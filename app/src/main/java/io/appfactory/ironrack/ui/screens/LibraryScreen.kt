package io.appfactory.ironrack.ui.screens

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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.ironrack.domain.model.EquipmentType
import io.appfactory.ironrack.domain.model.Exercise
import io.appfactory.ironrack.domain.model.MuscleGroup
import io.appfactory.ironrack.ui.IronRackAction
import io.appfactory.ironrack.ui.IronRackUiState

@Composable
fun LibraryScreen(state: IronRackUiState, onAction: (IronRackAction) -> Unit, modifier: Modifier = Modifier) {
    var query by rememberSaveable { mutableStateOf("") }
    var selectedMuscleName by rememberSaveable { mutableStateOf<String?>(null) }
    var showAddExerciseDialog by rememberSaveable { mutableStateOf(false) }
    var showAddRoutineDialog by rememberSaveable { mutableStateOf(false) }

    val selectedMuscle = selectedMuscleName?.let { runCatching { MuscleGroup.valueOf(it) }.getOrNull() }
    val filtered =
        remember(state.exercises, query, selectedMuscle) {
            state.exercises.filter { ex ->
                val matchesMuscle = selectedMuscle == null || ex.primaryMuscle == selectedMuscle
                val matchesQuery =
                    query.isBlank() ||
                        ex.name.contains(query, ignoreCase = true) ||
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
            onConfirm = { name, desc, ids ->
                onAction(IronRackAction.AddCustomRoutine(name, desc, ids, defaultSets = 3, defaultReps = 8))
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
            text = "EXERCISE LIBRARY ($exerciseCount)",
            style = MaterialTheme.typography.headlineMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            FilledTonalButton(
                onClick = onAddExercise,
                modifier = Modifier.weight(1f).height(48.dp).testTag("btn_add_custom_exercise"),
            ) { Text("+ Custom Lift", maxLines = 1) }
            OutlinedButton(
                onClick = onAddRoutine,
                modifier = Modifier.weight(1f).height(48.dp).testTag("btn_add_custom_routine"),
            ) { Text("+ Custom Routine", maxLines = 1) }
        }
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            label = { Text("Search exercises or equipment") },
            singleLine = true,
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
                label = { Text("All", maxLines = 1) },
            )
        }
        items(MuscleGroup.entries) { muscle ->
            FilterChip(
                selected = selectedMuscle == muscle,
                onClick = { onSelect(muscle) },
                label = { Text(muscle.displayName, maxLines = 1) },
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
                    text = exercise.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val meta =
                    "${exercise.primaryMuscle.displayName} · ${exercise.equipment.displayName}" +
                        if (exercise.isCustom) " · Custom" else ""
                Text(
                    text = meta,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (exercise.cues.isNotBlank()) {
                    Text(
                        text = exercise.cues,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (hasActiveWorkout) {
                TextButton(onClick = onAddToWorkout) { Text("+ Add", maxLines = 1) }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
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
    val muscleChoices =
        listOf(
            MuscleGroup.CHEST,
            MuscleGroup.BACK,
            MuscleGroup.QUADS,
            MuscleGroup.SHOULDERS,
            MuscleGroup.BICEPS,
            MuscleGroup.CORE,
        )
    val equipChoices =
        listOf(
            EquipmentType.BARBELL,
            EquipmentType.DUMBBELL,
            EquipmentType.CABLE,
            EquipmentType.MACHINE,
            EquipmentType.BODYWEIGHT,
        )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Custom Exercise") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Exercise name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text("Primary Muscle", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    muscleChoices.forEach { m ->
                        FilterChip(selected = muscle == m, onClick = {
                            muscleName = m.name
                        }, label = { Text(m.displayName) })
                    }
                }
                Text("Equipment", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    equipChoices.forEach { e ->
                        FilterChip(selected = equip == e, onClick = {
                            equipName = e.name
                        }, label = { Text(e.displayName) })
                    }
                }
                OutlinedTextField(
                    value = cues,
                    onValueChange = { cues = it },
                    label = { Text("Form cues (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(enabled = name.isNotBlank(), onClick = { onConfirm(name, muscle, equip, cues) }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun AddCustomRoutineDialog(
    exercises: List<Exercise>,
    onConfirm: (String, String, List<String>) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var desc by rememberSaveable { mutableStateOf("") }
    val defaultIds = remember(exercises) { exercises.take(4).map { it.id } }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Custom Routine") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Routine name (e.g., Arms & Shoulders)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Focus description") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(enabled = name.isNotBlank(), onClick = { onConfirm(name, desc, defaultIds) }) { Text("Create") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
