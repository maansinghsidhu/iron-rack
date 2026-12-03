package io.appfactory.ironrack.ui

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import io.appfactory.ironrack.R
import io.appfactory.ironrack.domain.catalog.cuesRes
import io.appfactory.ironrack.domain.catalog.descriptionRes
import io.appfactory.ironrack.domain.catalog.labelRes
import io.appfactory.ironrack.domain.catalog.localizedBuiltInExerciseNameRes
import io.appfactory.ironrack.domain.catalog.localizedBuiltInRoutineNameRes
import io.appfactory.ironrack.domain.catalog.nameRes
import io.appfactory.ironrack.domain.catalog.programGroupRes
import io.appfactory.ironrack.domain.model.AiCoachRecommendation
import io.appfactory.ironrack.domain.model.Exercise
import io.appfactory.ironrack.domain.model.MesocyclePlan
import io.appfactory.ironrack.domain.model.MesocycleWeekTarget
import io.appfactory.ironrack.domain.model.RoutineTemplate
import io.appfactory.ironrack.domain.model.SymmetryReport
import io.appfactory.ironrack.domain.model.WarmUpStep
import io.appfactory.ironrack.domain.model.WorkoutSession

@Composable
fun Exercise.localizedName(): String = nameRes?.let { stringResource(it) } ?: name

@Composable
fun Exercise.localizedCues(): String = cuesRes?.let { stringResource(it) } ?: cues

@Composable
fun RoutineTemplate.localizedName(): String = nameRes?.let { stringResource(it) } ?: name

@Composable
fun RoutineTemplate.localizedGroup(): String = programGroupRes?.let { stringResource(it) } ?: programGroup

@Composable
fun RoutineTemplate.localizedDescription(): String = descriptionRes?.let { stringResource(it) } ?: description

@Composable
fun WarmUpStep.localizedLabel(): String = labelRes?.let { stringResource(it) } ?: label

@Composable
fun localizedExerciseName(exerciseId: String, fallback: String): String =
    localizedBuiltInExerciseNameRes(exerciseId)?.let { stringResource(it) } ?: fallback

@Composable
fun WorkoutSession.localizedTitle(): String = localizedBuiltInRoutineNameRes(routineId)?.let { stringResource(it) }
    ?: if (title == "Freestyle Iron Session") {
        stringResource(R.string.default_workout_title)
    } else {
        title
    }

@Composable
fun ActiveWorkoutDraft.localizedTitle(): String = localizedBuiltInRoutineNameRes(routineId)?.let { stringResource(it) }
    ?: if (title == "Freestyle Iron Session") {
        stringResource(R.string.default_workout_title)
    } else {
        title
    }

@Composable
fun MesocyclePlan.localizedName(): String = if (id == "meso_default" && name == "6-Week Hypertrophy & Strength Block") {
    stringResource(R.string.mesocycle_default_name)
} else if (name == "Custom Strength Block") {
    stringResource(R.string.mesocycle_custom_default_name)
} else {
    name
}

@Composable
fun MesocycleWeekTarget.localizedGuidance(totalWeeks: Int, incrementKg: Double): String = when {
    isDeload -> stringResource(R.string.mesocycle_guidance_deload)
    weekNumber == 1 -> stringResource(R.string.mesocycle_guidance_week1)
    weekNumber == totalWeeks - 1 -> stringResource(R.string.mesocycle_guidance_peak)
    else -> stringResource(R.string.mesocycle_guidance_overload, incrementKg.toString())
}

@Composable
fun SymmetryReport.localizedCoachingNote(): String = when {
    metrics.all { it.weeklySets == 0 } -> stringResource(R.string.symmetry_note_empty)
    pushSets > pullSets + 4 -> stringResource(R.string.symmetry_note_push_heavy, pushSets, pullSets)
    lowerSets < (upperSets / 3).coerceAtLeast(4) -> stringResource(R.string.symmetry_note_lower_lag)
    else -> stringResource(R.string.symmetry_note_balanced)
}

fun SymmetryReport.localizedCoachingNote(context: Context): String = when {
    metrics.all { it.weeklySets == 0 } -> context.getString(R.string.symmetry_note_empty)
    pushSets > pullSets + 4 -> context.getString(R.string.symmetry_note_push_heavy, pushSets, pullSets)
    lowerSets < (upperSets / 3).coerceAtLeast(4) -> context.getString(R.string.symmetry_note_lower_lag)
    else -> context.getString(R.string.symmetry_note_balanced)
}

@Composable
fun AiCoachRecommendation.localizedSourceLabel(): String = when (sourceLabel) {
    "Offline Strength Heuristic Engine" -> stringResource(R.string.coach_source_heuristic)
    "Offline Heuristic Coach (FOSS)" -> stringResource(R.string.coach_source_foss)
    "Gemini AI Preview (Local Heuristic Fallback)" -> stringResource(R.string.coach_source_gemini_fallback)
    "Gemini 2.5 Flash (Firebase AI Logic)" -> stringResource(R.string.coach_source_gemini_live)
    else -> sourceLabel
}

@Composable
fun AiCoachRecommendation.localizedHeadline(): String = when {
    headline == "Baseline Calibration Week" -> stringResource(R.string.coach_headline_baseline)
    deloadRecommended -> stringResource(R.string.coach_headline_deload, fatigueScore)
    headline == "Green Light: Aggressive Overload" -> stringResource(R.string.coach_headline_aggressive)
    headline == "Steady Linear Progression" -> stringResource(R.string.coach_headline_steady)
    else -> headline
}

@Composable
fun AiCoachRecommendation.localizedSummary(symmetryNote: String): String = when {
    isCloudGemini -> summary
    headline == "Baseline Calibration Week" || avgRpe == null -> stringResource(R.string.coach_summary_baseline)
    deloadRecommended -> {
        val rpeStr = "%.1f".format(avgRpe)
        "${stringResource(R.string.coach_summary_deload, rpeStr)} $symmetryNote"
    }
    else -> {
        val rpeStr = "%.1f".format(avgRpe)
        "${stringResource(R.string.coach_summary_normal, rpeStr, analyzedSessionCount)} $symmetryNote"
    }
}

@Composable
fun localizedCoachTargetValue(raw: String): String =
    if (raw == "Baseline") stringResource(R.string.coach_target_baseline) else raw
