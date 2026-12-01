package io.appfactory.ironrack.domain.engine

import io.appfactory.ironrack.domain.model.BarbellConfig
import io.appfactory.ironrack.domain.model.PlateLoadSolution
import io.appfactory.ironrack.domain.model.PlateSpec
import io.appfactory.ironrack.domain.model.WarmUpStep
import io.appfactory.ironrack.domain.model.WeightUnit
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Greedy competition barbell plate-loading optimizer & warm-up ramp generator.
 * Respects configurable bar weights (20kg / 15kg / 45lb / 35lb), collars,
 * and Pro custom gym plate pair inventory.
 */
object BarbellPlateEngine {
    fun standardKgInventory(): List<PlateSpec> =
        listOf(
            PlateSpec(25.0, WeightUnit.KG, 0xFFDC2626, heightRatio = 1.00f, thicknessRatio = 1.00f, availablePairs = 4),
            PlateSpec(20.0, WeightUnit.KG, 0xFF2563EB, heightRatio = 1.00f, thicknessRatio = 0.88f, availablePairs = 4),
            PlateSpec(15.0, WeightUnit.KG, 0xFFEAB308, heightRatio = 0.90f, thicknessRatio = 0.80f, availablePairs = 2),
            PlateSpec(10.0, WeightUnit.KG, 0xFF16A34A, heightRatio = 0.80f, thicknessRatio = 0.72f, availablePairs = 4),
            PlateSpec(5.0, WeightUnit.KG, 0xFFE5E7EB, heightRatio = 0.64f, thicknessRatio = 0.62f, availablePairs = 4),
            PlateSpec(2.5, WeightUnit.KG, 0xFF1F2937, heightRatio = 0.54f, thicknessRatio = 0.56f, availablePairs = 4),
            PlateSpec(1.25, WeightUnit.KG, 0xFF9CA3AF, heightRatio = 0.45f, thicknessRatio = 0.48f, availablePairs = 4),
        )

    fun standardLbInventory(): List<PlateSpec> =
        listOf(
            PlateSpec(45.0, WeightUnit.LB, 0xFF2563EB, heightRatio = 1.00f, thicknessRatio = 0.96f, availablePairs = 6),
            PlateSpec(35.0, WeightUnit.LB, 0xFFEAB308, heightRatio = 0.90f, thicknessRatio = 0.84f, availablePairs = 2),
            PlateSpec(25.0, WeightUnit.LB, 0xFF16A34A, heightRatio = 0.80f, thicknessRatio = 0.76f, availablePairs = 4),
            PlateSpec(10.0, WeightUnit.LB, 0xFFE5E7EB, heightRatio = 0.64f, thicknessRatio = 0.64f, availablePairs = 4),
            PlateSpec(5.0, WeightUnit.LB, 0xFF1F2937, heightRatio = 0.54f, thicknessRatio = 0.56f, availablePairs = 4),
            PlateSpec(2.5, WeightUnit.LB, 0xFF9CA3AF, heightRatio = 0.45f, thicknessRatio = 0.48f, availablePairs = 4),
        )

    fun defaultConfig(unit: WeightUnit): BarbellConfig =
        when (unit) {
            WeightUnit.KG ->
                BarbellConfig(
                    barWeight = 20.0,
                    collarWeightPerSide = 0.0,
                    unit = WeightUnit.KG,
                    inventory = standardKgInventory(),
                )
            WeightUnit.LB ->
                BarbellConfig(
                    barWeight = 45.0,
                    collarWeightPerSide = 0.0,
                    unit = WeightUnit.LB,
                    inventory = standardLbInventory(),
                )
        }

    fun calculateLoad(
        targetWeight: Double,
        config: BarbellConfig,
    ): PlateLoadSolution {
        val safeTarget = if (targetWeight.isFinite()) max(0.0, targetWeight) else config.barWeight
        val collarsTotal = max(0.0, config.collarWeightPerSide) * 2.0
        val baseWeight = max(0.0, config.barWeight) + collarsTotal

        if (safeTarget <= baseWeight) {
            return PlateLoadSolution(
                targetWeight = roundTwoDecimals(safeTarget),
                achievedWeight = roundTwoDecimals(baseWeight),
                remainder = roundTwoDecimals(safeTarget - baseWeight),
                barWeight = config.barWeight,
                collarsTotal = collarsTotal,
                perSidePlates = emptyList(),
                unit = config.unit,
            )
        }

        var remainingPerSide = (safeTarget - baseWeight) / 2.0
        val selected = mutableListOf<PlateSpec>()
        val sortedInventory = config.inventory.sortedByDescending { it.weight }

        for (plate in sortedInventory) {
            if (plate.weight <= 0.0 || plate.availablePairs <= 0) continue
            var usedPairs = 0
            while (remainingPerSide + EPSILON >= plate.weight && usedPairs < plate.availablePairs) {
                selected.add(plate)
                remainingPerSide -= plate.weight
                usedPairs++
            }
        }

        val platesTotal = selected.sumOf { it.weight } * 2.0
        val achieved = roundTwoDecimals(baseWeight + platesTotal)
        val remainder = roundTwoDecimals(safeTarget - achieved)

        return PlateLoadSolution(
            targetWeight = roundTwoDecimals(safeTarget),
            achievedWeight = achieved,
            remainder = remainder,
            barWeight = config.barWeight,
            collarsTotal = collarsTotal,
            perSidePlates = selected,
            unit = config.unit,
        )
    }

    /**
     * Pro Warm-Up Ramp Generator: computes 40%, 60%, 75%, 85%, and 100% sets
     * with exact barbell plate loading solutions.
     */
    fun generateWarmUpRamp(
        workingWeight: Double,
        config: BarbellConfig,
    ): List<WarmUpStep> {
        val safeWorking = if (workingWeight.isFinite()) max(config.barWeight, workingWeight) else config.barWeight
        val stages =
            listOf(
                Triple(40, "Bar & Groove", 8),
                Triple(60, "Neural Prime", 5),
                Triple(75, "Speed Pull / Press", 3),
                Triple(85, "Heavy Potentiation", 1),
                Triple(100, "Top Working Set", 5),
            )
        return stages.map { (pct, label, reps) ->
            val rawTarget = max(config.barWeight, safeWorking * (pct / 100.0))
            val solution = calculateLoad(rawTarget, config)
            WarmUpStep(
                percentOfWorking = pct,
                label = label,
                reps = reps,
                targetWeight = solution.achievedWeight,
                solution = solution,
            )
        }
    }

    private fun roundTwoDecimals(value: Double): Double = (value * 100.0).roundToInt() / 100.0

    private const val EPSILON = 1e-4
}
