package io.appfactory.ironrack.ui

import io.appfactory.ironrack.domain.model.Exercise
import io.appfactory.ironrack.domain.model.RoutineTemplate
import io.appfactory.ironrack.domain.model.SetType
import io.appfactory.ironrack.domain.model.WeightUnit
import io.appfactory.ironrack.domain.model.WorkoutSet
import java.util.UUID

/**
 * Pure reducer for in-progress workout drafts, keeping [IronRackViewModel] concise and testable.
 */
object WorkoutDraftReducer {
    fun startEmpty(
        title: String,
        exercises: List<Exercise>,
    ): ActiveWorkoutDraft {
        val now = System.currentTimeMillis()
        val sessionId = "workout_${UUID.randomUUID()}"
        val defaultEx = exercises.firstOrNull { it.id == "barbell_bench_press" }
        val starterSet =
            defaultEx
                ?.let {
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
        return ActiveWorkoutDraft(sessionId, title, null, now, sets = starterSet)
    }

    fun startRoutine(
        routine: RoutineTemplate,
        exercises: List<Exercise>,
    ): ActiveWorkoutDraft {
        val now = System.currentTimeMillis()
        val sessionId = "workout_${UUID.randomUUID()}"
        val byId = exercises.associateBy { it.id }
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
        return ActiveWorkoutDraft(sessionId, routine.name, routine.id, now, sets = generatedSets)
    }

    fun addExercise(
        draft: ActiveWorkoutDraft,
        exercise: Exercise,
    ): ActiveWorkoutDraft {
        val nextNum = draft.sets.count { it.exerciseId == exercise.id } + 1
        val newSet =
            WorkoutSet(
                id = "set_${UUID.randomUUID()}",
                sessionId = draft.sessionId,
                exerciseId = exercise.id,
                exerciseName = exercise.name,
                setNumber = nextNum,
                weightKg = if (exercise.isCompound) 60.0 else 20.0,
                reps = 8,
                rpe = 7.5,
                completed = false,
                completedAtEpochMs = System.currentTimeMillis(),
            )
        return draft.copy(sets = draft.sets + newSet)
    }

    fun addSet(
        draft: ActiveWorkoutDraft,
        exerciseId: String,
        exerciseName: String,
    ): ActiveWorkoutDraft {
        val existing = draft.sets.filter { it.exerciseId == exerciseId }
        val last = existing.lastOrNull()
        val newSet =
            WorkoutSet(
                id = "set_${UUID.randomUUID()}",
                sessionId = draft.sessionId,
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
        return draft.copy(sets = draft.sets + newSet)
    }

    fun updateSet(
        draft: ActiveWorkoutDraft,
        action: IronRackAction.UpdateSet,
        unit: WeightUnit,
    ): ActiveWorkoutDraft {
        val kg = unit.toKg(action.weightInUnit.coerceAtLeast(0.0))
        val updated =
            draft.sets.map { set ->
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
        return draft.copy(sets = updated)
    }

    fun toggleSetCompleted(
        draft: ActiveWorkoutDraft,
        setId: String,
    ): Pair<ActiveWorkoutDraft, String?> {
        var newlyCompletedName: String? = null
        val updated =
            draft.sets.map { set ->
                if (set.id == setId) {
                    val nowDone = !set.completed
                    if (nowDone) newlyCompletedName = set.exerciseName
                    set.copy(completed = nowDone, completedAtEpochMs = System.currentTimeMillis())
                } else {
                    set
                }
            }
        return draft.copy(sets = updated) to newlyCompletedName
    }
}
