package com.example.myapplication.ui.workout

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.myapplication.R
import com.example.myapplication.domain.catalog.Exercise
import com.example.myapplication.domain.history.ExerciseHistoryEntry
import com.example.myapplication.domain.model.ExerciseStatus
import com.example.myapplication.domain.progression.WeightRecommendation
import com.example.myapplication.domain.workout.RuleRowView
import com.example.myapplication.domain.workout.SessionExerciseView
import com.example.myapplication.domain.workout.SessionSetView
import com.example.myapplication.domain.workout.remainingRestSeconds
import com.example.myapplication.ui.history.ExerciseHistorySection
import com.example.myapplication.ui.history.statusLabel
import com.example.myapplication.ui.theme.StatusAboveContainer
import com.example.myapplication.ui.theme.StatusAboveContent
import com.example.myapplication.ui.theme.StatusBelowContainer
import com.example.myapplication.ui.theme.StatusBelowContent
import com.example.myapplication.ui.theme.StatusCompletedContainer
import com.example.myapplication.ui.theme.StatusCompletedContent
import com.example.myapplication.ui.theme.StatusNormalContainer
import com.example.myapplication.ui.theme.StatusNormalContent
import com.example.myapplication.ui.theme.StatusSkippedContainer
import com.example.myapplication.ui.theme.StatusSkippedContent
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
    onReplaceExercise: (Long, Long) -> Unit,
    onApplyRecommendation: (Long) -> Unit,
    onRejectRecommendation: (Long, Long) -> Unit,
    onFinish: () -> Unit,
    onSaveBodyWeight: (Double) -> Unit,
    onSkipBodyWeight: () -> Unit,
    onStopRest: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var replaceTarget by remember { mutableStateOf<SessionExerciseView?>(null) }
    var showAddExercise by remember { mutableStateOf(false) }

    LaunchedEffect(message) {
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            onMessageShown()
        }
    }

    val session = uiState.session
    val restStarted = restStartedAt
    val restTotal = restSeconds
    val restActive = restStarted != null && restTotal != null
    var restModalVisible by remember { mutableStateOf(true) }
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

    LaunchedEffect(restActive, remaining) {
        if (restActive && remaining <= 0) {
            onStopRest()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(uiState.session?.workoutName ?: "Тренировка") },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("Назад") }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        if (session == null) {
            Text(
                text = if (uiState.loading) "Загрузка…" else "Сессия не найдена",
                modifier = Modifier.padding(innerPadding).padding(24.dp),
            )
        } else {
            val sessionExercises = session.exercises
            val focusedIndex = sessionExercises.indexOfFirst { it.id == uiState.focusedExerciseId }
                .takeIf { it >= 0 }
                ?: sessionExercises.indexOfFirst { !it.isCompleted }.takeIf { it >= 0 }
                ?: 0
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .testTag("session_content")
                    .pointerInput(restActive, restModalVisible) {
                        if (!restActive || !restModalVisible) return@pointerInput
                        awaitEachGesture {
                            val down = awaitFirstDown(
                                requireUnconsumed = false,
                                pass = PointerEventPass.Final,
                            )
                            var isTap = false
                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Final)
                                val change = event.changes.firstOrNull { it.id == down.id }
                                    ?: break
                                if (!change.pressed) {
                                    isTap = !down.isConsumed && !change.isConsumed
                                    break
                                }
                                if (change.isConsumed) break
                                if ((change.position - down.position).getDistance() >
                                    viewConfiguration.touchSlop
                                ) {
                                    break
                                }
                            }
                            if (isTap) restModalVisible = false
                        }
                    },
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    if (restActive && !restModalVisible) {
                        RestTimerBanner(
                            remainingSeconds = remaining,
                            onStopRest = onStopRest,
                        )
                    }
                    if (sessionExercises.isEmpty()) {
                        Text(
                            text = "В тренировке нет упражнений",
                            modifier = Modifier.padding(24.dp),
                        )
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
                            modifier = Modifier.fillMaxSize(),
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
                                    text = "Упражнение ${page + 1} из ${sessionExercises.size}",
                                    style = MaterialTheme.typography.labelLarge,
                                )
                                ExerciseCard(
                                    exercise = current,
                                    sessionFinished = session.isFinished,
                                    history = exerciseHistory[current.id].orEmpty(),
                                    recommendation = recommendations[current.id],
                                    onSaveSet = onSaveSet,
                                    onSaveMax = onSaveMax,
                                    onAddSet = onAddSet,
                                    onDeleteSet = onDeleteSet,
                                    onCompleteExercise = onCompleteExercise,
                                    onSkipExercise = onSkipExercise,
                                    onAddExercise = { showAddExercise = true },
                                    onUpdateDescription = onUpdateDescription,
                                    onReplace = { replaceTarget = current },
                                    onApplyRecommendation = {
                                        onApplyRecommendation(current.exerciseId)
                                    },
                                    onRejectRecommendation = {
                                        onRejectRecommendation(current.exerciseId, current.id)
                                    },
                                )
                            }
                        }
                    }
                }
                if (restActive && restModalVisible) {
                    RestTimerModal(
                        remainingSeconds = remaining,
                        onStopRest = onStopRest,
                        modifier = Modifier.align(Alignment.Center),
                    )
                }
            }
        }
    }

    replaceTarget?.let { target ->
        ReplaceExerciseDialog(
            currentExerciseId = target.exerciseId,
            exercises = exercises,
            onDismiss = { replaceTarget = null },
            onSelect = { newId ->
                replaceTarget = null
                onReplaceExercise(target.id, newId)
            },
        )
    }

    if (showAddExercise) {
        AddExerciseDialog(
            exercises = exercises,
            onDismiss = { showAddExercise = false },
            onSelect = { exerciseId ->
                showAddExercise = false
                onAddExercise(exerciseId)
            },
        )
    }

    if (pendingBodyWeight) {
        BodyWeightDialog(
            onSave = onSaveBodyWeight,
            onSkip = onSkipBodyWeight,
        )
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
                text = "Отдых: $remainingSeconds с",
                style = MaterialTheme.typography.titleMedium,
            )
            TextButton(onClick = onStopRest) { Text("Пропустить отдых") }
        }
    }
}

@Composable
private fun RestTimerModal(
    remainingSeconds: Int,
    onStopRest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .padding(24.dp)
            .widthIn(min = 240.dp)
            .testTag("rest_timer_modal")
            .pointerInput(Unit) {
                detectTapGestures(onTap = {})
            },
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "Отдых: $remainingSeconds с",
                style = MaterialTheme.typography.titleLarge,
            )
            TextButton(onClick = onStopRest) { Text("Пропустить отдых") }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ExerciseCard(
    exercise: SessionExerciseView,
    sessionFinished: Boolean,
    history: List<ExerciseHistoryEntry>,
    recommendation: WeightRecommendation?,
    onSaveSet: (SessionExerciseView, RuleRowView, Double, Int, Long?) -> Unit,
    onSaveMax: (SessionExerciseView, Double) -> Unit,
    onAddSet: (Long) -> Unit,
    onDeleteSet: (Long, Long?, Long?) -> Unit,
    onCompleteExercise: (Long, String) -> Unit,
    onSkipExercise: (Long) -> Unit,
    onAddExercise: () -> Unit,
    onUpdateDescription: (Long, String) -> Unit,
    onReplace: () -> Unit,
    onApplyRecommendation: () -> Unit,
    onRejectRecommendation: () -> Unit,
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
    var menuRow by remember(exercise.id) { mutableStateOf<RowState?>(null) }
    val focusManager = LocalFocusManager.current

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
                Text(
                    exercise.name,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                exerciseStatusChip(exercise)?.let { chip ->
                    ExerciseStatusChip(chip)
                }
            }
            exercise.ruleName?.let { name ->
                Text("Правило: $name", style = MaterialTheme.typography.bodySmall)
            }
            if (exercise.baseWeightKg > 0.0 && exercise.hasWeightGrid) {
                Text(
                    "У тренажёра базовый вес ${formatWeight(exercise.baseWeightKg)} кг; " +
                        "сетка указана без него",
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
            if (exercise.pastWeights.isNotEmpty()) {
                Text(
                    "Прошлые веса: " + exercise.pastWeights.joinToString { formatWeight(it) },
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            if (recommendation != null && !locked) {
                RecommendationBanner(
                    recommendation = recommendation,
                    onApply = onApplyRecommendation,
                    onReject = onRejectRecommendation,
                )
            }
            if (!locked) {
                val hasMax = exercise.maxWeightKg != null
                if (!hasMax || editingMax) {
                    OutlinedTextField(
                        value = maxInput,
                        onValueChange = {
                            maxInput = it
                            maxError = null
                        },
                        label = { Text("Максимальный вес, кг") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        enabled = !locked,
                    )
                    maxError?.let { error ->
                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (hasMax) {
                            TextButton(
                                onClick = {
                                    editingMax = false
                                    maxError = null
                                    maxInput = exercise.maxWeightKg?.let { formatWeight(it) } ?: ""
                                },
                            ) { Text("Отмена") }
                        }
                        Button(
                            onClick = {
                                val value = parseMaxInput(maxInput)
                                val error = if (value == null) {
                                    "Введите максимальный вес больше 0"
                                } else {
                                    com.example.myapplication.domain.workout.ExerciseMaxPolicy
                                        .validateWeight(value)
                                }
                                if (error != null || value == null) {
                                    maxError = error ?: "Введите максимальный вес больше 0"
                                } else {
                                    maxError = null
                                    editingMax = false
                                    onSaveMax(exercise, value)
                                }
                            },
                        ) { Text("Ок") }
                    }
                } else {
                    OutlinedButton(
                        onClick = {
                            maxInput = exercise.maxWeightKg?.let { formatWeight(it) } ?: ""
                            maxError = null
                            editingMax = true
                        },
                    ) { Text("Изменить максимальный вес") }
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
                    onLongPress = {
                        if (!locked) menuRow = row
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
                TextButton(onClick = { onAddSet(exercise.id) }) { Text("Добавить подход") }
            }
            if (!sessionFinished) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (!locked) {
                        Button(
                            onClick = {
                                savedDescription = description
                                onCompleteExercise(exercise.id, description)
                            },
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Завершить упражнение")
                        }
                    }
                    OutlinedButton(
                        onClick = onAddExercise,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Добавить упражнение")
                    }
                }
            }
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Описание") },
                enabled = !sessionFinished,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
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
            if (!locked) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { onSkipExercise(exercise.id) }) {
                        Text("Пропустить")
                    }
                    OutlinedButton(onClick = onReplace) { Text("Заменить") }
                }
            }
            if (history.isNotEmpty()) {
                ExerciseHistorySection(entries = history)
            }
        }
    }

    menuRow?.let { row ->
        AlertDialog(
            onDismissRequest = { menuRow = null },
            title = { Text("Подход ${row.ruleRow.setNumber}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = {
                            menuRow = null
                            editingRowNumber = row.ruleRow.setNumber
                        },
                    ) { Text("Изменить/Обновить") }
                    TextButton(
                        onClick = {
                            menuRow = null
                            onDeleteSet(
                                exercise.id,
                                row.existingSetId,
                                row.ruleRow.id.takeIf { it != 0L },
                            )
                        },
                    ) { Text("Удалить") }
                }
            },
            confirmButton = {
                TextButton(onClick = { menuRow = null }) { Text("Закрыть") }
            },
        )
    }
}

private data class StatusChipModel(
    val label: String,
    val container: Color,
    val content: Color,
)

@Composable
private fun ExerciseStatusChip(model: StatusChipModel) {
    Surface(
        color = model.container,
        contentColor = model.content,
        shape = RoundedCornerShape(50),
    ) {
        Text(
            text = model.label,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}

private fun exerciseStatusChip(exercise: SessionExerciseView): StatusChipModel? {
    if (exercise.skipped) {
        return StatusChipModel("пропущено", StatusSkippedContainer, StatusSkippedContent)
    }
    val status = exercise.status ?: exercise.computedStatus
    if (status != null) {
        return when (status) {
            ExerciseStatus.BELOW -> StatusChipModel(
                statusLabel(status), StatusBelowContainer, StatusBelowContent,
            )
            ExerciseStatus.NORMAL -> StatusChipModel(
                statusLabel(status), StatusNormalContainer, StatusNormalContent,
            )
            ExerciseStatus.ABOVE -> StatusChipModel(
                statusLabel(status), StatusAboveContainer, StatusAboveContent,
            )
        }
    }
    if (exercise.isCompleted) {
        return StatusChipModel("завершено", StatusCompletedContainer, StatusCompletedContent)
    }
    return null
}

@Composable
private fun RecommendationBanner(
    recommendation: WeightRecommendation,
    onApply: () -> Unit,
    onReject: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            when (recommendation) {
                is WeightRecommendation.Raise -> {
                    Text(
                        "Следующий максимальный вес: " +
                            "${formatWeight(recommendation.recommendedMaxKg)} кг " +
                            "вместо ${formatWeight(recommendation.currentMaxKg)} кг.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        "Успехов подряд: ${recommendation.successes}.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }

                is WeightRecommendation.Lower -> {
                    Text(
                        "Снизить максимальный вес до " +
                            "${formatWeight(recommendation.recommendedMaxKg)} кг?",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        "Обязательный подход не выполнен: " +
                            "${recommendation.failedReps} из ${recommendation.targetReps} повторов.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onApply) { Text("Применить") }
                TextButton(onClick = onReject) { Text("Отклонить") }
            }
        }
    }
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
                reps = set.targetReps ?: 0,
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
    onLongPress: () -> Unit,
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
    val fieldsEnabled = !locked && editing
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("set_row_${row.ruleRow.setNumber}")
            .combinedClickable(
                enabled = !locked,
                onClick = {},
                onLongClick = onLongPress,
            ),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = "Подход ${row.ruleRow.setNumber}: " +
                "${formatWeight(row.ruleRow.percent)}% · ${row.ruleRow.reps}",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.testTag("set_row_label_${row.ruleRow.setNumber}"),
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = weight,
                onValueChange = { weight = it },
                label = { Text("Вес, кг") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                enabled = fieldsEnabled,
                modifier = Modifier.weight(1f).testTag("set_weight_${row.ruleRow.setNumber}"),
            )
            OutlinedTextField(
                value = reps,
                onValueChange = { reps = it },
                label = { Text("Повторы") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                enabled = fieldsEnabled,
                modifier = Modifier.weight(1f).testTag("set_reps_${row.ruleRow.setNumber}"),
            )
            if (!locked && editing) {
                Button(
                    onClick = {
                        val w = weight.toDoubleOrNull()
                        val r = reps.toIntOrNull()
                        if (w != null && r != null && r > 0 && w >= 0.0) {
                            onSave(w, r)
                        }
                    },
                ) { Text("Сохранить") }
            }
        }
    }
}

@Composable
private fun ReplaceExerciseDialog(
    currentExerciseId: Long,
    exercises: List<Exercise>,
    onDismiss: () -> Unit,
    onSelect: (Long) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Заменить упражнение") },
        text = {
            LazyColumn {
                items(exercises.filter { it.id != currentExerciseId }, key = { it.id }) { exercise ->
                    TextButton(
                        onClick = { onSelect(exercise.id) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(exercise.name)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        },
    )
}

@Composable
private fun AddExerciseDialog(
    exercises: List<Exercise>,
    onDismiss: () -> Unit,
    onSelect: (Long) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Добавить упражнение") },
        text = {
            if (exercises.isEmpty()) {
                Text("В справочнике пока нет упражнений")
            } else {
                LazyColumn {
                    items(exercises, key = { it.id }) { exercise ->
                        TextButton(
                            onClick = { onSelect(exercise.id) },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(exercise.name)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        },
    )
}

@Composable
private fun BodyWeightDialog(
    onSave: (Double) -> Unit,
    onSkip: () -> Unit,
) {
    var value by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = { },
        title = { Text("Вес тела") },
        text = {
            Column {
                Text("Записать вес тела после тренировки?")
                OutlinedTextField(
                    value = value,
                    onValueChange = { value = it },
                    label = { Text("Вес, кг") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { value.toDoubleOrNull()?.let(onSave) },
                enabled = value.toDoubleOrNull() != null,
            ) { Text("Сохранить") }
        },
        dismissButton = {
            TextButton(onClick = onSkip) { Text("Пропустить") }
        },
    )
}

private fun parseMaxInput(raw: String): Double? =
    raw.trim().replace(',', '.').toDoubleOrNull()

private fun formatWeight(value: Double): String {
    val rounded = kotlin.math.round(value * 10.0) / 10.0
    return if (rounded % 1.0 == 0.0) rounded.toInt().toString() else rounded.toString()
}
