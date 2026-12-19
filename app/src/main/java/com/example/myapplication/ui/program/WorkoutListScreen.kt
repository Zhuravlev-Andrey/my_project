package com.example.myapplication.ui.program

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.myapplication.R
import com.example.myapplication.domain.history.ExerciseHistoryEntry
import com.example.myapplication.domain.program.WorkoutDetail
import com.example.myapplication.domain.program.WorkoutExerciseItem
import com.example.myapplication.domain.program.WorkoutSummary
import com.example.myapplication.domain.workout.OpenSessionInfo
import com.example.myapplication.ui.components.AddFab
import com.example.myapplication.ui.components.AppTopBar
import com.example.myapplication.ui.components.ConfirmDialog
import com.example.myapplication.ui.components.DestructiveButton
import com.example.myapplication.ui.components.IconAction
import com.example.myapplication.ui.components.PrimaryButton
import com.example.myapplication.ui.components.TextAction
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WorkoutListScreen(
    uiState: WorkoutListUiState,
    openSession: OpenSessionInfo?,
    message: String?,
    onMessageShown: () -> Unit,
    onStartWorkout: () -> Unit,
    onContinueSession: () -> Unit,
    onDeleteOpenSession: () -> Unit,
    onSelectWorkout: (Long) -> Unit,
    onCreateWorkout: (String) -> Unit,
    onRenameWorkout: (Long, String) -> Unit,
    onDeleteWorkout: (Long) -> Unit,
    onMoveWorkout: (Long, Int) -> Unit,
    onSetCurrentWorkout: (Long) -> Unit,
    onAddExercise: (Long) -> Unit,
    onEditExercise: (Long, Long) -> Unit,
    onRemoveExercise: (Long) -> Unit,
    onMoveExercise: (Long, Int) -> Unit,
    exerciseHistory: Map<Long, List<ExerciseHistoryEntry>> = emptyMap(),
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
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
        topBar = { AppTopBar(title = stringResource(R.string.nav_today)) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            val selected = uiState.selectedWorkout
            when {
                uiState.workouts.isEmpty() -> ExtendedFloatingActionButton(
                    onClick = { showCreateWorkout = true },
                ) { Text("Создать тренировку") }

                selected != null -> ExtendedFloatingActionButton(
                    onClick = { onAddExercise(selected.id) },
                ) { Text("Добавить упражнение") }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            if (uiState.workouts.isEmpty()) {
                Text(
                    text = "Здесь будут ваши тренировки. Создайте первую, чтобы подобрать " +
                        "упражнения и начать занятия.",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp),
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        uiState.workouts.forEach { workout ->
                            FilterChip(
                                selected = workout.id == uiState.selectedWorkoutId,
                                onClick = { onSelectWorkout(workout.id) },
                                label = { Text(workout.name) },
                                leadingIcon = if (workout.isCurrent) {
                                    {
                                        Icon(
                                            painter = painterResource(
                                                R.drawable.ic_fiber_manual_record,
                                            ),
                                            contentDescription = stringResource(
                                                R.string.cd_current_workout,
                                            ),
                                            modifier = Modifier.size(12.dp),
                                        )
                                    }
                                } else {
                                    null
                                },
                            )
                        }
                        AddFab(
                            onClick = { showCreateWorkout = true },
                            contentDescription = stringResource(R.string.cd_create_workout),
                            modifier = Modifier.testTag("workout_create_fab"),
                        )
                    }

                    uiState.workouts
                        .firstOrNull { it.id == uiState.selectedWorkoutId }
                        ?.let { selected ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = selected.name,
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                IconAction(
                                    onClick = { workoutMenu = selected },
                                    iconRes = R.drawable.ic_more_vert,
                                    contentDescription = stringResource(R.string.cd_workout_menu),
                                )
                            }
                        }

                    if (openSession != null) {
                        PrimaryButton(
                            onClick = onContinueSession,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Продолжить «${openSession.workoutName}»")
                        }
                    } else if (uiState.selectedWorkout != null) {
                        PrimaryButton(
                            onClick = onStartWorkout,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Начать тренировку")
                        }
                    }

                    uiState.selectedWorkout?.let { detail ->
                        WorkoutExercises(
                            workout = detail,
                            onEditExercise = { exerciseId -> onEditExercise(detail.id, exerciseId) },
                            onRemoveExercise = onRemoveExercise,
                            onMoveExercise = onMoveExercise,
                        )
                    }
                }
            }
        }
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
                    TextAction(
                        onClick = {
                            workoutMenu = null
                            renamingWorkout = workout
                        },
                    ) { Text("Переименовать") }
                    TextAction(
                        onClick = {
                            workoutMenu = null
                            deletingWorkout = workout
                        },
                    ) { Text("Удалить") }
                }
            },
            confirmButton = {
                TextAction(onClick = { workoutMenu = null }) { Text("Закрыть") }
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
        ConfirmDialog(
            title = "Удалить тренировку?",
            text = "Тренировка будет удалена. История завершённых тренировок сохранится.",
            confirmLabel = stringResource(R.string.action_delete),
            onConfirm = {
                deletingWorkout = null
                onDeleteWorkout(workout.id)
            },
            onDismiss = { deletingWorkout = null },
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
                PrimaryButton(onClick = onContinueSession) { Text("Продолжить") }
            },
            dismissButton = {
                DestructiveButton(onClick = onDeleteOpenSession) { Text("Удалить") }
            },
        )
    }
}

@Composable
private fun WorkoutExercises(
    workout: WorkoutDetail,
    onEditExercise: (Long) -> Unit,
    onRemoveExercise: (Long) -> Unit,
    onMoveExercise: (Long, Int) -> Unit,
) {
    var menuExercise by remember { mutableStateOf<WorkoutExerciseItem?>(null) }
    var expandedExerciseId by remember { mutableStateOf<Long?>(null) }
    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
    Text("Упражнения", style = MaterialTheme.typography.titleMedium)
    if (workout.exercises.isEmpty()) {
        Text(
            text = "Добавьте упражнения из справочника или создайте новое.",
            style = MaterialTheme.typography.bodyMedium,
        )
    } else {
        workout.exercises.forEachIndexed { index, item ->
            key(item.id) {
                val thresholdPx = with(LocalDensity.current) { 72.dp.toPx() }
                var dragOffset by remember(item.id) { mutableStateOf(0f) }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer { translationY = dragOffset }
                        .pointerInput(item.id) {
                            detectDragGesturesAfterLongPress(
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    dragOffset += dragAmount.y
                                    if (dragOffset > thresholdPx) {
                                        onMoveExercise(item.id, 1)
                                        dragOffset -= thresholdPx
                                    } else if (dragOffset < -thresholdPx) {
                                        onMoveExercise(item.id, -1)
                                        dragOffset += thresholdPx
                                    }
                                },
                                onDragEnd = { dragOffset = 0f },
                                onDragCancel = { dragOffset = 0f },
                            )
                        }
                        .clickable {
                            expandedExerciseId = if (expandedExerciseId == item.id) {
                                null
                            } else {
                                item.id
                            }
                        },
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${index + 1}. ${item.name}",
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.weight(1f),
                            )
                            IconAction(
                                onClick = { menuExercise = item },
                                iconRes = R.drawable.ic_more_vert,
                                contentDescription = stringResource(
                                    R.string.cd_exercise_menu,
                                    item.name,
                                ),
                            )
                        }
                        if (expandedExerciseId == item.id) {
                            if (item.machineName.isNotBlank()) {
                                Text(
                                    text = "Тренажёр: ${item.machineName}",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                            item.progressionRuleName?.let { ruleName ->
                                Text(
                                    text = "Правило прогрессии: $ruleName",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    menuExercise?.let { item ->
        AlertDialog(
            onDismissRequest = { menuExercise = null },
            title = { Text(item.name) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextAction(
                        onClick = {
                            menuExercise = null
                            onEditExercise(item.exerciseId)
                        },
                    ) { Text("Редактировать") }
                    TextAction(
                        onClick = {
                            menuExercise = null
                            onRemoveExercise(item.id)
                        },
                    ) { Text("Убрать") }
                }
            },
            confirmButton = {
                TextAction(onClick = { menuExercise = null }) { Text("Закрыть") }
            },
        )
    }
}

private fun today(): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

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
            PrimaryButton(
                onClick = { onConfirm(value) },
                enabled = value.isNotBlank(),
            ) { Text(confirmLabel) }
        },
        dismissButton = {
            TextAction(onClick = onDismiss) { Text("Отмена") }
        },
    )
}
