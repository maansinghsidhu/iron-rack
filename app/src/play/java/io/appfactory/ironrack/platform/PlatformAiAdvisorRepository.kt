package io.appfactory.ironrack.platform

import android.content.Context
import android.os.Build
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import io.appfactory.ironrack.domain.engine.HeuristicMesocycleCoachEngine
import io.appfactory.ironrack.domain.model.AiCoachRecommendation
import io.appfactory.ironrack.domain.model.Exercise
import io.appfactory.ironrack.domain.model.MesocyclePlan
import io.appfactory.ironrack.domain.model.WeightUnit
import io.appfactory.ironrack.domain.model.WorkoutSession
import kotlinx.coroutines.CancellationException

/**
 * Play-flavor AI Mesocycle & Deload Coach powered by Firebase AI Logic (Gemini).
 * Compiles cleanly without `google-services.json` and falls back automatically to
 * [HeuristicMesocycleCoachEngine] when Firebase is not provisioned, offline, or under Robolectric.
 */
class PlatformAiAdvisorRepository(
    private val context: Context,
) : AiAdvisorRepository {
    private val isRobolectric: Boolean =
        Build.FINGERPRINT.equals("robolectric", ignoreCase = true)

    override val isCloudModelConfigured: Boolean
        get() =
            !isRobolectric &&
                runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)

    override suspend fun generateCoaching(
        sessions: List<WorkoutSession>,
        exercisesById: Map<String, Exercise>,
        mesocycle: MesocyclePlan?,
        unit: WeightUnit,
    ): AiCoachRecommendation {
        val baseline =
            HeuristicMesocycleCoachEngine.analyze(
                sessions = sessions,
                exercisesById = exercisesById,
                mesocycle = mesocycle,
                unit = unit,
                sourceLabel = "Gemini AI Preview (Local Heuristic Fallback)",
            )

        if (!isCloudModelConfigured) {
            return baseline
        }

        val prompt = buildPrompt(baseline, sessions, mesocycle, unit)
        return runCatching {
            val model =
                Firebase
                    .ai(backend = GenerativeBackend.googleAI())
                    .generativeModel(MODEL_NAME)
            val responseText =
                model
                    .generateContent(prompt)
                    .text
                    ?.trim()
                    .orEmpty()
            if (responseText.isBlank()) {
                baseline
            } else {
                baseline.copy(
                    summary = responseText.take(MAX_SUMMARY_CHARS),
                    sourceLabel = "Gemini 2.5 Flash (Firebase AI Logic)",
                    isCloudGemini = true,
                )
            }
        }.onFailure { err ->
            if (err is CancellationException) throw err
        }.getOrDefault(baseline)
    }

    private fun buildPrompt(
        baseline: AiCoachRecommendation,
        sessions: List<WorkoutSession>,
        mesocycle: MesocyclePlan?,
        unit: WeightUnit,
    ): String {
        val recentCount = sessions.size
        val weekLabel = mesocycle?.let { "Week ${it.currentWeek}/${it.weeksCount}" } ?: "Open Block"
        val targets =
            baseline.progressionTargets.joinToString("; ") {
                "${it.exerciseName}: ${it.currentTopSet} -> ${it.recommendedNext}"
            }
        return "You are IronRack's concise strength coach. Summarize next-week progression and deload advice " +
            "in 2 crisp sentences (max 280 chars). Context: $recentCount logged sessions, $weekLabel, " +
            "unit=${unit.shortLabel}, fatigue=${baseline.fatigueScore}/100, " +
            "deloadRecommended=${baseline.deloadRecommended}, targets=[$targets]."
    }

    companion object {
        private const val MODEL_NAME = "gemini-2.5-flash"
        private const val MAX_SUMMARY_CHARS = 380
    }
}
