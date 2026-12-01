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
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.ironrack.domain.engine.OneRepMaxEngine
import io.appfactory.ironrack.domain.model.Exercise
import io.appfactory.ironrack.domain.model.RoutineTemplate
import io.appfactory.ironrack.domain.model.WeightUnit
import io.appfactory.ironrack.domain.model.WorkoutSession
import io.appfactory.ironrack.domain.model.WorkoutSet
import io.appfactory.ironrack.ui.ActiveWorkoutDraft
import io.appfactory.ironrack.ui.IronRackAction
import io.appfactory.ironrack.ui.IronRackUiState
import io.appfactory.ironrack.ui.theme.PlateEmerald
import io.appfactory.ironrack.ui.theme.PlateGold
import io.appfactory.ironrack.ui.theme.TabularMetricStyle
import io.appfactory.ironrack.ui.theme.TabularSmallStyle
import kotlin.math.roundToInt

@Composable
fun WorkoutScreen(
    state: IronRackUiState,
    onAction: (IronRackAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showExercisePicker by rememberSaveable { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("workout_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            WorkoutHeaderStrip(state = state, onAction = onAction)
        }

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
                    onAction = onAction,
                    onOpenExercisePicker = { showExercisePicker = true },
                )
            }
        } else {
            item {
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
                        Text("Start Workout", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    FilledTonalButton(
                        onClick = { onAction(IronRackAction.StartRestTimer(state.preferences.defaultRestSeconds, "Quick Rest")) },
                        modifier = Modifier.height(50.dp).testTag("btn_quick_rest"),
                    ) {
                        Icon(Icons.Default.Timer, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("${state.preferences.defaultRestSeconds}s", maxLines = 1)
                    }
                }
            }

            item {
                Text(
                    text = "STARTER & CUSTOM ROUTINES",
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

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "RECENT SESSIONS (${state.sessions.size})",
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (state.sessions.isEmpty()) {
                    TextButton(
                        onClick = { onAction(IronRackAction.LoadSampleData) },
                        modifier = Modifier.testTag("btn_load_sample_data"),
                    ) {
                        Text("Load Demo Log", maxLines = 1)
                    }
                }
            }
        }

        if (state.sessions.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text("No Completed Sessions Yet", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Tap Start Workout or launch any PPL / 5×5 routine above to track sets, PRs, and weekly tonnage 100% offline.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            items(state.sessions.take(8), key = { it.id }) { session ->
                CompletedSessionCard(
                    session = session,
                    unit = state.preferences.weightUnit,
                    onDelete = { onAction(IronRackAction.DeleteSession(session.id)) },
                )
            }
        }
    }

    if (showExercisePicker) {
        ExercisePickerDialog(
            exercises = state.exercises,
            onSelect = { ex ->
                onAction(IronRackAction.AddExerciseToWorkout(ex))
                showExercisePicker = false
            },
            onDismiss = { showExercisePicker = false },
        )
    }
}

@Composable
private fun WorkoutHeaderStrip(
    state: IronRackUiState,
    onAction: (IronRackAction) -> Unit,
) {
    val unit = state.preferences.weightUnit
    val weeklyVol = unit.fromKg(state.weeklyTonnageKg).roundToInt()

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "IRONRACK",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "FORGED IRON LOGBOOK · OFFLINE",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (state.isPro) {
                Text(
                    text = "PRO",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onTertiary,
                    modifier =
                        Modifier
                            .background(PlateGold, RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("pro_badge"),
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            KpiStatTile(
                label = "7D TONNAGE",
                value = "$weeklyVol ${unit.shortLabel}",
                modifier = Modifier.weight(1f),
            )
            KpiStatTile(
                label = "SESSIONS",
                value = "${state.sessions.size}",
                modifier = Modifier.weight(0.7f),
            )
            KpiStatTile(
                label = "PRS",
                value = "${state.totalPrCount}",
                modifier = Modifier.weight(0.7f),
            )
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
private fun FirstRunOnboardingCard(
    onStartQuick: () -> Unit,
    onLoadSample: () -> Unit,
    onDismiss: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.testTag("onboarding_card"),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("Welcome to the Rack", style = MaterialTheme.typography.headlineSmall)
            Text(
                text = "Zero subscriptions, zero cloud lock-in. Log sets offline, load competition plates visually, and track progressive overload.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onStartQuick, modifier = Modifier.weight(1f)) {
                    Text("First Lift", maxLines = 1)
                }
                OutlinedButton(onClick = onLoadSample, modifier = Modifier.weight(1f)) {
                    Text("Demo Log", maxLines = 1)
                }
            }
            TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) {
                Text("Dismiss", maxLines = 1)
            }
        }
    }
}

@Composable
private fun ActiveWorkoutCard(
    draft: ActiveWorkoutDraft,
    unit: WeightUnit,
    onAction: (IronRackAction) -> Unit,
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
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("ACTIVE SESSION", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Text(
                    text = draft.title,
                    style = MaterialTheme.typography.headlineSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            TextButton(onClick = { onAction(IronRackAction.DiscardActiveWorkout) }) {
                Text("Cancel", maxLines = 1)
            }
        }

        grouped.forEach { (pair, sets) ->
            val (exId, exName) = pair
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
                        text = exName,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(
                        onClick = { onAction(IronRackAction.AddSetToExercise(exId, exName)) },
                        modifier = Modifier.testTag("btn_add_set_$exId"),
                    ) {
                        Text("+ Set", maxLines = 1)
                    }
                }

                sets.forEach { set ->
                    WorkoutSetRow(
                        set = set,
                        unit = unit,
                        onUpdate = { w, r, rpe ->
                            onAction(
                                IronRackAction.UpdateSet(
                                    setId = set.id,
                                    weightInUnit = w,
                                    reps = r,
                                    rpe = rpe,
                                    setType = set.setType,
                                    supersetGroup = set.supersetGroup,
                                ),
                            )
                        },
                        onToggleComplete = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onAction(IronRackAction.ToggleSetCompleted(set.id))
                        },
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = onOpenExercisePicker,
                modifier = Modifier.weight(1f).height(48.dp).testTag("btn_add_exercise_to_workout"),
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Add Lift", maxLines = 1)
            }
            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onAction(IronRackAction.FinishActiveWorkout)
                },
                modifier = Modifier.weight(1f).height(48.dp).testTag("btn_finish_workout"),
            ) {
                Text("Finish Workout", maxLines = 1)
            }
        }
    }
}

@Composable
private fun WorkoutSetRow(
    set: WorkoutSet,
    unit: WeightUnit,
    onUpdate: (Double, Int, Double?) -> Unit,
    onToggleComplete: () -> Unit,
) {
    val initialWeight = remember(set.id, unit) {
        val v = unit.fromKg(set.weightKg)
        if (v % 1.0 == 0.0) v.toInt().toString() else "%.1f".format(v)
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
            text = "#${set.setNumber}",
            style = TabularSmallStyle,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(24.dp),
        )
        OutlinedTextField(
            value = weightText,
            onValueChange = { raw ->
                weightText = raw
                raw.toDoubleOrNull()?.let { parsed -> onUpdate(parsed, repsText.toIntOrNull() ?: set.reps, set.rpe) }
            },
            label = { Text(unit.shortLabel, maxLines = 1) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.weight(1f),
        )
        OutlinedTextField(
            value = repsText,
            onValueChange = { raw ->
                repsText = raw
                raw.toIntOrNull()?.let { parsed ->
                    onUpdate(weightText.toDoubleOrNull() ?: unit.fromKg(set.weightKg), parsed, set.rpe)
                }
            },
            label = { Text("Reps", maxLines = 1) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(0.8f),
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            FilledTonalIconButton(
                onClick = onToggleComplete,
                modifier = Modifier.size(48.dp).testTag("btn_complete_set_${set.setNumber}"),
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Complete set ${set.setNumber}",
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
}

@Composable
private fun RoutineTemplateCard(
    routine: RoutineTemplate,
    onStart: () -> Unit,
) {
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
                    text = routine.programGroup.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = routine.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${routine.exerciseIds.size} lifts · ${routine.defaultSets}×${routine.defaultReps} · ${routine.restSeconds}s rest",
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
            ) {
                Text("Start", maxLines = 1)
            }
        }
    }
}

@Composable
private fun CompletedSessionCard(
    session: WorkoutSession,
    unit: WeightUnit,
    onDelete: () -> Unit,
) {
    val tonnage = unit.fromKg(session.totalTonnageKg).roundToInt()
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
                    text = session.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${session.workingSetCount} sets · $tonnage ${unit.shortLabel} · ${session.prCount} PRs",
                    style = TabularSmallStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(48.dp)) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete session ${session.title}",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ExercisePickerDialog(
    exercises: List<Exercise>,
    onSelect: (Exercise) -> Unit,
    onDismiss: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val filtered =
        remember(exercises, query) {
            if (query.isBlank()) {
                exercises.take(25)
            } else {
                exercises.filter {
                    it.name.contains(query, ignoreCase = true) ||
                        it.primaryMuscle.displayName.contains(query, ignoreCase = true)
                }.take(25)
            }
        }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Exercise") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Search 120+ exercises") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                LazyColumn(modifier = Modifier.height(260.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    items(filtered, key = { it.id }) { ex ->
                        TextButton(
                            onClick = { onSelect(ex) },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(ex.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    "${ex.primaryMuscle.displayName} · ${ex.equipment.displayName}",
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
            TextButton(onClick = onDismiss) { Text("Close") }
        },
    )
}
