package io.appfactory.ironrack.platform

import io.appfactory.ironrack.domain.model.AiCoachRecommendation
import io.appfactory.ironrack.domain.model.Exercise
import io.appfactory.ironrack.domain.model.MesocyclePlan
import io.appfactory.ironrack.domain.model.WeightUnit
import io.appfactory.ironrack.domain.model.WorkoutSession

/**
 * Dual-flavor AI Mesocycle & Deload Coach contract.
 * - `foss`: 100% offline rule-based heuristic engine (zero network/Firebase).
 * - `play`: Firebase AI Logic (Gemini) with automatic local heuristic fallback when unprovisioned/offline.
 */
interface AiAdvisorRepository {
    val isCloudModelConfigured: Boolean

    suspend fun generateCoaching(
        sessions: List<WorkoutSession>,
        exercisesById: Map<String, Exercise>,
        mesocycle: MesocyclePlan?,
        unit: WeightUnit,
    ): AiCoachRecommendation
}
