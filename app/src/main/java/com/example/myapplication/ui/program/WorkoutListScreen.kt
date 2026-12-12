package com.example.myapplication.ui.program

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.myapplication.domain.history.CompletedSessionSummary
import com.example.myapplication.domain.program.Program
import com.example.myapplication.domain.program.WorkoutSummary
import com.example.myapplication.domain.workout.OpenSessionInfo
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun WorkoutListScreen(
    uiState: WorkoutListUiState,
    openSession: OpenSessionInfo?,
    message: String?,
    onMessageShown: () -> Unit,
    onStartWorkout: () -> Unit,
    onContinueSession: () -> Unit,
    onDeleteOpenSession: () -> Unit,
    onSelectProgram: (Long) -> Unit,
    onCreateProgram: (String) -> Unit,
    onRenameProgram: (Long, String) -> Unit,
    onDeleteProgram: (Long) -> Unit,
    onCreateWorkout: (String) -> Unit,
    onWorkoutClick: (Long) -> Unit,
    onHistorySessionClick: (Long) -> Unit,
    onRenameWorkout: (Long, String) -> Unit,
    onDeleteWorkout: (Long) -> Unit,
    onMoveWorkout: (Long, Int) -> Unit,
    onSetCurrentWorkout: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var showCreateProgram by remember { mutableStateOf(false) }
    var programMenu by remember { mutableStateOf<Program?>(null) }
    var renamingProgram by remember { mutableStateOf<Program?>(null) }
    var deletingProgram by remember { mutableStateOf<Program?>(null) }
    var showCreateWorkout by remember { mutableStateOf(false) }
    var workoutMenu by remember { mutableStateOf<WorkoutSummary?>(null) }
    var renamingWorkout by remember { mutableStateOf<WorkoutSummary?>(null) }
    var deletingWorkout by remember { mutableStateOf<WorkoutSummary?>(null) }

    LaunchedEffect(message) {
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            onMessageShown()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text("Тренировки") }) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (uiState.selectedProgram != null) {
                ExtendedFloatingActionButton(onClick = { showCreateWorkout = true }) {
                    Text("Добавить тренировку")
                }
            }
        },
    ) { innerPadding ->
        if (uiState.programs.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "Пока нет ни одной программы. Создайте первую.",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                )
                Button(
                    onClick = { showCreateProgram = true },
                    modifier = Modifier.padding(top = 16.dp),
                ) {
                    Text("Создать программу")
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            uiState.programs.forEach { program ->
                                Box(
                                    modifier = Modifier.combinedClickable(
                                        onClick = { onSelectProgram(program.id) },
                                        onLongClick = { programMenu = program },
                                    ),
                                ) {
                                    FilterChip(
                                        selected = program.id == uiState.selectedProgramId,
                                        onClick = { onSelectProgram(program.id) },
                                        label = { Text(program.name) },
                                    )
                                }
                            }
                        }
                    }
                    TextButton(onClick = { showCreateProgram = true }) { Text("+") }
                }

                uiState.selectedProgram?.let { program ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = program.name,
                            style = MaterialTheme.typography.titleMedium,
                        )
                        TextButton(onClick = { programMenu = program }) { Text("⋯") }
                    }
                }

                if (openSession != null) {
                    Button(
                        onClick = onContinueSession,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Продолжить «${openSession.workoutName}»")
                    }
                } else if (uiState.workouts.any { it.isCurrent }) {
                    Button(
                        onClick = onStartWorkout,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Начать тренировку")
                    }
                }

                if (uiState.workouts.isEmpty()) {
                    Text(
                        text = "В программе пока нет тренировок. Добавьте первую.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                } else {
                    uiState.workouts.forEachIndexed { index, workout ->
                        WorkoutRow(
                            workout = workout,
                            canMoveUp = index > 0,
                            canMoveDown = index < uiState.workouts.lastIndex,
                            onClick = { onWorkoutClick(workout.id) },
                            onMenu = { workoutMenu = workout },
                            onMove = { offset -> onMoveWorkout(workout.id, offset) },
                            onSetCurrent = { onSetCurrentWorkout(workout.id) },
                        )
                        HorizontalDivider()
                    }
                }

                Text(
                    text = "Завершённые тренировки",
                    style = MaterialTheme.typography.titleMedium,
                )
                if (uiState.completedSessions.isEmpty()) {
                    Text(
                        text = "Завершённых тренировок пока нет.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                } else {
                    uiState.completedSessions.forEach { session ->
                        CompletedSessionRow(
                            session = session,
                            onClick = { onHistorySessionClick(session.sessionId) },
                        )
                        HorizontalDivider()
                    }
                }
            }
        }
    }

    if (showCreateProgram) {
        NameDialog(
            title = "Новая программа",
            initial = "",
            confirmLabel = "Создать",
            onDismiss = { showCreateProgram = false },
            onConfirm = { name ->
                showCreateProgram = false
                onCreateProgram(name)
            },
        )
    }

    programMenu?.let { program ->
        AlertDialog(
            onDismissRequest = { programMenu = null },
            title = { Text(program.name) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = {
                            programMenu = null
                            renamingProgram = program
                        },
                    ) { Text("Переименовать") }
                    TextButton(
                        onClick = {
                            programMenu = null
                            deletingProgram = program
                        },
                    ) { Text("Удалить") }
                }
            },
            confirmButton = {
                TextButton(onClick = { programMenu = null }) { Text("Закрыть") }
            },
        )
    }

    renamingProgram?.let { program ->
        NameDialog(
            title = "Переименовать программу",
            initial = program.name,
            confirmLabel = "Сохранить",
            onDismiss = { renamingProgram = null },
            onConfirm = { name ->
                renamingProgram = null
                onRenameProgram(program.id, name)
            },
        )
    }

    deletingProgram?.let { program ->
        AlertDialog(
            onDismissRequest = { deletingProgram = null },
            title = { Text("Удалить программу?") },
            text = {
                Text(
                    "«${program.name}» и вся её история тренировок будут удалены безвозвратно.",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        deletingProgram = null
                        onDeleteProgram(program.id)
                    },
                ) { Text("Удалить") }
            },
            dismissButton = {
                TextButton(onClick = { deletingProgram = null }) { Text("Отмена") }
            },
        )
    }

    if (showCreateWorkout) {
        NameDialog(
            title = "Новая тренировка",
            initial = "",
            confirmLabel = "Создать",
            onDismiss = { showCreateWorkout = false },
            onConfirm = { name ->
                showCreateWorkout = false
                onCreateWorkout(name)
            },
        )
    }

    workoutMenu?.let { workout ->
        AlertDialog(
            onDismissRequest = { workoutMenu = null },
            title = { Text(workout.name) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = {
                            workoutMenu = null
                            renamingWorkout = workout
                        },
                    ) { Text("Переименовать") }
                    TextButton(
                        onClick = {
                            workoutMenu = null
                            deletingWorkout = workout
                        },
                    ) { Text("Удалить тренировку") }
                }
            },
            confirmButton = {
                TextButton(onClick = { workoutMenu = null }) { Text("Закрыть") }
            },
        )
    }

    renamingWorkout?.let { workout ->
        NameDialog(
            title = "Переименовать тренировку",
            initial = workout.name,
            confirmLabel = "Сохранить",
            onDismiss = { renamingWorkout = null },
            onConfirm = { name ->
                renamingWorkout = null
                onRenameWorkout(workout.id, name)
            },
        )
    }

    deletingWorkout?.let { workout ->
        AlertDialog(
            onDismissRequest = { deletingWorkout = null },
            title = { Text("Удалить тренировку?") },
            text = {
                Text(
                    "«${workout.name}» будет удалена. Если по ней есть история, удаление будет отменено.",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        deletingWorkout = null
                        onDeleteWorkout(workout.id)
                    },
                ) { Text("Удалить") }
            },
            dismissButton = {
                TextButton(onClick = { deletingWorkout = null }) { Text("Отмена") }
            },
        )
    }

    if (openSession != null && openSession.localDate != today()) {
        AlertDialog(
            onDismissRequest = { },
            title = { Text("Незавершённая тренировка") },
            text = {
                Text(
                    "Тренировка «${openSession.workoutName}» от ${openSession.localDate} " +
                        "не завершена. Продолжить или удалить её?",
                )
            },
            confirmButton = {
                TextButton(onClick = onContinueSession) { Text("Продолжить") }
            },
            dismissButton = {
                TextButton(onClick = onDeleteOpenSession) { Text("Удалить") }
            },
        )
    }
}

private fun today(): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

@Composable
private fun CompletedSessionRow(
    session: CompletedSessionSummary,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = {}),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(session.workoutName, style = MaterialTheme.typography.titleMedium)
            Text(session.localDate, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun WorkoutRow(
    workout: WorkoutSummary,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onClick: () -> Unit,
    onMenu: () -> Unit,
    onMove: (Int) -> Unit,
    onSetCurrent: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(onClick = onClick, onLongClick = onMenu),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(workout.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "${workout.exerciseCount} ${exerciseWord(workout.exerciseCount)}" +
                        if (workout.isCurrent) " · текущая" else "",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            TextButton(onClick = onMenu) { Text("⋯") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            TextButton(onClick = { onMove(-1) }, enabled = canMoveUp) { Text("Выше") }
            TextButton(onClick = { onMove(1) }, enabled = canMoveDown) { Text("Ниже") }
            if (!workout.isCurrent) {
                TextButton(onClick = onSetCurrent) { Text("Сделать текущей") }
            }
        }
    }
}

@Composable
private fun NameDialog(
    title: String,
    initial: String,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var value by remember(initial) { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = value,
                onValueChange = { value = it },
                label = { Text("Название") },
                singleLine = true,
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(value) },
                enabled = value.isNotBlank(),
            ) { Text(confirmLabel) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        },
    )
}

private fun exerciseWord(count: Int): String = when {
    count % 10 == 1 && count % 100 != 11 -> "упражнение"
    count % 10 in 2..4 && count % 100 !in 12..14 -> "упражнения"
    else -> "упражнений"
}
