package io.appfactory.ironrack.domain.engine

import io.appfactory.ironrack.domain.model.Exercise
import io.appfactory.ironrack.domain.model.MesocyclePlan
import io.appfactory.ironrack.domain.model.MesocycleWeekTarget
import io.appfactory.ironrack.domain.model.MuscleGroup
import io.appfactory.ironrack.domain.model.MuscleVolumeMetric
import io.appfactory.ironrack.domain.model.OneRepMaxFormula
import io.appfactory.ironrack.domain.model.SetType
import io.appfactory.ironrack.domain.model.SymmetryReport
import io.appfactory.ironrack.domain.model.VolumeZone
import io.appfactory.ironrack.domain.model.WorkoutSession
import io.appfactory.ironrack.domain.model.WorkoutSet
import kotlin.math.abs
import kotlin.math.roundToInt

data class ExerciseProgressPoint(
    val epochMs: Long,
    val bestEstimated1RmKg: Double,
    val sessionVolumeKg: Double,
    val topWeightKg: Double,
    val topReps: Int,
)

data class PrEvaluation(
    val isWeightPr: Boolean,
    val isOneRmPr: Boolean,
    val isVolumePr: Boolean,
) {
    val isAnyPr: Boolean get() = isWeightPr || isOneRmPr || isVolumePr
}

/**
 * Pure-Kotlin PR detector, progressive overload tracker, mesocycle periodization planner,
 * and weekly muscle-group symmetry engine.
 */
object ProgressiveOverloadEngine {
    private const val SEVEN_DAYS_MS = 7L * 24L * 60L * 60L * 1000L

    private val coreSymmetryGroups =
        listOf(
            MuscleGroup.CHEST,
            MuscleGroup.BACK,
            MuscleGroup.QUADS,
            MuscleGroup.HAMSTRINGS,
            MuscleGroup.GLUTES,
            MuscleGroup.SHOULDERS,
            MuscleGroup.BICEPS,
            MuscleGroup.TRICEPS,
            MuscleGroup.CORE,
        )

    fun evaluatePr(
        candidate: WorkoutSet,
        historicalSetsForExercise: List<WorkoutSet>,
        formula: OneRepMaxFormula = OneRepMaxFormula.EPLEY,
    ): PrEvaluation {
        val eligible = candidate.completed && candidate.setType != SetType.WARMUP && candidate.weightKg > 0.0
        val prior =
            historicalSetsForExercise.filter {
                it.id != candidate.id && it.completed && it.setType != SetType.WARMUP && it.weightKg > 0.0
            }
        return when {
            !eligible -> PrEvaluation(isWeightPr = false, isOneRmPr = false, isVolumePr = false)
            prior.isEmpty() -> PrEvaluation(isWeightPr = true, isOneRmPr = true, isVolumePr = true)
            else -> {
                val bestWeight = prior.maxOf { it.weightKg }
                val best1Rm = prior.maxOf { OneRepMaxEngine.estimate(it.weightKg, it.reps, formula) }
                val bestVol = prior.maxOf { it.volumeKg }
                val candidate1Rm = OneRepMaxEngine.estimate(candidate.weightKg, candidate.reps, formula)
                PrEvaluation(
                    isWeightPr = candidate.weightKg > bestWeight,
                    isOneRmPr = candidate1Rm > best1Rm,
                    isVolumePr = candidate.volumeKg > bestVol,
                )
            }
        }
    }

    fun buildExerciseHistory(
        exerciseId: String,
        sessions: List<WorkoutSession>,
        formula: OneRepMaxFormula = OneRepMaxFormula.EPLEY,
    ): List<ExerciseProgressPoint> =
        sessions
            .sortedBy { it.startedAtEpochMs }
            .mapNotNull { session ->
                val matching =
                    session.sets.filter {
                        it.exerciseId == exerciseId &&
                            it.completed &&
                            it.setType != SetType.WARMUP &&
                            it.weightKg > 0.0
                    }
                if (matching.isEmpty()) return@mapNotNull null
                val best1Rm = matching.maxOf { OneRepMaxEngine.estimate(it.weightKg, it.reps, formula) }
                val topSet = matching.maxBy { it.weightKg }
                ExerciseProgressPoint(
                    epochMs = session.startedAtEpochMs,
                    bestEstimated1RmKg = best1Rm,
                    sessionVolumeKg = matching.sumOf { it.volumeKg },
                    topWeightKg = topSet.weightKg,
                    topReps = topSet.reps,
                )
            }

    fun weeklyTonnageKg(
        sessions: List<WorkoutSession>,
        nowEpochMs: Long,
    ): Double {
        val cutoff = nowEpochMs - SEVEN_DAYS_MS
        return sessions.filter { it.startedAtEpochMs >= cutoff }.sumOf { it.totalTonnageKg }
    }

    fun buildMesocycleSchedule(plan: MesocyclePlan): List<MesocycleWeekTarget> {
        val totalWeeks = plan.weeksCount.coerceIn(4, 12)
        val deloadWeek = plan.deloadWeekNumber.coerceIn(totalWeeks, totalWeeks)
        val buildWeeks = (totalWeeks - 1).coerceAtLeast(1)
        val rpeSpan = (plan.targetRpeEnd - plan.targetRpeStart).coerceAtLeast(0.0)

        return (1..totalWeeks).map { week ->
            if (week == deloadWeek) {
                MesocycleWeekTarget(
                    weekNumber = week,
                    isDeload = true,
                    intensityPercent = 65,
                    volumeMultiplier = 0.55,
                    targetRpe = 6.0,
                    guidance = "Deload: cut working sets by ~45%, keep bar speed crisp, recover CNS.",
                )
            } else {
                val fraction = (week - 1).toDouble() / buildWeeks.toDouble()
                val intensity = (74 + (fraction * 14.0)).roundToInt().coerceIn(72, 92)
                val volMult = ((1.0 + fraction * 0.25) * 100.0).roundToInt() / 100.0
                val rpe = ((plan.targetRpeStart + fraction * rpeSpan) * 2.0).roundToInt() / 2.0
                val note =
                    when {
                        week == 1 -> "Accumulation intro: lock technique and baseline RPE."
                        week == totalWeeks - 1 -> "Overreach peak: push top sets before next week's deload."
                        else -> "Progressive overload: add +${plan.progressionIncrementKg} kg or +1 rep."
                    }
                MesocycleWeekTarget(week, false, intensity, volMult, rpe, note)
            }
        }
    }

    fun computeWeeklySymmetry(
        sessions: List<WorkoutSession>,
        exercisesById: Map<String, Exercise>,
        nowEpochMs: Long,
    ): SymmetryReport {
        val cutoff = nowEpochMs - SEVEN_DAYS_MS
        val recentSets =
            sessions
                .filter { it.startedAtEpochMs >= cutoff }
                .flatMap { it.sets }
                .filter { it.completed && it.setType != SetType.WARMUP }

        val setCountMap = mutableMapOf<MuscleGroup, Int>()
        val tonnageMap = mutableMapOf<MuscleGroup, Double>()
        for (set in recentSets) {
            val muscle = exercisesById[set.exerciseId]?.primaryMuscle ?: continue
            setCountMap[muscle] = (setCountMap[muscle] ?: 0) + 1
            tonnageMap[muscle] = (tonnageMap[muscle] ?: 0.0) + set.volumeKg
        }

        val metrics = buildMuscleMetrics(setCountMap, tonnageMap)
        val pushSets = sumGroups(setCountMap, MuscleGroup.CHEST, MuscleGroup.SHOULDERS, MuscleGroup.TRICEPS)
        val pullSets = sumGroups(setCountMap, MuscleGroup.BACK, MuscleGroup.BICEPS)
        val lowerSets = sumGroups(setCountMap, MuscleGroup.QUADS, MuscleGroup.HAMSTRINGS, MuscleGroup.GLUTES)
        val upperSets = pushSets + pullSets
        val pushPullRatio =
            if (pullSets > 0) ((pushSets.toDouble() / pullSets.toDouble()) * 100.0).roundToInt() / 100.0 else 0.0

        val optimalGroups = metrics.count { it.zone == VolumeZone.OPTIMAL || it.zone == VolumeZone.HIGH_MRV }
        val ratioPenalty = if (pushSets > 0 && pullSets > 0) (abs(1.0 - pushPullRatio) * 20.0).roundToInt() else 15
        val balanceScore =
            if (recentSets.isEmpty()) {
                0
            } else {
                ((optimalGroups * 100 / coreSymmetryGroups.size) - ratioPenalty).coerceIn(20, 100)
            }

        return SymmetryReport(
            metrics = metrics,
            pushSets = pushSets,
            pullSets = pullSets,
            pushPullRatio = pushPullRatio,
            lowerSets = lowerSets,
            upperSets = upperSets,
            balanceScore = balanceScore,
            coachingNote = buildSymmetryNote(recentSets.isEmpty(), pushSets, pullSets, lowerSets, upperSets),
        )
    }

    private fun buildMuscleMetrics(
        setCountMap: Map<MuscleGroup, Int>,
        tonnageMap: Map<MuscleGroup, Double>,
    ): List<MuscleVolumeMetric> =
        coreSymmetryGroups.map { group ->
            val sets = setCountMap[group] ?: 0
            val tonnage = tonnageMap[group] ?: 0.0
            val zone =
                when {
                    sets < group.weeklyMinSets -> VolumeZone.BELOW_MEV
                    sets <= group.weeklyOptimalSets -> VolumeZone.OPTIMAL
                    sets <= group.weeklyMaxSets -> VolumeZone.HIGH_MRV
                    else -> VolumeZone.OVER_MRV
                }
            val ratio = (sets.toFloat() / group.weeklyMaxSets.toFloat()).coerceIn(0f, 1.15f)
            MuscleVolumeMetric(group, sets, tonnage, zone, ratio)
        }

    private fun sumGroups(
        counts: Map<MuscleGroup, Int>,
        vararg groups: MuscleGroup,
    ): Int = groups.sumOf { counts[it] ?: 0 }

    private fun buildSymmetryNote(
        isEmpty: Boolean,
        pushSets: Int,
        pullSets: Int,
        lowerSets: Int,
        upperSets: Int,
    ): String =
        when {
            isEmpty -> "Log a week of workouts to unlock muscle-group symmetry analysis."
            pushSets > pullSets + 4 -> "Push volume exceeds Pull (${pushSets}v$pullSets) — add rows or face pulls."
            lowerSets < (upperSets / 3).coerceAtLeast(4) -> "Lower-body sets lag upper body — add squat/hinge work."
            else -> "Solid weekly balance across push, pull, and lower-body patterns."
        }
}
