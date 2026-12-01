package io.appfactory.ironrack.domain.engine

import io.appfactory.ironrack.domain.model.OneRepMaxFormula
import kotlin.math.pow
import kotlin.math.roundToInt

data class OneRepMaxEstimate(
    val epley: Double,
    val brzycki: Double,
    val lombardi: Double,
    val average: Double,
)

/**
 * Pure-Kotlin 1RM estimator supporting Epley, Brzycki, and Lombardi formulas
 * with strict finite/bounds validation.
 */
object OneRepMaxEngine {
    private const val MAX_BRZYCKI_REPS = 36

    fun estimate(
        weight: Double,
        reps: Int,
        formula: OneRepMaxFormula = OneRepMaxFormula.EPLEY,
    ): Double {
        val raw =
            when {
                !weight.isFinite() || weight <= 0.0 || reps <= 0 -> 0.0
                reps == 1 -> weight
                formula == OneRepMaxFormula.EPLEY -> weight * (1.0 + reps / 30.0)
                formula == OneRepMaxFormula.BRZYCKI -> {
                    val safeReps = reps.coerceAtMost(MAX_BRZYCKI_REPS)
                    weight * (36.0 / (37.0 - safeReps))
                }
                else -> weight * reps.toDouble().pow(0.10)
            }
        return roundOneDecimal(raw)
    }

    fun estimateAll(
        weight: Double,
        reps: Int,
    ): OneRepMaxEstimate {
        val epley = estimate(weight, reps, OneRepMaxFormula.EPLEY)
        val brzycki = estimate(weight, reps, OneRepMaxFormula.BRZYCKI)
        val lombardi = estimate(weight, reps, OneRepMaxFormula.LOMBARDI)
        val avg = roundOneDecimal((epley + brzycki + lombardi) / 3.0)
        return OneRepMaxEstimate(
            epley = epley,
            brzycki = brzycki,
            lombardi = lombardi,
            average = avg,
        )
    }

    fun workingWeightForPercent(
        oneRm: Double,
        percent: Int,
    ): Double {
        if (!oneRm.isFinite() || oneRm <= 0.0 || percent <= 0) return 0.0
        return roundOneDecimal(oneRm * (percent / 100.0))
    }

    private fun roundOneDecimal(value: Double): Double = (value * 10.0).roundToInt() / 10.0
}
