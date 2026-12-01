package io.appfactory.ironrack.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.ironrack.domain.model.AiCoachRecommendation
import io.appfactory.ironrack.domain.model.MesocyclePlan
import io.appfactory.ironrack.domain.model.MesocycleWeekTarget
import io.appfactory.ironrack.domain.model.OneRepMaxFormula
import io.appfactory.ironrack.platform.AppTier
import io.appfactory.ironrack.ui.IronRackAction
import io.appfactory.ironrack.ui.IronRackUiState
import io.appfactory.ironrack.ui.components.ExerciseProgressChartCard
import io.appfactory.ironrack.ui.components.VolumeSymmetryHeatmapCard
import io.appfactory.ironrack.ui.theme.PlateEmerald
import io.appfactory.ironrack.ui.theme.PlateGold
import io.appfactory.ironrack.ui.theme.TabularSmallStyle

@Composable
fun AnalyticsScreen(
    state: IronRackUiState,
    onAction: (IronRackAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val featuredExercises =
        listOf(
            "barbell_back_squat" to "Back Squat",
            "barbell_bench_press" to "Bench Press",
            "conventional_deadlift" to "Deadlift",
            "overhead_press" to "OHP",
            "barbell_row" to "Barbell Row",
        )
    val selectedName =
        state.exercises.firstOrNull { it.id == state.selectedAnalyticsExerciseId }?.name ?: "Barbell Back Squat"

    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("analytics_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "PROGRESSIVE OVERLOAD & 1RM",
                    style = MaterialTheme.typography.headlineMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OneRepMaxFormula.entries.forEach { formula ->
                        FilterChip(
                            selected = state.preferences.oneRmFormula == formula,
                            onClick = { onAction(IronRackAction.SetOneRmFormula(formula)) },
                            label = { Text(formula.displayName, maxLines = 1) },
                        )
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(featuredExercises) { (id, label) ->
                        FilterChip(
                            selected = state.selectedAnalyticsExerciseId == id,
                            onClick = { onAction(IronRackAction.SelectAnalyticsExercise(id)) },
                            label = { Text(label, maxLines = 1) },
                        )
                    }
                }
            }
        }

        item {
            ExerciseProgressChartCard(
                exerciseName = selectedName,
                points = state.selectedExerciseHistory,
                unit = state.preferences.weightUnit,
            )
        }

        if (!state.isPro) {
            item {
                ProAnalyticsLockedCard(
                    onEnablePro = { onAction(IronRackAction.SetTier(AppTier.PRO)) },
                )
            }
        } else {
            item {
                MesocyclePlannerCard(
                    plan = state.activeMesocycle,
                    schedule = state.mesocycleSchedule,
                    onAdvanceWeek = { onAction(IronRackAction.AdvanceMesocycleWeek) },
                    onExportPdf = { onAction(IronRackAction.ExportPdfReport) },
                )
            }

            item {
                VolumeSymmetryHeatmapCard(report = state.symmetryReport)
            }

            item {
                AiMesocycleCoachCard(
                    recommendation = state.aiCoachRecommendation,
                    isLoading = state.isAiCoachLoading,
                    onRunAnalysis = { onAction(IronRackAction.RunAiMesocycleCoach) },
                )
            }
        }
    }
}

@Composable
private fun ProAnalyticsLockedCard(onEnablePro: () -> Unit) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(14.dp))
                .border(1.dp, PlateGold, RoundedCornerShape(14.dp))
                .padding(16.dp)
                .testTag("pro_analytics_locked_card"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text("IRONRACK PRO ANALYTICS & AI COACH", style = MaterialTheme.typography.titleLarge, color = PlateGold)
        Text(
            text =
                "Unlock Multi-Week Mesocycle & Deload Planner, Muscle-Group Weekly Symmetry " +
                    "Heatmap, AI Mesocycle Coach, and Printable PDF Reports.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Button(
            onClick = onEnablePro,
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_unlock_pro_analytics"),
        ) {
            Text("Switch to Pro Preview", maxLines = 1)
        }
    }
}

@Composable
private fun MesocyclePlannerCard(
    plan: MesocyclePlan?,
    schedule: List<MesocycleWeekTarget>,
    onAdvanceWeek: () -> Unit,
    onExportPdf: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(14.dp))
                .border(1.dp, PlateGold, RoundedCornerShape(14.dp))
                .padding(14.dp)
                .testTag("mesocycle_planner_card"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "MESOCYCLE & DELOAD PLANNER",
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = plan?.let { "${it.name} · Week ${it.currentWeek}/${it.weeksCount}" } ?: "6-Week Block",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = "PRO",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onTertiary,
                modifier =
                    Modifier
                        .background(PlateGold, RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 3.dp),
            )
        }

        schedule.forEach { target ->
            val isCurrent = plan?.currentWeek == target.weekNumber
            val border = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(8.dp))
                        .border(1.dp, border, RoundedCornerShape(8.dp))
                        .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    val weekLabel =
                        if (target.isDeload) "Week ${target.weekNumber} · DELOAD" else "Week ${target.weekNumber}"
                    Text(
                        text = weekLabel,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (target.isDeload) PlateEmerald else MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${target.intensityPercent}% 1RM · RPE ${target.targetRpe}",
                        style = TabularSmallStyle,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Text(
                    text = target.guidance,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalButton(
                onClick = onAdvanceWeek,
                modifier = Modifier.weight(1f).height(48.dp).testTag("btn_advance_mesocycle_week"),
            ) { Text("Next Week", maxLines = 1) }
            OutlinedButton(
                onClick = onExportPdf,
                modifier = Modifier.weight(1f).height(48.dp).testTag("btn_export_pdf_report"),
            ) { Text("PDF Report", maxLines = 1) }
        }
    }
}

@Composable
private fun AiMesocycleCoachCard(
    recommendation: AiCoachRecommendation?,
    isLoading: Boolean,
    onRunAnalysis: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(14.dp))
                .border(1.dp, MaterialTheme.colorScheme.secondary, RoundedCornerShape(14.dp))
                .padding(14.dp)
                .testTag("ai_coach_card"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text("AI MESOCYCLE & DELOAD COACH", style = MaterialTheme.typography.titleLarge)
        Text(
            text =
                "Analyzes recent volume, RPE, and PR plateaus to recommend next-week " +
                    "progressions and deload timing.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Button(
            onClick = onRunAnalysis,
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_run_ai_coach"),
        ) {
            if (isLoading) {
                CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.height(20.dp))
            } else {
                Text("Analyze Training Block", maxLines = 1)
            }
        }

        if (recommendation != null) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(10.dp))
                        .padding(12.dp)
                        .testTag("ai_coach_result"),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = recommendation.headline,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(recommendation.sourceLabel, style = TabularSmallStyle, color = MaterialTheme.colorScheme.secondary)
                Text(recommendation.summary, style = MaterialTheme.typography.bodyMedium)
                recommendation.progressionTargets.forEach { target ->
                    Text(
                        text = "• ${target.exerciseName}: ${target.currentTopSet} → ${target.recommendedNext}",
                        style = TabularSmallStyle,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
