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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.ironrack.domain.model.WeightUnit
import io.appfactory.ironrack.platform.AppTier
import io.appfactory.ironrack.ui.IronRackAction
import io.appfactory.ironrack.ui.IronRackUiState
import io.appfactory.ironrack.ui.components.BarbellSleeveVisualizer
import io.appfactory.ironrack.ui.theme.PlateGold
import io.appfactory.ironrack.ui.theme.TabularHeroWeightStyle
import io.appfactory.ironrack.ui.theme.TabularSmallStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlateCalculatorScreen(
    state: IronRackUiState,
    onAction: (IronRackAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val unit = state.preferences.weightUnit
    val solution = state.plateSolution
    val smallStep = if (unit == WeightUnit.KG) 2.5 else 5.0
    val bigStep = if (unit == WeightUnit.KG) 10.0 else 25.0
    val barPresets = if (unit == WeightUnit.KG) listOf(20.0, 15.0, 10.0) else listOf(45.0, 35.0, 15.0)
    val quickTargets = if (unit == WeightUnit.KG) listOf(60.0, 100.0, 140.0, 180.0) else listOf(135.0, 225.0, 315.0, 405.0)

    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("plate_calculator_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("BARBELL PLATE CALCULATOR", style = MaterialTheme.typography.headlineMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("Competition IWF/IPF Color Calibration", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = unit == WeightUnit.KG,
                        onClick = { onAction(IronRackAction.SetWeightUnit(WeightUnit.KG)) },
                        label = { Text("KG", maxLines = 1) },
                        modifier = Modifier.testTag("chip_unit_kg"),
                    )
                    FilterChip(
                        selected = unit == WeightUnit.LB,
                        onClick = { onAction(IronRackAction.SetWeightUnit(WeightUnit.LB)) },
                        label = { Text("LB", maxLines = 1) },
                        modifier = Modifier.testTag("chip_unit_lb"),
                    )
                }
            }
        }

        item {
            BarbellSleeveVisualizer(solution = solution)
        }

        item {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(14.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                        .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text("TARGET LOAD", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = unit.format(solution.achievedWeight),
                            style = TabularHeroWeightStyle,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.testTag("plate_achieved_weight"),
                        )
                    }
                    if (solution.remainder != 0.0) {
                        Text(
                            text = "Delta ${unit.format(solution.remainder)}",
                            style = TabularSmallStyle,
                            color = MaterialTheme.colorScheme.tertiary,
                            maxLines = 1,
                        )
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onAction(IronRackAction.StepPlateTargetWeight(-bigStep))
                        },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("btn_plate_minus_big"),
                    ) { Text("-${bigStep.toInt()}", maxLines = 1) }
                    OutlinedButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onAction(IronRackAction.StepPlateTargetWeight(-smallStep))
                        },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("btn_plate_minus_small"),
                    ) { Text("-$smallStep", maxLines = 1) }
                    FilledTonalButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onAction(IronRackAction.StepPlateTargetWeight(smallStep))
                        },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("btn_plate_plus_small"),
                    ) { Text("+$smallStep", maxLines = 1) }
                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onAction(IronRackAction.StepPlateTargetWeight(bigStep))
                        },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("btn_plate_plus_big"),
                    ) { Text("+${bigStep.toInt()}", maxLines = 1) }
                }

                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    quickTargets.forEach { preset ->
                        FilterChip(
                            selected = state.plateTargetWeight == preset,
                            onClick = { onAction(IronRackAction.SetPlateTargetWeight(preset)) },
                            label = { Text(unit.format(preset), maxLines = 1) },
                            modifier = Modifier.testTag("chip_preset_${preset.toInt()}"),
                        )
                    }
                }
            }
        }

        item {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(14.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                        .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("BAR & COLLARS", style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    barPresets.forEach { barW ->
                        val activeBar = if (unit == WeightUnit.KG) state.preferences.barWeightKg else state.preferences.barWeightLb
                        FilterChip(
                            selected = activeBar == barW,
                            onClick = { onAction(IronRackAction.SetBarWeight(barW)) },
                            label = { Text("Bar ${unit.format(barW)}", maxLines = 1) },
                        )
                    }
                    val collarOn = state.preferences.collarWeightPerSide > 0.0
                    FilterChip(
                        selected = collarOn,
                        onClick = {
                            val next = if (collarOn) 0.0 else if (unit == WeightUnit.KG) 2.5 else 5.0
                            onAction(IronRackAction.SetCollarWeight(next))
                        },
                        label = {
                            val collarLabel = if (unit == WeightUnit.KG) "Comp Collars (+5kg)" else "Comp Collars (+10lb)"
                            Text(collarLabel, maxLines = 1)
                        },
                    )
                }

                Text("QUICK REST TIMER", style = MaterialTheme.typography.titleMedium)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(60, 90, 120, 180).forEach { sec ->
                        FilledTonalButton(
                            onClick = { onAction(IronRackAction.StartRestTimer(sec, "${sec}s Rest")) },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("btn_rest_${sec}s"),
                        ) { Text("${sec}s", maxLines = 1) }
                    }
                }
            }
        }

        item {
            ProWarmUpAndInventorySection(state = state, onAction = onAction)
        }
    }
}

@Composable
private fun ProWarmUpAndInventorySection(
    state: IronRackUiState,
    onAction: (IronRackAction) -> Unit,
) {
    val unit = state.preferences.weightUnit
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(14.dp))
                .border(1.dp, if (state.isPro) PlateGold else MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                .padding(14.dp)
                .testTag("pro_warmup_section"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "WARM-UP RAMP & GYM INVENTORY",
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = if (state.isPro) "PRO ACTIVE" else "PRO",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onTertiary,
                modifier = Modifier.background(PlateGold, RoundedCornerShape(6.dp)).padding(horizontal = 6.dp, vertical = 3.dp),
            )
        }

        if (!state.isPro) {
            Text(
                text = "Auto-compute 40/60/75/85% warm-up sets with exact plate loading and customize your home gym's plate pair inventory.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(
                onClick = { onAction(IronRackAction.SetTier(AppTier.PRO)) },
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_unlock_pro_from_plates"),
            ) {
                Text("Enable Pro Preview", maxLines = 1)
            }
        } else {
            state.warmUpRamp.forEach { step ->
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${step.percentOfWorking}% · ${step.label}", style = MaterialTheme.typography.titleSmall, maxLines = 1)
                        val plateText =
                            if (step.solution.perSidePlates.isEmpty()) {
                                "Empty bar"
                            } else {
                                step.solution.perSidePlates.joinToString("+") {
                                    if (it.weight % 1.0 == 0.0) "${it.weight.toInt()}" else "${it.weight}"
                                } + " / side"
                            }
                        Text(plateText, style = TabularSmallStyle, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Text(
                        text = "${unit.format(step.targetWeight)} × ${step.reps}",
                        style = TabularSmallStyle,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                    )
                }
            }

            Text("Custom Plate Pairs Available", style = MaterialTheme.typography.titleSmall)
            state.barbellConfig.inventory.forEach { spec ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(unit.format(spec.weight), style = TabularSmallStyle)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(
                            onClick = { onAction(IronRackAction.AdjustPlateInventoryPairs(spec.weight, -1)) },
                            modifier = Modifier.height(40.dp),
                        ) { Text("-") }
                        Text("${spec.availablePairs} pairs", style = TabularSmallStyle)
                        OutlinedButton(
                            onClick = { onAction(IronRackAction.AdjustPlateInventoryPairs(spec.weight, 1)) },
                            modifier = Modifier.height(40.dp),
                        ) { Text("+") }
                    }
                }
            }
        }
    }
}
