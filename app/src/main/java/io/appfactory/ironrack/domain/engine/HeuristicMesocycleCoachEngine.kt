package io.appfactory.ironrack.domain.engine

import io.appfactory.ironrack.domain.model.AiCoachRecommendation
import io.appfactory.ironrack.domain.model.Exercise
import io.appfactory.ironrack.domain.model.MesocyclePlan
import io.appfactory.ironrack.domain.model.ProgressionSuggestion
import io.appfactory.ironrack.domain.model.SetType
import io.appfactory.ironrack.domain.model.WeightUnit
import io.appfactory.ironrack.domain.model.WorkoutSession
import kotlin.math.roundToInt

/**
 * 100% deterministic, offline heuristic AI Mesocycle & Deload Coach.
 * Used directly in the `foss` flavor and as the instant local fallback in `play`
 * when Firebase AI Logic / Gemini is not provisioned or offline.
 */
object HeuristicMesocycleCoachEngine {
    fun analyze(
        sessions: List<WorkoutSession>,
        exercisesById: Map<String, Exercise>,
        mesocycle: MesocyclePlan?,
        unit: WeightUnit,
        sourceLabel: String = "Offline Strength Heuristic Engine",
    ): AiCoachRecommendation {
        val nowEpochMs = System.currentTimeMillis()
        val recentSessions = sessions.sortedByDescending { it.startedAtEpochMs }.take(8)
        val workingSets =
            recentSessions
                .flatMap { it.sets }
                .filter { it.completed && it.setType != SetType.WARMUP && it.weightKg > 0.0 }

        if (workingSets.isEmpty()) {
            return baselineRecommendation(sourceLabel, nowEpochMs)
        }

        val rpeValues = workingSets.mapNotNull { it.rpe }
        val avgRpe = if (rpeValues.isNotEmpty()) rpeValues.average() else 7.8
        val highRpeRatio =
            if (rpeValues.isNotEmpty()) rpeValues.count { it >= 9.0 }.toDouble() / rpeValues.size else 0.0
        val symmetry = ProgressiveOverloadEngine.computeWeeklySymmetry(sessions, exercisesById, nowEpochMs)
        val isDeloadWeek = mesocycle != null && mesocycle.currentWeek >= mesocycle.deloadWeekNumber

        val fatigueScore =
            (((avgRpe - 5.5) * 18.0) + (highRpeRatio * 30.0) + (recentSessions.size * 2.5))
                .roundToInt()
                .coerceIn(15, 98)

        val deloadRecommended = isDeloadWeek || fatigueScore >= 78 || (avgRpe >= 8.8 && recentSessions.size >= 4)
        val incrementKg = mesocycle?.progressionIncrementKg ?: 2.5
        val suggestions = buildProgressionTargets(recentSessions, unit, incrementKg, deloadRecommended)

        return AiCoachRecommendation(
            headline = buildHeadline(deloadRecommended, fatigueScore, avgRpe),
            summary = buildSummary(deloadRecommended, avgRpe, recentSessions.size, symmetry.coachingNote),
            sourceLabel = sourceLabel,
            isCloudGemini = false,
            deloadRecommended = deloadRecommended,
            fatigueScore = fatigueScore,
            progressionTargets = suggestions,
            generatedAtEpochMs = nowEpochMs,
            avgRpe = avgRpe,
            analyzedSessionCount = recentSessions.size,
        )
    }

    private fun baselineRecommendation(sourceLabel: String, nowEpochMs: Long): AiCoachRecommendation =
        AiCoachRecommendation(
            headline = "Baseline Calibration Week",
            summary =
            "Log 2–3 sessions with RPE tags so IronRack can detect progressive overload trends, " +
                "plateaus, and optimal deload timing.",
            sourceLabel = sourceLabel,
            isCloudGemini = false,
            deloadRecommended = false,
            fatigueScore = 15,
            progressionTargets =
            listOf(
                ProgressionSuggestion(
                    exerciseName = "Barbell Back Squat",
                    currentTopSet = "Baseline",
                    recommendedNext = "3×5 @ RPE 7.5",
                    rationale = "Establish clean bar speed before adding weekly load.",
                    exerciseId = "barbell_back_squat",
                ),
                ProgressionSuggestion(
                    exerciseName = "Barbell Bench Press",
                    currentTopSet = "Baseline",
                    recommendedNext = "3×6 @ RPE 7.5",
                    rationale = "Leave 2–3 reps in reserve for Week 1 accumulation.",
                    exerciseId = "barbell_bench_press",
                ),
            ),
            generatedAtEpochMs = nowEpochMs,
        )

    private fun buildHeadline(deloadRecommended: Boolean, fatigueScore: Int, avgRpe: Double): String = when {
        deloadRecommended -> "Deload Recommended (Fatigue $fatigueScore/100)"
        avgRpe <= 7.5 -> "Green Light: Aggressive Overload"
        else -> "Steady Linear Progression"
    }

    private fun buildSummary(
        deloadRecommended: Boolean,
        avgRpe: Double,
        sessionCount: Int,
        symmetryNote: String,
    ): String {
        val lead =
            if (deloadRecommended) {
                "Average working RPE (${"%.1f".format(avgRpe)}) and accumulated fatigue indicate " +
                    "a 5–7 day deload at 65% intensity and half volume before pushing new PRs. "
            } else {
                "Avg working RPE is ${"%.1f".format(avgRpe)} across $sessionCount recent sessions. " +
                    "Progressive overload targets are ready for next week. "
            }
        return lead + symmetryNote
    }

    private fun buildProgressionTargets(
        recentSessions: List<WorkoutSession>,
        unit: WeightUnit,
        incrementKg: Double,
        deload: Boolean,
    ): List<ProgressionSuggestion> {
        val byExercise =
            recentSessions
                .flatMap { it.sets }
                .filter { it.completed && it.setType != SetType.WARMUP && it.weightKg > 0.0 }
                .groupBy { it.exerciseId }

        return byExercise.values.take(4).map { sets ->
            val top = sets.maxBy { it.weightKg }
            val currentDisp = unit.format(unit.fromKg(top.weightKg))
            val rpe = top.rpe ?: 8.0
            val nextWeightKg =
                when {
                    deload -> (top.weightKg * 0.65).coerceAtLeast(20.0)
                    rpe <= 8.0 -> top.weightKg + incrementKg
                    rpe <= 8.5 -> top.weightKg + (incrementKg / 2.0)
                    else -> top.weightKg
                }
            val nextReps =
                if (deload) {
                    (top.reps - 1).coerceAtLeast(3)
                } else if (rpe > 8.5) {
                    top.reps + 1
                } else {
                    top.reps
                }
            val nextDisp = unit.format(unit.fromKg(nextWeightKg))
            val rationale =
                when {
                    deload -> "Deload drop to dissipate systemic fatigue while preserving skill."
                    rpe <= 8.0 -> "RPE ${"%.1f".format(rpe)} leaves room to add load cleanly."
                    rpe <= 8.5 -> "Micro-load progression to sustain momentum without stalling."
                    else -> "Hold weight and add +1 rep to break through near-max RPE."
                }
            ProgressionSuggestion(
                exerciseName = top.exerciseName,
                currentTopSet = "$currentDisp × ${top.reps}",
                recommendedNext = "$nextDisp × $nextReps",
                rationale = rationale,
                exerciseId = top.exerciseId,
            )
        }
    }
}
