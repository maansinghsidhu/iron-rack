package io.appfactory.ironrack.domain.catalog

import io.appfactory.ironrack.domain.model.MesocyclePlan
import io.appfactory.ironrack.domain.model.RoutineTemplate
import io.appfactory.ironrack.domain.model.SetType
import io.appfactory.ironrack.domain.model.WorkoutSession
import io.appfactory.ironrack.domain.model.WorkoutSet

/**
 * Starter training programs (PPL, Upper/Lower, Full Body 5x5) and deterministic sample sessions.
 */
object StarterPrograms {
    val builtInRoutines: List<RoutineTemplate> =
        listOf(
            RoutineTemplate(
                id = "ppl_push",
                name = "PPL — Push (Heavy)",
                programGroup = "Push / Pull / Legs",
                description = "Compound pressing + lateral/tricep hypertrophy.",
                exerciseIds =
                    listOf(
                        "barbell_bench_press",
                        "overhead_press",
                        "incline_db_press",
                        "db_lateral_raise",
                        "cable_rope_pushdown",
                    ),
                defaultSets = 3,
                defaultReps = 6,
                restSeconds = 120,
                isBuiltIn = true,
            ),
            RoutineTemplate(
                id = "ppl_pull",
                name = "PPL — Pull (Thickness)",
                programGroup = "Push / Pull / Legs",
                description = "Heavy rows, vertical pulls, rear delts & curls.",
                exerciseIds =
                    listOf(
                        "conventional_deadlift",
                        "barbell_row",
                        "weighted_pull_up",
                        "cable_face_pull",
                        "ez_bar_curl",
                    ),
                defaultSets = 3,
                defaultReps = 8,
                restSeconds = 120,
                isBuiltIn = true,
            ),
            RoutineTemplate(
                id = "ppl_legs",
                name = "PPL — Legs (Strength)",
                programGroup = "Push / Pull / Legs",
                description = "Squat, hinge, unilateral quad & calf volume.",
                exerciseIds =
                    listOf(
                        "barbell_back_squat",
                        "romanian_deadlift",
                        "bulgarian_split_squat",
                        "lying_leg_curl",
                        "standing_calf_raise",
                    ),
                defaultSets = 3,
                defaultReps = 6,
                restSeconds = 150,
                isBuiltIn = true,
            ),
            RoutineTemplate(
                id = "upper_strength",
                name = "Upper Body Strength",
                programGroup = "Upper / Lower",
                description = "Balanced horizontal & vertical push/pull.",
                exerciseIds =
                    listOf(
                        "barbell_bench_press",
                        "barbell_row",
                        "overhead_press",
                        "lat_pulldown",
                        "ez_skullcrusher",
                        "hammer_curl",
                    ),
                defaultSets = 4,
                defaultReps = 6,
                restSeconds = 120,
                isBuiltIn = true,
            ),
            RoutineTemplate(
                id = "lower_strength",
                name = "Lower Body Strength",
                programGroup = "Upper / Lower",
                description = "Back squat, RDL, leg press & core brace.",
                exerciseIds =
                    listOf(
                        "barbell_back_squat",
                        "romanian_deadlift",
                        "leg_press",
                        "seated_leg_curl",
                        "hanging_leg_raise",
                    ),
                defaultSets = 4,
                defaultReps = 6,
                restSeconds = 150,
                isBuiltIn = true,
            ),
            RoutineTemplate(
                id = "full_body_5x5",
                name = "Full Body 5×5 Foundation",
                programGroup = "5×5 Strength",
                description = "Classic linear overload: Squat, Bench, Barbell Row.",
                exerciseIds =
                    listOf(
                        "barbell_back_squat",
                        "barbell_bench_press",
                        "barbell_row",
                    ),
                defaultSets = 5,
                defaultReps = 5,
                restSeconds = 180,
                isBuiltIn = true,
            ),
        )

    fun defaultMesocycle(nowEpochMs: Long): MesocyclePlan =
        MesocyclePlan(
            id = "meso_default",
            name = "6-Week Hypertrophy & Strength Block",
            focusGoal = "Linear +2.5 kg compounds with Week 6 CNS Deload",
            weeksCount = 6,
            currentWeek = 2,
            progressionIncrementKg = 2.5,
            deloadWeekNumber = 6,
            targetRpeStart = 7.0,
            targetRpeEnd = 9.0,
            startedAtEpochMs = nowEpochMs - 7L * 86_400_000L,
        )

    fun buildSampleSessions(nowEpochMs: Long): List<WorkoutSession> {
        val dayMs = 86_400_000L
        val pushTime = nowEpochMs - 4L * dayMs
        val pullTime = nowEpochMs - 2L * dayMs
        val legsTime = nowEpochMs - 1L * dayMs

        return listOf(
            WorkoutSession(
                id = "sample_push_1",
                title = "PPL — Push (Heavy)",
                routineId = "ppl_push",
                startedAtEpochMs = pushTime,
                completedAtEpochMs = pushTime + 3_300_000L,
                notes = "Paused reps on bench felt snappy.",
                sets =
                    listOf(
                        sampleSet("sp1", "sample_push_1", "barbell_bench_press", "Barbell Bench Press", 1, 90.0, 5, 7.5, false, pushTime),
                        sampleSet("sp2", "sample_push_1", "barbell_bench_press", "Barbell Bench Press", 2, 95.0, 5, 8.0, false, pushTime),
                        sampleSet("sp3", "sample_push_1", "barbell_bench_press", "Barbell Bench Press", 3, 100.0, 5, 8.5, true, pushTime),
                        sampleSet("sp4", "sample_push_1", "overhead_press", "Barbell Overhead Press", 1, 60.0, 6, 8.0, false, pushTime),
                        sampleSet("sp5", "sample_push_1", "overhead_press", "Barbell Overhead Press", 2, 62.5, 6, 8.5, true, pushTime),
                        sampleSet("sp6", "sample_push_1", "cable_rope_pushdown", "Cable Rope Pushdown", 1, 32.5, 12, 8.0, false, pushTime),
                    ),
            ),
            WorkoutSession(
                id = "sample_pull_1",
                title = "PPL — Pull (Thickness)",
                routineId = "ppl_pull",
                startedAtEpochMs = pullTime,
                completedAtEpochMs = pullTime + 3_600_000L,
                notes = "Clean bar speed off the floor.",
                sets =
                    listOf(
                        sampleSet("sl1", "sample_pull_1", "conventional_deadlift", "Conventional Barbell Deadlift", 1, 140.0, 5, 7.5, false, pullTime),
                        sampleSet("sl2", "sample_pull_1", "conventional_deadlift", "Conventional Barbell Deadlift", 2, 150.0, 5, 8.5, true, pullTime),
                        sampleSet("sl3", "sample_pull_1", "barbell_row", "Barbell Bent-Over Row", 1, 80.0, 8, 8.0, false, pullTime),
                        sampleSet("sl4", "sample_pull_1", "barbell_row", "Barbell Bent-Over Row", 2, 82.5, 8, 8.5, true, pullTime),
                        sampleSet("sl5", "sample_pull_1", "ez_bar_curl", "EZ-Bar Standing Curl", 1, 35.0, 10, 8.0, false, pullTime),
                    ),
            ),
            WorkoutSession(
                id = "sample_legs_1",
                title = "PPL — Legs (Strength)",
                routineId = "ppl_legs",
                startedAtEpochMs = legsTime,
                completedAtEpochMs = legsTime + 3_900_000L,
                notes = "Deep squat depth with 3-min rest.",
                sets =
                    listOf(
                        sampleSet("sq1", "sample_legs_1", "barbell_back_squat", "Barbell Back Squat", 1, 115.0, 5, 7.5, false, legsTime),
                        sampleSet("sq2", "sample_legs_1", "barbell_back_squat", "Barbell Back Squat", 2, 122.5, 5, 8.0, false, legsTime),
                        sampleSet("sq3", "sample_legs_1", "barbell_back_squat", "Barbell Back Squat", 3, 127.5, 5, 8.5, true, legsTime),
                        sampleSet("sq4", "sample_legs_1", "romanian_deadlift", "Barbell Romanian Deadlift", 1, 100.0, 8, 8.0, false, legsTime),
                        sampleSet("sq5", "sample_legs_1", "romanian_deadlift", "Barbell Romanian Deadlift", 2, 105.0, 8, 8.5, true, legsTime),
                    ),
            ),
        )
    }

    @Suppress("LongParameterList")
    private fun sampleSet(
        id: String,
        sessionId: String,
        exerciseId: String,
        name: String,
        setNum: Int,
        weightKg: Double,
        reps: Int,
        rpe: Double,
        isPr: Boolean,
        ts: Long,
    ): WorkoutSet =
        WorkoutSet(
            id = id,
            sessionId = sessionId,
            exerciseId = exerciseId,
            exerciseName = name,
            setNumber = setNum,
            weightKg = weightKg,
            reps = reps,
            rpe = rpe,
            setType = SetType.WORKING,
            completed = true,
            isPr = isPr,
            completedAtEpochMs = ts,
        )
}
