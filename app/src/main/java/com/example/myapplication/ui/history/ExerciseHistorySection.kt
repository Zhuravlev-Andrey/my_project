package com.example.myapplication.ui.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.domain.history.ExerciseHistoryEntry
import com.example.myapplication.domain.model.ExerciseStatus

@Composable
fun ExerciseHistorySection(
    entries: List<ExerciseHistoryEntry>,
    showEmpty: Boolean = false,
) {
    HorizontalDivider()
    Text("История подходов", style = MaterialTheme.typography.titleSmall)
    if (entries.isEmpty() && showEmpty) {
        Text("Подходов нет", style = MaterialTheme.typography.bodySmall)
        return
    }
    entries.forEach { entry ->
        ExerciseHistoryBlock(entry)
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
                Text(statusLabel(it), style = MaterialTheme.typography.labelSmall)
            }
        }
        if (entry.sets.isEmpty()) {
            Text("Подходов нет", style = MaterialTheme.typography.bodySmall)
        } else {
            entry.sets.forEach { set ->
                Text(
                    text = "Подход ${set.setNumber}: " +
                        "${formatHistoryWeight(set.weightKg)} кг × ${set.reps}",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

fun statusLabel(status: ExerciseStatus): String = when (status) {
    ExerciseStatus.BELOW -> "ниже"
    ExerciseStatus.NORMAL -> "норма"
    ExerciseStatus.ABOVE -> "выше"
}

private fun formatHistoryWeight(value: Double): String {
    val rounded = kotlin.math.round(value * 10.0) / 10.0
    return if (rounded % 1.0 == 0.0) rounded.toInt().toString() else rounded.toString()
}
