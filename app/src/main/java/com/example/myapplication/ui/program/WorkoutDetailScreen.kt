package com.example.myapplication.ui.program

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.domain.history.ExerciseHistoryEntry
import com.example.myapplication.domain.program.WorkoutDetail
import com.example.myapplication.ui.history.ExerciseHistorySection

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutDetailScreen(
    workout: WorkoutDetail?,
    form: WorkoutDetailFormState,
    message: String?,
    onMessageShown: () -> Unit,
    onBack: () -> Unit,
    onNameChange: (String) -> Unit,
    onSaveName: () -> Unit,
    onAddExercise: () -> Unit,
    onEditExercise: (Long) -> Unit,
    onRemoveExercise: (Long) -> Unit,
    onMoveExercise: (Long, Int) -> Unit,
    onDeleteWorkout: () -> Unit,
    exerciseHistory: Map<Long, List<ExerciseHistoryEntry>> = emptyMap(),
    modifier: Modifier = Modifier,
) {
    var expandedExercises by remember { mutableStateOf(setOf<Long>()) }
    val snackbarHostState = remember { SnackbarHostState() }
    var confirmDelete by remember { mutableStateOf(false) }

    LaunchedEffect(message) {
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            onMessageShown()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Тренировка") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Назад") } },
                actions = { TextButton(onClick = onSaveName) { Text("Сохранить") } },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = form.name,
                onValueChange = onNameChange,
                label = { Text("Название") },
                singleLine = true,
                enabled = !form.isSaving,
                modifier = Modifier.fillMaxWidth(),
            )
            form.error?.let { error ->
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Упражнения", style = MaterialTheme.typography.titleMedium)
                TextButton(onClick = onAddExercise) { Text("Добавить упражнение") }
            }

            val exercises = workout?.exercises.orEmpty()
            if (exercises.isEmpty()) {
                Text(
                    text = "Добавьте упражнения из справочника или создайте новое.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            } else {
                exercises.forEachIndexed { index, item ->
                    val expanded = item.exerciseId in expandedExercises
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                expandedExercises = if (expanded) {
                                    expandedExercises - item.exerciseId
                                } else {
                                    expandedExercises + item.exerciseId
                                }
                            },
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${index + 1}. ${item.name}",
                                    style = MaterialTheme.typography.bodyLarge,
                                )
                                Text(
                                    text = item.progressionRuleName ?: "Без правила прогрессии",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                            TextButton(onClick = { onEditExercise(item.exerciseId) }) {
                                Text("⋯")
                            }
                        }
                        if (expanded) {
                            ExerciseHistorySection(
                                entries = exerciseHistory[item.exerciseId].orEmpty(),
                                showEmpty = true,
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            TextButton(
                                onClick = { onMoveExercise(item.id, -1) },
                                enabled = index > 0,
                            ) { Text("Выше") }
                            TextButton(
                                onClick = { onMoveExercise(item.id, 1) },
                                enabled = index < exercises.lastIndex,
                            ) { Text("Ниже") }
                            TextButton(onClick = { onRemoveExercise(item.id) }) {
                                Text("Убрать")
                            }
                        }
                        HorizontalDivider()
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            TextButton(onClick = { confirmDelete = true }) { Text("Удалить тренировку") }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Удалить тренировку?") },
            text = {
                Text(
                    "Тренировка будет удалена. Если по ней есть история, удаление будет отменено.",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmDelete = false
                        onDeleteWorkout()
                    },
                ) { Text("Удалить") }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("Отмена") }
            },
        )
    }
}
