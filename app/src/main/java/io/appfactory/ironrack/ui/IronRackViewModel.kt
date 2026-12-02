package io.appfactory.ironrack.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import io.appfactory.ironrack.AppContainer
import io.appfactory.ironrack.data.repository.exportCsvHistory
import io.appfactory.ironrack.data.repository.exportEncryptedBackup
import io.appfactory.ironrack.data.repository.exportJsonBackup
import io.appfactory.ironrack.data.repository.importEncryptedBackup
import io.appfactory.ironrack.data.repository.importJsonBackup
import io.appfactory.ironrack.domain.catalog.StarterPrograms
import io.appfactory.ironrack.domain.model.Exercise
import io.appfactory.ironrack.domain.model.MesocyclePlan
import io.appfactory.ironrack.domain.model.RoutineTemplate
import io.appfactory.ironrack.domain.model.WeightUnit
import io.appfactory.ironrack.domain.model.WorkoutSession
import io.appfactory.ironrack.platform.AppTier
import io.appfactory.ironrack.platform.IronRackGlanceWidget
import io.appfactory.ironrack.platform.TrainingBlockPdfExporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean

class IronRackViewModel(private val appContext: Context, private val container: AppContainer) : ViewModel() {
    private val _uiState = MutableStateFlow(IronRackUiState())
    val uiState: StateFlow<IronRackUiState> = _uiState.asStateFlow()
    private val isSavingWorkout = AtomicBoolean(false)
    private val authSyncHandler = IronRackAuthSyncHandler(appContext, container, _uiState, viewModelScope)

    init {
        observeCoreFlows()
    }

    private fun observeCoreFlows() {
        viewModelScope.launch {
            container.preferencesRepository.preferences.collect { prefs ->
                _uiState.update { state ->
                    val adjusted =
                        if (state.preferences.weightUnit != prefs.weightUnit) {
                            if (prefs.weightUnit == WeightUnit.KG) 100.0 else 225.0
                        } else {
                            state.plateTargetWeight
                        }
                    state.copy(preferences = prefs, plateTargetWeight = adjusted)
                }
            }
        }
        viewModelScope.launch {
            container.entitlementRepository.tier.collect { t -> _uiState.update { it.copy(tier = t) } }
        }
        viewModelScope.launch {
            container.accountAuthRepository.accountState.collect { acc ->
                _uiState.update { it.copy(accountState = acc) }
            }
        }
        viewModelScope.launch {
            container.cloudSyncRepository.syncState.collect { sync ->
                _uiState.update { it.copy(cloudSyncState = sync) }
            }
        }
        viewModelScope.launch {
            container.repository.allExercises.collect { e -> _uiState.update { it.copy(exercises = e) } }
        }
        viewModelScope.launch {
            container.repository.allRoutines.collect { r -> _uiState.update { it.copy(routines = r) } }
        }
        viewModelScope.launch {
            container.repository.sessions.collect { s -> _uiState.update { it.copy(sessions = s) } }
        }
        viewModelScope.launch {
            container.repository.activeMesocycle.collect { meso ->
                _uiState.update {
                    it.copy(activeMesocycle = meso ?: StarterPrograms.defaultMesocycle(System.currentTimeMillis()))
                }
            }
        }
        viewModelScope.launch {
            container.restTimerController.state.collect { timer ->
                _uiState.update { it.copy(restTimer = timer) }
            }
        }
    }

    fun onAction(action: IronRackAction) {
        when {
            handleNavigationAndSessionAction(action) -> Unit
            handleActiveDraftAction(action) -> Unit
            handlePlateAndLibraryAction(action) -> Unit
            handleAnalyticsAction(action) -> Unit
            handleBackupAction(action, container, _uiState) -> Unit
            authSyncHandler.handle(action) -> Unit
            else -> handleSettingsAction(action)
        }
    }

    private fun handleNavigationAndSessionAction(action: IronRackAction): Boolean {
        when (action) {
            is IronRackAction.SelectTab ->
                _uiState.update { it.copy(selectedTab = action.tab, activeOverlay = IronRackOverlay.NONE) }
            is IronRackAction.OpenOverlay ->
                _uiState.update { it.copy(activeOverlay = action.overlay, authError = null) }
            IronRackAction.CloseOverlay ->
                _uiState.update { it.copy(activeOverlay = IronRackOverlay.NONE, authError = null) }
            IronRackAction.DismissOnboarding -> launchIo { container.preferencesRepository.dismissOnboarding() }
            IronRackAction.LoadSampleData ->
                launchIo {
                    container.repository.loadSampleTrainingData()
                    container.preferencesRepository.dismissOnboarding()
                    IronRackGlanceWidget.refreshAll(appContext)
                    _uiState.postStatus("Loaded 3 sample PPL sessions & 6-week mesocycle.")
                }
            is IronRackAction.StartEmptyWorkout ->
                _uiState.update {
                    it.copy(
                        selectedTab = IronRackTab.WORKOUT,
                        activeOverlay = IronRackOverlay.NONE,
                        activeWorkout = WorkoutDraftReducer.startEmpty(action.title, it.exercises),
                    )
                }
            is IronRackAction.StartRoutineWorkout ->
                _uiState.update {
                    it.copy(
                        selectedTab = IronRackTab.WORKOUT,
                        activeOverlay = IronRackOverlay.NONE,
                        activeWorkout = WorkoutDraftReducer.startRoutine(action.routine, it.exercises),
                    )
                }
            IronRackAction.FinishActiveWorkout -> finishActiveWorkout()
            IronRackAction.DiscardActiveWorkout -> _uiState.update { it.copy(activeWorkout = null) }
            is IronRackAction.DeleteSession ->
                launchIo {
                    container.repository.deleteSession(action.sessionId)
                    IronRackGlanceWidget.refreshAll(appContext)
                    _uiState.postStatus("Workout session deleted.")
                }
            else -> return false
        }
        return true
    }

    private fun handleActiveDraftAction(action: IronRackAction): Boolean {
        when (action) {
            is IronRackAction.AddExerciseToWorkout ->
                _uiState.update { s ->
                    val next = s.activeWorkout?.let { WorkoutDraftReducer.addExercise(it, action.exercise) }
                    val msg = if (next != null) "Added ${action.exercise.name} to workout." else s.statusMessage
                    s.copy(activeWorkout = next, statusMessage = msg)
                }
            is IronRackAction.AddSetToExercise ->
                _uiState.update { s ->
                    val next =
                        s.activeWorkout?.let {
                            WorkoutDraftReducer.addSet(it, action.exerciseId, action.exerciseName)
                        }
                    s.copy(activeWorkout = next)
                }
            is IronRackAction.UpdateSet ->
                _uiState.update { s ->
                    val next =
                        s.activeWorkout?.let {
                            WorkoutDraftReducer.updateSet(it, action, s.preferences.weightUnit)
                        }
                    s.copy(activeWorkout = next)
                }
            is IronRackAction.ToggleSetCompleted ->
                _uiState.value.activeWorkout?.let { draft ->
                    val (updated, completedName) = WorkoutDraftReducer.toggleSetCompleted(draft, action.setId)
                    _uiState.update { it.copy(activeWorkout = updated) }
                    if (completedName != null) {
                        val restSec = _uiState.value.preferences.defaultRestSeconds
                        container.restTimerController.start(restSec, "Rest · $completedName")
                    }
                }
            is IronRackAction.RemoveSet ->
                _uiState.update { s ->
                    val filtered = s.activeWorkout?.sets?.filterNot { it.id == action.setId }
                    s.copy(activeWorkout = s.activeWorkout?.copy(sets = filtered.orEmpty()))
                }
            is IronRackAction.UpdateWorkoutNotes ->
                _uiState.update { s -> s.copy(activeWorkout = s.activeWorkout?.copy(notes = action.notes)) }
            else -> return false
        }
        return true
    }

    private fun handlePlateAndLibraryAction(action: IronRackAction): Boolean {
        when (action) {
            is IronRackAction.StartRestTimer -> container.restTimerController.start(action.seconds, action.label)
            IronRackAction.AddRest30s -> container.restTimerController.addSeconds(30)
            IronRackAction.SkipRestTimer -> container.restTimerController.skip()
            is IronRackAction.SetPlateTargetWeight ->
                _uiState.update { it.copy(plateTargetWeight = action.weight.coerceIn(0.0, 1200.0)) }
            is IronRackAction.StepPlateTargetWeight ->
                _uiState.update { s ->
                    s.copy(plateTargetWeight = (s.plateTargetWeight + action.delta).coerceIn(0.0, 1200.0))
                }
            is IronRackAction.SetBarWeight ->
                launchIo {
                    container.preferencesRepository.setBarWeight(_uiState.value.preferences.weightUnit, action.weight)
                }
            is IronRackAction.SetCollarWeight ->
                launchIo { container.preferencesRepository.setCollarWeightPerSide(action.weightPerSide) }
            is IronRackAction.AdjustPlateInventoryPairs -> {
                val prefs = _uiState.value.preferences
                val unit = prefs.weightUnit
                val inv = if (unit == WeightUnit.KG) prefs.customKgInventory else prefs.customLbInventory
                val updated =
                    inv.map { spec ->
                        if (spec.weight == action.plateWeight) {
                            spec.copy(availablePairs = (spec.availablePairs + action.delta).coerceIn(0, 12))
                        } else {
                            spec
                        }
                    }
                launchIo { container.preferencesRepository.saveCustomPlateInventory(unit, updated) }
            }
            is IronRackAction.AddCustomExercise ->
                launchIo {
                    container.repository.addCustomExercise(
                        Exercise(
                            id = "custom_${UUID.randomUUID()}",
                            name = action.name.trim(),
                            primaryMuscle = action.primaryMuscle,
                            equipment = action.equipment,
                            isCustom = true,
                            cues = action.cues.trim(),
                        ),
                    )
                    _uiState.postStatus("Added custom exercise: ${action.name.trim()}")
                }
            is IronRackAction.AddCustomRoutine ->
                launchIo {
                    container.repository.addCustomRoutine(
                        RoutineTemplate(
                            id = "routine_${UUID.randomUUID()}",
                            name = action.name.trim(),
                            programGroup = "Custom",
                            description = action.description.trim().ifBlank { "Custom user routine" },
                            exerciseIds = action.exerciseIds,
                            defaultSets = action.defaultSets.coerceIn(1, 10),
                            defaultReps = action.defaultReps.coerceIn(1, 30),
                            restSeconds = _uiState.value.preferences.defaultRestSeconds,
                            isBuiltIn = false,
                        ),
                    )
                    _uiState.postStatus("Saved custom routine: ${action.name.trim()}")
                }
            else -> return false
        }
        return true
    }

    private fun handleAnalyticsAction(action: IronRackAction): Boolean {
        when (action) {
            is IronRackAction.SelectAnalyticsExercise ->
                _uiState.update { it.copy(selectedAnalyticsExerciseId = action.exerciseId) }
            is IronRackAction.SaveMesocycle ->
                launchIo {
                    val weeks = action.weeksCount.coerceIn(4, 12)
                    val plan =
                        MesocyclePlan(
                            id = _uiState.value.activeMesocycle?.id ?: "meso_default",
                            name = action.name.trim().ifBlank { "Custom Strength Block" },
                            focusGoal = "Progressive +${action.incrementKg} kg overload with Week $weeks deload",
                            weeksCount = weeks,
                            currentWeek = action.currentWeek.coerceIn(1, weeks),
                            progressionIncrementKg = action.incrementKg.coerceIn(1.0, 10.0),
                            deloadWeekNumber = weeks,
                            startedAtEpochMs = System.currentTimeMillis(),
                        )
                    container.repository.saveMesocycle(plan)
                    _uiState.postStatus("Updated Mesocycle: ${plan.name}")
                }
            IronRackAction.AdvanceMesocycleWeek ->
                _uiState.value.activeMesocycle?.let { meso ->
                    val nextWeek = if (meso.currentWeek >= meso.weeksCount) 1 else meso.currentWeek + 1
                    launchIo {
                        container.repository.saveMesocycle(meso.copy(currentWeek = nextWeek))
                        _uiState.postStatus("Advanced mesocycle to Week $nextWeek/${meso.weeksCount}")
                    }
                }
            IronRackAction.RunAiMesocycleCoach -> runAiCoach()
            IronRackAction.ExportPdfReport ->
                launchIo {
                    val s = _uiState.value
                    val res =
                        TrainingBlockPdfExporter.exportReport(
                            appContext,
                            s.sessions,
                            s.activeMesocycle,
                            s.symmetryReport,
                            s.preferences.weightUnit,
                        )
                    val msg = res.fold({ "PDF Report saved: ${it.name}" }, { "PDF export failed: ${it.message}" })
                    _uiState.postStatus(msg)
                }
            else -> return false
        }
        return true
    }

    private fun handleSettingsAction(action: IronRackAction) {
        when (action) {
            is IronRackAction.SetWeightUnit -> launchIo { container.preferencesRepository.setWeightUnit(action.unit) }
            is IronRackAction.SetTier ->
                launchIo {
                    container.entitlementRepository.setPreviewTier(action.tier)
                    if (action.tier == AppTier.FREE) {
                        _uiState.update { it.copy(aiCoachRecommendation = null, lastExportPreview = null) }
                    }
                }
            IronRackAction.RestorePurchases ->
                launchIo {
                    container.entitlementRepository.refreshEntitlements()
                    val label = if (container.entitlementRepository.tier.value == AppTier.PRO) {
                        "IronRack Pro entitlement restored."
                    } else {
                        "Checked purchases: Free Core plan active."
                    }
                    _uiState.postStatus(label)
                }
            is IronRackAction.SetOneRmFormula ->
                launchIo { container.preferencesRepository.setOneRmFormula(action.formula) }
            is IronRackAction.SetDefaultRestSeconds ->
                launchIo { container.preferencesRepository.setDefaultRestSeconds(action.seconds) }
            is IronRackAction.SetThemeMode -> launchIo { container.preferencesRepository.setThemeMode(action.mode) }
            is IronRackAction.SetDynamicColor ->
                launchIo { container.preferencesRepository.setDynamicColor(action.enabled) }
            is IronRackAction.SetHapticsEnabled ->
                launchIo { container.preferencesRepository.setHapticsEnabled(action.enabled) }
            IronRackAction.ClearStatusMessage -> _uiState.update { it.copy(statusMessage = null) }
            else -> Unit
        }
    }

    private fun finishActiveWorkout() {
        val draft = _uiState.value.activeWorkout ?: return
        val completedSets = draft.sets.filter { it.completed }
        if (completedSets.isEmpty()) {
            _uiState.postStatus("Check off at least 1 completed set before finishing.")
        } else if (isSavingWorkout.compareAndSet(false, true)) {
            launchIo {
                try {
                    val saved =
                        container.repository.saveWorkoutSession(
                            session =
                            WorkoutSession(
                                id = draft.sessionId,
                                title = draft.title,
                                routineId = draft.routineId,
                                startedAtEpochMs = draft.startedAtEpochMs,
                                completedAtEpochMs = System.currentTimeMillis(),
                                notes = draft.notes,
                                sets = completedSets,
                            ),
                            formula = _uiState.value.preferences.oneRmFormula,
                        )
                    container.restTimerController.skip()
                    IronRackGlanceWidget.refreshAll(appContext)
                    _uiState.update {
                        it.copy(
                            activeWorkout = null,
                            statusMessage = "Workout saved! ${saved.workingSetCount} sets · ${saved.prCount} PRs",
                        )
                    }
                } finally {
                    isSavingWorkout.set(false)
                }
            }
        }
    }

    private fun runAiCoach() {
        if (!_uiState.value.isPro) return
        _uiState.update { it.copy(isAiCoachLoading = true) }
        launchIo {
            try {
                val state = _uiState.value
                val rec =
                    container.aiAdvisorRepository.generateCoaching(
                        sessions = state.sessions,
                        exercisesById = state.exercises.associateBy { it.id },
                        mesocycle = state.activeMesocycle,
                        unit = state.preferences.weightUnit,
                    )
                if (_uiState.value.isPro) {
                    _uiState.update {
                        it.copy(
                            aiCoachRecommendation = rec,
                            statusMessage = "AI Coach updated (${rec.sourceLabel})",
                        )
                    }
                }
            } finally {
                _uiState.update { it.copy(isAiCoachLoading = false) }
            }
        }
    }

    class Factory(private val context: Context, private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            IronRackViewModel(context.applicationContext, container) as T
    }
}

private fun ViewModel.handleBackupAction(
    action: IronRackAction,
    container: AppContainer,
    uiState: MutableStateFlow<IronRackUiState>,
): Boolean {
    when (action) {
        IronRackAction.ExportJsonBackup ->
            launchIo {
                val json = container.repository.exportJsonBackup()
                val msg = "JSON exported (${json.length} chars)"
                uiState.update {
                    it.copy(lastExportPreview = json, lastExportKind = ExportKind.JSON, statusMessage = msg)
                }
            }
        is IronRackAction.ImportJsonBackup ->
            launchIo {
                val res = container.repository.importJsonBackup(action.rawJson)
                if (res.isSuccess) IronRackGlanceWidget.refreshAll(container.appContextForWidget())
                val msg = res.fold({ "Imported $it sessions." }, { "JSON import failed: ${it.message}" })
                uiState.postStatus(msg)
            }
        IronRackAction.ExportCsvHistory ->
            launchIo {
                val csv = container.repository.exportCsvHistory()
                val msg = "CSV exported (${csv.lines().size - 1} rows)"
                uiState.update {
                    it.copy(lastExportPreview = csv, lastExportKind = ExportKind.CSV, statusMessage = msg)
                }
            }
        is IronRackAction.ExportEncryptedBackup ->
            launchIo {
                container.repository.exportEncryptedBackup(action.passphrase).fold(
                    onSuccess = { blob ->
                        uiState.update {
                            it.copy(
                                lastExportPreview = blob,
                                lastExportKind = ExportKind.ENCRYPTED,
                                statusMessage = "AES-256-GCM backup ready.",
                            )
                        }
                    },
                    onFailure = { uiState.postStatus("Encryption failed: ${it.message}") },
                )
            }
        is IronRackAction.ImportEncryptedBackup ->
            launchIo {
                val res = container.repository.importEncryptedBackup(action.blob, action.passphrase)
                if (res.isSuccess) IronRackGlanceWidget.refreshAll(container.appContextForWidget())
                val msg = res.fold({ "Decrypted & restored $it sessions." }, { "Decrypt failed: ${it.message}" })
                uiState.postStatus(msg)
            }
        else -> return false
    }
    return true
}

private fun ViewModel.launchIo(block: suspend () -> Unit) {
    viewModelScope.launch(Dispatchers.IO) { block() }
}

private fun MutableStateFlow<IronRackUiState>.postStatus(message: String) {
    update { it.copy(statusMessage = message) }
}
