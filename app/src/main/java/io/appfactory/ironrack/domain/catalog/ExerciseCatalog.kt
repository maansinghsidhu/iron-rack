package io.appfactory.ironrack.domain.catalog

import io.appfactory.ironrack.domain.model.EquipmentType
import io.appfactory.ironrack.domain.model.Exercise
import io.appfactory.ironrack.domain.model.MuscleGroup

/**
 * 124 curated offline gym exercises covering all 12 muscle groups and 8 equipment types.
 */
object ExerciseCatalog {
    val builtInExercises: List<Exercise> by lazy {
        chestExercises() +
            backExercises() +
            quadExercises() +
            posteriorChainExercises() +
            shoulderExercises() +
            armExercises() +
            coreAndAccessoryExercises()
    }

    val exercisesById: Map<String, Exercise> by lazy {
        builtInExercises.associateBy { it.id }
    }

    private fun ex(
        id: String,
        name: String,
        primary: MuscleGroup,
        equip: EquipmentType,
        compound: Boolean = true,
    ): Exercise =
        Exercise(
            id = id,
            name = name,
            primaryMuscle = primary,
            equipment = equip,
            isCompound = compound,
            isCustom = false,
        )

    private fun cueEx(
        id: String,
        name: String,
        primary: MuscleGroup,
        secondary: List<MuscleGroup>,
        cues: String,
    ): Exercise =
        Exercise(
            id = id,
            name = name,
            primaryMuscle = primary,
            secondaryMuscles = secondary,
            equipment = EquipmentType.BARBELL,
            isCompound = true,
            isCustom = false,
            cues = cues,
        )

    private fun chestExercises(): List<Exercise> =
        listOf(
            cueEx(
                "barbell_bench_press",
                "Barbell Bench Press",
                MuscleGroup.CHEST,
                listOf(MuscleGroup.TRICEPS, MuscleGroup.SHOULDERS),
                "Retract scapulae, arch subtly, touch lower sternum.",
            ),
            ex("incline_barbell_bench", "Incline Barbell Bench Press", MuscleGroup.CHEST, EquipmentType.BARBELL),
            ex("decline_barbell_bench", "Decline Barbell Bench Press", MuscleGroup.CHEST, EquipmentType.BARBELL),
            ex("close_grip_bench", "Close-Grip Barbell Bench", MuscleGroup.CHEST, EquipmentType.BARBELL),
            ex("spoto_press", "Spoto Pause Bench Press", MuscleGroup.CHEST, EquipmentType.BARBELL),
            ex("floor_press", "Barbell Floor Press", MuscleGroup.CHEST, EquipmentType.BARBELL),
            ex("db_bench_press", "Dumbbell Flat Bench Press", MuscleGroup.CHEST, EquipmentType.DUMBBELL),
            ex("incline_db_press", "Incline Dumbbell Press", MuscleGroup.CHEST, EquipmentType.DUMBBELL),
            ex("decline_db_press", "Decline Dumbbell Press", MuscleGroup.CHEST, EquipmentType.DUMBBELL),
            ex("db_chest_fly", "Dumbbell Chest Fly", MuscleGroup.CHEST, EquipmentType.DUMBBELL, false),
            ex("incline_db_fly", "Incline Dumbbell Fly", MuscleGroup.CHEST, EquipmentType.DUMBBELL, false),
            ex("cable_chest_fly", "Cable Standing Fly", MuscleGroup.CHEST, EquipmentType.CABLE, false),
            ex("low_to_high_cable_fly", "Low-to-High Cable Fly", MuscleGroup.CHEST, EquipmentType.CABLE, false),
            ex("pec_deck_fly", "Pec Deck Machine Fly", MuscleGroup.CHEST, EquipmentType.MACHINE, false),
            ex("machine_chest_press", "Plate-Loaded Chest Press", MuscleGroup.CHEST, EquipmentType.MACHINE),
            ex("weighted_chest_dip", "Weighted Chest Dip", MuscleGroup.CHEST, EquipmentType.BODYWEIGHT),
            ex("push_up", "Standard Push-Up", MuscleGroup.CHEST, EquipmentType.BODYWEIGHT),
            ex("deficit_push_up", "Deficit Push-Up", MuscleGroup.CHEST, EquipmentType.BODYWEIGHT),
        )

    private fun backExercises(): List<Exercise> =
        listOf(
            cueEx(
                "conventional_deadlift",
                "Conventional Barbell Deadlift",
                MuscleGroup.BACK,
                listOf(MuscleGroup.HAMSTRINGS, MuscleGroup.GLUTES),
                "Pull slack out of bar, wedge hips, push floor away.",
            ),
            ex("barbell_row", "Barbell Bent-Over Row", MuscleGroup.BACK, EquipmentType.BARBELL),
            ex("pendlay_row", "Pendlay Strict Row", MuscleGroup.BACK, EquipmentType.BARBELL),
            ex("t_bar_row", "T-Bar Chest-Supported Row", MuscleGroup.BACK, EquipmentType.BARBELL),
            ex("seal_row", "Barbell Seal Row", MuscleGroup.BACK, EquipmentType.BARBELL),
            ex("rack_pull", "Barbell Rack Pull", MuscleGroup.BACK, EquipmentType.BARBELL),
            ex("pull_up", "Pull-Up", MuscleGroup.BACK, EquipmentType.BODYWEIGHT),
            ex("weighted_pull_up", "Weighted Pull-Up", MuscleGroup.BACK, EquipmentType.BODYWEIGHT),
            ex("chin_up", "Supinated Chin-Up", MuscleGroup.BACK, EquipmentType.BODYWEIGHT),
            ex("inverted_row", "Inverted Bodyweight Row", MuscleGroup.BACK, EquipmentType.BODYWEIGHT),
            ex("lat_pulldown", "Wide-Grip Lat Pulldown", MuscleGroup.BACK, EquipmentType.CABLE),
            ex("neutral_lat_pulldown", "Neutral-Grip Lat Pulldown", MuscleGroup.BACK, EquipmentType.CABLE),
            ex("seated_cable_row", "Seated Cable Row", MuscleGroup.BACK, EquipmentType.CABLE),
            ex("single_arm_cable_row", "Single-Arm Cable Row", MuscleGroup.BACK, EquipmentType.CABLE),
            ex("straight_arm_pulldown", "Straight-Arm Lat Pulldown", MuscleGroup.BACK, EquipmentType.CABLE, false),
            ex("one_arm_db_row", "Single-Arm Dumbbell Row", MuscleGroup.BACK, EquipmentType.DUMBBELL),
            ex("chest_supported_db_row", "Chest-Supported DB Row", MuscleGroup.BACK, EquipmentType.DUMBBELL),
            ex("db_pullover", "Dumbbell Pullover", MuscleGroup.BACK, EquipmentType.DUMBBELL, false),
            ex("machine_high_row", "Plate-Loaded High Row", MuscleGroup.BACK, EquipmentType.MACHINE),
            ex("machine_low_row", "Plate-Loaded Low Row", MuscleGroup.BACK, EquipmentType.MACHINE),
        )

    private fun quadExercises(): List<Exercise> =
        listOf(
            cueEx(
                "barbell_back_squat",
                "Barbell Back Squat",
                MuscleGroup.QUADS,
                listOf(MuscleGroup.GLUTES, MuscleGroup.CORE),
                "Brace 360 degrees, root midfoot, drive knees out.",
            ),
            ex("barbell_front_squat", "Barbell Front Squat", MuscleGroup.QUADS, EquipmentType.BARBELL),
            ex("pause_back_squat", "Pause Back Squat", MuscleGroup.QUADS, EquipmentType.BARBELL),
            ex("box_squat", "Barbell Box Squat", MuscleGroup.QUADS, EquipmentType.BARBELL),
            ex("zercher_squat", "Barbell Zercher Squat", MuscleGroup.QUADS, EquipmentType.BARBELL),
            ex("barbell_split_squat", "Barbell Split Squat", MuscleGroup.QUADS, EquipmentType.BARBELL),
            ex("trap_bar_deadlift", "Trap Bar Deadlift", MuscleGroup.QUADS, EquipmentType.TRAP_BAR),
            ex("hack_squat", "Hack Squat Machine", MuscleGroup.QUADS, EquipmentType.MACHINE),
            ex("leg_press", "45-Degree Leg Press", MuscleGroup.QUADS, EquipmentType.MACHINE),
            ex("pendulum_squat", "Pendulum Squat", MuscleGroup.QUADS, EquipmentType.MACHINE),
            ex("leg_extension", "Seated Leg Extension", MuscleGroup.QUADS, EquipmentType.MACHINE, false),
            ex("bulgarian_split_squat", "Bulgarian Split Squat", MuscleGroup.QUADS, EquipmentType.DUMBBELL),
            ex("goblet_squat", "Goblet Squat", MuscleGroup.QUADS, EquipmentType.DUMBBELL),
            ex("db_walking_lunge", "Dumbbell Walking Lunge", MuscleGroup.QUADS, EquipmentType.DUMBBELL),
            ex("db_step_up", "Dumbbell Step-Up", MuscleGroup.QUADS, EquipmentType.DUMBBELL),
            ex("sissy_squat", "Bodyweight Sissy Squat", MuscleGroup.QUADS, EquipmentType.BODYWEIGHT, false),
        )

    private fun posteriorChainExercises(): List<Exercise> =
        listOf(
            cueEx(
                "romanian_deadlift",
                "Barbell Romanian Deadlift",
                MuscleGroup.HAMSTRINGS,
                listOf(MuscleGroup.GLUTES, MuscleGroup.BACK),
                "Soft knees, push hips back until deep hamstring stretch.",
            ),
            ex("stiff_leg_deadlift", "Stiff-Legged Deadlift", MuscleGroup.HAMSTRINGS, EquipmentType.BARBELL),
            ex("sumo_deadlift", "Sumo Barbell Deadlift", MuscleGroup.GLUTES, EquipmentType.BARBELL),
            ex("good_morning", "Barbell Good Morning", MuscleGroup.HAMSTRINGS, EquipmentType.BARBELL),
            ex("barbell_hip_thrust", "Barbell Hip Thrust", MuscleGroup.GLUTES, EquipmentType.BARBELL),
            ex("db_rdl", "Dumbbell Romanian Deadlift", MuscleGroup.HAMSTRINGS, EquipmentType.DUMBBELL),
            ex("single_leg_db_rdl", "Single-Leg DB RDL", MuscleGroup.HAMSTRINGS, EquipmentType.DUMBBELL),
            ex("lying_leg_curl", "Lying Leg Curl", MuscleGroup.HAMSTRINGS, EquipmentType.MACHINE, false),
            ex("seated_leg_curl", "Seated Leg Curl", MuscleGroup.HAMSTRINGS, EquipmentType.MACHINE, false),
            ex(
                "nordic_hamstring_curl",
                "Nordic Hamstring Curl",
                MuscleGroup.HAMSTRINGS,
                EquipmentType.BODYWEIGHT,
                false,
            ),
            ex("glute_ham_raise", "Glute-Ham Raise", MuscleGroup.HAMSTRINGS, EquipmentType.BODYWEIGHT),
            ex("cable_pull_through", "Cable Pull-Through", MuscleGroup.GLUTES, EquipmentType.CABLE),
            ex("cable_glute_kickback", "Cable Glute Kickback", MuscleGroup.GLUTES, EquipmentType.CABLE, false),
            ex("hip_abduction_machine", "Hip Abduction Machine", MuscleGroup.GLUTES, EquipmentType.MACHINE, false),
            ex("kettlebell_swing", "Kettlebell Russian Swing", MuscleGroup.GLUTES, EquipmentType.KETTLEBELL),
            ex("back_extension_45", "45-Degree Back Extension", MuscleGroup.GLUTES, EquipmentType.BODYWEIGHT),
        )

    private fun shoulderExercises(): List<Exercise> =
        listOf(
            cueEx(
                "overhead_press",
                "Barbell Overhead Press",
                MuscleGroup.SHOULDERS,
                listOf(MuscleGroup.TRICEPS, MuscleGroup.CORE),
                "Squeeze glutes, press straight overhead, tuck head through.",
            ),
            ex("push_press", "Barbell Push Press", MuscleGroup.SHOULDERS, EquipmentType.BARBELL),
            ex("seated_barbell_ohp", "Seated Barbell Press", MuscleGroup.SHOULDERS, EquipmentType.BARBELL),
            ex("landmine_press", "Single-Arm Landmine Press", MuscleGroup.SHOULDERS, EquipmentType.BARBELL),
            ex("seated_db_ohp", "Seated Dumbbell Shoulder Press", MuscleGroup.SHOULDERS, EquipmentType.DUMBBELL),
            ex("arnold_press", "Arnold Dumbbell Press", MuscleGroup.SHOULDERS, EquipmentType.DUMBBELL),
            ex("db_lateral_raise", "Dumbbell Lateral Raise", MuscleGroup.SHOULDERS, EquipmentType.DUMBBELL, false),
            ex("db_rear_delt_fly", "Bent-Over Rear Delt Fly", MuscleGroup.SHOULDERS, EquipmentType.DUMBBELL, false),
            ex("db_front_raise", "Dumbbell Front Raise", MuscleGroup.SHOULDERS, EquipmentType.DUMBBELL, false),
            ex("cable_lateral_raise", "Cable Lateral Raise", MuscleGroup.SHOULDERS, EquipmentType.CABLE, false),
            ex("cable_face_pull", "Rope Face Pull", MuscleGroup.SHOULDERS, EquipmentType.CABLE, false),
            ex("reverse_pec_deck", "Reverse Pec Deck Fly", MuscleGroup.SHOULDERS, EquipmentType.MACHINE, false),
            ex("machine_shoulder_press", "Machine Overhead Press", MuscleGroup.SHOULDERS, EquipmentType.MACHINE),
            ex("upright_barbell_row", "Wide-Grip Upright Row", MuscleGroup.SHOULDERS, EquipmentType.BARBELL),
            ex("kb_clean_and_press", "Kettlebell Clean & Press", MuscleGroup.SHOULDERS, EquipmentType.KETTLEBELL),
        )

    private fun armExercises(): List<Exercise> =
        listOf(
            ex("barbell_curl", "Standing Barbell Curl", MuscleGroup.BICEPS, EquipmentType.BARBELL, false),
            ex("ez_bar_curl", "EZ-Bar Standing Curl", MuscleGroup.BICEPS, EquipmentType.EZ_BAR, false),
            ex("ez_preacher_curl", "EZ-Bar Preacher Curl", MuscleGroup.BICEPS, EquipmentType.EZ_BAR, false),
            ex("incline_db_curl", "Incline Dumbbell Curl", MuscleGroup.BICEPS, EquipmentType.DUMBBELL, false),
            ex("hammer_curl", "Dumbbell Hammer Curl", MuscleGroup.BICEPS, EquipmentType.DUMBBELL, false),
            ex("concentration_curl", "Concentration Curl", MuscleGroup.BICEPS, EquipmentType.DUMBBELL, false),
            ex("spider_curl", "Dumbbell Spider Curl", MuscleGroup.BICEPS, EquipmentType.DUMBBELL, false),
            ex("cable_rope_hammer_curl", "Cable Rope Hammer Curl", MuscleGroup.BICEPS, EquipmentType.CABLE, false),
            ex("bayesian_cable_curl", "Bayesian Cable Curl", MuscleGroup.BICEPS, EquipmentType.CABLE, false),
            ex("machine_preacher_curl", "Machine Preacher Curl", MuscleGroup.BICEPS, EquipmentType.MACHINE, false),
            ex("ez_skullcrusher", "EZ-Bar Skullcrusher", MuscleGroup.TRICEPS, EquipmentType.EZ_BAR, false),
            ex("jm_press", "Barbell JM Press", MuscleGroup.TRICEPS, EquipmentType.BARBELL),
            ex("cable_rope_pushdown", "Cable Rope Pushdown", MuscleGroup.TRICEPS, EquipmentType.CABLE, false),
            ex("cable_bar_pushdown", "Straight-Bar Pushdown", MuscleGroup.TRICEPS, EquipmentType.CABLE, false),
            ex("overhead_cable_ext", "Overhead Cable Tricep Ext", MuscleGroup.TRICEPS, EquipmentType.CABLE, false),
            ex("db_overhead_tricep_ext", "DB Overhead Tricep Ext", MuscleGroup.TRICEPS, EquipmentType.DUMBBELL, false),
            ex("weighted_bench_dip", "Parallel Bar Tricep Dip", MuscleGroup.TRICEPS, EquipmentType.BODYWEIGHT),
            ex("single_arm_pushdown", "Single-Arm Cable Pushdown", MuscleGroup.TRICEPS, EquipmentType.CABLE, false),
        )

    private fun coreAndAccessoryExercises(): List<Exercise> =
        listOf(
            ex("hanging_leg_raise", "Hanging Leg Raise", MuscleGroup.CORE, EquipmentType.BODYWEIGHT, false),
            ex("ab_wheel_rollout", "Ab Wheel Rollout", MuscleGroup.CORE, EquipmentType.BODYWEIGHT, false),
            ex("cable_crunch", "Kneeling Cable Crunch", MuscleGroup.CORE, EquipmentType.CABLE, false),
            ex("pallof_press", "Cable Pallof Press", MuscleGroup.CORE, EquipmentType.CABLE, false),
            ex("cable_woodchop", "Cable Woodchopper", MuscleGroup.CORE, EquipmentType.CABLE, false),
            ex("weighted_plank", "Weighted Front Plank", MuscleGroup.CORE, EquipmentType.BODYWEIGHT, false),
            ex("dragon_flag", "Dragon Flag Progression", MuscleGroup.CORE, EquipmentType.BODYWEIGHT, false),
            ex("decline_sit_up", "Weighted Decline Sit-Up", MuscleGroup.CORE, EquipmentType.BODYWEIGHT, false),
            ex("standing_calf_raise", "Standing Calf Raise", MuscleGroup.CALVES, EquipmentType.MACHINE, false),
            ex("seated_calf_raise", "Seated Calf Raise", MuscleGroup.CALVES, EquipmentType.MACHINE, false),
            ex("leg_press_calf_raise", "Leg Press Calf Raise", MuscleGroup.CALVES, EquipmentType.MACHINE, false),
            ex("donkey_calf_raise", "Donkey Calf Raise", MuscleGroup.CALVES, EquipmentType.MACHINE, false),
            ex("single_leg_db_calf", "Single-Leg DB Calf Raise", MuscleGroup.CALVES, EquipmentType.DUMBBELL, false),
            ex("barbell_shrug", "Barbell Power Shrug", MuscleGroup.TRAPS, EquipmentType.BARBELL, false),
            ex("db_shrug", "Dumbbell Shrug", MuscleGroup.TRAPS, EquipmentType.DUMBBELL, false),
            ex("trap_bar_shrug", "Trap Bar Shrug", MuscleGroup.TRAPS, EquipmentType.TRAP_BAR, false),
            ex("farmers_walk", "Heavy Farmer's Carry", MuscleGroup.FOREARMS, EquipmentType.TRAP_BAR),
            ex("barbell_wrist_curl", "Barbell Wrist Curl", MuscleGroup.FOREARMS, EquipmentType.BARBELL, false),
            ex("reverse_ez_curl", "Reverse-Grip EZ Curl", MuscleGroup.FOREARMS, EquipmentType.EZ_BAR, false),
            ex("dead_hang", "Timed Bar Dead Hang", MuscleGroup.FOREARMS, EquipmentType.BODYWEIGHT, false),
            ex("kb_goblet_carry", "Kettlebell Suitcase Carry", MuscleGroup.CORE, EquipmentType.KETTLEBELL),
        )
}
