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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import com.example.myapplication.ui.components.AppOutlinedTextField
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.myapplication.R
import com.example.myapplication.domain.history.ExerciseHistoryEntry
import com.example.myapplication.domain.program.WorkoutDetail
import com.example.myapplication.domain.program.WorkoutExerciseItem
import com.example.myapplication.domain.program.WorkoutSummary
import com.example.myapplication.domain.workout.OpenSessionInfo
import com.example.myapplication.ui.components.AddFab
import com.example.myapplication.ui.components.AppTopBar
import com.example.myapplication.ui.components.ConfirmDialog
import com.example.myapplication.ui.components.IconAction
import com.example.myapplication.ui.components.ImeAwareFieldGroup
import com.example.myapplication.ui.components.PrimaryButton
import com.example.myapplication.ui.components.StartButton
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
    var dismissedOpenSessionId by rememberSaveable { mutableStateOf(0L) }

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
        bottomBar = {
            val selectedId = uiState.selectedWorkoutId
            val hasSelected = uiState.workouts.any { it.id == selectedId }
            when {
                uiState.workouts.isEmpty() -> PrimaryButton(
                    onClick = { showCreateWorkout = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                ) { Text(stringResource(R.string.workout_create)) }

                hasSelected -> {
                    val openSessionForSelected =
                        openSession?.takeIf { it.workoutId == selectedId }
                    StartButton(
                        onClick = if (openSessionForSelected != null) {
                            onContinueSession
                        } else {
                            onStartWorkout
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .testTag("workout_start_button"),
                    ) {
                        Text(
                            if (openSessionForSelected != null) {
                                stringResource(
                                    R.string.workout_continue_named,
                                    openSessionForSelected.workoutName,
                                )
                            } else {
                                stringResource(R.string.workout_start)
                            },
                        )
                    }
                }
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
                    text = stringResource(R.string.empty_workouts),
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
                        uiState.workouts.forEachIndexed { index, workout ->
                            key(workout.id) {
                                val selected = workout.id == uiState.selectedWorkoutId
                                val thresholdPx = with(LocalDensity.current) { 72.dp.toPx() }
                                var dragOffset by remember(workout.id) { mutableStateOf(0f) }
                                val moveLeftLabel = stringResource(
                                    R.string.cd_move_workout_left,
                                    workout.name,
                                )
                                val moveRightLabel = stringResource(
                                    R.string.cd_move_workout_right,
                                    workout.name,
                                )
                                FilterChip(
                                    selected = selected,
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
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                    } else {
                                        null
                                    },
                                    trailingIcon = if (selected) {
                                        {
                                            Icon(
                                                painter = painterResource(
                                                    R.drawable.ic_drag_indicator,
                                                ),
                                                contentDescription = null,
                                                modifier = Modifier
                                                    .size(18.dp)
                                                    .testTag("workout_drag_handle"),
                                            )
                                        }
                                    } else {
                                        null
                                    },
                                    modifier = Modifier
                                        .graphicsLayer { translationX = dragOffset }
                                        .semantics {
                                            customActions = buildList {
                                                if (index > 0) {
                                                    add(
                                                        CustomAccessibilityAction(moveLeftLabel) {
                                                            onMoveWorkout(workout.id, -1)
                                                            true
                                                        },
                                                    )
                                                }
                                                if (index < uiState.workouts.lastIndex) {
                                                    add(
                                                        CustomAccessibilityAction(moveRightLabel) {
                                                            onMoveWorkout(workout.id, 1)
                                                            true
                                                        },
                                                    )
                                                }
                                            }
                                        }
                                        .pointerInput(workout.id) {
                                            detectDragGesturesAfterLongPress(
                                                onDrag = { change, dragAmount ->
                                                    change.consume()
                                                    dragOffset += dragAmount.x
                                                    if (dragOffset > thresholdPx) {
                                                        onMoveWorkout(workout.id, 1)
                                                        dragOffset -= thresholdPx
                                                    } else if (dragOffset < -thresholdPx) {
                                                        onMoveWorkout(workout.id, -1)
                                                        dragOffset += thresholdPx
                                                    }
                                                },
                                                onDragEnd = { dragOffset = 0f },
                                                onDragCancel = { dragOffset = 0f },
                                            )
                                        },
                                )
                            }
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
                                Box {
                                    IconAction(
                                        onClick = { workoutMenu = selected },
                                        iconRes = R.drawable.ic_more_vert,
                                        contentDescription = stringResource(R.string.cd_workout_menu),
                                    )
                                    DropdownMenu(
                                        expanded = workoutMenu?.id == selected.id,
                                        onDismissRequest = { workoutMenu = null },
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text(stringResource(R.string.action_rename)) },
                                            onClick = {
                                                workoutMenu = null
                                                renamingWorkout = selected
                                            },
                                        )
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = stringResource(R.string.action_delete),
                                                    color = MaterialTheme.colorScheme.error,
                                                )
                                            },
                                            onClick = {
                                                workoutMenu = null
                                                deletingWorkout = selected
                                            },
                                        )
                                    }
                                }
                            }
                        }

                    uiState.selectedWorkout?.let { detail ->
                        PrimaryButton(
                            onClick = { onAddExercise(detail.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("workout_add_exercise_button"),
                        ) {
                            Text(stringResource(R.string.workout_add_exercise))
                        }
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
            title = stringResource(R.string.title_new_workout),
            initial = "",
            confirmLabel = stringResource(R.string.action_create),
            onDismiss = { showCreateWorkout = false },
            onConfirm = { name ->
                showCreateWorkout = false
                onCreateWorkout(name)
            },
        )
    }

    renamingWorkout?.let { workout ->
        NameDialog(
            title = stringResource(R.string.title_rename_workout),
            initial = workout.name,
            confirmLabel = stringResource(R.string.action_save),
            onDismiss = { renamingWorkout = null },
            onConfirm = { name ->
                renamingWorkout = null
                onRenameWorkout(workout.id, name)
            },
        )
    }

    deletingWorkout?.let { workout ->
        ConfirmDialog(
            title = stringResource(R.string.workout_delete_title),
            text = stringResource(R.string.workout_delete_text),
            confirmLabel = stringResource(R.string.action_delete),
            onConfirm = {
                deletingWorkout = null
                onDeleteWorkout(workout.id)
            },
            onDismiss = { deletingWorkout = null },
        )
    }

    if (openSession != null &&
        openSession.localDate != today() &&
        openSession.id != dismissedOpenSessionId
    ) {
        AlertDialog(
            onDismissRequest = { dismissedOpenSessionId = openSession.id },
            title = { Text(stringResource(R.string.title_unfinished_workout)) },
            text = {
                Text(
                    stringResource(
                        R.string.workout_unfinished_text,
                        openSession.workoutName,
                        openSession.localDate,
                    ),
                )
            },
            confirmButton = {
                val closeReminder = { dismissedOpenSessionId = openSession.id }
                val buttons: @Composable () -> Unit = {
                    TextAction(onClick = closeReminder) {
                        Text(stringResource(R.string.action_later))
                    }
                    TextAction(
                        onClick = {
                            closeReminder()
                            onDeleteOpenSession()
                        },
                        destructive = true,
                    ) { Text(stringResource(R.string.action_delete)) }
                    PrimaryButton(onClick = onContinueSession) {
                        Text(stringResource(R.string.action_continue))
                    }
                }
                if (LocalDensity.current.fontScale >= 1.5f) {
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) { buttons() }
                } else {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) { buttons() }
                }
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
    Text(stringResource(R.string.nav_exercises), style = MaterialTheme.typography.titleMedium)
    if (workout.exercises.isEmpty()) {
        Text(
            text = stringResource(R.string.empty_workout_exercises),
            style = MaterialTheme.typography.bodyMedium,
        )
    } else {
        workout.exercises.forEachIndexed { index, item ->
            key(item.id) {
                val thresholdPx = with(LocalDensity.current) { 72.dp.toPx() }
                var dragOffset by remember(item.id) { mutableStateOf(0f) }
                val dragging = dragOffset != 0f
                val moveUpLabel = stringResource(R.string.cd_move_exercise_up, item.name)
                val moveDownLabel = stringResource(R.string.cd_move_exercise_down, item.name)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .zIndex(if (dragging) 1f else 0f)
                        .graphicsLayer { translationY = dragOffset }
                        .testTag("exercise_card_${item.id}")
                        .semantics {
                            customActions = buildList {
                                if (index > 0) {
                                    add(
                                        CustomAccessibilityAction(moveUpLabel) {
                                            onMoveExercise(item.id, -1)
                                            true
                                        },
                                    )
                                }
                                if (index < workout.exercises.lastIndex) {
                                    add(
                                        CustomAccessibilityAction(moveDownLabel) {
                                            onMoveExercise(item.id, 1)
                                            true
                                        },
                                    )
                                }
                            }
                        }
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
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = if (dragging) 8.dp else 0.dp,
                    ),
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
                            Icon(
                                painter = painterResource(R.drawable.ic_drag_indicator),
                                contentDescription = null,
                                modifier = Modifier
                                    .size(20.dp)
                                    .testTag("exercise_drag_handle_${item.id}"),
                            )
                            Text(
                                text = "${index + 1}. ${item.name}",
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 4.dp),
                            )
                            Box {
                                IconAction(
                                    onClick = { menuExercise = item },
                                    iconRes = R.drawable.ic_more_vert,
                                    contentDescription = stringResource(
                                        R.string.cd_exercise_menu,
                                        item.name,
                                    ),
                                )
                                DropdownMenu(
                                    expanded = menuExercise?.id == item.id,
                                    onDismissRequest = { menuExercise = null },
                                ) {
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.action_edit)) },
                                        onClick = {
                                            menuExercise = null
                                            onEditExercise(item.exerciseId)
                                        },
                                    )
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = stringResource(R.string.action_remove),
                                                color = MaterialTheme.colorScheme.error,
                                            )
                                        },
                                        onClick = {
                                            menuExercise = null
                                            onRemoveExercise(item.id)
                                        },
                                    )
                                }
                            }
                        }
                        if (expandedExerciseId == item.id) {
                            if (item.machineName.isNotBlank()) {
                                Text(
                                    text = stringResource(R.string.exercise_machine_label, item.machineName),
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                            item.progressionRuleName?.let { ruleName ->
                                Text(
                                    text = stringResource(R.string.workout_rule_label, ruleName),
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        }
                    }
                }
            }
        }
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
            ImeAwareFieldGroup(modifier = Modifier.fillMaxWidth()) {
                AppOutlinedTextField(
                    value = value,
                    onValueChange = { value = it },
                    label = { Text(stringResource(R.string.label_name)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                )
            }
        },
        confirmButton = {
            PrimaryButton(
                onClick = { onConfirm(value) },
                enabled = value.isNotBlank(),
            ) { Text(confirmLabel) }
        },
        dismissButton = {
            TextAction(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}
