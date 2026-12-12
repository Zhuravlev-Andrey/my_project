package com.example.myapplication.ui.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.domain.history.HistoryExercise
import com.example.myapplication.domain.history.HistorySession
import com.example.myapplication.domain.history.HistorySet
import com.example.myapplication.domain.model.ExerciseStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistorySessionScreen(
    uiState: HistorySessionUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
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
    ) { innerPadding ->
        val session = uiState.session
        if (session == null) {
            Text(
                text = if (uiState.loading) "Загрузка…" else "Тренировка не найдена",
                modifier = Modifier.padding(innerPadding).padding(24.dp),
            )
        } else {
            HistorySessionContent(session = session, innerPadding = innerPadding)
        }
    }
}

@Composable
private fun HistorySessionContent(
    session: HistorySession,
    innerPadding: PaddingValues,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(innerPadding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(session.workoutName, style = MaterialTheme.typography.headlineSmall)
            Text(session.localDate, style = MaterialTheme.typography.bodyMedium)
        }
        items(session.exercises, key = { it.id }) { exercise ->
            HistoryExerciseCard(exercise)
        }
    }
}

@Composable
private fun HistoryExerciseCard(exercise: HistoryExercise) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(exercise.name, style = MaterialTheme.typography.titleMedium)
                if (exercise.status != null) {
                    Text(statusText(exercise.status), style = MaterialTheme.typography.labelLarge)
                } else if (exercise.skipped) {
                    Text("Пропущено", style = MaterialTheme.typography.labelLarge)
                }
            }
            if (!exercise.description.isNullOrBlank()) {
                Text(exercise.description, style = MaterialTheme.typography.bodySmall)
            }
            if (exercise.sets.isEmpty()) {
                Text("Подходов нет", style = MaterialTheme.typography.bodySmall)
            } else {
                exercise.sets.forEach { set ->
                    HistorySetRow(set)
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
private fun HistorySetRow(set: HistorySet) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = "Подход ${set.setNumber}: " + targetText(set),
            style = MaterialTheme.typography.bodySmall,
        )
        Text(
            text = "Факт: ${formatWeight(set.weightKg)} кг × ${set.reps}",
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

private fun targetText(set: HistorySet): String {
    val percent = set.plannedPercent?.let { "${formatWeight(it)}%" }
    val reps = if (set.targetRepsMin != null && set.targetRepsMax != null) {
        "${set.targetRepsMin}–${set.targetRepsMax}"
    } else {
        null
    }
    return listOfNotNull(percent, reps).joinToString(" · ").ifBlank { "цель не задана" }
}

internal fun statusText(status: ExerciseStatus): String = when (status) {
    ExerciseStatus.BELOW -> "Статус: ниже"
    ExerciseStatus.NORMAL -> "Статус: норма"
    ExerciseStatus.ABOVE -> "Статус: выше"
}

internal fun formatWeight(value: Double): String {
    val rounded = kotlin.math.round(value * 10.0) / 10.0
    return if (rounded % 1.0 == 0.0) rounded.toInt().toString() else rounded.toString()
}
