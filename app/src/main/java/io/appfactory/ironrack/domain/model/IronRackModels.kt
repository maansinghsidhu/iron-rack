package io.appfactory.ironrack.domain.model

import androidx.annotation.StringRes
import io.appfactory.ironrack.R
import kotlinx.serialization.Serializable
import kotlin.math.roundToInt

@Serializable
enum class WeightUnit(val shortLabel: String) {
    KG("kg"),
    LB("lb"),
    ;

    @get:StringRes
    val shortLabelRes: Int
        get() = when (this) {
            KG -> R.string.unit_kg
            LB -> R.string.unit_lb
        }

    fun fromKg(kg: Double): Double = when (this) {
        KG -> kg
        LB -> kg * LB_PER_KG
    }

    fun toKg(value: Double): Double = when (this) {
        KG -> value
        LB -> value / LB_PER_KG
    }

    fun format(valueInUnit: Double): String {
        if (!valueInUnit.isFinite()) return "0 $shortLabel"
        val rounded = (valueInUnit * 100.0).roundToInt() / 100.0
        return when {
            rounded % 1.0 == 0.0 -> "${rounded.toInt()} $shortLabel"
            (rounded * 10.0) % 1.0 == 0.0 -> "${"%.1f".format(rounded)} $shortLabel"
            else -> "${"%.2f".format(rounded)} $shortLabel"
        }
    }

    companion object {
        const val LB_PER_KG: Double = 2.20462262
    }
}

@Serializable
enum class MuscleGroup(
    val displayName: String,
    val weeklyMinSets: Int,
    val weeklyOptimalSets: Int,
    val weeklyMaxSets: Int,
) {
    CHEST("Chest", 10, 16, 22),
    BACK("Back", 10, 18, 24),
    QUADS("Quads", 8, 14, 20),
    HAMSTRINGS("Hamstrings", 6, 12, 18),
    GLUTES("Glutes", 6, 12, 18),
    SHOULDERS("Shoulders", 8, 16, 22),
    BICEPS("Biceps", 6, 12, 18),
    TRICEPS("Triceps", 6, 12, 18),
    CORE("Core", 6, 12, 18),
    CALVES("Calves", 6, 12, 18),
    FOREARMS("Forearms", 4, 8, 14),
    TRAPS("Traps", 4, 10, 16),
    ;

    @get:StringRes
    val displayNameRes: Int
        get() = when (this) {
            CHEST -> R.string.muscle_chest
            BACK -> R.string.muscle_back
            QUADS -> R.string.muscle_quads
            HAMSTRINGS -> R.string.muscle_hamstrings
            GLUTES -> R.string.muscle_glutes
            SHOULDERS -> R.string.muscle_shoulders
            BICEPS -> R.string.muscle_biceps
            TRICEPS -> R.string.muscle_triceps
            CORE -> R.string.muscle_core
            CALVES -> R.string.muscle_calves
            FOREARMS -> R.string.muscle_forearms
            TRAPS -> R.string.muscle_traps
        }
}

@Serializable
enum class EquipmentType(val displayName: String) {
    BARBELL("Barbell"),
    DUMBBELL("Dumbbell"),
    CABLE("Cable"),
    MACHINE("Machine"),
    BODYWEIGHT("Bodyweight"),
    KETTLEBELL("Kettlebell"),
    EZ_BAR("EZ Bar"),
    TRAP_BAR("Trap Bar"),
    ;

    @get:StringRes
    val displayNameRes: Int
        get() = when (this) {
            BARBELL -> R.string.equip_barbell
            DUMBBELL -> R.string.equip_dumbbell
            CABLE -> R.string.equip_cable
            MACHINE -> R.string.equip_machine
            BODYWEIGHT -> R.string.equip_bodyweight
            KETTLEBELL -> R.string.equip_kettlebell
            EZ_BAR -> R.string.equip_ez_bar
            TRAP_BAR -> R.string.equip_trap_bar
        }
}

@Serializable
enum class SetType(val badge: String) {
    WORKING("W"),
    WARMUP("WU"),
    DROP("D"),
    AMRAP("A"),
    FAILURE("F"),
}

@Serializable
enum class OneRepMaxFormula(val displayName: String) {
    EPLEY("Epley"),
    BRZYCKI("Brzycki"),
    LOMBARDI("Lombardi"),
    ;

    @get:StringRes
    val displayNameRes: Int
        get() = when (this) {
            EPLEY -> R.string.formula_epley
            BRZYCKI -> R.string.formula_brzycki
            LOMBARDI -> R.string.formula_lombardi
        }
}

@Serializable
data class Exercise(
    val id: String,
    val name: String,
    val primaryMuscle: MuscleGroup,
    val secondaryMuscles: List<MuscleGroup> = emptyList(),
    val equipment: EquipmentType,
    val isCompound: Boolean = true,
    val isCustom: Boolean = false,
    val cues: String = "",
)

@Serializable
data class RoutineTemplate(
    val id: String,
    val name: String,
    val programGroup: String,
    val description: String,
    val exerciseIds: List<String>,
    val defaultSets: Int = 3,
    val defaultReps: Int = 8,
    val restSeconds: Int = 90,
    val isBuiltIn: Boolean = false,
)

@Serializable
data class WorkoutSet(
    val id: String,
    val sessionId: String,
    val exerciseId: String,
    val exerciseName: String,
    val setNumber: Int,
    val weightKg: Double,
    val reps: Int,
    val rpe: Double? = null,
    val setType: SetType = SetType.WORKING,
    val supersetGroup: String? = null,
    val completed: Boolean = true,
    val isPr: Boolean = false,
    val completedAtEpochMs: Long = 0L,
) {
    val volumeKg: Double
        get() =
            if (weightKg.isFinite() && weightKg > 0.0 && reps > 0) {
                (weightKg * reps).takeIf { it.isFinite() } ?: 0.0
            } else {
                0.0
            }
}

@Serializable
data class WorkoutSession(
    val id: String,
    val title: String,
    val routineId: String? = null,
    val startedAtEpochMs: Long,
    val completedAtEpochMs: Long? = null,
    val notes: String = "",
    val sets: List<WorkoutSet> = emptyList(),
) {
    val totalTonnageKg: Double
        get() =
            sets
                .filter { it.completed && it.setType != SetType.WARMUP }
                .sumOf { it.volumeKg }
                .takeIf { it.isFinite() } ?: 0.0

    val workingSetCount: Int
        get() = sets.count { it.completed && it.setType != SetType.WARMUP }

    val prCount: Int
        get() = sets.count { it.completed && it.isPr }
}

@Serializable
data class PlateSpec(
    val weight: Double,
    val unit: WeightUnit,
    val colorHex: Long,
    val heightRatio: Float,
    val thicknessRatio: Float,
    val availablePairs: Int = 6,
)

@Serializable
data class BarbellConfig(
    val barWeight: Double,
    val collarWeightPerSide: Double = 0.0,
    val unit: WeightUnit = WeightUnit.KG,
    val inventory: List<PlateSpec>,
)

@Serializable
data class PlateLoadSolution(
    val targetWeight: Double,
    val achievedWeight: Double,
    val remainder: Double,
    val barWeight: Double,
    val collarsTotal: Double,
    val perSidePlates: List<PlateSpec>,
    val unit: WeightUnit,
)

@Serializable
data class WarmUpStep(
    val percentOfWorking: Int,
    val label: String,
    val reps: Int,
    val targetWeight: Double,
    val solution: PlateLoadSolution,
)

@Serializable
data class MesocyclePlan(
    val id: String,
    val name: String,
    val focusGoal: String,
    val weeksCount: Int = 6,
    val currentWeek: Int = 1,
    val progressionIncrementKg: Double = 2.5,
    val deloadWeekNumber: Int = 6,
    val targetRpeStart: Double = 7.0,
    val targetRpeEnd: Double = 9.0,
    val startedAtEpochMs: Long = 0L,
)

@Serializable
data class MesocycleWeekTarget(
    val weekNumber: Int,
    val isDeload: Boolean,
    val intensityPercent: Int,
    val volumeMultiplier: Double,
    val targetRpe: Double,
    val guidance: String,
)

@Serializable
enum class VolumeZone(val label: String) {
    BELOW_MEV("Under MEV"),
    OPTIMAL("Optimal MAV"),
    HIGH_MRV("Near MRV"),
    OVER_MRV("Over MRV"),
    ;

    @get:StringRes
    val labelRes: Int
        get() = when (this) {
            BELOW_MEV -> R.string.zone_under_mev
            OPTIMAL -> R.string.zone_optimal_mav
            HIGH_MRV -> R.string.zone_near_mrv
            OVER_MRV -> R.string.zone_over_mrv
        }
}

@Serializable
data class MuscleVolumeMetric(
    val muscle: MuscleGroup,
    val weeklySets: Int,
    val weeklyTonnageKg: Double,
    val zone: VolumeZone,
    val fillRatio: Float,
)

@Serializable
data class SymmetryReport(
    val metrics: List<MuscleVolumeMetric>,
    val pushSets: Int,
    val pullSets: Int,
    val pushPullRatio: Double,
    val lowerSets: Int,
    val upperSets: Int,
    val balanceScore: Int,
    val coachingNote: String,
)

@Serializable
data class ProgressionSuggestion(
    val exerciseName: String,
    val currentTopSet: String,
    val recommendedNext: String,
    val rationale: String,
    val exerciseId: String = "",
)

@Serializable
data class AiCoachRecommendation(
    val headline: String,
    val summary: String,
    val sourceLabel: String,
    val isCloudGemini: Boolean,
    val deloadRecommended: Boolean,
    val fatigueScore: Int,
    val progressionTargets: List<ProgressionSuggestion>,
    val generatedAtEpochMs: Long,
    val avgRpe: Double? = null,
    val analyzedSessionCount: Int = 0,
)

/**
 * Parses a decimal number entered with either '.' or ',' as the decimal separator,
 * returning null for blank, malformed, or non-finite values.
 */
fun parseLocaleDecimal(raw: String): Double? = raw
    .trim()
    .replace(',', '.')
    .takeIf { it.isNotEmpty() }
    ?.toDoubleOrNull()
    ?.takeIf { it.isFinite() }
