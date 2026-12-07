package io.appfactory.ironrack.ui

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import io.appfactory.ironrack.AppContainer
import io.appfactory.ironrack.R
import io.appfactory.ironrack.data.repository.exportCsvHistory
import io.appfactory.ironrack.data.repository.exportEncryptedBackup
import io.appfactory.ironrack.data.repository.exportJsonBackup
import io.appfactory.ironrack.data.repository.importEncryptedBackup
import io.appfactory.ironrack.data.repository.importJsonBackup
import io.appfactory.ironrack.domain.catalog.ExerciseCatalog
import io.appfactory.ironrack.domain.catalog.StarterPrograms
import io.appfactory.ironrack.domain.catalog.localizedBuiltInExerciseNameRes
import io.appfactory.ironrack.domain.model.Exercise
import io.appfactory.ironrack.domain.model.MesocyclePlan
import io.appfactory.ironrack.domain.model.RoutineTemplate
import io.appfactory.ironrack.domain.model.WeightUnit
import io.appfactory.ironrack.domain.model.WorkoutSession
import io.appfactory.ironrack.domain.model.WorkoutSet
import io.appfactory.ironrack.platform.AppLocaleManager
import io.appfactory.ironrack.platform.AppTier
import io.appfactory.ironrack.platform.BackupShareHelper
import io.appfactory.ironrack.platform.IronRackGlanceWidget
import io.appfactory.ironrack.platform.TrainingBlockPdfExporter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean

private const val KEY_ACTIVE_WORKOUT_DRAFT = "active_workout_draft_json"

class IronRackViewModel(
    private val appContext: Context,
    private val container: AppContainer,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle(),
) : ViewModel() {
    private val draftJson = Json { ignoreUnknownKeys = true }
    private val _uiState =
        MutableStateFlow(
            IronRackUiState(
                isBillingLive = container.entitlementRepository.isBillingLive,
                activeWorkout =
                savedStateHandle.get<String>(KEY_ACTIVE_WORKOUT_DRAFT)?.let { raw ->
                    runCatching { draftJson.decodeFromString<ActiveWorkoutDraft>(raw) }.getOrNull()
                },
            ),
        )
    val uiState: StateFlow<IronRackUiState> = _uiState.asStateFlow()
    private val isSavingWorkout = AtomicBoolean(false)
    private val authSyncHandler = IronRackAuthSyncHandler(appContext, container, _uiState, viewModelScope)
    private val locContext: Context get() = AppLocaleManager.wrapContext(appContext)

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
            container.entitlementRepository.source.collect { src ->
                _uiState.update { it.copy(entitlementSource = src) }
            }
        }
        viewModelScope.launch {
            container.entitlementRepository.selectedPlan.collect { plan ->
                _uiState.update { it.copy(selectedBillingPlan = plan) }
            }
        }
        viewModelScope.launch {
            container.entitlementRepository.billingCatalog.collect { catalog ->
                _uiState.update { it.copy(billingCatalog = catalog) }
            }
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
        viewModelScope.launch {
            _uiState
                .map { it.activeWorkout }
                .distinctUntilChanged()
                .collect { draft ->
                    if (draft == null) {
                        savedStateHandle.remove<String>(KEY_ACTIVE_WORKOUT_DRAFT)
                    } else {
                        savedStateHandle[KEY_ACTIVE_WORKOUT_DRAFT] = draftJson.encodeToString(draft)
                    }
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
            IronRackAction.DismissOnboarding -> launchIo(_uiState) {
                container.preferencesRepository.dismissOnboarding()
            }
            IronRackAction.LoadSampleData ->
                launchIo(_uiState) {
                    container.repository.loadSampleTrainingData()
                    container.preferencesRepository.dismissOnboarding()
                    IronRackGlanceWidget.refreshAll(appContext)
                    _uiState.postStatus(locContext.getString(R.string.status_loaded_samples))
                }
            is IronRackAction.StartEmptyWorkout ->
                _uiState.update { state ->
                    val nextWorkout =
                        if (action.preserveExisting && state.activeWorkout != null) {
                            state.activeWorkout
                        } else {
                            WorkoutDraftReducer.startEmpty(
                                action.title,
                                state.exercises.ifEmpty { ExerciseCatalog.builtInExercises },
                            )
                        }
                    state.copy(
                        selectedTab = IronRackTab.WORKOUT,
                        activeOverlay = IronRackOverlay.NONE,
                        activeWorkout = nextWorkout,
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
                launchIo(_uiState) {
                    container.repository.deleteSession(action.sessionId)
                    IronRackGlanceWidget.refreshAll(appContext)
                    _uiState.postStatus(locContext.getString(R.string.status_session_deleted))
                }
            else -> return false
        }
        return true
    }

    private fun handleActiveDraftAction(action: IronRackAction): Boolean {
        when (action) {
            is IronRackAction.AddExerciseToWorkout -> addExerciseToWorkout(locContext, _uiState, action.exercise)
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
                toggleDraftSetCompleted(locContext, container, _uiState, action.setId)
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
                launchIo(_uiState) {
                    container.preferencesRepository.setBarWeight(_uiState.value.preferences.weightUnit, action.weight)
                }
            is IronRackAction.SetCollarWeight ->
                launchIo(_uiState) { container.preferencesRepository.setCollarWeightPerSide(action.weightPerSide) }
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
                launchIo(_uiState) { container.preferencesRepository.saveCustomPlateInventory(unit, updated) }
            }
            is IronRackAction.AddCustomExercise ->
                launchIo(_uiState) {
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
                    _uiState.postStatus(
                        locContext.getString(R.string.status_added_custom_exercise, action.name.trim()),
                    )
                }
            is IronRackAction.AddCustomRoutine ->
                launchIo(_uiState) {
                    container.repository.addCustomRoutine(
                        RoutineTemplate(
                            id = "routine_${UUID.randomUUID()}",
                            name = action.name.trim(),
                            programGroup = "Custom",
                            description = action.description.trim().ifBlank {
                                locContext.getString(R.string.routine_custom_default_desc)
                            },
                            exerciseIds = action.exerciseIds,
                            defaultSets = action.defaultSets.coerceIn(1, 10),
                            defaultReps = action.defaultReps.coerceIn(1, 30),
                            restSeconds = _uiState.value.preferences.defaultRestSeconds,
                            isBuiltIn = false,
                        ),
                    )
                    _uiState.postStatus(
                        locContext.getString(R.string.status_saved_custom_routine, action.name.trim()),
                    )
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
                launchIo(_uiState) {
                    val weeks = action.weeksCount.coerceIn(4, 12)
                    val plan =
                        MesocyclePlan(
                            id = _uiState.value.activeMesocycle?.id ?: "meso_default",
                            name = action.name.trim().ifBlank {
                                locContext.getString(R.string.mesocycle_custom_default_name)
                            },
                            focusGoal = "Progressive +${action.incrementKg} kg overload with Week $weeks deload",
                            weeksCount = weeks,
                            currentWeek = action.currentWeek.coerceIn(1, weeks),
                            progressionIncrementKg = action.incrementKg.coerceIn(1.0, 10.0),
                            deloadWeekNumber = weeks,
                            startedAtEpochMs = System.currentTimeMillis(),
                        )
                    container.repository.saveMesocycle(plan)
                    _uiState.postStatus(locContext.getString(R.string.status_updated_mesocycle, plan.name))
                }
            IronRackAction.AdvanceMesocycleWeek ->
                _uiState.value.activeMesocycle?.let { meso ->
                    val nextWeek = if (meso.currentWeek >= meso.weeksCount) 1 else meso.currentWeek + 1
                    launchIo(_uiState) {
                        container.repository.saveMesocycle(meso.copy(currentWeek = nextWeek))
                        _uiState.postStatus(
                            locContext.getString(R.string.status_advanced_mesocycle, nextWeek, meso.weeksCount),
                        )
                    }
                }
            IronRackAction.RunAiMesocycleCoach -> runAiCoach()
            IronRackAction.ExportPdfReport ->
                launchIo(_uiState) {
                    val s = _uiState.value
                    val res =
                        TrainingBlockPdfExporter.exportReport(
                            locContext,
                            s.sessions,
                            s.activeMesocycle,
                            s.symmetryReport,
                            s.preferences.weightUnit,
                        )
                    val msg =
                        res.fold(
                            { locContext.getString(R.string.status_pdf_saved, it.name) },
                            { locContext.getString(R.string.status_pdf_failed, it.message.orEmpty()) },
                        )
                    _uiState.postStatus(msg)
                }
            else -> return false
        }
        return true
    }

    private fun handleSettingsAction(action: IronRackAction) {
        if (handleEntitlementAction(action, container, _uiState, locContext)) return
        when (action) {
            is IronRackAction.SetWeightUnit ->
                launchIo(_uiState) { container.preferencesRepository.setWeightUnit(action.unit) }
            is IronRackAction.SetOneRmFormula ->
                launchIo(_uiState) { container.preferencesRepository.setOneRmFormula(action.formula) }
            is IronRackAction.SetDefaultRestSeconds ->
                launchIo(_uiState) { container.preferencesRepository.setDefaultRestSeconds(action.seconds) }
            is IronRackAction.SetThemeMode ->
                launchIo(_uiState) { container.preferencesRepository.setThemeMode(action.mode) }
            is IronRackAction.SetDynamicColor ->
                launchIo(_uiState) { container.preferencesRepository.setDynamicColor(action.enabled) }
            is IronRackAction.SetHapticsEnabled ->
                launchIo(_uiState) { container.preferencesRepository.setHapticsEnabled(action.enabled) }
            IronRackAction.ClearStatusMessage -> _uiState.update { it.copy(statusMessage = null) }
            else -> Unit
        }
    }

    private fun finishActiveWorkout() {
        val draft = _uiState.value.activeWorkout ?: return
        val completedSets = draft.sets.filter { it.completed }
        if (completedSets.isEmpty()) {
            _uiState.postStatus(locContext.getString(R.string.status_need_completed_set))
        } else if (isSavingWorkout.compareAndSet(false, true)) {
            val payload = FinishWorkoutPayload(draft = draft, completedSets = completedSets)
            launchIo(_uiState) {
                saveActiveWorkoutSession(appContext, container, _uiState, isSavingWorkout, payload)
            }
        }
    }

    private fun runAiCoach() {
        if (!_uiState.value.isPro) return
        _uiState.update { it.copy(isAiCoachLoading = true) }
        launchIo(_uiState) {
            try {
                executeAiCoach(_uiState, container, locContext)
            } finally {
                _uiState.update { it.copy(isAiCoachLoading = false) }
            }
        }
    }

    class Factory(private val context: Context, private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
            val handle = runCatching { extras.createSavedStateHandle() }.getOrElse { SavedStateHandle() }
            return IronRackViewModel(context.applicationContext, container, handle) as T
        }
    }
}

private suspend fun executeAiCoach(
    uiState: MutableStateFlow<IronRackUiState>,
    container: AppContainer,
    locContext: Context,
) {
    val state = uiState.value
    val result =
        runCatching {
            container.aiAdvisorRepository.generateCoaching(
                sessions = state.sessions,
                exercisesById = state.exercises.associateBy { it.id },
                mesocycle = state.activeMesocycle,
                unit = state.preferences.weightUnit,
            )
        }
    result.onSuccess { rec ->
        if (uiState.value.isPro) {
            val msg =
                locContext.getString(
                    R.string.status_ai_coach_updated,
                    localizedCoachSource(locContext, rec.sourceLabel),
                )
            uiState.update { it.copy(aiCoachRecommendation = rec, statusMessage = msg) }
        }
    }.onFailure { err ->
        if (err is CancellationException) throw err
        uiState.postStatus(err.message?.takeIf { it.isNotBlank() } ?: "AI coach unavailable.")
    }
}

private data class FinishWorkoutPayload(val draft: ActiveWorkoutDraft, val completedSets: List<WorkoutSet>)

private suspend fun saveActiveWorkoutSession(
    appContext: Context,
    container: AppContainer,
    uiState: MutableStateFlow<IronRackUiState>,
    isSavingWorkout: AtomicBoolean,
    payload: FinishWorkoutPayload,
) {
    val draft = payload.draft
    val locContext = AppLocaleManager.wrapContext(appContext)
    try {
        runCatching {
            container.repository.saveWorkoutSession(
                session =
                WorkoutSession(
                    id = draft.sessionId,
                    title = draft.title,
                    routineId = draft.routineId,
                    startedAtEpochMs = draft.startedAtEpochMs,
                    completedAtEpochMs = System.currentTimeMillis(),
                    notes = draft.notes,
                    sets = payload.completedSets,
                ),
                formula = uiState.value.preferences.oneRmFormula,
            )
        }.onSuccess { saved ->
            container.restTimerController.skip()
            IronRackGlanceWidget.refreshAll(appContext)
            uiState.update {
                it.copy(
                    activeWorkout = null,
                    statusMessage =
                    locContext.getString(
                        R.string.status_workout_saved,
                        saved.workingSetCount,
                        saved.prCount,
                    ),
                )
            }
        }.onFailure { err ->
            if (err is CancellationException) throw err
            uiState.postStatus(err.message?.takeIf { it.isNotBlank() } ?: "Unable to save workout.")
        }
    } finally {
        isSavingWorkout.set(false)
    }
}

private fun ViewModel.handleBackupAction(
    action: IronRackAction,
    container: AppContainer,
    uiState: MutableStateFlow<IronRackUiState>,
): Boolean {
    val loc = AppLocaleManager.wrapContext(container.appContextForWidget())
    when (action) {
        IronRackAction.ExportJsonBackup ->
            launchIo(uiState) {
                val json = container.repository.exportJsonBackup()
                val msg = loc.getString(R.string.status_json_exported, json.length)
                uiState.update {
                    it.copy(lastExportPreview = json, lastExportKind = ExportKind.JSON, statusMessage = msg)
                }
            }
        is IronRackAction.ImportJsonBackup ->
            launchIo(uiState) {
                val res = container.repository.importJsonBackup(action.rawJson)
                if (res.isSuccess) IronRackGlanceWidget.refreshAll(container.appContextForWidget())
                val msg =
                    res.fold(
                        { loc.getString(R.string.status_imported_sessions, it) },
                        { loc.getString(R.string.status_json_import_failed, it.message.orEmpty()) },
                    )
                uiState.postStatus(msg)
            }
        IronRackAction.ExportCsvHistory ->
            launchIo(uiState) {
                val csv = container.repository.exportCsvHistory()
                val msg = loc.getString(R.string.status_csv_exported, csv.lines().size - 1)
                uiState.update {
                    it.copy(lastExportPreview = csv, lastExportKind = ExportKind.CSV, statusMessage = msg)
                }
            }
        is IronRackAction.ExportEncryptedBackup ->
            launchIo(uiState) {
                container.repository.exportEncryptedBackup(action.passphrase).fold(
                    onSuccess = { blob ->
                        uiState.update {
                            it.copy(
                                lastExportPreview = blob,
                                lastExportKind = ExportKind.ENCRYPTED,
                                statusMessage = loc.getString(R.string.status_aes_ready),
                            )
                        }
                    },
                    onFailure = {
                        uiState.postStatus(loc.getString(R.string.status_encryption_failed, it.message.orEmpty()))
                    },
                )
            }
        is IronRackAction.ImportEncryptedBackup ->
            launchIo(uiState) {
                val res = container.repository.importEncryptedBackup(action.blob, action.passphrase)
                if (res.isSuccess) IronRackGlanceWidget.refreshAll(container.appContextForWidget())
                val msg =
                    res.fold(
                        { loc.getString(R.string.status_decrypted_sessions, it) },
                        { loc.getString(R.string.status_decrypt_failed, it.message.orEmpty()) },
                    )
                uiState.postStatus(msg)
            }
        is IronRackAction.UpdateImportDraftText ->
            uiState.update { it.copy(importDraftText = action.text, importReadError = null) }
        IronRackAction.ClearImportDraft ->
            uiState.update { it.copy(importDraftText = "", importReadError = null) }
        is IronRackAction.LoadBackupFileFromUri -> loadBackupFileFromUri(action, container, uiState, loc)
        else -> return false
    }
    return true
}

private fun ViewModel.loadBackupFileFromUri(
    action: IronRackAction.LoadBackupFileFromUri,
    container: AppContainer,
    uiState: MutableStateFlow<IronRackUiState>,
    loc: Context,
) {
    launchIo(uiState) {
        val ctx = container.appContextForWidget()
        BackupShareHelper.readTextFromUri(ctx, action.uri).fold(
            onSuccess = { raw -> uiState.update { it.copy(importDraftText = raw, importReadError = null) } },
            onFailure = { err ->
                val msg = err.message?.takeIf { it.isNotBlank() }
                    ?: loc.getString(R.string.settings_backup_read_error)
                uiState.update { it.copy(importReadError = msg, statusMessage = msg) }
            },
        )
    }
}

private fun addExerciseToWorkout(locContext: Context, uiState: MutableStateFlow<IronRackUiState>, exercise: Exercise) {
    uiState.update { s ->
        val next = s.activeWorkout?.let { WorkoutDraftReducer.addExercise(it, exercise) }
        val exName =
            localizedBuiltInExerciseNameRes(exercise.id)?.let { locContext.getString(it) }
                ?: exercise.name
        val msg =
            if (next != null) {
                locContext.getString(R.string.status_added_exercise, exName)
            } else {
                s.statusMessage
            }
        s.copy(activeWorkout = next, statusMessage = msg)
    }
}

private fun toggleDraftSetCompleted(
    locContext: Context,
    container: AppContainer,
    uiState: MutableStateFlow<IronRackUiState>,
    setId: String,
) {
    val draft = uiState.value.activeWorkout ?: return
    val (updated, completedName) = WorkoutDraftReducer.toggleSetCompleted(draft, setId)
    uiState.update { it.copy(activeWorkout = updated) }
    if (completedName == null) return
    val set = draft.sets.firstOrNull { it.id == setId }
    val resolvedName =
        set?.let { s ->
            localizedBuiltInExerciseNameRes(s.exerciseId)?.let { locContext.getString(it) }
        } ?: completedName
    val restSec = uiState.value.preferences.defaultRestSeconds
    container.restTimerController.start(
        restSec,
        locContext.getString(R.string.rest_timer_exercise_label, resolvedName),
    )
}

private fun localizedCoachSource(context: Context, sourceLabel: String): String = when (sourceLabel) {
    "Offline Strength Heuristic Engine" -> context.getString(R.string.coach_source_heuristic)
    "Offline Heuristic Coach (FOSS)" -> context.getString(R.string.coach_source_foss)
    "Gemini AI Preview (Local Heuristic Fallback)" -> context.getString(R.string.coach_source_gemini_fallback)
    "Gemini 2.5 Flash (Firebase AI Logic)" -> context.getString(R.string.coach_source_gemini_live)
    else -> sourceLabel
}

private fun ViewModel.launchIo(uiState: MutableStateFlow<IronRackUiState>? = null, block: suspend () -> Unit) {
    val handler =
        CoroutineExceptionHandler { _, throwable ->
            if (throwable is CancellationException) throw throwable
            uiState?.postStatus(throwable.message?.takeIf { it.isNotBlank() } ?: "Unexpected error.")
        }
    viewModelScope.launch(Dispatchers.IO + handler) {
        runCatching { block() }.onFailure { throwable ->
            if (throwable is CancellationException) throw throwable
            uiState?.postStatus(throwable.message?.takeIf { it.isNotBlank() } ?: "Unexpected error.")
        }
    }
}

private fun ViewModel.handleEntitlementAction(
    action: IronRackAction,
    container: AppContainer,
    uiState: MutableStateFlow<IronRackUiState>,
    locContext: Context,
): Boolean {
    when (action) {
        is IronRackAction.SetTier ->
            launchIo(uiState) {
                container.entitlementRepository.setPreviewTier(action.tier)
                if (action.tier == AppTier.FREE) {
                    uiState.update { it.copy(aiCoachRecommendation = null, lastExportPreview = null) }
                }
            }
        is IronRackAction.SelectBillingPlan ->
            launchIo(uiState) { container.entitlementRepository.selectPlan(action.plan) }
        is IronRackAction.PurchasePlan -> purchasePlan(action, container, uiState, locContext)
        IronRackAction.RestorePurchases -> restorePurchases(container, uiState, locContext)
        else -> return false
    }
    return true
}

private fun ViewModel.purchasePlan(
    action: IronRackAction.PurchasePlan,
    container: AppContainer,
    uiState: MutableStateFlow<IronRackUiState>,
    locContext: Context,
) {
    launchIo(uiState) {
        container.entitlementRepository.selectPlan(action.plan)
        container.entitlementRepository
            .purchaseOrPreviewUpgrade(action.plan, action.activity)
            .fold(
                onSuccess = { tier ->
                    if (tier == AppTier.PRO) {
                        val msgRes =
                            if (container.entitlementRepository.isBillingLive) {
                                R.string.sub_pro_unlocked
                            } else {
                                R.string.status_pro_preview_enabled
                            }
                        uiState.postStatus(locContext.getString(msgRes))
                    }
                },
                onFailure = { err ->
                    val msg = err.message?.takeIf { it.isNotBlank() }
                        ?: locContext.getString(R.string.status_auth_failed)
                    uiState.postStatus(msg)
                },
            )
    }
}

private fun ViewModel.restorePurchases(
    container: AppContainer,
    uiState: MutableStateFlow<IronRackUiState>,
    locContext: Context,
) {
    launchIo(uiState) {
        container.entitlementRepository
            .restorePurchases()
            .fold(
                onSuccess = { tier ->
                    val label = if (tier == AppTier.PRO) {
                        locContext.getString(R.string.status_pro_restored)
                    } else {
                        locContext.getString(R.string.status_free_plan_active)
                    }
                    uiState.postStatus(label)
                },
                onFailure = { err ->
                    val msg = err.message?.takeIf { it.isNotBlank() }
                        ?: locContext.getString(R.string.status_free_plan_active)
                    uiState.postStatus(msg)
                },
            )
    }
}

private fun MutableStateFlow<IronRackUiState>.postStatus(message: String) {
    update { it.copy(statusMessage = message) }
}
