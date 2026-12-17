package com.example.myapplication.ui.workout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.myapplication.R
import com.example.myapplication.domain.catalog.Exercise
import com.example.myapplication.domain.history.ExerciseHistoryEntry
import com.example.myapplication.domain.model.ExerciseStatus
import com.example.myapplication.domain.progression.WeightRecommendation
import com.example.myapplication.domain.workout.ExerciseMaxPolicy
import com.example.myapplication.domain.workout.RuleRowView
import com.example.myapplication.domain.workout.SessionExerciseView
import com.example.myapplication.domain.workout.SessionSetView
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
import kotlin.math.ceil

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
    onCompleteExercise: (Long, String) -> Unit,
    onSkipExercise: (Long) -> Unit,
    onNextExercise: (Long) -> Unit,
    onAddExercise: (Long) -> Unit,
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

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(uiState.session?.workoutName ?: "Тренировка") },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("Назад") }
                },
                actions = {
                    if (uiState.session?.isFinished == false) {
                        TextButton(onClick = { showAddExercise = true }) {
                            Text("Добавить упражнение")
                        }
                    }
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
            val exercises = session.exercises
            val focusedIndex = exercises.indexOfFirst { it.id == uiState.focusedExerciseId }
                .takeIf { it >= 0 }
                ?: exercises.indexOfFirst { !it.isCompleted }.takeIf { it >= 0 }
                ?: 0
            val current = exercises.getOrNull(focusedIndex)
            Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                RestTimerBanner(
                    restStartedAt = restStartedAt,
                    restSeconds = restSeconds,
                    onStopRest = onStopRest,
                )
                if (current == null) {
                    Text(
                        text = "В тренировке нет упражнений",
                        modifier = Modifier.padding(24.dp),
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "Упражнение ${focusedIndex + 1} из ${exercises.size}",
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
                            onCompleteExercise = onCompleteExercise,
                            onSkipExercise = onSkipExercise,
                            onNextExercise = onNextExercise,
                            onReplace = { replaceTarget = current },
                            onApplyRecommendation = { onApplyRecommendation(current.exerciseId) },
                            onRejectRecommendation = {
                                onRejectRecommendation(current.exerciseId, current.id)
                            },
                        )
                    }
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
    restStartedAt: Long?,
    restSeconds: Int?,
    onStopRest: () -> Unit,
) {
    if (restStartedAt == null || restSeconds == null) return
    var now by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(restStartedAt) {
        while (true) {
            now = System.currentTimeMillis()
            kotlinx.coroutines.delay(1000)
        }
    }
    val elapsed = (now - restStartedAt) / 1000.0
    val remaining = ceil(restSeconds - elapsed).toInt().coerceAtLeast(0)
    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (remaining > 0) "Отдых: $remaining с" else "Отдых завершён",
                style = MaterialTheme.typography.titleMedium,
            )
            TextButton(onClick = onStopRest) { Text("Пропустить отдых") }
        }
    }
}

@Composable
private fun ExerciseCard(
    exercise: SessionExerciseView,
    sessionFinished: Boolean,
    history: List<ExerciseHistoryEntry>,
    recommendation: WeightRecommendation?,
    onSaveSet: (SessionExerciseView, RuleRowView, Double, Int, Long?) -> Unit,
    onSaveMax: (SessionExerciseView, Double) -> Unit,
    onAddSet: (Long) -> Unit,
    onCompleteExercise: (Long, String) -> Unit,
    onSkipExercise: (Long) -> Unit,
    onNextExercise: (Long) -> Unit,
    onReplace: () -> Unit,
    onApplyRecommendation: () -> Unit,
    onRejectRecommendation: () -> Unit,
) {
    var description by remember(exercise.id) { mutableStateOf(exercise.description) }
    var editingMax by remember(exercise.id) { mutableStateOf(false) }
    var maxInput by remember(exercise.id, exercise.maxWeightKg) {
        mutableStateOf(exercise.maxWeightKg?.let { formatWeight(it) } ?: "")
    }
    var maxError by remember(exercise.id) { mutableStateOf<String?>(null) }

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
                                    ExerciseMaxPolicy.validateWeight(value)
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
                SetRowEditor(
                    row = row,
                    maxWeightKg = exercise.maxWeightKg,
                    locked = locked,
                    onSave = { weight, reps ->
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
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Описание") },
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { onSkipExercise(exercise.id) }) {
                        Text("Пропустить")
                    }
                    OutlinedButton(onClick = onReplace) { Text("Заменить") }
                }
            } else if (exercise.isCompleted && !sessionFinished) {
                OutlinedButton(onClick = { onNextExercise(exercise.id) }) {
                    Text("Перейти к следующему упражнению")
                }
            }
            if (history.isNotEmpty()) {
                ExerciseHistorySection(entries = history)
            }
            if (!locked) {
                Button(
                    onClick = { onCompleteExercise(exercise.id, description) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Завершить упражнение")
                }
            }
        }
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

@Composable
private fun SetRowEditor(
    row: RowState,
    maxWeightKg: Double?,
    locked: Boolean,
    onSave: (Double, Int) -> Unit,
) {
    val initialWeight = row.savedSet?.weightKg ?: row.ruleRow.plannedWeightKg
    var weight by remember(row.ruleRow.id, row.existingSetId, maxWeightKg, initialWeight) {
        mutableStateOf(initialWeight?.let { formatWeight(it) } ?: "")
    }
    val initialReps = row.savedSet?.reps ?: row.ruleRow.reps
    var reps by remember(row.ruleRow.id, row.existingSetId, initialReps) {
        mutableStateOf(initialReps.toString())
    }
    val hasSavedSet = row.existingSetId != null
    var editing by remember(row.ruleRow.id, row.existingSetId) {
        mutableStateOf(!hasSavedSet)
    }
    val fieldsEnabled = !locked && editing
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = "Подход ${row.ruleRow.setNumber}: " +
                "${formatWeight(row.ruleRow.percent)}% · ${row.ruleRow.reps}",
            style = MaterialTheme.typography.bodySmall,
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
            Button(
                onClick = {
                    if (hasSavedSet && !editing) {
                        editing = true
                    } else {
                        val w = weight.toDoubleOrNull()
                        val r = reps.toIntOrNull()
                        if (w != null && r != null) {
                            onSave(w, r)
                            if (hasSavedSet) editing = false
                        }
                    }
                },
                enabled = !locked,
            ) { Text(if (hasSavedSet && !editing) "Обновить" else "Сохранить") }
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
