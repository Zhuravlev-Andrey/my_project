package com.example.myapplication.ui.progress

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.myapplication.domain.progression.BodyWeightEntry
import com.example.myapplication.domain.progression.ChartPoint
import com.example.myapplication.domain.progression.ExerciseProgress
import com.example.myapplication.domain.progression.MaxEntry
import com.example.myapplication.domain.progression.ProgressionExercise
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressScreen(
    uiState: ProgressUiState,
    onBack: () -> Unit,
    onSelectExercise: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Прогресс") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Назад") } },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (uiState.exercises.isEmpty()) {
                Text(
                    text = "Нужно хотя бы одно завершённое упражнение.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            } else {
                ExerciseSelector(
                    exercises = uiState.exercises,
                    selectedId = uiState.selectedExerciseId,
                    onSelect = onSelectExercise,
                )
                uiState.progress?.let { ProgressContent(it) }
            }
            BodyWeightBlock(uiState.bodyWeight.last, uiState.bodyWeight.history)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExerciseSelector(
    exercises: List<ProgressionExercise>,
    selectedId: Long?,
    onSelect: (Long) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val selected = exercises.firstOrNull { it.id == selectedId }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
    ) {
        OutlinedTextField(
            value = selected?.name ?: "Выберите упражнение",
            onValueChange = {},
            readOnly = true,
            label = { Text("Упражнение") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            exercises.forEach { exercise ->
                DropdownMenuItem(
                    text = { Text(exercise.name) },
                    onClick = {
                        onSelect(exercise.id)
                        expanded = false
                    },
                )
            }
        }
    }
}

@Composable
private fun ProgressContent(progress: ExerciseProgress) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(progress.exerciseName, style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Текущий максимум: " +
                    (progress.currentMaxKg?.let { "${formatWeight(it)} кг" } ?: "нет"),
                style = MaterialTheme.typography.bodyLarge,
            )
            if (progress.chartPoints.isNotEmpty()) {
                MaxChart(progress.chartPoints, progress.exerciseName, progress.currentMaxKg)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        progress.chartPoints.first().localDate,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Text(
                        progress.chartPoints.last().localDate,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
            HorizontalDivider()
            Text("История максимумов", style = MaterialTheme.typography.titleSmall)
            progress.maxHistory.forEach { MaxHistoryRow(it) }
        }
    }
}

@Composable
private fun MaxChart(
    points: List<ChartPoint>,
    exerciseName: String,
    currentMaxKg: Double?,
) {
    val lineColor = MaterialTheme.colorScheme.primary
    val pointColor = MaterialTheme.colorScheme.secondary
    val description = "График максимума упражнения $exerciseName: " +
        "${points.firstOrNull()?.localDate.orEmpty()} — ${points.lastOrNull()?.localDate.orEmpty()}, " +
        "текущий максимум " + (currentMaxKg?.let { "${formatWeight(it)} кг" } ?: "нет")
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
            .semantics { contentDescription = description },
    ) {
        if (points.isEmpty()) return@Canvas
        val min = points.minOf { it.weightKg }
        val max = points.maxOf { it.weightKg }
        val range = (max - min).takeIf { it > 0.0 } ?: 1.0
        val stepX = if (points.size > 1) size.width / (points.size - 1) else 0f
        val offsets = points.mapIndexed { index, point ->
            val x = if (points.size > 1) index * stepX else size.width / 2
            val normalized = ((point.weightKg - min) / range).toFloat()
            val y = size.height - normalized * size.height
            Offset(x, y)
        }
        if (offsets.size > 1) {
            val path = Path()
            offsets.forEachIndexed { index, offset ->
                if (index == 0) path.moveTo(offset.x, offset.y) else path.lineTo(offset.x, offset.y)
            }
            drawPath(path = path, color = lineColor, style = Stroke(width = 4f))
        }
        offsets.forEach { offset ->
            drawCircle(color = pointColor, radius = 6f, center = offset)
            drawCircle(color = Color.White, radius = 3f, center = offset)
        }
    }
}

@Composable
private fun MaxHistoryRow(entry: MaxEntry) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(formatDate(entry.setOn), style = MaterialTheme.typography.bodySmall)
        Text("${formatWeight(entry.weightKg)} кг", style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun BodyWeightBlock(last: BodyWeightEntry?, history: List<BodyWeightEntry>) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("Вес тела", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Последний: " + (last?.let { "${formatWeight(it.weightKg)} кг" } ?: "нет"),
                style = MaterialTheme.typography.bodyLarge,
            )
            history.forEach { entry ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(entry.localDate, style = MaterialTheme.typography.bodySmall)
                    Text(
                        "${formatWeight(entry.weightKg)} кг",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
    }
}

private fun formatDate(timestamp: Long): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(timestamp))

private fun formatWeight(value: Double): String {
    val rounded = kotlin.math.round(value * 10.0) / 10.0
    return if (rounded % 1.0 == 0.0) rounded.toInt().toString() else rounded.toString()
}
