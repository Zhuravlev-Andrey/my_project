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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.myapplication.R
import com.example.myapplication.domain.history.HistoryExercise
import com.example.myapplication.domain.history.HistorySession
import com.example.myapplication.domain.history.HistorySet
import com.example.myapplication.ui.components.AppTopBar
import com.example.myapplication.ui.components.StatusBadge
import com.example.myapplication.ui.components.StatusBadgeKind
import com.example.myapplication.ui.components.toBadgeKind

@Composable
fun HistorySessionScreen(
    uiState: HistorySessionUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            AppTopBar(
                title = uiState.session?.workoutName ?: stringResource(R.string.title_workout),
                onBack = onBack,
            )
        },
    ) { innerPadding ->
        val session = uiState.session
        if (session == null) {
            Text(
                text = if (uiState.loading) {
                    stringResource(R.string.loading)
                } else {
                    stringResource(R.string.error_workout_not_found)
                },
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
                val badgeKind = when {
                    exercise.status != null -> exercise.status.toBadgeKind()
                    exercise.skipped -> StatusBadgeKind.SKIPPED
                    else -> null
                }
                badgeKind?.let { StatusBadge(it) }
            }
            if (!exercise.description.isNullOrBlank()) {
                Text(exercise.description, style = MaterialTheme.typography.bodySmall)
            }
            if (exercise.sets.isEmpty()) {
                Text(stringResource(R.string.empty_sets), style = MaterialTheme.typography.bodySmall)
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
            text = stringResource(R.string.history_set_title, set.setNumber, targetText(set)),
            style = MaterialTheme.typography.bodySmall,
        )
        Text(
            text = stringResource(
                R.string.history_set_fact,
                formatWeight(set.weightKg),
                set.reps,
            ),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun targetText(set: HistorySet): String {
    val percent = set.plannedPercent?.let { "${formatWeight(it)}%" }
    val reps = set.targetReps?.let { "$it" }
    return listOfNotNull(percent, reps)
        .joinToString(" · ")
        .ifBlank { stringResource(R.string.history_target_empty) }
}

internal fun formatWeight(value: Double): String {
    val rounded = kotlin.math.round(value * 10.0) / 10.0
    return if (rounded % 1.0 == 0.0) rounded.toInt().toString() else rounded.toString()
}
