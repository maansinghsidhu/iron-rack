package io.appfactory.ironrack.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.appfactory.ironrack.R
import io.appfactory.ironrack.domain.model.AiCoachRecommendation
import io.appfactory.ironrack.domain.model.MesocyclePlan
import io.appfactory.ironrack.domain.model.MesocycleWeekTarget
import io.appfactory.ironrack.domain.model.OneRepMaxFormula
import io.appfactory.ironrack.domain.model.WeightUnit
import io.appfactory.ironrack.domain.model.parseLocaleDecimal
import io.appfactory.ironrack.ui.IronRackAction
import io.appfactory.ironrack.ui.IronRackOverlay
import io.appfactory.ironrack.ui.IronRackUiState
import io.appfactory.ironrack.ui.components.ExerciseProgressChartCard
import io.appfactory.ironrack.ui.components.VolumeSymmetryHeatmapCard
import io.appfactory.ironrack.ui.localizedCoachTargetValue
import io.appfactory.ironrack.ui.localizedCoachingNote
import io.appfactory.ironrack.ui.localizedExerciseName
import io.appfactory.ironrack.ui.localizedGuidance
import io.appfactory.ironrack.ui.localizedHeadline
import io.appfactory.ironrack.ui.localizedName
import io.appfactory.ironrack.ui.localizedSourceLabel
import io.appfactory.ironrack.ui.localizedSummary
import io.appfactory.ironrack.ui.theme.CastIronGraphite
import io.appfactory.ironrack.ui.theme.PlateGold
import io.appfactory.ironrack.ui.theme.TabularSmallStyle
import io.appfactory.ironrack.ui.theme.accentPrimaryTextColor
import io.appfactory.ironrack.ui.theme.accentSecondaryTextColor
import java.util.Locale

@Composable
fun AnalyticsScreen(state: IronRackUiState, onAction: (IronRackAction) -> Unit, modifier: Modifier = Modifier) {
    var showEditMesocycle by rememberSaveable { mutableStateOf(false) }
    val selectedExercise = state.exercises.firstOrNull { it.id == state.selectedAnalyticsExerciseId }
    val selectedName =
        selectedExercise?.localizedName() ?: stringResource(R.string.exercise_barbell_back_squat)

    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("analytics_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item { AnalyticsHeaderSection(state = state, onAction = onAction) }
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
                    onEnablePro = { onAction(IronRackAction.OpenOverlay(IronRackOverlay.SUBSCRIPTION)) },
                )
            }
        } else {
            item {
                MesocyclePlannerCard(
                    plan = state.activeMesocycle,
                    schedule = state.mesocycleSchedule,
                    onAdvanceWeek = { onAction(IronRackAction.AdvanceMesocycleWeek) },
                    onEditBlock = { showEditMesocycle = true },
                    onSharePdf = { onAction(IronRackAction.SharePdfReport) },
                )
            }
            item { VolumeSymmetryHeatmapCard(report = state.symmetryReport) }
            item {
                AiMesocycleCoachCard(
                    recommendation = state.aiCoachRecommendation,
                    symmetryNote = state.symmetryReport.localizedCoachingNote(),
                    isLoading = state.isAiCoachLoading,
                    onRunAnalysis = { onAction(IronRackAction.RunAiMesocycleCoach) },
                )
            }
        }
    }

    if (showEditMesocycle) {
        EditMesocycleDialog(
            currentPlan = state.activeMesocycle,
            unit = state.preferences.weightUnit,
            onConfirm = { name, weeks, currentWeek, incrementKg ->
                onAction(IronRackAction.SaveMesocycle(name, weeks, currentWeek, incrementKg))
                showEditMesocycle = false
            },
            onDismiss = { showEditMesocycle = false },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AnalyticsHeaderSection(state: IronRackUiState, onAction: (IronRackAction) -> Unit) {
    val featuredExercises =
        listOf(
            "barbell_back_squat" to stringResource(R.string.analytics_feat_squat),
            "barbell_bench_press" to stringResource(R.string.analytics_feat_bench),
            "conventional_deadlift" to stringResource(R.string.analytics_feat_deadlift),
            "overhead_press" to stringResource(R.string.analytics_feat_ohp),
            "barbell_row" to stringResource(R.string.analytics_feat_row),
        )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.analytics_title),
            style = MaterialTheme.typography.headlineMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OneRepMaxFormula.entries.forEach { formula ->
                FilterChip(
                    selected = state.preferences.oneRmFormula == formula,
                    onClick = { onAction(IronRackAction.SetOneRmFormula(formula)) },
                    label = {
                        Text(
                            stringResource(formula.displayNameRes),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    modifier = Modifier.testTag("chip_formula_${formula.name.lowercase()}"),
                )
            }
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(featuredExercises) { (id, label) ->
                FilterChip(
                    selected = state.selectedAnalyticsExerciseId == id,
                    onClick = { onAction(IronRackAction.SelectAnalyticsExercise(id)) },
                    label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    modifier = Modifier.testTag("chip_analytics_ex_$id"),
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
        Text(
            text = stringResource(R.string.analytics_pro_locked_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.tertiary,
        )
        Text(
            text = stringResource(R.string.analytics_pro_locked_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Button(
            onClick = onEnablePro,
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_unlock_pro_analytics"),
        ) {
            Text(stringResource(R.string.cta_explore_pro), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun MesocyclePlannerCard(
    plan: MesocyclePlan?,
    schedule: List<MesocycleWeekTarget>,
    onAdvanceWeek: () -> Unit,
    onEditBlock: () -> Unit,
    onSharePdf: () -> Unit,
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
        MesocycleHeaderRow(plan = plan)
        val totalWeeks = plan?.weeksCount ?: schedule.size
        val incKg = plan?.progressionIncrementKg ?: 2.5
        schedule.forEach { target ->
            MesocycleWeekRow(
                target = target,
                totalWeeks = totalWeeks,
                incrementKg = incKg,
                isCurrent = plan?.currentWeek == target.weekNumber,
            )
        }
        MesocycleActionsRow(onAdvanceWeek = onAdvanceWeek, onEditBlock = onEditBlock, onSharePdf = onSharePdf)
    }
}

@Composable
private fun MesocycleHeaderRow(plan: MesocyclePlan?) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.analytics_meso_title),
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            val mesoSubtitle =
                plan?.let {
                    stringResource(
                        R.string.analytics_meso_subtitle,
                        it.localizedName(),
                        it.currentWeek,
                        it.weeksCount,
                    )
                } ?: stringResource(R.string.analytics_meso_fallback)
            Text(
                text = mesoSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = stringResource(R.string.badge_pro),
            style = MaterialTheme.typography.labelSmall,
            color = CastIronGraphite,
            modifier =
            Modifier
                .background(PlateGold, RoundedCornerShape(6.dp))
                .padding(horizontal = 6.dp, vertical = 3.dp),
        )
    }
}

@Composable
private fun MesocycleActionsRow(onAdvanceWeek: () -> Unit, onEditBlock: () -> Unit, onSharePdf: () -> Unit) {
    val compactPad = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        FilledTonalButton(
            onClick = onAdvanceWeek,
            contentPadding = compactPad,
            modifier = Modifier.weight(1.1f).height(48.dp).testTag("btn_advance_mesocycle_week"),
        ) {
            Text(
                stringResource(R.string.analytics_meso_next_wk),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        OutlinedButton(
            onClick = onEditBlock,
            contentPadding = compactPad,
            modifier = Modifier.weight(1f).height(48.dp).testTag("btn_edit_mesocycle"),
        ) {
            Text(
                stringResource(R.string.analytics_meso_edit),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        OutlinedButton(
            onClick = onSharePdf,
            contentPadding = compactPad,
            modifier = Modifier.weight(0.9f).height(48.dp).testTag("btn_export_pdf_report"),
        ) {
            Text(
                stringResource(R.string.analytics_meso_pdf),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun EditMesocycleDialog(
    currentPlan: MesocyclePlan?,
    unit: WeightUnit,
    onConfirm: (String, Int, Int, Double) -> Unit,
    onDismiss: () -> Unit,
) {
    val defaultBlockName = stringResource(R.string.analytics_meso_default_block_name)
    var name by rememberSaveable { mutableStateOf(currentPlan?.name ?: defaultBlockName) }
    var weeks by rememberSaveable { mutableIntStateOf(currentPlan?.weeksCount ?: 6) }
    val defaultInc = unit.fromKg(currentPlan?.progressionIncrementKg ?: 2.5)
    var incrementText by rememberSaveable { mutableStateOf(String.format(Locale.US, "%.1f", defaultInc)) }
    val unitLabel = stringResource(unit.shortLabelRes)

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text(stringResource(R.string.analytics_meso_dialog_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.analytics_meso_block_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_meso_name"),
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(4, 6, 8, 12).forEach { w ->
                        FilterChip(
                            selected = weeks == w,
                            onClick = { weeks = w },
                            label = { Text(stringResource(R.string.analytics_meso_weeks_chip, w), maxLines = 1) },
                            modifier = Modifier.weight(1f).testTag("chip_meso_weeks_$w"),
                        )
                    }
                }
                OutlinedTextField(
                    value = incrementText,
                    onValueChange = { incrementText = it },
                    label = { Text(stringResource(R.string.analytics_meso_increment_label, unitLabel)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth().testTag("input_meso_increment"),
                )
            }
        },
        confirmButton = {
            val parsedInc = parseLocaleDecimal(incrementText)?.takeIf { it > 0.0 }
            Button(
                enabled = name.isNotBlank() && parsedInc != null,
                onClick = {
                    val incKg = unit.toKg(parsedInc ?: defaultInc)
                    val preservedWeek = (currentPlan?.currentWeek ?: 1).coerceIn(1, weeks)
                    onConfirm(name, weeks, preservedWeek, incKg)
                },
                modifier = Modifier.testTag("btn_save_mesocycle"),
            ) { Text(stringResource(R.string.analytics_meso_save_block)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}

@Composable
private fun MesocycleWeekRow(target: MesocycleWeekTarget, totalWeeks: Int, incrementKg: Double, isCurrent: Boolean) {
    val border = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    val weekLabel =
        if (target.isDeload) {
            stringResource(R.string.analytics_meso_week_deload, target.weekNumber)
        } else {
            stringResource(R.string.analytics_meso_week, target.weekNumber)
        }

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
            val labelColor =
                if (target.isDeload) accentSecondaryTextColor() else MaterialTheme.colorScheme.onSurface
            Text(
                text = weekLabel,
                style = MaterialTheme.typography.titleSmall,
                color = labelColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(
                text =
                stringResource(
                    R.string.analytics_meso_rpe_line,
                    target.intensityPercent,
                    target.targetRpe.toString(),
                ),
                style = TabularSmallStyle,
                color = accentPrimaryTextColor(),
                maxLines = 1,
            )
        }
        Text(
            text = target.localizedGuidance(totalWeeks, incrementKg),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun AiMesocycleCoachCard(
    recommendation: AiCoachRecommendation?,
    symmetryNote: String,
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
        Text(stringResource(R.string.analytics_coach_title), style = MaterialTheme.typography.titleLarge)
        Text(
            text = stringResource(R.string.analytics_coach_desc),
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
                Text(
                    stringResource(R.string.analytics_coach_analyze_btn),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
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
                    text = recommendation.localizedHeadline(),
                    style = MaterialTheme.typography.titleMedium,
                    color = accentPrimaryTextColor(),
                )
                Text(
                    recommendation.localizedSourceLabel(),
                    style = TabularSmallStyle,
                    color = accentSecondaryTextColor(),
                )
                Text(recommendation.localizedSummary(symmetryNote), style = MaterialTheme.typography.bodyMedium)
                val arrow = if (LocalLayoutDirection.current == LayoutDirection.Rtl) "←" else "→"
                recommendation.progressionTargets.forEach { target ->
                    val resolvedId = target.exerciseId.ifBlank { target.exerciseName.lowercase().replace(' ', '_') }
                    val exName = localizedExerciseName(resolvedId, target.exerciseName)
                    val cur = localizedCoachTargetValue(target.currentTopSet)
                    Text(
                        text = "• $exName: $cur $arrow ${target.recommendedNext}",
                        style = TabularSmallStyle,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
