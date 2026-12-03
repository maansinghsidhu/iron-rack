package io.appfactory.ironrack.domain.catalog

import androidx.annotation.StringRes
import io.appfactory.ironrack.R
import io.appfactory.ironrack.domain.model.Exercise
import io.appfactory.ironrack.domain.model.RoutineTemplate
import io.appfactory.ironrack.domain.model.WarmUpStep

private val exerciseNameResById: Map<String, Int> =
    mapOf(
        "barbell_bench_press" to R.string.exercise_barbell_bench_press,
        "incline_barbell_bench" to R.string.exercise_incline_barbell_bench,
        "decline_barbell_bench" to R.string.exercise_decline_barbell_bench,
        "close_grip_bench" to R.string.exercise_close_grip_bench,
        "spoto_press" to R.string.exercise_spoto_press,
        "floor_press" to R.string.exercise_floor_press,
        "db_bench_press" to R.string.exercise_db_bench_press,
        "incline_db_press" to R.string.exercise_incline_db_press,
        "decline_db_press" to R.string.exercise_decline_db_press,
        "db_chest_fly" to R.string.exercise_db_chest_fly,
        "incline_db_fly" to R.string.exercise_incline_db_fly,
        "cable_chest_fly" to R.string.exercise_cable_chest_fly,
        "low_to_high_cable_fly" to R.string.exercise_low_to_high_cable_fly,
        "pec_deck_fly" to R.string.exercise_pec_deck_fly,
        "machine_chest_press" to R.string.exercise_machine_chest_press,
        "weighted_chest_dip" to R.string.exercise_weighted_chest_dip,
        "push_up" to R.string.exercise_push_up,
        "deficit_push_up" to R.string.exercise_deficit_push_up,
        "conventional_deadlift" to R.string.exercise_conventional_deadlift,
        "barbell_row" to R.string.exercise_barbell_row,
        "pendlay_row" to R.string.exercise_pendlay_row,
        "t_bar_row" to R.string.exercise_t_bar_row,
        "seal_row" to R.string.exercise_seal_row,
        "rack_pull" to R.string.exercise_rack_pull,
        "pull_up" to R.string.exercise_pull_up,
        "weighted_pull_up" to R.string.exercise_weighted_pull_up,
        "chin_up" to R.string.exercise_chin_up,
        "inverted_row" to R.string.exercise_inverted_row,
        "lat_pulldown" to R.string.exercise_lat_pulldown,
        "neutral_lat_pulldown" to R.string.exercise_neutral_lat_pulldown,
        "seated_cable_row" to R.string.exercise_seated_cable_row,
        "single_arm_cable_row" to R.string.exercise_single_arm_cable_row,
        "straight_arm_pulldown" to R.string.exercise_straight_arm_pulldown,
        "one_arm_db_row" to R.string.exercise_one_arm_db_row,
        "chest_supported_db_row" to R.string.exercise_chest_supported_db_row,
        "db_pullover" to R.string.exercise_db_pullover,
        "machine_high_row" to R.string.exercise_machine_high_row,
        "machine_low_row" to R.string.exercise_machine_low_row,
        "barbell_back_squat" to R.string.exercise_barbell_back_squat,
        "barbell_front_squat" to R.string.exercise_barbell_front_squat,
        "pause_back_squat" to R.string.exercise_pause_back_squat,
        "box_squat" to R.string.exercise_box_squat,
        "zercher_squat" to R.string.exercise_zercher_squat,
        "barbell_split_squat" to R.string.exercise_barbell_split_squat,
        "trap_bar_deadlift" to R.string.exercise_trap_bar_deadlift,
        "hack_squat" to R.string.exercise_hack_squat,
        "leg_press" to R.string.exercise_leg_press,
        "pendulum_squat" to R.string.exercise_pendulum_squat,
        "leg_extension" to R.string.exercise_leg_extension,
        "bulgarian_split_squat" to R.string.exercise_bulgarian_split_squat,
        "goblet_squat" to R.string.exercise_goblet_squat,
        "db_walking_lunge" to R.string.exercise_db_walking_lunge,
        "db_step_up" to R.string.exercise_db_step_up,
        "sissy_squat" to R.string.exercise_sissy_squat,
        "romanian_deadlift" to R.string.exercise_romanian_deadlift,
        "stiff_leg_deadlift" to R.string.exercise_stiff_leg_deadlift,
        "sumo_deadlift" to R.string.exercise_sumo_deadlift,
        "good_morning" to R.string.exercise_good_morning,
        "barbell_hip_thrust" to R.string.exercise_barbell_hip_thrust,
        "db_rdl" to R.string.exercise_db_rdl,
        "single_leg_db_rdl" to R.string.exercise_single_leg_db_rdl,
        "lying_leg_curl" to R.string.exercise_lying_leg_curl,
        "seated_leg_curl" to R.string.exercise_seated_leg_curl,
        "nordic_hamstring_curl" to R.string.exercise_nordic_hamstring_curl,
        "glute_ham_raise" to R.string.exercise_glute_ham_raise,
        "cable_pull_through" to R.string.exercise_cable_pull_through,
        "cable_glute_kickback" to R.string.exercise_cable_glute_kickback,
        "hip_abduction_machine" to R.string.exercise_hip_abduction_machine,
        "kettlebell_swing" to R.string.exercise_kettlebell_swing,
        "back_extension_45" to R.string.exercise_back_extension_45,
        "overhead_press" to R.string.exercise_overhead_press,
        "push_press" to R.string.exercise_push_press,
        "seated_barbell_ohp" to R.string.exercise_seated_barbell_ohp,
        "landmine_press" to R.string.exercise_landmine_press,
        "seated_db_ohp" to R.string.exercise_seated_db_ohp,
        "arnold_press" to R.string.exercise_arnold_press,
        "db_lateral_raise" to R.string.exercise_db_lateral_raise,
        "db_rear_delt_fly" to R.string.exercise_db_rear_delt_fly,
        "db_front_raise" to R.string.exercise_db_front_raise,
        "cable_lateral_raise" to R.string.exercise_cable_lateral_raise,
        "cable_face_pull" to R.string.exercise_cable_face_pull,
        "reverse_pec_deck" to R.string.exercise_reverse_pec_deck,
        "machine_shoulder_press" to R.string.exercise_machine_shoulder_press,
        "upright_barbell_row" to R.string.exercise_upright_barbell_row,
        "kb_clean_and_press" to R.string.exercise_kb_clean_and_press,
        "barbell_curl" to R.string.exercise_barbell_curl,
        "ez_bar_curl" to R.string.exercise_ez_bar_curl,
        "ez_preacher_curl" to R.string.exercise_ez_preacher_curl,
        "incline_db_curl" to R.string.exercise_incline_db_curl,
        "hammer_curl" to R.string.exercise_hammer_curl,
        "concentration_curl" to R.string.exercise_concentration_curl,
        "spider_curl" to R.string.exercise_spider_curl,
        "cable_rope_hammer_curl" to R.string.exercise_cable_rope_hammer_curl,
        "bayesian_cable_curl" to R.string.exercise_bayesian_cable_curl,
        "machine_preacher_curl" to R.string.exercise_machine_preacher_curl,
        "ez_skullcrusher" to R.string.exercise_ez_skullcrusher,
        "jm_press" to R.string.exercise_jm_press,
        "cable_rope_pushdown" to R.string.exercise_cable_rope_pushdown,
        "cable_bar_pushdown" to R.string.exercise_cable_bar_pushdown,
        "overhead_cable_ext" to R.string.exercise_overhead_cable_ext,
        "db_overhead_tricep_ext" to R.string.exercise_db_overhead_tricep_ext,
        "weighted_bench_dip" to R.string.exercise_weighted_bench_dip,
        "single_arm_pushdown" to R.string.exercise_single_arm_pushdown,
        "hanging_leg_raise" to R.string.exercise_hanging_leg_raise,
        "ab_wheel_rollout" to R.string.exercise_ab_wheel_rollout,
        "cable_crunch" to R.string.exercise_cable_crunch,
        "pallof_press" to R.string.exercise_pallof_press,
        "cable_woodchop" to R.string.exercise_cable_woodchop,
        "weighted_plank" to R.string.exercise_weighted_plank,
        "dragon_flag" to R.string.exercise_dragon_flag,
        "decline_sit_up" to R.string.exercise_decline_sit_up,
        "standing_calf_raise" to R.string.exercise_standing_calf_raise,
        "seated_calf_raise" to R.string.exercise_seated_calf_raise,
        "leg_press_calf_raise" to R.string.exercise_leg_press_calf_raise,
        "donkey_calf_raise" to R.string.exercise_donkey_calf_raise,
        "single_leg_db_calf" to R.string.exercise_single_leg_db_calf,
        "barbell_shrug" to R.string.exercise_barbell_shrug,
        "db_shrug" to R.string.exercise_db_shrug,
        "trap_bar_shrug" to R.string.exercise_trap_bar_shrug,
        "farmers_walk" to R.string.exercise_farmers_walk,
        "barbell_wrist_curl" to R.string.exercise_barbell_wrist_curl,
        "reverse_ez_curl" to R.string.exercise_reverse_ez_curl,
        "dead_hang" to R.string.exercise_dead_hang,
        "kb_goblet_carry" to R.string.exercise_kb_goblet_carry,
    )

private val exerciseCueResById: Map<String, Int> =
    mapOf(
        "barbell_bench_press" to R.string.exercise_cue_barbell_bench_press,
        "conventional_deadlift" to R.string.exercise_cue_conventional_deadlift,
        "barbell_back_squat" to R.string.exercise_cue_barbell_back_squat,
        "romanian_deadlift" to R.string.exercise_cue_romanian_deadlift,
        "overhead_press" to R.string.exercise_cue_overhead_press,
    )

private val routineNameResById: Map<String, Int> =
    mapOf(
        "ppl_push" to R.string.routine_name_ppl_push,
        "ppl_pull" to R.string.routine_name_ppl_pull,
        "ppl_legs" to R.string.routine_name_ppl_legs,
        "upper_strength" to R.string.routine_name_upper_strength,
        "lower_strength" to R.string.routine_name_lower_strength,
        "full_body_5x5" to R.string.routine_name_full_body_5x5,
    )

private val routineGroupResById: Map<String, Int> =
    mapOf(
        "ppl_push" to R.string.routine_group_ppl,
        "ppl_pull" to R.string.routine_group_ppl,
        "ppl_legs" to R.string.routine_group_ppl,
        "upper_strength" to R.string.routine_group_upper_lower,
        "lower_strength" to R.string.routine_group_upper_lower,
        "full_body_5x5" to R.string.routine_group_5x5,
    )

private val routineDescResById: Map<String, Int> =
    mapOf(
        "ppl_push" to R.string.routine_desc_ppl_push,
        "ppl_pull" to R.string.routine_desc_ppl_pull,
        "ppl_legs" to R.string.routine_desc_ppl_legs,
        "upper_strength" to R.string.routine_desc_upper_strength,
        "lower_strength" to R.string.routine_desc_lower_strength,
        "full_body_5x5" to R.string.routine_desc_full_body_5x5,
    )

private val warmUpLabelResByPercent: Map<Int, Int> =
    mapOf(
        40 to R.string.warmup_40_label,
        60 to R.string.warmup_60_label,
        75 to R.string.warmup_75_label,
        85 to R.string.warmup_85_label,
        100 to R.string.warmup_100_label,
    )

@get:StringRes
val Exercise.nameRes: Int?
    get() = if (isCustom) null else exerciseNameResById[id]

@get:StringRes
val Exercise.cuesRes: Int?
    get() = if (isCustom) null else exerciseCueResById[id]

@get:StringRes
val RoutineTemplate.nameRes: Int?
    get() = if (isBuiltIn) routineNameResById[id] else null

@get:StringRes
val RoutineTemplate.programGroupRes: Int?
    get() =
        if (isBuiltIn) {
            routineGroupResById[id]
        } else if (programGroup == "Custom") {
            R.string.routine_group_custom
        } else {
            null
        }

@get:StringRes
val RoutineTemplate.descriptionRes: Int?
    get() = if (isBuiltIn) routineDescResById[id] else null

@get:StringRes
val WarmUpStep.labelRes: Int?
    get() = warmUpLabelResByPercent[percentOfWorking]

fun localizedBuiltInExerciseNameRes(exerciseId: String): Int? = exerciseNameResById[exerciseId]

fun localizedBuiltInRoutineNameRes(routineId: String?): Int? = routineId?.let { routineNameResById[it] }
