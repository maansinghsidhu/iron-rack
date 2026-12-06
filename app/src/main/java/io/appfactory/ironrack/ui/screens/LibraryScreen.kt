package io.appfactory.ironrack.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.ironrack.R
import io.appfactory.ironrack.domain.catalog.nameRes
import io.appfactory.ironrack.domain.model.EquipmentType
import io.appfactory.ironrack.domain.model.Exercise
import io.appfactory.ironrack.domain.model.MuscleGroup
import io.appfactory.ironrack.ui.IronRackAction
import io.appfactory.ironrack.ui.IronRackUiState
import io.appfactory.ironrack.ui.localizedCues
import io.appfactory.ironrack.ui.localizedName
import io.appfactory.ironrack.ui.theme.accentSecondaryTextColor

@Composable
fun LibraryScreen(state: IronRackUiState, onAction: (IronRackAction) -> Unit, modifier: Modifier = Modifier) {
    var query by rememberSaveable { mutableStateOf("") }
    var selectedMuscleName by rememberSaveable { mutableStateOf<String?>(null) }
    var showAddExerciseDialog by rememberSaveable { mutableStateOf(false) }
    var showAddRoutineDialog by rememberSaveable { mutableStateOf(false) }

    val context = LocalContext.current
    val selectedMuscle = selectedMuscleName?.let { runCatching { MuscleGroup.valueOf(it) }.getOrNull() }
    val filtered =
        remember(state.exercises, query, selectedMuscle, context) {
            state.exercises.filter { ex ->
                val matchesMuscle = selectedMuscle == null || ex.primaryMuscle == selectedMuscle
                val locName = ex.nameRes?.let { context.getString(it) } ?: ex.name
                val locEquip = context.getString(ex.equipment.displayNameRes)
                val matchesQuery =
                    query.isBlank() ||
                        locName.contains(query, ignoreCase = true) ||
                        ex.name.contains(query, ignoreCase = true) ||
                        locEquip.contains(query, ignoreCase = true) ||
                        ex.equipment.displayName.contains(query, ignoreCase = true)
                matchesMuscle && matchesQuery
            }
        }

    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("library_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            LibrarySearchHeader(
                exerciseCount = state.exercises.size,
                query = query,
                onQueryChange = { query = it },
                onAddExercise = { showAddExerciseDialog = true },
                onAddRoutine = { showAddRoutineDialog = true },
            )
        }
        item {
            MuscleFilterStrip(
                selectedMuscle = selectedMuscle,
                onSelect = { selectedMuscleName = it?.name },
            )
        }
        items(filtered, key = { it.id }) { exercise ->
            ExerciseLibraryCard(
                exercise = exercise,
                hasActiveWorkout = state.activeWorkout != null,
                onAddToWorkout = { onAction(IronRackAction.AddExerciseToWorkout(exercise)) },
            )
        }
    }

    if (showAddExerciseDialog) {
        AddCustomExerciseDialog(
            onConfirm = { name, muscle, equip, cues ->
                onAction(IronRackAction.AddCustomExercise(name, muscle, equip, cues))
                showAddExerciseDialog = false
            },
            onDismiss = { showAddExerciseDialog = false },
        )
    }

    if (showAddRoutineDialog) {
        AddCustomRoutineDialog(
            exercises = state.exercises,
            onConfirm = { name, desc, ids, sets, reps ->
                onAction(IronRackAction.AddCustomRoutine(name, desc, ids, defaultSets = sets, defaultReps = reps))
                showAddRoutineDialog = false
            },
            onDismiss = { showAddRoutineDialog = false },
        )
    }
}

@Composable
private fun LibrarySearchHeader(
    exerciseCount: Int,
    query: String,
    onQueryChange: (String) -> Unit,
    onAddExercise: () -> Unit,
    onAddRoutine: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.library_title, exerciseCount),
            style = MaterialTheme.typography.headlineMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            FilledTonalButton(
                onClick = onAddExercise,
                modifier = Modifier.weight(1f).height(48.dp).testTag("btn_add_custom_exercise"),
            ) {
                Text(
                    stringResource(R.string.library_add_custom_lift),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            OutlinedButton(
                onClick = onAddRoutine,
                modifier = Modifier.weight(1f).height(48.dp).testTag("btn_add_custom_routine"),
            ) {
                Text(
                    stringResource(R.string.library_add_custom_routine),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            label = { Text(stringResource(R.string.library_search_label)) },
            singleLine = true,
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(
                        onClick = { onQueryChange("") },
                        modifier = Modifier.testTag("btn_clear_library_search"),
                    ) {
                        Icon(Icons.Default.Clear, contentDescription = stringResource(R.string.action_close))
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().testTag("input_library_search"),
        )
    }
}

@Composable
private fun MuscleFilterStrip(selectedMuscle: MuscleGroup?, onSelect: (MuscleGroup?) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        item {
            FilterChip(
                selected = selectedMuscle == null,
                onClick = { onSelect(null) },
                label = { Text(stringResource(R.string.library_filter_all), maxLines = 1) },
                modifier = Modifier.testTag("chip_muscle_all"),
            )
        }
        items(MuscleGroup.entries) { muscle ->
            FilterChip(
                selected = selectedMuscle == muscle,
                onClick = { onSelect(muscle) },
                label = { Text(stringResource(muscle.displayNameRes), maxLines = 1) },
                modifier = Modifier.testTag("chip_muscle_${muscle.name.lowercase()}"),
            )
        }
    }
}

@Composable
private fun ExerciseLibraryCard(exercise: Exercise, hasActiveWorkout: Boolean, onAddToWorkout: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp)),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = exercise.localizedName(),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val customSuffix =
                    if (exercise.isCustom) " · ${stringResource(R.string.library_custom_badge)}" else ""
                val meta =
                    "${stringResource(exercise.primaryMuscle.displayNameRes)} · " +
                        "${stringResource(exercise.equipment.displayNameRes)}$customSuffix"
                Text(
                    text = meta,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val cuesText = exercise.localizedCues()
                if (cuesText.isNotBlank()) {
                    Text(
                        text = cuesText,
                        style = MaterialTheme.typography.bodySmall,
                        color = accentSecondaryTextColor(),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (hasActiveWorkout) {
                TextButton(
                    onClick = onAddToWorkout,
                    modifier = Modifier.testTag("btn_library_add_${exercise.id}"),
                ) {
                    Text(stringResource(R.string.action_add_short), maxLines = 1)
                }
            }
        }
    }
}

private val customMuscleChoices =
    listOf(
        MuscleGroup.CHEST,
        MuscleGroup.BACK,
        MuscleGroup.QUADS,
        MuscleGroup.SHOULDERS,
        MuscleGroup.BICEPS,
        MuscleGroup.CORE,
    )

private val customEquipChoices =
    listOf(
        EquipmentType.BARBELL,
        EquipmentType.DUMBBELL,
        EquipmentType.CABLE,
        EquipmentType.MACHINE,
        EquipmentType.BODYWEIGHT,
    )

@OptIn(ExperimentalLayoutApi::class, ExperimentalComposeUiApi::class)
@Composable
private fun AddCustomExerciseDialog(
    onConfirm: (String, MuscleGroup, EquipmentType, String) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var muscleName by rememberSaveable { mutableStateOf(MuscleGroup.CHEST.name) }
    var equipName by rememberSaveable { mutableStateOf(EquipmentType.BARBELL.name) }
    var cues by rememberSaveable { mutableStateOf("") }
    val muscle = MuscleGroup.valueOf(muscleName)
    val equip = EquipmentType.valueOf(equipName)

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text(stringResource(R.string.library_dialog_exercise_title)) },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 380.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.library_dialog_exercise_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_custom_exercise_name"),
                )
                Text(
                    stringResource(R.string.library_dialog_primary_muscle),
                    style = MaterialTheme.typography.labelLarge,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    customMuscleChoices.forEach { m ->
                        FilterChip(
                            selected = muscle == m,
                            onClick = { muscleName = m.name },
                            label = { Text(stringResource(m.displayNameRes)) },
                            modifier = Modifier.testTag("chip_custom_muscle_${m.name.lowercase()}"),
                        )
                    }
                }
                Text(stringResource(R.string.library_dialog_equipment), style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    customEquipChoices.forEach { e ->
                        FilterChip(
                            selected = equip == e,
                            onClick = { equipName = e.name },
                            label = { Text(stringResource(e.displayNameRes)) },
                            modifier = Modifier.testTag("chip_custom_equip_${e.name.lowercase()}"),
                        )
                    }
                }
                OutlinedTextField(
                    value = cues,
                    onValueChange = { cues = it },
                    label = { Text(stringResource(R.string.library_dialog_cues)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_custom_exercise_cues"),
                )
            }
        },
        confirmButton = {
            Button(
                enabled = name.isNotBlank(),
                onClick = { onConfirm(name, muscle, equip, cues) },
                modifier = Modifier.testTag("btn_save_custom_exercise"),
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.testTag("btn_cancel_custom_exercise")) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun AddCustomRoutineDialog(
    exercises: List<Exercise>,
    onConfirm: (String, String, List<String>, Int, Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    var name by rememberSaveable { mutableStateOf("") }
    var desc by rememberSaveable { mutableStateOf("") }
    var filterQuery by rememberSaveable { mutableStateOf("") }
    var setsCount by rememberSaveable { mutableIntStateOf(3) }
    var repsCount by rememberSaveable { mutableIntStateOf(8) }
    var selectedIds by rememberSaveable { mutableStateOf(exercises.take(3).map { it.id }) }
    val visibleExercises =
        remember(exercises, filterQuery, context) {
            if (filterQuery.isBlank()) {
                exercises.take(25)
            } else {
                exercises.filter { ex ->
                    val locName = ex.nameRes?.let { context.getString(it) } ?: ex.name
                    locName.contains(filterQuery, ignoreCase = true) || ex.name.contains(filterQuery, ignoreCase = true)
                }.take(25)
            }
        }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text(stringResource(R.string.library_dialog_routine_title)) },
        text = {
            CustomRoutineDialogContent(
                name = name,
                desc = desc,
                filterQuery = filterQuery,
                setsCount = setsCount,
                repsCount = repsCount,
                selectedIds = selectedIds,
                visibleExercises = visibleExercises,
                onNameChange = { name = it },
                onDescChange = { desc = it },
                onQueryChange = { filterQuery = it },
                onCycleSets = { setsCount = if (setsCount >= 6) 2 else setsCount + 1 },
                onCycleReps = { repsCount = if (repsCount >= 15) 5 else repsCount + 1 },
                onToggleExercise = { id ->
                    selectedIds = if (id in selectedIds) selectedIds - id else selectedIds + id
                },
            )
        },
        confirmButton = {
            Button(
                enabled = name.isNotBlank() && selectedIds.isNotEmpty(),
                onClick = { onConfirm(name, desc, selectedIds, setsCount, repsCount) },
                modifier = Modifier.testTag("btn_save_custom_routine"),
            ) { Text(stringResource(R.string.action_create)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.testTag("btn_cancel_custom_routine")) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}

@Composable
private fun CustomRoutineDialogContent(
    name: String,
    desc: String,
    filterQuery: String,
    setsCount: Int,
    repsCount: Int,
    selectedIds: List<String>,
    visibleExercises: List<Exercise>,
    onNameChange: (String) -> Unit,
    onDescChange: (String) -> Unit,
    onQueryChange: (String) -> Unit,
    onCycleSets: () -> Unit,
    onCycleReps: () -> Unit,
    onToggleExercise: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            label = { Text(stringResource(R.string.library_dialog_routine_name)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("input_custom_routine_name"),
        )
        OutlinedTextField(
            value = desc,
            onValueChange = onDescChange,
            label = { Text(stringResource(R.string.library_dialog_routine_desc)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("input_custom_routine_desc"),
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = false,
                onClick = onCycleSets,
                label = { Text(stringResource(R.string.library_dialog_sets, setsCount), maxLines = 1) },
                modifier = Modifier.weight(1f).testTag("chip_routine_sets"),
            )
            FilterChip(
                selected = false,
                onClick = onCycleReps,
                label = { Text(stringResource(R.string.library_dialog_reps, repsCount), maxLines = 1) },
                modifier = Modifier.weight(1f).testTag("chip_routine_reps"),
            )
        }
        OutlinedTextField(
            value = filterQuery,
            onValueChange = onQueryChange,
            label = { Text(stringResource(R.string.library_dialog_select_lifts, selectedIds.size)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("input_custom_routine_filter"),
        )
        LazyColumn(
            modifier = Modifier.fillMaxWidth().heightIn(max = 170.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            items(visibleExercises, key = { it.id }) { ex ->
                val isChecked = ex.id in selectedIds
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { onToggleExercise(ex.id) },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(checked = isChecked, onCheckedChange = { onToggleExercise(ex.id) })
                    Text(
                        text = ex.localizedName(),
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}
