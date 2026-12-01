package io.appfactory.ironrack.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import io.appfactory.ironrack.AppContainer
import io.appfactory.ironrack.domain.catalog.StarterPrograms
import io.appfactory.ironrack.domain.model.Exercise
import io.appfactory.ironrack.domain.model.MesocyclePlan
import io.appfactory.ironrack.domain.model.RoutineTemplate
import io.appfactory.ironrack.domain.model.SetType
import io.appfactory.ironrack.domain.model.WeightUnit
import io.appfactory.ironrack.domain.model.WorkoutSession
import io.appfactory.ironrack.domain.model.WorkoutSet
import io.appfactory.ironrack.platform.IronRackGlanceWidget
import io.appfactory.ironrack.platform.TrainingBlockPdfExporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

class IronRackViewModel(
    private val appContext: Context,
    private val container: AppContainer,
) : ViewModel() {
    private val _uiState = MutableStateFlow(IronRackUiState())
    val uiState: StateFlow<IronRackUiState> = _uiState.asStateFlow()

    init {
        observeCoreFlows()
    }

    private fun observeCoreFlows() {
        viewModelScope.launch {
            container.preferencesRepository.preferences.collect { prefs ->
                _uiState.update { state ->
                    val adjustedTarget =
                        if (state.preferences.weightUnit != prefs.weightUnit) {
                            if (prefs.weightUnit == WeightUnit.KG) 100.0 else 225.0
                        } else {
                            state.plateTargetWeight
                        }
                    state.copy(preferences = prefs, plateTargetWeight = adjustedTarget)
                }
            }
        }
        viewModelScope.launch {
            container.entitlementRepository.tier.collect { tier ->
                _uiState.update { it.copy(tier = tier) }
            }
        }
        viewModelScope.launch {
            container.accountAuthRepository.accountState.collect { acc ->
                _uiState.update { it.copy(accountState = acc) }
            }
        }
        viewModelScope.launch {
            container.repository.allExercises.collect { exercises ->
                _uiState.update { it.copy(exercises = exercises) }
            }
        }
        viewModelScope.launch {
            container.repository.allRoutines.collect { routines ->
                _uiState.update { it.copy(routines = routines) }
            }
        }
        viewModelScope.launch {
            container.repository.sessions.collect { sessions ->
                _uiState.update { it.copy(sessions = sessions) }
            }
        }
        viewModelScope.launch {
            container.repository.activeMesocycle.collect { meso ->
                _uiState.update {
                    it.copy(
                        activeMesocycle = meso ?: StarterPrograms.defaultMesocycle(System.currentTimeMillis()),
                    )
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
        when (action) {
            is IronRackAction.SelectTab -> _uiState.update { it.copy(selectedTab = action.tab) }
            IronRackAction.DismissOnboarding -> launchIo { container.preferencesRepository.dismissOnboarding() }
            IronRackAction.LoadSampleData -> handleLoadSampleData()
            is IronRackAction.StartEmptyWorkout -> startEmptyWorkout(action.title)
            is IronRackAction.StartRoutineWorkout -> startRoutineWorkout(action.routine)
            is IronRackAction.AddExerciseToWorkout -> addExerciseToActiveWorkout(action.exercise)
            is IronRackAction.AddSetToExercise -> addSetToExercise(action.exerciseId, action.exerciseName)
            is IronRackAction.UpdateSet -> updateDraftSet(action)
            is IronRackAction.ToggleSetCompleted -> toggleDraftSetCompleted(action.setId)
            is IronRackAction.RemoveSet -> removeDraftSet(action.setId)
            is IronRackAction.UpdateWorkoutNotes ->
                _uiState.update { s -> s.copy(activeWorkout = s.activeWorkout?.copy(notes = action.notes)) }
            IronRackAction.FinishActiveWorkout -> finishActiveWorkout()
            IronRackAction.DiscardActiveWorkout -> _uiState.update { it.copy(activeWorkout = null) }
            is IronRackAction.DeleteSession -> launchIo { container.repository.deleteSession(action.sessionId) }
            is IronRackAction.StartRestTimer -> container.restTimerController.start(action.seconds, action.label)
            IronRackAction.AddRest30s -> container.restTimerController.addSeconds(30)
            IronRackAction.SkipRestTimer -> container.restTimerController.skip()
            is IronRackAction.SetPlateTargetWeight ->
                _uiState.update { it.copy(plateTargetWeight = action.weight.coerceIn(0.0, 1200.0)) }
            is IronRackAction.StepPlateTargetWeight ->
                _uiState.update { it.copy(plateTargetWeight = (it.plateTargetWeight + action.delta).coerceIn(0.0, 1200.0)) }
            is IronRackAction.SetWeightUnit -> launchIo { container.preferencesRepository.setWeightUnit(action.unit) }
            is IronRackAction.SetBarWeight ->
                launchIo { container.preferencesRepository.setBarWeight(_uiState.value.preferences.weightUnit, action.weight) }
            is IronRackAction.SetCollarWeight ->
                launchIo { container.preferencesRepository.setCollarWeightPerSide(action.weightPerSide) }
            is IronRackAction.AdjustPlateInventoryPairs -> adjustPlateInventory(action.plateWeight, action.delta)
            else -> handleSecondaryAction(action)
        }
    }

    private fun handleSecondaryAction(action: IronRackAction) {
        when (action) {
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
                    postStatus("Added custom exercise: ${action.name.trim()}")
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
                    postStatus("Saved custom routine: ${action.name.trim()}")
                }
            is IronRackAction.SelectAnalyticsExercise ->
                _uiState.update { it.copy(selectedAnalyticsExerciseId = action.exerciseId) }
            is IronRackAction.SaveMesocycle -> saveMesocycle(action)
            IronRackAction.AdvanceMesocycleWeek -> advanceMesocycleWeek()
            IronRackAction.RunAiMesocycleCoach -> runAiCoach()
            IronRackAction.ExportPdfReport -> exportPdfReport()
            IronRackAction.ExportJsonBackup ->
                launchIo {
                    val json = container.repository.exportJsonBackup()
                    _uiState.update { it.copy(lastExportPreview = json, statusMessage = "JSON backup exported (${json.length} chars)") }
                }
            is IronRackAction.ImportJsonBackup ->
                launchIo {
                    val res = container.repository.importJsonBackup(action.rawJson)
                    postStatus(res.fold({ "Imported $it sessions from JSON." }, { "JSON import failed: ${it.message}" }))
                }
            IronRackAction.ExportCsvHistory ->
                launchIo {
                    val csv = container.repository.exportCsvHistory()
                    _uiState.update { it.copy(lastExportPreview = csv, statusMessage = "CSV history exported (${csv.lines().size - 1} rows)") }
                }
            is IronRackAction.ExportEncryptedBackup ->
                launchIo {
                    val res = container.repository.exportEncryptedBackup(action.passphrase)
                    res.fold(
                        onSuccess = { blob ->
                            _uiState.update { it.copy(lastExportPreview = blob, statusMessage = "AES-256-GCM encrypted backup ready.") }
                        },
                        onFailure = { postStatus("Encryption failed: ${it.message}") },
                    )
                }
            is IronRackAction.ImportEncryptedBackup ->
                launchIo {
                    val res = container.repository.importEncryptedBackup(action.blob, action.passphrase)
                    postStatus(res.fold({ "Decrypted & restored $it sessions." }, { "Decrypt failed: ${it.message}" }))
                }
            is IronRackAction.SetTier -> launchIo { container.entitlementRepository.setPreviewTier(action.tier) }
            is IronRackAction.SetOneRmFormula -> launchIo { container.preferencesRepository.setOneRmFormula(action.formula) }
            is IronRackAction.SetDefaultRestSeconds -> launchIo { container.preferencesRepository.setDefaultRestSeconds(action.seconds) }
            is IronRackAction.SetThemeMode -> launchIo { container.preferencesRepository.setThemeMode(action.mode) }
            is IronRackAction.SetDynamicColor -> launchIo { container.preferencesRepository.setDynamicColor(action.enabled) }
            is IronRackAction.SignInAccount ->
                launchIo {
                    val res = container.accountAuthRepository.signIn(action.activity)
                    postStatus(res.fold({ "Signed in as ${it.displayName}" }, { "Sign-in cancelled or failed" }))
                }
            IronRackAction.SignOutAccount ->
                launchIo {
                    container.accountAuthRepository.signOut()
                    postStatus("Signed out")
                }
            IronRackAction.ClearStatusMessage -> _uiState.update { it.copy(statusMessage = null) }
            else -> Unit
        }
    }

    private fun handleLoadSampleData() =
        launchIo {
            container.repository.loadSampleTrainingData()
            container.preferencesRepository.dismissOnboarding()
            IronRackGlanceWidget.refreshAll(appContext)
            postStatus("Loaded 3 sample PPL sessions & 6-week mesocycle.")
        }

    private fun startEmptyWorkout(title: String) {
        val now = System.currentTimeMillis()
        val sessionId = "workout_${UUID.randomUUID()}"
        val defaultEx = _uiState.value.exercises.firstOrNull { it.id == "barbell_bench_press" }
        val starterSet =
            defaultEx?.let {
                listOf(
                    WorkoutSet(
                        id = "set_${UUID.randomUUID()}",
                        sessionId = sessionId,
                        exerciseId = it.id,
                        exerciseName = it.name,
                        setNumber = 1,
                        weightKg = 60.0,
                        reps = 8,
                        rpe = 7.5,
                        completed = false,
                        completedAtEpochMs = now,
                    ),
                )
            }.orEmpty()
        _uiState.update {
            it.copy(
                selectedTab = IronRackTab.WORKOUT,
                activeWorkout = ActiveWorkoutDraft(sessionId, title, null, now, sets = starterSet),
            )
        }
    }

    private fun startRoutineWorkout(routine: RoutineTemplate) {
        val now = System.currentTimeMillis()
        val sessionId = "workout_${UUID.randomUUID()}"
        val byId = _uiState.value.exercises.associateBy { it.id }
        val generatedSets =
            routine.exerciseIds.flatMap { exId ->
                val ex = byId[exId] ?: return@flatMap emptyList()
                (1..routine.defaultSets).map { idx ->
                    WorkoutSet(
                        id = "set_${UUID.randomUUID()}",
                        sessionId = sessionId,
                        exerciseId = ex.id,
                        exerciseName = ex.name,
                        setNumber = idx,
                        weightKg = if (ex.isCompound) 60.0 else 20.0,
                        reps = routine.defaultReps,
                        rpe = 7.5,
                        completed = false,
                        completedAtEpochMs = now,
                    )
                }
            }
        _uiState.update {
            it.copy(
                selectedTab = IronRackTab.WORKOUT,
                activeWorkout = ActiveWorkoutDraft(sessionId, routine.name, routine.id, now, sets = generatedSets),
            )
        }
    }

    private fun addExerciseToActiveWorkout(exercise: Exercise) {
        val current = _uiState.value.activeWorkout ?: return
        val nextNum = current.sets.count { it.exerciseId == exercise.id } + 1
        val newSet =
            WorkoutSet(
                id = "set_${UUID.randomUUID()}",
                sessionId = current.sessionId,
                exerciseId = exercise.id,
                exerciseName = exercise.name,
                setNumber = nextNum,
                weightKg = if (exercise.isCompound) 60.0 else 20.0,
                reps = 8,
                rpe = 7.5,
                completed = false,
                completedAtEpochMs = System.currentTimeMillis(),
            )
        _uiState.update { it.copy(activeWorkout = current.copy(sets = current.sets + newSet)) }
    }

    private fun addSetToExercise(exerciseId: String, exerciseName: String) {
        val current = _uiState.value.activeWorkout ?: return
        val existing = current.sets.filter { it.exerciseId == exerciseId }
        val last = existing.lastOrNull()
        val newSet =
            WorkoutSet(
                id = "set_${UUID.randomUUID()}",
                sessionId = current.sessionId,
                exerciseId = exerciseId,
                exerciseName = exerciseName,
                setNumber = existing.size + 1,
                weightKg = last?.weightKg ?: 60.0,
                reps = last?.reps ?: 8,
                rpe = last?.rpe ?: 8.0,
                setType = last?.setType ?: SetType.WORKING,
                supersetGroup = last?.supersetGroup,
                completed = false,
                completedAtEpochMs = System.currentTimeMillis(),
            )
        _uiState.update { it.copy(activeWorkout = current.copy(sets = current.sets + newSet)) }
    }

    private fun updateDraftSet(action: IronRackAction.UpdateSet) {
        val current = _uiState.value.activeWorkout ?: return
        val unit = _uiState.value.preferences.weightUnit
        val kg = unit.toKg(action.weightInUnit.coerceAtLeast(0.0))
        val updated =
            current.sets.map { set ->
                if (set.id == action.setId) {
                    set.copy(
                        weightKg = kg,
                        reps = action.reps.coerceIn(0, 200),
                        rpe = action.rpe?.coerceIn(5.0, 10.0),
                        setType = action.setType,
                        supersetGroup = action.supersetGroup,
                    )
                } else {
                    set
                }
            }
        _uiState.update { it.copy(activeWorkout = current.copy(sets = updated)) }
    }

    private fun toggleDraftSetCompleted(setId: String) {
        val current = _uiState.value.activeWorkout ?: return
        var newlyCompletedName: String? = null
        val updated =
            current.sets.map { set ->
                if (set.id == setId) {
                    val nowDone = !set.completed
                    if (nowDone) newlyCompletedName = set.exerciseName
                    set.copy(completed = nowDone, completedAtEpochMs = System.currentTimeMillis())
                } else {
                    set
                }
            }
        _uiState.update { it.copy(activeWorkout = current.copy(sets = updated)) }
        if (newlyCompletedName != null) {
            container.restTimerController.start(
                seconds = _uiState.value.preferences.defaultRestSeconds,
                label = "Rest · $newlyCompletedName",
            )
        }
    }

    private fun removeDraftSet(setId: String) {
        val current = _uiState.value.activeWorkout ?: return
        _uiState.update { it.copy(activeWorkout = current.copy(sets = current.sets.filterNot { s -> s.id == setId })) }
    }

    private fun finishActiveWorkout() {
        val draft = _uiState.value.activeWorkout ?: return
        val completedSets = draft.sets.filter { it.completed }
        if (completedSets.isEmpty()) {
            postStatus("Check off at least 1 completed set before finishing.")
            return
        }
        launchIo {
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
        }
    }

    private fun adjustPlateInventory(plateWeight: Double, delta: Int) {
        val prefs = _uiState.value.preferences
        val unit = prefs.weightUnit
        val current = if (unit == WeightUnit.KG) prefs.customKgInventory else prefs.customLbInventory
        val updated =
            current.map { spec ->
                if (spec.weight == plateWeight) {
                    spec.copy(availablePairs = (spec.availablePairs + delta).coerceIn(0, 12))
                } else {
                    spec
                }
            }
        launchIo { container.preferencesRepository.saveCustomPlateInventory(unit, updated) }
    }

    private fun saveMesocycle(action: IronRackAction.SaveMesocycle) =
        launchIo {
            val plan =
                MesocyclePlan(
                    id = _uiState.value.activeMesocycle?.id ?: "meso_default",
                    name = action.name.trim().ifBlank { "Custom Strength Block" },
                    focusGoal = "Progressive +${action.incrementKg} kg overload with Week ${action.weeksCount} deload",
                    weeksCount = action.weeksCount.coerceIn(4, 12),
                    currentWeek = action.currentWeek.coerceIn(1, action.weeksCount.coerceIn(4, 12)),
                    progressionIncrementKg = action.incrementKg.coerceIn(1.0, 10.0),
                    deloadWeekNumber = action.weeksCount.coerceIn(4, 12),
                    startedAtEpochMs = System.currentTimeMillis(),
                )
            container.repository.saveMesocycle(plan)
            postStatus("Updated Mesocycle: ${plan.name}")
        }

    private fun advanceMesocycleWeek() {
        val meso = _uiState.value.activeMesocycle ?: return
        val nextWeek = if (meso.currentWeek >= meso.weeksCount) 1 else meso.currentWeek + 1
        launchIo {
            container.repository.saveMesocycle(meso.copy(currentWeek = nextWeek))
            postStatus("Advanced mesocycle to Week $nextWeek/${meso.weeksCount}")
        }
    }

    private fun runAiCoach() {
        _uiState.update { it.copy(isAiCoachLoading = true) }
        launchIo {
            val state = _uiState.value
            val rec =
                container.aiAdvisorRepository.generateCoaching(
                    sessions = state.sessions,
                    exercisesById = state.exercises.associateBy { it.id },
                    mesocycle = state.activeMesocycle,
                    unit = state.preferences.weightUnit,
                )
            _uiState.update {
                it.copy(
                    aiCoachRecommendation = rec,
                    isAiCoachLoading = false,
                    statusMessage = "AI Coach updated (${rec.sourceLabel})",
                )
            }
        }
    }

    private fun exportPdfReport() =
        launchIo {
            val state = _uiState.value
            val res =
                TrainingBlockPdfExporter.exportReport(
                    context = appContext,
                    sessions = state.sessions,
                    mesocycle = state.activeMesocycle,
                    symmetry = state.symmetryReport,
                    unit = state.preferences.weightUnit,
                )
            postStatus(
                res.fold(
                    { "PDF Training Report saved: ${it.name}" },
                    { "PDF export failed: ${it.message}" },
                ),
            )
        }

    private fun launchIo(block: suspend () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) { block() }
    }

    private fun postStatus(message: String) {
        _uiState.update { it.copy(statusMessage = message) }
    }

    class Factory(
        private val context: Context,
        private val container: AppContainer,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            IronRackViewModel(context.applicationContext, container) as T
    }
}
