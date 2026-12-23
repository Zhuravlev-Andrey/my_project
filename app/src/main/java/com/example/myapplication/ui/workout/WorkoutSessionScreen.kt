package com.example.myapplication.ui.workout

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import com.example.myapplication.ui.components.AppOutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.myapplication.R
import com.example.myapplication.domain.catalog.Exercise
import com.example.myapplication.domain.history.ExerciseHistoryEntry
import com.example.myapplication.domain.model.SetKind
import com.example.myapplication.domain.progression.WeightRecommendation
import com.example.myapplication.domain.workout.RuleRowView
import com.example.myapplication.domain.workout.SessionExerciseView
import com.example.myapplication.domain.workout.SessionSetView
import com.example.myapplication.domain.workout.remainingRestSeconds
import com.example.myapplication.ui.components.AppTopBar
import com.example.myapplication.ui.components.ConfirmDialog
import com.example.myapplication.ui.components.ExercisePickerRow
import com.example.myapplication.ui.components.IconAction
import com.example.myapplication.ui.components.ImeAwareFieldGroup
import com.example.myapplication.ui.components.PrimaryButton
import com.example.myapplication.ui.components.SecondaryButton
import com.example.myapplication.ui.components.StatusBadge
import com.example.myapplication.ui.components.StatusBadgeKind
import com.example.myapplication.ui.components.TextAction
import com.example.myapplication.ui.components.rememberMachinePhotoBitmap
import com.example.myapplication.ui.components.toBadgeKind
import com.example.myapplication.ui.history.ExerciseHistorySection
import com.example.myapplication.ui.theme.MyApplicationTheme
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutSessionScreen(
    uiState: WorkoutSessionUiState,
    message: String?,
    exercises: List<Exercise>,
    restStartedAt: Long?,
    restSeconds: Int?,
    pendingBodyWeight: Boolean,
    exerciseHistory: Map<Long, List<ExerciseHistoryEntry>> = emptyMap(),
    recommendations: Map<Long, WeightRecommendation> = emptyMap(),
    statusMessage: SessionStatusMessage? = null,
    onStatusMessageShown: () -> Unit = {},
    onMessageShown: () -> Unit,
    onSaveSet: (SessionExerciseView, RuleRowView, Double, Int, Long?) -> Unit,
    onSaveMax: (SessionExerciseView, Double) -> Unit,
    onAddSet: (Long) -> Unit,
    onDeleteSet: (Long, Long?, Long?) -> Unit,
    onCompleteExercise: (Long, String) -> Unit,
    onSkipExercise: (Long) -> Unit,
    onAddExercise: (Long) -> Unit,
    onSelectExercise: (Long) -> Unit,
    onUpdateDescription: (Long, String) -> Unit,
    onApplyRecommendation: (Long) -> Unit,
    onRejectRecommendation: (Long, Long) -> Unit,
    onFinish: () -> Unit,
    onSaveBodyWeight: (Double) -> Unit,
    onSkipBodyWeight: () -> Unit,
    onStopRest: () -> Unit,
    onBack: () -> Unit,
    showExercisePicker: Boolean = false,
    onExercisePickerVisibleChange: (Boolean) -> Unit = {},
    onExerciseClick: (Long) -> Unit = {},
    hapticFeedback: HapticFeedback = LocalHapticFeedback.current,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(message) {
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            onMessageShown()
        }
    }

    val statusMessageText = statusMessage?.let { current ->
        val statusLabel = when (current.kind) {
            SessionStatusKind.BELOW -> stringResource(R.string.status_below)
            SessionStatusKind.NORMAL -> stringResource(R.string.status_normal)
            SessionStatusKind.ABOVE -> stringResource(R.string.status_above)
            SessionStatusKind.SKIPPED -> stringResource(R.string.status_skipped)
            SessionStatusKind.COMPLETED -> stringResource(R.string.status_completed)
        }
        stringResource(R.string.session_status_message, current.exerciseName, statusLabel)
    }
    LaunchedEffect(statusMessage) {
        if (statusMessageText != null) {
            snackbarHostState.showSnackbar(
                message = statusMessageText,
                duration = SnackbarDuration.Short,
            )
            onStatusMessageShown()
        }
    }

    val session = uiState.session
    val restStarted = restStartedAt
    val restTotal = restSeconds
    val restActive = restStarted != null && restTotal != null
    var restModalVisible by remember { mutableStateOf(true) }
    var confirmFinish by remember { mutableStateOf(false) }
    var dismissedRecommendationExerciseId by remember { mutableStateOf<Long?>(null) }
    var now by remember(restStarted) { mutableStateOf(System.currentTimeMillis()) }

    LaunchedEffect(restStarted) {
        if (restStarted == null) return@LaunchedEffect
        restModalVisible = true
        while (true) {
            now = System.currentTimeMillis()
            delay(1000)
        }
    }

    val remaining = if (restStarted != null && restTotal != null) {
        remainingRestSeconds(now, restStarted, restTotal)
    } else {
        0
    }

    val sessionExercises = session?.exercises.orEmpty()
    val focusedIndex = if (session == null) {
        -1
    } else {
        sessionExercises.indexOfFirst { it.id == uiState.focusedExerciseId }
            .takeIf { it >= 0 }
            ?: sessionExercises.indexOfFirst { !it.isCompleted }.takeIf { it >= 0 }
            ?: 0
    }
    val activeExercise = sessionExercises.getOrNull(focusedIndex)
    val activeRecommendation = if (session == null || session.isFinished) {
        null
    } else {
        activeExercise?.let { exercise ->
            recommendations[exercise.id]?.takeIf { !exercise.isCompleted }
        }
    }

    LaunchedEffect(restActive, remaining) {
        if (restActive && remaining <= 0) {
            hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
            onStopRest()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            AppTopBar(
                title = uiState.session?.workoutName ?: stringResource(R.string.title_workout),
                onBack = onBack,
                actions = {
                    if (
                        session != null &&
                        !session.isFinished &&
                        session.exercises.any { !it.isCompleted }
                    ) {
                        TextAction(
                            onClick = { confirmFinish = true },
                            modifier = Modifier.testTag("session_finish_top"),
                        ) {
                            Text(stringResource(R.string.session_finish))
                        }
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        if (session == null) {
            Text(
                text = if (uiState.loading) {
                    stringResource(R.string.loading)
                } else {
                    stringResource(R.string.error_session_not_found)
                },
                modifier = Modifier.padding(innerPadding).padding(24.dp),
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .testTag("session_content"),
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    if (restActive && !restModalVisible) {
                        RestTimerBanner(
                            remainingSeconds = remaining,
                            onStopRest = onStopRest,
                        )
                    }
                    if (sessionExercises.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                text = stringResource(R.string.empty_session_exercises),
                                style = MaterialTheme.typography.bodyLarge,
                            )
                            Spacer(Modifier.height(12.dp))
                            PrimaryButton(
                                onClick = { confirmFinish = true },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(stringResource(R.string.session_finish))
                            }
                            Spacer(Modifier.height(8.dp))
                            SecondaryButton(onClick = { onExercisePickerVisibleChange(true) }) {
                                Text(stringResource(R.string.session_add_exercise))
                            }
                        }
                    } else {
                        val pagerState = rememberPagerState(
                            initialPage = focusedIndex.coerceIn(0, sessionExercises.lastIndex),
                            pageCount = { sessionExercises.size },
                        )
                        val latestExercises by rememberUpdatedState(sessionExercises)
                        LaunchedEffect(pagerState) {
                            snapshotFlow { pagerState.settledPage }.collect { page ->
                                latestExercises.getOrNull(page)?.let { onSelectExercise(it.id) }
                            }
                        }
                        LaunchedEffect(focusedIndex, sessionExercises.size) {
                            if (pagerState.currentPage != focusedIndex) {
                                pagerState.animateScrollToPage(focusedIndex)
                            }
                        }
                        HorizontalPager(
                            state = pagerState,
                            key = { page -> sessionExercises[page].id },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                        ) { page ->
                            val current = sessionExercises[page]
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.session_exercise_counter, page + 1, sessionExercises.size),
                                    style = MaterialTheme.typography.labelLarge,
                                )
                                ExerciseCard(
                                    exercise = current,
                                    sessionFinished = session.isFinished,
                                    machinePhoto = uiState.machinePhotos[current.machineId],
                                    history = exerciseHistory[current.id].orEmpty(),
                                    onSaveSet = onSaveSet,
                                    onSaveMax = onSaveMax,
                                    onAddSet = onAddSet,
                                    onDeleteSet = onDeleteSet,
                                    onCompleteExercise = onCompleteExercise,
                                    onSkipExercise = onSkipExercise,
                                    onAddExercise = { onExercisePickerVisibleChange(true) },
                                    onUpdateDescription = onUpdateDescription,
                                )
                            }
                        }
                        if (!session.isFinished && sessionExercises.all { it.isCompleted }) {
                            PrimaryButton(
                                onClick = { confirmFinish = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                                    .testTag("session_finish_bottom"),
                            ) {
                                Text(stringResource(R.string.session_finish))
                            }
                        }
                    }
                }
                if (restActive && restModalVisible) {
                    RestTimerModal(
                        remainingSeconds = remaining,
                        onStopRest = onStopRest,
                        onDismiss = { restModalVisible = false },
                    )
                }
            }
        }
    }

    if (showExercisePicker) {
        AddExerciseDialog(
            exercises = exercises,
            onDismiss = { onExercisePickerVisibleChange(false) },
            onAddExercise = { exerciseId ->
                onExercisePickerVisibleChange(false)
                onAddExercise(exerciseId)
            },
            onExerciseClick = onExerciseClick,
        )
    }

    if (pendingBodyWeight) {
        BodyWeightDialog(
            onSave = onSaveBodyWeight,
            onSkip = onSkipBodyWeight,
        )
    }

    if (confirmFinish) {
        val exercises = uiState.session?.exercises.orEmpty()
        val completedCount = exercises.count { it.isCompleted && !it.skipped }
        val skippedCount = exercises.count { it.skipped }
        ConfirmDialog(
            title = stringResource(R.string.session_finish_confirm_title),
            text = stringResource(
                R.string.session_finish_confirm_text,
                completedCount,
                exercises.size,
                skippedCount,
            ),
            confirmLabel = stringResource(R.string.action_finish),
            onConfirm = {
                confirmFinish = false
                onFinish()
            },
            onDismiss = { confirmFinish = false },
            destructive = false,
        )
    }

    if (
        activeExercise != null &&
        activeRecommendation != null &&
        activeExercise.id != dismissedRecommendationExerciseId
    ) {
        RecommendationDialog(
            recommendation = activeRecommendation,
            onApply = { onApplyRecommendation(activeExercise.exerciseId) },
            onReject = { onRejectRecommendation(activeExercise.exerciseId, activeExercise.id) },
            onDismiss = { dismissedRecommendationExerciseId = activeExercise.id },
        )
    }
}

@Composable
private fun MaxWeightActions(
    hasMax: Boolean,
    onCancel: () -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (hasMax) {
            TextAction(
                onClick = onCancel,
                modifier = Modifier.testTag("exercise_max_cancel"),
            ) { Text(stringResource(R.string.action_cancel)) }
        }
        PrimaryButton(
            onClick = onSave,
            modifier = Modifier.testTag("exercise_max_save"),
        ) { Text(stringResource(R.string.action_save)) }
    }
}

@Composable
private fun RestTimerBanner(
    remainingSeconds: Int,
    onStopRest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .testTag("rest_timer_banner"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.session_rest_banner, remainingSeconds),
                style = MaterialTheme.typography.titleMedium,
            )
            TextAction(onClick = onStopRest) { Text(stringResource(R.string.session_skip_rest)) }
        }
    }
}

@Composable
private fun RestTimerModal(
    remainingSeconds: Int,
    onStopRest: () -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.4f))
                .testTag("rest_timer_scrim")
                .pointerInput(onDismiss) {
                    detectTapGestures { onDismiss() }
                },
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                modifier = Modifier
                    .padding(24.dp)
                    .widthIn(min = 240.dp)
                    .testTag("rest_timer_modal")
                    .pointerInput(Unit) {
                        detectTapGestures(onTap = {})
                    },
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                tonalElevation = 6.dp,
                shadowElevation = 6.dp,
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = stringResource(R.string.session_rest_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = stringResource(R.string.session_rest_seconds, remainingSeconds),
                        style = MaterialTheme.typography.displayLarge,
                    )
                    TextAction(onClick = onStopRest) { Text(stringResource(R.string.session_skip_rest)) }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ExerciseCard(
    exercise: SessionExerciseView,
    sessionFinished: Boolean,
    machinePhoto: ByteArray? = null,
    history: List<ExerciseHistoryEntry>,
    onSaveSet: (SessionExerciseView, RuleRowView, Double, Int, Long?) -> Unit,
    onSaveMax: (SessionExerciseView, Double) -> Unit,
    onAddSet: (Long) -> Unit,
    onDeleteSet: (Long, Long?, Long?) -> Unit,
    onCompleteExercise: (Long, String) -> Unit,
    onSkipExercise: (Long) -> Unit,
    onAddExercise: () -> Unit,
    onUpdateDescription: (Long, String) -> Unit,
) {
    var description by remember(exercise.id) { mutableStateOf(exercise.description) }
    var savedDescription by remember(exercise.id) { mutableStateOf(exercise.description) }
    var hadDescriptionFocus by remember(exercise.id) { mutableStateOf(false) }
    var editingMax by remember(exercise.id) { mutableStateOf(false) }
    var maxInput by remember(exercise.id, exercise.maxWeightKg) {
        mutableStateOf(exercise.maxWeightKg?.let { formatWeight(it) } ?: "")
    }
    var maxError by remember(exercise.id) { mutableStateOf<String?>(null) }
    var editingRowNumber by remember(exercise.id) { mutableStateOf<Int?>(null) }
    var showFullScreenPhoto by remember(exercise.id) { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val maxWeightError = stringResource(R.string.error_max_weight_positive)

    LaunchedEffect(exercise.description) {
        if (description == savedDescription) {
            description = exercise.description
            savedDescription = exercise.description
        }
    }

    fun saveDescription() {
        if (description != savedDescription) {
            savedDescription = description
            onUpdateDescription(exercise.id, description)
        }
    }

    val rows = remember(exercise.ruleRows, exercise.sets) {
        buildRows(exercise.ruleRows, exercise.sets)
    }
    val locked = sessionFinished || exercise.isCompleted

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        exercise.name,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    exercise.machineName?.takeIf { it.isNotBlank() }?.let { machineName ->
                        Text(
                            stringResource(R.string.exercise_machine_label, machineName),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.testTag("exercise_machine_name"),
                        )
                    }
                }
                if (machinePhoto != null) {
                    val thumbnail = rememberMachinePhotoBitmap(machinePhoto, 144)
                    val thumbnailDescription = stringResource(
                        R.string.cd_open_machine_photo,
                        exercise.name,
                    )
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { showFullScreenPhoto = true }
                            .semantics { contentDescription = thumbnailDescription }
                            .testTag("machine_photo_thumbnail"),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (thumbnail != null) {
                            Image(
                                bitmap = thumbnail,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                }
            }
            exercise.ruleName?.let { name ->
                Text(
                    stringResource(R.string.exercise_rule_label, name),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            if (exercise.baseWeightKg > 0.0 && exercise.hasWeightGrid) {
                Text(
                    stringResource(
                        R.string.session_base_weight_hint,
                        formatWeight(exercise.baseWeightKg),
                    ),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            if (exercise.hasRuleWithoutWeightGrid) {
                Text(
                    text = stringResource(R.string.warning_no_weight_grid),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            if (!locked) {
                val maxWeight = exercise.maxWeightKg
                if (maxWeight == null || editingMax) {
                    val onCancelMax = {
                        editingMax = false
                        maxError = null
                        maxInput = maxWeight?.let { formatWeight(it) } ?: ""
                    }
                    val onSaveMaxClick = {
                        val value = parseDecimalInput(maxInput)
                        val error = if (value == null) {
                            maxWeightError
                        } else {
                            com.example.myapplication.domain.workout.ExerciseMaxPolicy
                                .validateWeight(value)
                        }
                        if (error != null || value == null) {
                            maxError = error ?: maxWeightError
                        } else {
                            maxError = null
                            editingMax = false
                            onSaveMax(exercise, value)
                        }
                    }
                    ImeAwareFieldGroup(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            AppOutlinedTextField(
                                value = maxInput,
                                onValueChange = {
                                    maxInput = it
                                    maxError = null
                                },
                                label = { Text(stringResource(R.string.session_max_weight_label)) },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Decimal,
                                ),
                                singleLine = true,
                                enabled = !locked,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("exercise_max_input"),
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                MaxWeightActions(
                                    hasMax = maxWeight != null,
                                    onCancel = onCancelMax,
                                    onSave = onSaveMaxClick,
                                )
                            }
                            maxError?.let { error ->
                                Text(
                                    text = error,
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(
                                R.string.session_max_weight_value,
                                formatWeight(maxWeight),
                            ),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFeatureSettings = "tnum",
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("exercise_max_value"),
                        )
                        TextAction(
                            onClick = {
                                maxInput = formatWeight(maxWeight)
                                maxError = null
                                editingMax = true
                            },
                            modifier = Modifier.testTag("exercise_max_change"),
                        ) { Text(stringResource(R.string.action_change)) }
                    }
                }
            }
            rows.forEach { row ->
                val rowSaved = row.savedSet != null && row.savedSet.reps > 0
                val editing = !rowSaved || editingRowNumber == row.ruleRow.setNumber
                SetRowEditor(
                    row = row,
                    maxWeightKg = exercise.maxWeightKg,
                    locked = locked,
                    editing = editing,
                    onEdit = { editingRowNumber = row.ruleRow.setNumber },
                    onDelete = {
                        onDeleteSet(
                            exercise.id,
                            row.existingSetId,
                            row.ruleRow.id.takeIf { it != 0L },
                        )
                    },
                    onSave = { weight, reps ->
                        if (editingRowNumber == row.ruleRow.setNumber) {
                            editingRowNumber = null
                        }
                        onSaveSet(
                            exercise,
                            row.ruleRow,
                            weight,
                            reps,
                            row.existingSetId,
                        )
                    },
                )
            }
            if (!locked) {
                TextAction(onClick = { onAddSet(exercise.id) }) {
                    Text(stringResource(R.string.session_add_set))
                }
            }
            if (!sessionFinished || locked) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (!locked) {
                        PrimaryButton(
                            onClick = {
                                savedDescription = description
                                onCompleteExercise(exercise.id, description)
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(stringResource(R.string.session_complete_exercise))
                        }
                    } else {
                        exerciseBadgeKind(exercise)?.let { kind ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("exercise_status_placeholder"),
                                contentAlignment = Alignment.Center,
                            ) {
                                StatusBadge(kind)
                            }
                        }
                    }
                    if (!sessionFinished) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            SecondaryButton(
                                onClick = onAddExercise,
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(stringResource(R.string.session_add_exercise))
                            }
                            if (!locked) {
                                SecondaryButton(
                                    onClick = { onSkipExercise(exercise.id) },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text(stringResource(R.string.session_skip_exercise))
                                }
                            }
                        }
                    }
                }
            }
            ImeAwareFieldGroup(modifier = Modifier.fillMaxWidth()) {
                AppOutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(stringResource(R.string.session_description_label)) },
                    enabled = !sessionFinished,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            saveDescription()
                            focusManager.clearFocus()
                        },
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("exercise_description")
                        .onFocusChanged { state ->
                            if (hadDescriptionFocus && !state.isFocused) {
                                saveDescription()
                            }
                            hadDescriptionFocus = state.isFocused
                        },
                )
            }
            if (history.isNotEmpty()) {
                ExerciseHistorySection(entries = history)
            }
        }
    }

    if (machinePhoto != null && showFullScreenPhoto) {
        MachinePhotoFullScreenDialog(
            jpeg = machinePhoto,
            onDismiss = { showFullScreenPhoto = false },
        )
    }
}

@Composable
private fun MachinePhotoFullScreenDialog(
    jpeg: ByteArray,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.9f))
                .clickable(onClick = onDismiss)
                .testTag("machine_photo_dialog"),
            contentAlignment = Alignment.Center,
        ) {
            val bitmap = rememberMachinePhotoBitmap(jpeg, 1280)
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .clickable(onClick = onDismiss)
                        .testTag("machine_photo_fullscreen_image"),
                )
            } else {
                CircularProgressIndicator()
            }
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
            ) {
                TextAction(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("machine_photo_close"),
                ) { Text(stringResource(R.string.action_close)) }
            }
        }
    }
}

private fun exerciseBadgeKind(exercise: SessionExerciseView): StatusBadgeKind? {
    if (exercise.skipped) return StatusBadgeKind.SKIPPED
    val status = exercise.status ?: exercise.computedStatus
    if (status != null) return status.toBadgeKind()
    if (exercise.isCompleted) return StatusBadgeKind.COMPLETED
    return null
}

@Composable
private fun RecommendationDialog(
    recommendation: WeightRecommendation,
    onApply: () -> Unit,
    onReject: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("recommendation_dialog"),
        shape = MaterialTheme.shapes.extraLarge,
        title = { Text(stringResource(R.string.session_recommendation_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                when (recommendation) {
                    is WeightRecommendation.Raise -> {
                        Text(
                            stringResource(
                                R.string.session_recommendation_raise,
                                formatWeight(recommendation.recommendedMaxKg),
                                formatWeight(recommendation.currentMaxKg),
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            stringResource(
                                R.string.session_recommendation_successes,
                                recommendation.successes,
                            ),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }

                    is WeightRecommendation.Lower -> {
                        val targetReps = pluralStringResource(
                            R.plurals.rep_count,
                            recommendation.targetReps,
                            recommendation.targetReps,
                        )
                        Text(
                            stringResource(
                                R.string.session_recommendation_lower,
                                formatWeight(recommendation.recommendedMaxKg),
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            stringResource(
                                R.string.session_recommendation_lower_reason,
                                recommendation.failedReps,
                                targetReps,
                            ),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        },
        confirmButton = {
            PrimaryButton(
                onClick = onApply,
                modifier = Modifier.testTag("recommendation_apply"),
            ) { Text(stringResource(R.string.action_apply)) }
        },
        dismissButton = {
            TextAction(
                onClick = onReject,
                modifier = Modifier.testTag("recommendation_reject"),
            ) { Text(stringResource(R.string.action_reject)) }
        },
    )
}

private data class RowState(
    val ruleRow: RuleRowView,
    val existingSetId: Long?,
    val savedSet: SessionSetView?,
)

private fun buildRows(
    ruleRows: List<RuleRowView>,
    sets: List<SessionSetView>,
): List<RowState> {
    val result = mutableListOf<RowState>()
    ruleRows.forEach { row ->
        val saved = sets.firstOrNull { it.progressionRuleRowId == row.id }
            ?: sets.firstOrNull { it.setNumber == row.setNumber }
        result += RowState(row, saved?.id, saved)
    }
    sets.filter { set ->
        ruleRows.none { it.id == set.progressionRuleRowId || it.setNumber == set.setNumber }
    }.forEach { set ->
        result += RowState(
            ruleRow = RuleRowView(
                id = set.progressionRuleRowId ?: 0L,
                setNumber = set.setNumber,
                percent = set.plannedPercent ?: 0.0,
                reps = set.targetReps ?: set.reps,
                kind = set.kind,
                plannedWeightKg = set.plannedWeightKg,
            ),
            existingSetId = set.id,
            savedSet = set,
        )
    }
    return result
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SetRowEditor(
    row: RowState,
    maxWeightKg: Double?,
    locked: Boolean,
    editing: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onSave: (Double, Int) -> Unit,
) {
    val initialWeight = row.savedSet?.weightKg ?: row.ruleRow.plannedWeightKg
    var weight by remember(row.ruleRow.id, row.existingSetId, maxWeightKg, initialWeight) {
        mutableStateOf(initialWeight?.let { formatWeight(it) } ?: "")
    }
    val initialReps = row.savedSet?.reps?.takeIf { it > 0 } ?: row.ruleRow.reps
    var reps by remember(row.ruleRow.id, row.existingSetId, initialReps) {
        mutableStateOf(initialReps.toString())
    }
    var menuOpen by remember(row.ruleRow.setNumber, row.existingSetId) {
        mutableStateOf(false)
    }
    val fieldsEnabled = !locked && editing
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("set_row_${row.ruleRow.setNumber}")
            .combinedClickable(
                enabled = !locked,
                onClick = {},
                onLongClick = { if (!locked) menuOpen = true },
            ),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(
                    R.string.session_set_row_label,
                    row.ruleRow.setNumber,
                    formatWeight(row.ruleRow.percent),
                    row.ruleRow.reps,
                ),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier
                    .weight(1f)
                    .testTag("set_row_label_${row.ruleRow.setNumber}"),
            )
            if (!locked) {
                Box {
                    IconAction(
                        onClick = { menuOpen = true },
                        iconRes = R.drawable.ic_more_vert,
                        contentDescription = stringResource(
                            R.string.cd_set_menu,
                            row.ruleRow.setNumber,
                        ),
                        modifier = Modifier.testTag("set_menu_${row.ruleRow.setNumber}"),
                    )
                    DropdownMenu(
                        expanded = menuOpen,
                        onDismissRequest = { menuOpen = false },
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.action_edit_or_update)) },
                            onClick = {
                                menuOpen = false
                                onEdit()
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
                                menuOpen = false
                                onDelete()
                            },
                        )
                    }
                }
            }
        }
        ImeAwareFieldGroup(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppOutlinedTextField(
                    value = weight,
                    onValueChange = { weight = it },
                    label = { Text(stringResource(R.string.label_weight_kg)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    enabled = fieldsEnabled,
                    modifier = Modifier.weight(1f).testTag("set_weight_${row.ruleRow.setNumber}"),
                )
                AppOutlinedTextField(
                    value = reps,
                    onValueChange = { reps = it },
                    label = { Text(stringResource(R.string.label_reps)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    enabled = fieldsEnabled,
                    modifier = Modifier.weight(1f).testTag("set_reps_${row.ruleRow.setNumber}"),
                )
                if (!locked && editing) {
                    SecondaryButton(
                        onClick = {
                            val w = weight.toDoubleOrNull()
                            val r = reps.toIntOrNull()
                            if (w != null && r != null && r > 0 && w >= 0.0) {
                                onSave(w, r)
                            }
                        },
                        modifier = Modifier.testTag("set_save_${row.ruleRow.setNumber}"),
                    ) { Text(stringResource(R.string.action_save)) }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddExerciseDialog(
    exercises: List<Exercise>,
    onDismiss: () -> Unit,
    onAddExercise: (Long) -> Unit,
    onExerciseClick: (Long) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = Modifier.testTag("session_exercise_picker_sheet"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(stringResource(R.string.title_add_exercise), style = MaterialTheme.typography.titleLarge)
            if (exercises.isEmpty()) {
                Text(stringResource(R.string.empty_exercise_picker_short))
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 480.dp),
                ) {
                    items(exercises, key = { it.id }) { exercise ->
                        ExercisePickerRow(
                            exercise = exercise,
                            onAddClick = { onAddExercise(exercise.id) },
                            onClick = { onExerciseClick(exercise.id) },
                        )
                    }
                }
            }
            TextAction(
                onClick = onDismiss,
                modifier = Modifier.align(Alignment.End),
            ) { Text(stringResource(R.string.action_cancel)) }
        }
    }
}

@Composable
private fun BodyWeightDialog(
    onSave: (Double) -> Unit,
    onSkip: () -> Unit,
) {
    var value by remember { mutableStateOf("") }
    val parsed = parseDecimalInput(value)?.takeIf { it.isFinite() && it > 0.0 }
    val showError = value.isNotBlank() && parsed == null
    val errorText = stringResource(R.string.error_body_weight_positive)
    AlertDialog(
        onDismissRequest = { },
        title = { Text(stringResource(R.string.title_body_weight)) },
        text = {
            Column {
                Text(stringResource(R.string.session_body_weight_question))
                ImeAwareFieldGroup(modifier = Modifier.fillMaxWidth()) {
                    AppOutlinedTextField(
                        value = value,
                        onValueChange = { value = it },
                        label = { Text(stringResource(R.string.label_weight_kg)) },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Done,
                        ),
                        keyboardActions = KeyboardActions(onDone = { parsed?.let(onSave) }),
                        singleLine = true,
                        isError = showError,
                        supportingText = if (showError) {
                            { Text(errorText) }
                        } else {
                            null
                        },
                        modifier = Modifier.testTag("body_weight_input"),
                    )
                }
            }
        },
        confirmButton = {
            PrimaryButton(
                onClick = { parsed?.let(onSave) },
                enabled = parsed != null,
                modifier = Modifier.testTag("body_weight_save"),
            ) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = {
            TextAction(
                onClick = onSkip,
                modifier = Modifier.testTag("body_weight_skip"),
            ) { Text(stringResource(R.string.action_skip)) }
        },
    )
}

private fun parseDecimalInput(raw: String): Double? =
    raw.trim().replace(',', '.').toDoubleOrNull()

private fun formatWeight(value: Double): String {
    val rounded = kotlin.math.round(value * 10.0) / 10.0
    return if (rounded % 1.0 == 0.0) rounded.toInt().toString() else rounded.toString()
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun ExerciseCardPreview() {
    MyApplicationTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ExerciseCard(
                exercise = SessionExerciseView(
                    id = 1,
                    exerciseId = 1,
                    name = "Exercise",
                    machineName = "Smith Press",
                    position = 1,
                    description = "",
                    status = null,
                    skipped = false,
                    restSeconds = 60,
                    machineId = 1,
                    baseWeightKg = 0.0,
                    maxWeightKg = 40.0,
                    ruleName = "Base rule",
                    ruleRows = listOf(
                        RuleRowView(
                            id = 1,
                            setNumber = 1,
                            percent = 70.0,
                            reps = 8,
                            kind = SetKind.CALCULATED,
                            plannedWeightKg = 30.0,
                        ),
                    ),
                    sets = emptyList(),
                    hasWeightGrid = true,
                ),
                sessionFinished = false,
                history = emptyList(),
                onSaveSet = { _, _, _, _, _ -> },
                onSaveMax = { _, _ -> },
                onAddSet = {},
                onDeleteSet = { _, _, _ -> },
                onCompleteExercise = { _, _ -> },
                onSkipExercise = {},
                onAddExercise = {},
                onUpdateDescription = { _, _ -> },
            )
        }
    }
}
