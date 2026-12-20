package com.example.myapplication.ui.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.myapplication.R
import com.example.myapplication.domain.history.ExerciseHistoryEntry
import com.example.myapplication.ui.components.StatusBadge
import com.example.myapplication.ui.components.toBadgeKind

@Composable
fun ExerciseHistorySection(
    entries: List<ExerciseHistoryEntry>,
    showEmpty: Boolean = false,
) {
    HorizontalDivider()
    Text(stringResource(R.string.history_title), style = MaterialTheme.typography.titleSmall)
    if (entries.isEmpty() && showEmpty) {
        Text(stringResource(R.string.empty_sets), style = MaterialTheme.typography.bodySmall)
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
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(entry.localDate, style = MaterialTheme.typography.bodySmall)
            entry.status?.let {
                StatusBadge(kind = it.toBadgeKind())
            }
        }
        if (entry.sets.isEmpty()) {
            Text(stringResource(R.string.empty_sets), style = MaterialTheme.typography.bodySmall)
        } else {
            entry.sets.forEach { set ->
                Text(
                    text = stringResource(
                        R.string.history_set_entry,
                        set.setNumber,
                        formatHistoryWeight(set.weightKg),
                        set.reps,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

private fun formatHistoryWeight(value: Double): String {
    val rounded = kotlin.math.round(value * 10.0) / 10.0
    return if (rounded % 1.0 == 0.0) rounded.toInt().toString() else rounded.toString()
}
