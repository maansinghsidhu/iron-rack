package io.appfactory.ironrack.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import io.appfactory.ironrack.domain.model.EquipmentType
import io.appfactory.ironrack.domain.model.Exercise
import io.appfactory.ironrack.domain.model.MesocyclePlan
import io.appfactory.ironrack.domain.model.MuscleGroup
import io.appfactory.ironrack.domain.model.RoutineTemplate
import io.appfactory.ironrack.domain.model.SetType
import io.appfactory.ironrack.domain.model.WorkoutSession
import io.appfactory.ironrack.domain.model.WorkoutSet

@Entity(tableName = "custom_exercises")
data class CustomExerciseEntity(
    @PrimaryKey val id: String,
    val name: String,
    val primaryMuscle: String,
    val secondaryMusclesCsv: String,
    val equipment: String,
    val isCompound: Boolean,
    val cues: String,
)

@Entity(tableName = "custom_routines")
data class CustomRoutineEntity(
    @PrimaryKey val id: String,
    val name: String,
    val programGroup: String,
    val description: String,
    val exerciseIdsCsv: String,
    val defaultSets: Int,
    val defaultReps: Int,
    val restSeconds: Int,
)

@Entity(tableName = "workout_sessions")
data class WorkoutSessionEntity(
    @PrimaryKey val id: String,
    val title: String,
    val routineId: String?,
    val startedAtEpochMs: Long,
    val completedAtEpochMs: Long?,
    val notes: String,
)

@Entity(
    tableName = "workout_sets",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("sessionId"), Index("exerciseId")],
)
data class WorkoutSetEntity(
    @PrimaryKey val id: String,
    val sessionId: String,
    val exerciseId: String,
    val exerciseName: String,
    val setNumber: Int,
    val weightKg: Double,
    val reps: Int,
    val rpe: Double?,
    val setType: String,
    val supersetGroup: String?,
    val completed: Boolean,
    val isPr: Boolean,
    val completedAtEpochMs: Long,
)

@Entity(tableName = "mesocycle_plans")
data class MesocyclePlanEntity(
    @PrimaryKey val id: String,
    val name: String,
    val focusGoal: String,
    val weeksCount: Int,
    val currentWeek: Int,
    val progressionIncrementKg: Double,
    val deloadWeekNumber: Int,
    val targetRpeStart: Double,
    val targetRpeEnd: Double,
    val startedAtEpochMs: Long,
)

fun CustomExerciseEntity.toDomain(): Exercise =
    Exercise(
        id = id,
        name = name,
        primaryMuscle = runCatching { MuscleGroup.valueOf(primaryMuscle) }.getOrDefault(MuscleGroup.CHEST),
        secondaryMuscles =
            secondaryMusclesCsv
                .split(",")
                .filter { it.isNotBlank() }
                .mapNotNull { runCatching { MuscleGroup.valueOf(it) }.getOrNull() },
        equipment = runCatching { EquipmentType.valueOf(equipment) }.getOrDefault(EquipmentType.BARBELL),
        isCompound = isCompound,
        isCustom = true,
        cues = cues,
    )

fun Exercise.toEntity(): CustomExerciseEntity =
    CustomExerciseEntity(
        id = id,
        name = name,
        primaryMuscle = primaryMuscle.name,
        secondaryMusclesCsv = secondaryMuscles.joinToString(",") { it.name },
        equipment = equipment.name,
        isCompound = isCompound,
        cues = cues,
    )

fun CustomRoutineEntity.toDomain(): RoutineTemplate =
    RoutineTemplate(
        id = id,
        name = name,
        programGroup = programGroup,
        description = description,
        exerciseIds = exerciseIdsCsv.split(",").filter { it.isNotBlank() },
        defaultSets = defaultSets,
        defaultReps = defaultReps,
        restSeconds = restSeconds,
        isBuiltIn = false,
    )

fun RoutineTemplate.toEntity(): CustomRoutineEntity =
    CustomRoutineEntity(
        id = id,
        name = name,
        programGroup = programGroup,
        description = description,
        exerciseIdsCsv = exerciseIds.joinToString(","),
        defaultSets = defaultSets,
        defaultReps = defaultReps,
        restSeconds = restSeconds,
    )

fun WorkoutSetEntity.toDomain(): WorkoutSet =
    WorkoutSet(
        id = id,
        sessionId = sessionId,
        exerciseId = exerciseId,
        exerciseName = exerciseName,
        setNumber = setNumber,
        weightKg = weightKg,
        reps = reps,
        rpe = rpe,
        setType = runCatching { SetType.valueOf(setType) }.getOrDefault(SetType.WORKING),
        supersetGroup = supersetGroup,
        completed = completed,
        isPr = isPr,
        completedAtEpochMs = completedAtEpochMs,
    )

fun WorkoutSet.toEntity(): WorkoutSetEntity =
    WorkoutSetEntity(
        id = id,
        sessionId = sessionId,
        exerciseId = exerciseId,
        exerciseName = exerciseName,
        setNumber = setNumber,
        weightKg = weightKg,
        reps = reps,
        rpe = rpe,
        setType = setType.name,
        supersetGroup = supersetGroup,
        completed = completed,
        isPr = isPr,
        completedAtEpochMs = completedAtEpochMs,
    )

fun WorkoutSessionEntity.toDomain(sets: List<WorkoutSet>): WorkoutSession =
    WorkoutSession(
        id = id,
        title = title,
        routineId = routineId,
        startedAtEpochMs = startedAtEpochMs,
        completedAtEpochMs = completedAtEpochMs,
        notes = notes,
        sets = sets.sortedBy { it.setNumber },
    )

fun WorkoutSession.toEntity(): WorkoutSessionEntity =
    WorkoutSessionEntity(
        id = id,
        title = title,
        routineId = routineId,
        startedAtEpochMs = startedAtEpochMs,
        completedAtEpochMs = completedAtEpochMs,
        notes = notes,
    )

fun MesocyclePlanEntity.toDomain(): MesocyclePlan =
    MesocyclePlan(
        id = id,
        name = name,
        focusGoal = focusGoal,
        weeksCount = weeksCount,
        currentWeek = currentWeek,
        progressionIncrementKg = progressionIncrementKg,
        deloadWeekNumber = deloadWeekNumber,
        targetRpeStart = targetRpeStart,
        targetRpeEnd = targetRpeEnd,
        startedAtEpochMs = startedAtEpochMs,
    )

fun MesocyclePlan.toEntity(): MesocyclePlanEntity =
    MesocyclePlanEntity(
        id = id,
        name = name,
        focusGoal = focusGoal,
        weeksCount = weeksCount,
        currentWeek = currentWeek,
        progressionIncrementKg = progressionIncrementKg,
        deloadWeekNumber = deloadWeekNumber,
        targetRpeStart = targetRpeStart,
        targetRpeEnd = targetRpeEnd,
        startedAtEpochMs = startedAtEpochMs,
    )
