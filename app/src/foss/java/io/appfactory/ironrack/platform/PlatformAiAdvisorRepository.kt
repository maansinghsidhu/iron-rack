package io.appfactory.ironrack.platform

import io.appfactory.ironrack.domain.engine.HeuristicMesocycleCoachEngine
import io.appfactory.ironrack.domain.model.AiCoachRecommendation
import io.appfactory.ironrack.domain.model.Exercise
import io.appfactory.ironrack.domain.model.MesocyclePlan
import io.appfactory.ironrack.domain.model.WeightUnit
import io.appfactory.ironrack.domain.model.WorkoutSession

/**
 * 100% offline FOSS Smart Heuristic Engine — zero Firebase, GMS, or network imports.
 */
class PlatformAiAdvisorRepository : AiAdvisorRepository {
    override val isCloudModelConfigured: Boolean = false

    override suspend fun generateCoaching(
        sessions: List<WorkoutSession>,
        exercisesById: Map<String, Exercise>,
        mesocycle: MesocyclePlan?,
        unit: WeightUnit,
    ): AiCoachRecommendation =
        HeuristicMesocycleCoachEngine.analyze(
            sessions = sessions,
            exercisesById = exercisesById,
            mesocycle = mesocycle,
            unit = unit,
            sourceLabel = "Offline Heuristic Coach (FOSS)",
        )
}
