package io.appfactory.ironrack.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.ironrack.R
import io.appfactory.ironrack.domain.engine.OneRepMaxEngine
import io.appfactory.ironrack.domain.model.Exercise
import io.appfactory.ironrack.domain.model.RoutineTemplate
import io.appfactory.ironrack.domain.model.WeightUnit
import io.appfactory.ironrack.domain.model.WorkoutSession
import io.appfactory.ironrack.domain.model.WorkoutSet
import io.appfactory.ironrack.domain.model.parseLocaleDecimal
import io.appfactory.ironrack.ui.ActiveWorkoutDraft
import io.appfactory.ironrack.ui.IronRackAction
import io.appfactory.ironrack.ui.IronRackUiState
import io.appfactory.ironrack.ui.localizedExerciseName
import io.appfactory.ironrack.ui.localizedGroup
import io.appfactory.ironrack.ui.localizedName
import io.appfactory.ironrack.ui.localizedTitle
import io.appfactory.ironrack.ui.theme.CastIronGraphite
import io.appfactory.ironrack.ui.theme.PlateEmerald
import io.appfactory.ironrack.ui.theme.PlateGold
import io.appfactory.ironrack.ui.theme.TabularMetricStyle
import io.appfactory.ironrack.ui.theme.TabularSmallStyle
import io.appfactory.ironrack.ui.theme.accentPrimaryTextColor
import io.appfactory.ironrack.ui.theme.accentSecondaryTextColor
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun WorkoutScreen(state: IronRackUiState, onAction: (IronRackAction) -> Unit, modifier: Modifier = Modifier) {
    var showExercisePicker by rememberSaveable { mutableStateOf(false) }
    var pendingDeleteSessionId by rememberSaveable { mutableStateOf<String?>(null) }
    var confirmDiscardWorkout by rememberSaveable { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("workout_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { WorkoutHeaderStrip(state = state) }
        if (!state.preferences.onboardingDismissed && state.sessions.isEmpty() && state.activeWorkout == null) {
            item {
                FirstRunOnboardingCard(
                    onStartQuick = { onAction(IronRackAction.StartEmptyWorkout()) },
                    onLoadSample = { onAction(IronRackAction.LoadSampleData) },
                    onDismiss = { onAction(IronRackAction.DismissOnboarding) },
                )
            }
        }
        val active = state.activeWorkout
        if (active != null) {
            item {
                ActiveWorkoutCard(
                    draft = active,
                    unit = state.preferences.weightUnit,
                    hapticsEnabled = state.preferences.hapticsEnabled,
                    onAction = onAction,
                    onRequestDiscard = { confirmDiscardWorkout = true },
                    onOpenExercisePicker = { showExercisePicker = true },
                )
            }
        } else {
            item { QuickActionRow(restSeconds = state.preferences.defaultRestSeconds, onAction = onAction) }
            item {
                Text(
                    text = stringResource(R.string.workout_routines_header),
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            items(state.routines, key = { it.id }) { routine ->
                RoutineTemplateCard(
                    routine = routine,
                    onStart = { onAction(IronRackAction.StartRoutineWorkout(routine)) },
                )
            }
        }
        item { RecentSessionsHeader(sessionCount = state.sessions.size, onAction = onAction) }
        if (state.sessions.isEmpty()) {
            item { EmptySessionsCard() }
        } else {
            items(state.sessions.take(8), key = { it.id }) { session ->
                CompletedSessionCard(
                    session = session,
                    unit = state.preferences.weightUnit,
                    onDelete = { pendingDeleteSessionId = session.id },
                )
            }
        }
    }

    WorkoutDialogs(
        showExercisePicker = showExercisePicker,
        pendingDeleteSessionId = pendingDeleteSessionId,
        confirmDiscardWorkout = confirmDiscardWorkout,
        exercises = state.exercises,
        onDismissPicker = { showExercisePicker = false },
        onDismissDelete = { pendingDeleteSessionId = null },
        onDismissDiscard = { confirmDiscardWorkout = false },
        onAction = onAction,
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun WorkoutDialogs(
    showExercisePicker: Boolean,
    pendingDeleteSessionId: String?,
    confirmDiscardWorkout: Boolean,
    exercises: List<Exercise>,
    onDismissPicker: () -> Unit,
    onDismissDelete: () -> Unit,
    onDismissDiscard: () -> Unit,
    onAction: (IronRackAction) -> Unit,
) {
    if (showExercisePicker) {
        ExercisePickerDialog(
            exercises = exercises,
            onSelect = { ex ->
                onAction(IronRackAction.AddExerciseToWorkout(ex))
                onDismissPicker()
            },
            onDismiss = onDismissPicker,
        )
    }
    pendingDeleteSessionId?.let { sessionId ->
        AlertDialog(
            onDismissRequest = onDismissDelete,
            modifier = Modifier.semantics { testTagsAsResourceId = true },
            title = { Text(stringResource(R.string.workout_delete_dialog_title)) },
            text = { Text(stringResource(R.string.workout_delete_dialog_body)) },
            confirmButton = {
                Button(
                    onClick = {
                        onAction(IronRackAction.DeleteSession(sessionId))
                        onDismissDelete()
                    },
                    modifier = Modifier.testTag("btn_confirm_delete_session"),
                ) { Text(stringResource(R.string.action_delete)) }
            },
            dismissButton = {
                TextButton(
                    onClick = onDismissDelete,
                    modifier = Modifier.testTag("btn_cancel_delete_session"),
                ) { Text(stringResource(R.string.action_cancel)) }
            },
        )
    }
    if (confirmDiscardWorkout) {
        AlertDialog(
            onDismissRequest = onDismissDiscard,
            modifier = Modifier.semantics { testTagsAsResourceId = true },
            title = { Text(stringResource(R.string.workout_discard_dialog_title)) },
            text = { Text(stringResource(R.string.workout_discard_dialog_body)) },
            confirmButton = {
                Button(
                    onClick = {
                        onAction(IronRackAction.DiscardActiveWorkout)
                        onDismissDiscard()
                    },
                    modifier = Modifier.testTag("btn_confirm_discard"),
                ) { Text(stringResource(R.string.action_discard)) }
            },
            dismissButton = {
                TextButton(
                    onClick = onDismissDiscard,
                    modifier = Modifier.testTag("btn_keep_lifting"),
                ) { Text(stringResource(R.string.workout_discard_keep)) }
            },
        )
    }
}

@Composable
private fun QuickActionRow(restSeconds: Int, onAction: (IronRackAction) -> Unit) {
    val quickRestLabel = stringResource(R.string.rest_timer_quick_label)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Button(
            onClick = { onAction(IronRackAction.StartEmptyWorkout()) },
            modifier = Modifier.weight(1f).height(50.dp).testTag("btn_start_empty_workout"),
        ) {
            Icon(Icons.Default.FitnessCenter, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.workout_start_btn), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        FilledTonalButton(
            onClick = { onAction(IronRackAction.StartRestTimer(restSeconds, quickRestLabel)) },
            modifier = Modifier.height(50.dp).testTag("btn_quick_rest"),
        ) {
            Icon(Icons.Default.Timer, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text(stringResource(R.string.workout_quick_rest_sec, restSeconds), maxLines = 1)
        }
    }
}

@Composable
private fun RecentSessionsHeader(sessionCount: Int, onAction: (IronRackAction) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.workout_recent_sessions, sessionCount),
            style = MaterialTheme.typography.titleLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(end = 8.dp),
        )
        if (sessionCount == 0) {
            TextButton(
                onClick = { onAction(IronRackAction.LoadSampleData) },
                modifier = Modifier.testTag("btn_load_sample_data"),
            ) {
                Text(stringResource(R.string.workout_load_demo), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun EmptySessionsCard() {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        shape = RoundedCornerShape(14.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(stringResource(R.string.workout_empty_title), style = MaterialTheme.typography.titleMedium)
            Text(
                text = stringResource(R.string.workout_empty_body),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun WorkoutHeaderStrip(state: IronRackUiState) {
    val unit = state.preferences.weightUnit
    val unitLabel = stringResource(unit.shortLabelRes)
    val weeklyVol = unit.fromKg(state.weeklyTonnageKg).roundToInt()

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.brand_name_upper),
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.workout_subtitle),
                    style = MaterialTheme.typography.labelMedium,
                    color = accentPrimaryTextColor(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (state.isPro) {
                Text(
                    text = stringResource(R.string.badge_pro),
                    style = MaterialTheme.typography.labelMedium,
                    color = CastIronGraphite,
                    modifier =
                    Modifier
                        .background(PlateGold, RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .testTag("pro_badge"),
                )
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            KpiStatTile(stringResource(R.string.workout_kpi_tonnage), "$weeklyVol $unitLabel", Modifier.weight(1f))
            KpiStatTile(stringResource(R.string.workout_kpi_sessions), "${state.sessions.size}", Modifier.weight(0.7f))
            KpiStatTile(stringResource(R.string.workout_kpi_prs), "${state.totalPrCount}", Modifier.weight(0.7f))
        }
    }
}

@Composable
private fun KpiStatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier =
        modifier
            .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(12.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = value,
            style = TabularMetricStyle,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun FirstRunOnboardingCard(onStartQuick: () -> Unit, onLoadSample: () -> Unit, onDismiss: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.testTag("onboarding_card"),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(stringResource(R.string.workout_onboarding_title), style = MaterialTheme.typography.headlineSmall)
            Text(
                text = stringResource(R.string.workout_onboarding_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onStartQuick,
                    modifier = Modifier.weight(1f).testTag("btn_onboarding_first_lift"),
                ) {
                    Text(
                        stringResource(R.string.workout_onboarding_first_lift),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                OutlinedButton(
                    onClick = onLoadSample,
                    modifier = Modifier.weight(1f).testTag("btn_onboarding_demo_log"),
                ) {
                    Text(
                        stringResource(R.string.workout_onboarding_demo_log),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.align(Alignment.End).testTag("btn_onboarding_dismiss"),
            ) {
                Text(stringResource(R.string.action_dismiss), maxLines = 1)
            }
        }
    }
}

@Composable
private fun ActiveWorkoutCard(
    draft: ActiveWorkoutDraft,
    unit: WeightUnit,
    hapticsEnabled: Boolean,
    onAction: (IronRackAction) -> Unit,
    onRequestDiscard: () -> Unit,
    onOpenExercisePicker: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val grouped = draft.sets.groupBy { it.exerciseId to it.exerciseName }

    Column(
        modifier =
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(14.dp))
            .border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(14.dp))
            .padding(14.dp)
            .testTag("active_workout_card"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ActiveWorkoutHeaderRow(title = draft.localizedTitle(), onRequestDiscard = onRequestDiscard)
        grouped.forEach { (pair, sets) ->
            ActiveExerciseGroupBlock(
                exerciseId = pair.first,
                exerciseName = localizedExerciseName(pair.first, pair.second),
                sets = sets,
                unit = unit,
                hapticsEnabled = hapticsEnabled,
                onAction = onAction,
            )
        }
        OutlinedTextField(
            value = draft.notes,
            onValueChange = { onAction(IronRackAction.UpdateWorkoutNotes(it)) },
            label = { Text(stringResource(R.string.workout_notes_label)) },
            maxLines = 2,
            modifier = Modifier.fillMaxWidth().testTag("input_workout_notes"),
        )
        ActiveWorkoutActionButtons(
            onOpenExercisePicker = onOpenExercisePicker,
            onFinish = {
                if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onAction(IronRackAction.FinishActiveWorkout)
            },
        )
    }
}

@Composable
private fun ActiveWorkoutHeaderRow(title: String, onRequestDiscard: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.workout_active_session_label),
                style = MaterialTheme.typography.labelMedium,
                color = accentPrimaryTextColor(),
            )
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        TextButton(
            onClick = onRequestDiscard,
            modifier = Modifier.testTag("btn_discard_workout"),
        ) { Text(stringResource(R.string.action_cancel), maxLines = 1) }
    }
}

@Composable
private fun ActiveWorkoutActionButtons(onOpenExercisePicker: () -> Unit, onFinish: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(
            onClick = onOpenExercisePicker,
            modifier = Modifier.weight(1f).height(48.dp).testTag("btn_add_exercise_to_workout"),
        ) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text(stringResource(R.string.workout_add_lift), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Button(
            onClick = onFinish,
            modifier = Modifier.weight(1f).height(48.dp).testTag("btn_finish_workout"),
        ) {
            Text(stringResource(R.string.workout_finish), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun ActiveExerciseGroupBlock(
    exerciseId: String,
    exerciseName: String,
    sets: List<WorkoutSet>,
    unit: WeightUnit,
    hapticsEnabled: Boolean,
    onAction: (IronRackAction) -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    Column(
        modifier =
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(10.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = exerciseName,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            TextButton(
                onClick = { onAction(IronRackAction.AddSetToExercise(exerciseId, exerciseName)) },
                modifier = Modifier.testTag("btn_add_set_$exerciseId"),
            ) { Text(stringResource(R.string.workout_add_set), maxLines = 1) }
        }
        sets.forEach { set ->
            WorkoutSetRow(
                set = set,
                unit = unit,
                canRemove = sets.size > 1,
                onUpdate = { w, r, rpe ->
                    onAction(IronRackAction.UpdateSet(set.id, w, r, rpe, set.setType, set.supersetGroup))
                },
                onToggleComplete = {
                    if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onAction(IronRackAction.ToggleSetCompleted(set.id))
                },
                onRemove = { onAction(IronRackAction.RemoveSet(set.id)) },
            )
        }
    }
}

@Composable
private fun WorkoutSetRow(
    set: WorkoutSet,
    unit: WeightUnit,
    canRemove: Boolean,
    onUpdate: (Double, Int, Double?) -> Unit,
    onToggleComplete: () -> Unit,
    onRemove: () -> Unit,
) {
    val initialWeight =
        remember(set.id, unit) {
            val v = unit.fromKg(set.weightKg)
            if (v % 1.0 == 0.0) v.toInt().toString() else String.format(Locale.US, "%.1f", v)
        }
    var weightText by remember(set.id, unit) { mutableStateOf(initialWeight) }
    var repsText by remember(set.id) { mutableStateOf(set.reps.toString()) }
    val est1Rm = OneRepMaxEngine.estimate(unit.fromKg(set.weightKg), set.reps)

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = stringResource(R.string.workout_set_number, set.setNumber),
            style = TabularSmallStyle,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(24.dp),
        )
        OutlinedTextField(
            value = weightText,
            onValueChange = { raw ->
                weightText = raw
                val parsed = if (raw.isBlank()) 0.0 else parseLocaleDecimal(raw)
                if (parsed != null) onUpdate(parsed, repsText.toIntOrNull() ?: set.reps, set.rpe)
            },
            label = { Text(stringResource(unit.shortLabelRes), maxLines = 1) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.weight(1f).testTag("input_weight_${set.exerciseId}_${set.setNumber}"),
        )
        OutlinedTextField(
            value = repsText,
            onValueChange = { raw ->
                repsText = raw
                val parsed = if (raw.isBlank()) 0 else raw.toIntOrNull()
                if (parsed != null) {
                    val w = parseLocaleDecimal(weightText) ?: unit.fromKg(set.weightKg)
                    onUpdate(w, parsed, set.rpe)
                }
            },
            label = { Text(stringResource(R.string.workout_reps_label), maxLines = 1) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(0.8f).testTag("input_reps_${set.exerciseId}_${set.setNumber}"),
        )
        SetCompleteColumn(set = set, est1Rm = est1Rm, onToggleComplete = onToggleComplete)
        if (canRemove) {
            IconButton(
                onClick = onRemove,
                modifier = Modifier.size(48.dp).testTag("btn_remove_set_${set.setNumber}"),
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = stringResource(R.string.workout_remove_set_cd, set.setNumber),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun SetCompleteColumn(set: WorkoutSet, est1Rm: Double, onToggleComplete: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        FilledTonalIconButton(
            onClick = onToggleComplete,
            modifier = Modifier.size(48.dp).testTag("btn_complete_set_${set.setNumber}"),
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = stringResource(R.string.workout_complete_set_cd, set.setNumber),
                tint = if (set.completed) PlateEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (est1Rm > 0.0) {
            Text(
                text = "${est1Rm.roundToInt()}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun RoutineTemplateCard(routine: RoutineTemplate, onStart: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp)),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = routine.localizedGroup().uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = accentSecondaryTextColor(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = routine.localizedName(),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val summary =
                    stringResource(
                        R.string.workout_routine_summary,
                        routine.exerciseIds.size,
                        routine.defaultSets,
                        routine.defaultReps,
                        routine.restSeconds,
                    )
                Text(
                    text = summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(8.dp))
            FilledTonalButton(
                onClick = onStart,
                modifier = Modifier.height(48.dp).testTag("btn_start_routine_${routine.id}"),
            ) { Text(stringResource(R.string.action_start), maxLines = 1) }
        }
    }
}

@Composable
private fun CompletedSessionCard(session: WorkoutSession, unit: WeightUnit, onDelete: () -> Unit) {
    val tonnage = unit.fromKg(session.totalTonnageKg).roundToInt()
    val unitLabel = stringResource(unit.shortLabelRes)
    val sessionTitle = session.localizedTitle()
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp)),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = sessionTitle,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text =
                    stringResource(
                        R.string.workout_session_summary,
                        session.workingSetCount,
                        tonnage,
                        unitLabel,
                        session.prCount,
                    ),
                    style = TabularSmallStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(48.dp).testTag("btn_delete_session_${session.id}"),
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = stringResource(R.string.workout_delete_session_cd, sessionTitle),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun ExercisePickerDialog(exercises: List<Exercise>, onSelect: (Exercise) -> Unit, onDismiss: () -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    val localizedEntries = exercises.map { ex ->
        Triple(ex, ex.localizedName(), stringResource(ex.primaryMuscle.displayNameRes))
    }
    val filtered =
        remember(localizedEntries, query) {
            if (query.isBlank()) {
                localizedEntries.take(25)
            } else {
                localizedEntries
                    .filter { (ex, locName, locMuscle) ->
                        locName.contains(query, ignoreCase = true) ||
                            ex.name.contains(query, ignoreCase = true) ||
                            locMuscle.contains(query, ignoreCase = true) ||
                            ex.primaryMuscle.displayName.contains(query, ignoreCase = true)
                    }.take(25)
            }
        }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text(stringResource(R.string.workout_add_exercise_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text(stringResource(R.string.workout_search_exercises_hint)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_picker_search"),
                )
                LazyColumn(modifier = Modifier.height(260.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    items(filtered, key = { it.first.id }) { (ex, locName, locMuscle) ->
                        val equipName = stringResource(ex.equipment.displayNameRes)
                        TextButton(
                            onClick = { onSelect(ex) },
                            modifier = Modifier.fillMaxWidth().testTag("picker_item_${ex.id}"),
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(locName, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    "$locMuscle · $equipName",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.testTag("btn_picker_close")) {
                Text(stringResource(R.string.action_close))
            }
        },
    )
}
