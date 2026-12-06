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
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.ironrack.R
import io.appfactory.ironrack.domain.model.WarmUpStep
import io.appfactory.ironrack.domain.model.WeightUnit
import io.appfactory.ironrack.ui.IronRackAction
import io.appfactory.ironrack.ui.IronRackOverlay
import io.appfactory.ironrack.ui.IronRackUiState
import io.appfactory.ironrack.ui.components.BarbellSleeveVisualizer
import io.appfactory.ironrack.ui.localizedLabel
import io.appfactory.ironrack.ui.theme.CastIronGraphite
import io.appfactory.ironrack.ui.theme.PlateGold
import io.appfactory.ironrack.ui.theme.TabularHeroWeightStyle
import io.appfactory.ironrack.ui.theme.TabularSmallStyle
import io.appfactory.ironrack.ui.theme.accentPrimaryTextColor

@Composable
fun PlateCalculatorScreen(state: IronRackUiState, onAction: (IronRackAction) -> Unit, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("plate_calculator_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item { PlateCalcHeader(unit = state.preferences.weightUnit, onAction = onAction) }
        item { BarbellSleeveVisualizer(solution = state.plateSolution) }
        item { TargetLoadControlsCard(state = state, onAction = onAction) }
        item { BarCollarAndRestCard(state = state, onAction = onAction) }
        item { ProWarmUpAndInventorySection(state = state, onAction = onAction) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlateCalcHeader(unit: WeightUnit, onAction: (IronRackAction) -> Unit) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(modifier = Modifier.padding(end = 8.dp)) {
            Text(
                text = stringResource(R.string.plates_title),
                style = MaterialTheme.typography.headlineMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(R.string.plates_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(
                selected = unit == WeightUnit.KG,
                onClick = { onAction(IronRackAction.SetWeightUnit(WeightUnit.KG)) },
                label = { Text(stringResource(WeightUnit.KG.shortLabelRes).uppercase(), maxLines = 1) },
                modifier = Modifier.testTag("chip_unit_kg"),
            )
            FilterChip(
                selected = unit == WeightUnit.LB,
                onClick = { onAction(IronRackAction.SetWeightUnit(WeightUnit.LB)) },
                label = { Text(stringResource(WeightUnit.LB.shortLabelRes).uppercase(), maxLines = 1) },
                modifier = Modifier.testTag("chip_unit_lb"),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TargetLoadControlsCard(state: IronRackUiState, onAction: (IronRackAction) -> Unit) {
    val haptic = LocalHapticFeedback.current
    val unit = state.preferences.weightUnit
    val solution = state.plateSolution
    val smallStep = if (unit == WeightUnit.KG) 2.5 else 5.0
    val bigStep = if (unit == WeightUnit.KG) 10.0 else 25.0
    val presets = if (unit == WeightUnit.KG) listOf(60.0, 100.0, 140.0, 180.0) else listOf(135.0, 225.0, 315.0, 405.0)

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
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                    text = stringResource(R.string.plates_target_load),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = unit.format(solution.achievedWeight),
                    style = TabularHeroWeightStyle,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("plate_achieved_weight"),
                )
            }
            if (solution.remainder != 0.0) {
                Text(
                    text = stringResource(R.string.plates_delta, unit.format(solution.remainder)),
                    style = TabularSmallStyle,
                    color = MaterialTheme.colorScheme.tertiary,
                    maxLines = 1,
                )
            }
        }

        PlateStepButtonsRow(
            bigStep = bigStep,
            smallStep = smallStep,
            onStep = { delta ->
                if (state.preferences.hapticsEnabled) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                onAction(IronRackAction.StepPlateTargetWeight(delta))
            },
        )

        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            presets.forEach { preset ->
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

@Composable
private fun PlateStepButtonsRow(bigStep: Double, smallStep: Double, onStep: (Double) -> Unit) {
    val compactPad = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        OutlinedButton(
            onClick = { onStep(-bigStep) },
            contentPadding = compactPad,
            modifier = Modifier.weight(1f).height(48.dp).testTag("btn_plate_minus_big"),
        ) { Text("-${bigStep.toInt()}", maxLines = 1, overflow = TextOverflow.Ellipsis) }
        OutlinedButton(
            onClick = { onStep(-smallStep) },
            contentPadding = compactPad,
            modifier = Modifier.weight(1f).height(48.dp).testTag("btn_plate_minus_small"),
        ) { Text("-$smallStep", maxLines = 1, overflow = TextOverflow.Ellipsis) }
        FilledTonalButton(
            onClick = { onStep(smallStep) },
            contentPadding = compactPad,
            modifier = Modifier.weight(1f).height(48.dp).testTag("btn_plate_plus_small"),
        ) { Text("+$smallStep", maxLines = 1, overflow = TextOverflow.Ellipsis) }
        Button(
            onClick = { onStep(bigStep) },
            contentPadding = compactPad,
            modifier = Modifier.weight(1f).height(48.dp).testTag("btn_plate_plus_big"),
        ) { Text("+${bigStep.toInt()}", maxLines = 1, overflow = TextOverflow.Ellipsis) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BarCollarAndRestCard(state: IronRackUiState, onAction: (IronRackAction) -> Unit) {
    val unit = state.preferences.weightUnit
    val barPresets = if (unit == WeightUnit.KG) listOf(20.0, 15.0, 10.0) else listOf(45.0, 35.0, 15.0)
    val activeBar = if (unit == WeightUnit.KG) state.preferences.barWeightKg else state.preferences.barWeightLb
    val collarOn = state.preferences.collarWeightPerSide > 0.0

    Column(
        modifier =
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(14.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(stringResource(R.string.plates_bar_collars_header), style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            barPresets.forEach { barW ->
                FilterChip(
                    selected = activeBar == barW,
                    onClick = { onAction(IronRackAction.SetBarWeight(barW)) },
                    label = { Text(stringResource(R.string.plates_bar_chip, unit.format(barW)), maxLines = 1) },
                    modifier = Modifier.testTag("chip_bar_${barW.toInt()}"),
                )
            }
            FilterChip(
                selected = collarOn,
                onClick = {
                    val next =
                        if (collarOn) {
                            0.0
                        } else if (unit == WeightUnit.KG) {
                            2.5
                        } else {
                            5.0
                        }
                    onAction(IronRackAction.SetCollarWeight(next))
                },
                label = {
                    val label =
                        if (unit == WeightUnit.KG) {
                            stringResource(R.string.plates_collars_kg)
                        } else {
                            stringResource(R.string.plates_collars_lb)
                        }
                    Text(label, maxLines = 1)
                },
                modifier = Modifier.testTag("chip_collars"),
            )
        }

        Text(stringResource(R.string.plates_quick_rest_header), style = MaterialTheme.typography.titleMedium)
        val restPad = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(60, 90, 120, 180).forEach { sec ->
                val restLabel = stringResource(R.string.rest_timer_preset_label, sec)
                FilledTonalButton(
                    onClick = { onAction(IronRackAction.StartRestTimer(sec, restLabel)) },
                    contentPadding = restPad,
                    modifier = Modifier.weight(1f).height(48.dp).testTag("btn_rest_${sec}s"),
                ) {
                    Text(
                        stringResource(R.string.workout_quick_rest_sec, sec),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun ProWarmUpAndInventorySection(state: IronRackUiState, onAction: (IronRackAction) -> Unit) {
    val unit = state.preferences.weightUnit
    val borderColor = if (state.isPro) PlateGold else MaterialTheme.colorScheme.outline

    Column(
        modifier =
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(14.dp))
            .border(1.dp, borderColor, RoundedCornerShape(14.dp))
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
                text = stringResource(R.string.plates_warmup_header),
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(
                text =
                if (state.isPro) {
                    stringResource(R.string.badge_pro_active)
                } else {
                    stringResource(R.string.badge_pro)
                },
                style = MaterialTheme.typography.labelSmall,
                color = CastIronGraphite,
                modifier =
                Modifier
                    .background(PlateGold, RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp, vertical = 3.dp),
            )
        }

        if (!state.isPro) {
            Text(
                text = stringResource(R.string.plates_warmup_locked_body),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(
                onClick = { onAction(IronRackAction.OpenOverlay(IronRackOverlay.SUBSCRIPTION)) },
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_unlock_pro_from_plates"),
            ) { Text(stringResource(R.string.cta_explore_pro), maxLines = 1) }
        } else {
            state.warmUpRamp.forEach { step -> WarmUpStepRow(step = step, unit = unit) }
            CustomPlateInventoryList(state = state, onAction = onAction)
        }
    }
}

@Composable
private fun WarmUpStepRow(step: WarmUpStep, unit: WeightUnit) {
    val plateText =
        if (step.solution.perSidePlates.isEmpty()) {
            stringResource(R.string.plates_empty_bar_short)
        } else {
            val joined =
                step.solution.perSidePlates.joinToString("+") {
                    if (it.weight % 1.0 == 0.0) "${it.weight.toInt()}" else "${it.weight}"
                }
            stringResource(R.string.plates_per_side_suffix, joined)
        }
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
            Text(
                text = "${step.percentOfWorking}% · ${step.localizedLabel()}",
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
            )
            Text(
                text = plateText,
                style = TabularSmallStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = "${unit.format(step.targetWeight)} × ${step.reps}",
            style = TabularSmallStyle,
            color = accentPrimaryTextColor(),
            maxLines = 1,
        )
    }
}

@Composable
private fun CustomPlateInventoryList(state: IronRackUiState, onAction: (IronRackAction) -> Unit) {
    val unit = state.preferences.weightUnit
    Text(stringResource(R.string.plates_custom_pairs_title), style = MaterialTheme.typography.titleSmall)
    state.barbellConfig.inventory.forEach { spec ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(unit.format(spec.weight), style = TabularSmallStyle)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(
                    onClick = { onAction(IronRackAction.AdjustPlateInventoryPairs(spec.weight, -1)) },
                    modifier = Modifier.height(48.dp).testTag("btn_inv_minus_${spec.weight}"),
                ) { Text("-") }
                Text(
                    stringResource(R.string.plates_pairs_count, spec.availablePairs),
                    style = TabularSmallStyle,
                )
                OutlinedButton(
                    onClick = { onAction(IronRackAction.AdjustPlateInventoryPairs(spec.weight, 1)) },
                    modifier = Modifier.height(48.dp).testTag("btn_inv_plus_${spec.weight}"),
                ) { Text("+") }
            }
        }
    }
}
