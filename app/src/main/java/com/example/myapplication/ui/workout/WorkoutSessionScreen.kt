package com.example.myapplication.ui.workout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.res.stringResource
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
    onSaveSet: (SessionExerciseView, RuleRowView, Double, Int, Long?, Double?) -> Unit,
    onAddSet: (Long) -> Unit,
    onCompleteExercise: (Long, String) -> Unit,
    onSkipExercise: (Long) -> Unit,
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
                title = { Text(uiState.session?.workoutName ?: "Тренировка") },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("Назад") }
                },
                actions = {
                    TextButton(
                        onClick = onFinish,
                        enabled = uiState.session?.isFinished == false,
                    ) { Text("Завершить") }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        val session = uiState.session
        if (session == null) {
            Text(
                text = if (uiState.loading) "Загрузка…" else "Сессия не найдена",
                modifier = Modifier.padding(innerPadding).padding(24.dp),
            )
        } else {
            Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                RestTimerBanner(
                    restStartedAt = restStartedAt,
                    restSeconds = restSeconds,
                    onStopRest = onStopRest,
                )
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(session.exercises, key = { it.id }) { exercise ->
                        ExerciseCard(
                            exercise = exercise,
                            sessionFinished = session.isFinished,
                            history = exerciseHistory[exercise.id].orEmpty(),
                            recommendation = recommendations[exercise.id],
                            onSaveSet = onSaveSet,
                            onAddSet = onAddSet,
                            onCompleteExercise = onCompleteExercise,
                            onSkipExercise = onSkipExercise,
                            onReplace = { replaceTarget = exercise },
                            onApplyRecommendation = { onApplyRecommendation(exercise.exerciseId) },
                            onRejectRecommendation = {
                                onRejectRecommendation(exercise.exerciseId, exercise.id)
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
    onSaveSet: (SessionExerciseView, RuleRowView, Double, Int, Long?, Double?) -> Unit,
    onAddSet: (Long) -> Unit,
    onCompleteExercise: (Long, String) -> Unit,
    onSkipExercise: (Long) -> Unit,
    onReplace: () -> Unit,
    onApplyRecommendation: () -> Unit,
    onRejectRecommendation: () -> Unit,
) {
    var description by remember(exercise.id) { mutableStateOf(exercise.description) }
    var startingWeight by remember(exercise.id) { mutableStateOf("") }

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
                Text(exercise.name, style = MaterialTheme.typography.titleMedium)
                val shownStatus = exercise.status ?: exercise.computedStatus
                if (shownStatus != null) {
                    Text(statusText(shownStatus), style = MaterialTheme.typography.labelLarge)
                } else if (exercise.skipped) {
                    Text("Пропущено", style = MaterialTheme.typography.labelLarge)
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
            if (exercise.maxWeightKg == null) {
                OutlinedTextField(
                    value = startingWeight,
                    onValueChange = { startingWeight = it },
                    label = { Text("Стартовый вес, кг") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    enabled = !locked,
                )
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
                            startingWeight.toDoubleOrNull(),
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
                    Button(onClick = { onCompleteExercise(exercise.id, description) }) {
                        Text("Завершить упражнение")
                    }
                    OutlinedButton(onClick = { onSkipExercise(exercise.id) }) {
                        Text("Пропустить")
                    }
                    OutlinedButton(onClick = onReplace) { Text("Заменить") }
                }
            }
            if (history.isNotEmpty()) {
                HorizontalDivider()
                Text("История подходов", style = MaterialTheme.typography.titleSmall)
                history.forEach { entry ->
                    ExerciseHistoryBlock(entry)
                }
            }
        }
    }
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

@Composable
private fun ExerciseHistoryBlock(entry: ExerciseHistoryEntry) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(entry.localDate, style = MaterialTheme.typography.bodySmall)
            entry.status?.let {
                Text(statusText(it), style = MaterialTheme.typography.labelSmall)
            }
        }
        if (entry.sets.isEmpty()) {
            Text("Подходов нет", style = MaterialTheme.typography.bodySmall)
        } else {
            entry.sets.forEach { set ->
                Text(
                    text = "Подход ${set.setNumber}: " +
                        "${formatWeight(set.weightKg)} кг × ${set.reps}",
                    style = MaterialTheme.typography.bodySmall,
                )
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
                enabled = !locked,
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = reps,
                onValueChange = { reps = it },
                label = { Text("Повторы") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                enabled = !locked,
                modifier = Modifier.weight(1f),
            )
            Button(
                onClick = {
                    val w = weight.toDoubleOrNull()
                    val r = reps.toIntOrNull()
                    if (w != null && r != null) onSave(w, r)
                },
                enabled = !locked,
            ) { Text(if (row.existingSetId != null) "Обновить" else "Сохранить") }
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

private fun statusText(status: ExerciseStatus): String = when (status) {
    ExerciseStatus.BELOW -> "Статус: ниже"
    ExerciseStatus.NORMAL -> "Статус: норма"
    ExerciseStatus.ABOVE -> "Статус: выше"
}

private fun formatWeight(value: Double): String {
    val rounded = kotlin.math.round(value * 10.0) / 10.0
    return if (rounded % 1.0 == 0.0) rounded.toInt().toString() else rounded.toString()
}
