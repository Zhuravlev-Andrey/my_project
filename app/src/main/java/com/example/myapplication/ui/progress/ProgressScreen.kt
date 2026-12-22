package com.example.myapplication.ui.progress

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import com.example.myapplication.ui.components.AppOutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.myapplication.R
import com.example.myapplication.domain.progression.BodyWeightEntry
import com.example.myapplication.domain.progression.ChartPoint
import com.example.myapplication.domain.progression.ExerciseProgress
import com.example.myapplication.domain.progression.MaxEntry
import com.example.myapplication.domain.progression.ProgressionExercise
import com.example.myapplication.domain.progression.ProgressPeriod
import com.example.myapplication.domain.progression.ProgressPeriodFilter
import com.example.myapplication.ui.components.AppTopBar
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressScreen(
    uiState: ProgressUiState,
    onBack: () -> Unit,
    onSelectExercise: (Long) -> Unit,
    onSelectTab: (ProgressTab) -> Unit = {},
    onSelectPeriod: (ProgressPeriod) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { AppTopBar(title = stringResource(R.string.title_progress), onBack = onBack) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ProgressTabs(selected = uiState.selectedTab, onSelect = onSelectTab)
            PeriodSelector(
                period = uiState.period,
                availableMonths = uiState.availableMonths,
                onSelect = onSelectPeriod,
            )
            val initialLoading = uiState.loading &&
                uiState.exercises.isEmpty() &&
                uiState.progress == null &&
                uiState.bodyWeight.last == null &&
                uiState.bodyWeight.history.isEmpty()
            if (initialLoading) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                    Text(
                        text = stringResource(R.string.loading),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            } else {
                when (uiState.selectedTab) {
                    ProgressTab.MAXIMA -> MaximaTab(
                        uiState = uiState,
                        onSelectExercise = onSelectExercise,
                    )
                    ProgressTab.BODY_WEIGHT -> BodyWeightTab(
                        last = uiState.bodyWeight.last,
                        history = uiState.visibleBodyWeightHistory,
                        hasAnyHistory = uiState.bodyWeight.history.isNotEmpty(),
                        periodLabel = periodLabel(uiState.period, uiState.availableMonths),
                    )
                }
            }
        }
    }
}

@Composable
private fun ProgressTabs(
    selected: ProgressTab,
    onSelect: (ProgressTab) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FilterChip(
            selected = selected == ProgressTab.MAXIMA,
            onClick = { onSelect(ProgressTab.MAXIMA) },
            label = { Text(stringResource(R.string.progress_tab_maxima)) },
        )
        FilterChip(
            selected = selected == ProgressTab.BODY_WEIGHT,
            onClick = { onSelect(ProgressTab.BODY_WEIGHT) },
            label = { Text(stringResource(R.string.progress_tab_body_weight)) },
        )
    }
}

@Composable
private fun periodLabel(
    period: ProgressPeriod,
    availableMonths: List<ProgressMonthOption>,
): String = when (period) {
    ProgressPeriod.Last30Days -> stringResource(R.string.progress_period_30_days)
    ProgressPeriod.AllTime -> stringResource(R.string.progress_period_all)
    is ProgressPeriod.Month -> availableMonths.firstOrNull { it.yearMonth == period.yearMonth }?.label
        ?: period.yearMonth
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PeriodSelector(
    period: ProgressPeriod,
    availableMonths: List<ProgressMonthOption>,
    onSelect: (ProgressPeriod) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
    ) {
        AppOutlinedTextField(
            value = periodLabel(period, availableMonths),
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.progress_period_label)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("progress_period_selector")
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.progress_period_30_days)) },
                onClick = {
                    onSelect(ProgressPeriod.Last30Days)
                    expanded = false
                },
            )
            availableMonths.forEach { month ->
                DropdownMenuItem(
                    text = { Text(month.label) },
                    onClick = {
                        onSelect(ProgressPeriod.Month(month.yearMonth))
                        expanded = false
                    },
                )
            }
            DropdownMenuItem(
                text = { Text(stringResource(R.string.progress_period_all)) },
                onClick = {
                    onSelect(ProgressPeriod.AllTime)
                    expanded = false
                },
            )
        }
    }
}

@Composable
private fun MaximaTab(
    uiState: ProgressUiState,
    onSelectExercise: (Long) -> Unit,
) {
    if (uiState.exercises.isEmpty()) {
        Text(
            text = stringResource(R.string.progress_no_data),
            style = MaterialTheme.typography.bodyMedium,
        )
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        ExerciseSelector(
            exercises = uiState.exercises,
            selectedId = uiState.selectedExerciseId,
            onSelect = onSelectExercise,
        )
        uiState.progress?.let { progress ->
            MaximaContent(
                progress = progress,
                chartPoints = uiState.visibleChartPoints,
                maxHistory = uiState.visibleMaxHistory,
            )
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
        AppOutlinedTextField(
            value = selected?.name ?: stringResource(R.string.progress_exercise_hint),
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.progress_exercise)) },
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
private fun MaximaContent(
    progress: ExerciseProgress,
    chartPoints: List<ChartPoint>,
    maxHistory: List<MaxEntry>,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(progress.exerciseName, style = MaterialTheme.typography.titleMedium)
            Text(
                text = stringResource(
                    R.string.progress_current,
                    formatWeightText(progress.currentMaxKg),
                ),
                style = MaterialTheme.typography.bodyLarge,
            )
            if (maxHistory.isEmpty()) {
                Text(
                    text = stringResource(R.string.progress_period_empty),
                    style = MaterialTheme.typography.bodyMedium,
                )
            } else {
                if (chartPoints.isNotEmpty()) {
                    val description = stringResource(
                        R.string.cd_progress_max_chart,
                        progress.exerciseName,
                        chartPoints.first().localDate,
                        chartPoints.last().localDate,
                        formatWeightText(progress.currentMaxKg),
                    )
                    WeightChart(points = chartPoints, description = description)
                    ChartDates(chartPoints = chartPoints)
                }
                HorizontalDivider()
                Text(
                    text = stringResource(R.string.progress_history),
                    style = MaterialTheme.typography.titleSmall,
                )
                maxHistory.forEach { MaxHistoryRow(it) }
            }
        }
    }
}

@Composable
private fun ChartDates(chartPoints: List<ChartPoint>) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clearAndSetSemantics {},
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            chartPoints.first().localDate,
            style = MaterialTheme.typography.bodySmall,
        )
        Text(
            chartPoints.last().localDate,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun WeightChart(
    points: List<ChartPoint>,
    description: String,
) {
    val lineColor = MaterialTheme.colorScheme.primary
    val pointColor = MaterialTheme.colorScheme.secondary
    val pointInnerColor = MaterialTheme.colorScheme.surface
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
            drawPath(path = path, color = lineColor, style = Stroke(width = 2.dp.toPx()))
        }
        offsets.forEach { offset ->
            drawCircle(color = pointColor, radius = 5.dp.toPx(), center = offset)
            drawCircle(color = pointInnerColor, radius = 2.5.dp.toPx(), center = offset)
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
        Text(
            stringResource(R.string.progress_weight_kg, formatWeight(entry.weightKg)),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun BodyWeightTab(
    last: BodyWeightEntry?,
    history: List<BodyWeightEntry>,
    hasAnyHistory: Boolean,
    periodLabel: String,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.progress_body_weight),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(
                    R.string.progress_body_weight_last,
                    formatWeightText(last?.weightKg),
                ),
                style = MaterialTheme.typography.bodyLarge,
            )
            when {
                !hasAnyHistory -> Text(
                    text = stringResource(R.string.progress_body_weight_empty),
                    style = MaterialTheme.typography.bodyMedium,
                )
                history.isEmpty() -> Text(
                    text = stringResource(R.string.progress_period_empty),
                    style = MaterialTheme.typography.bodyMedium,
                )
                else -> {
                    val points = ProgressPeriodFilter.bodyWeightChartPoints(history)
                    val description = stringResource(
                        R.string.cd_progress_body_weight_chart,
                        periodLabel,
                        points.first().localDate,
                        points.last().localDate,
                        formatWeightText(last?.weightKg),
                    )
                    WeightChart(points = points, description = description)
                    ChartDates(chartPoints = points)
                    HorizontalDivider()
                    history.forEach { BodyWeightRow(it) }
                }
            }
        }
    }
}

@Composable
private fun BodyWeightRow(entry: BodyWeightEntry) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(entry.localDate, style = MaterialTheme.typography.bodySmall)
        Text(
            stringResource(R.string.progress_weight_kg, formatWeight(entry.weightKg)),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun formatWeightText(value: Double?): String =
    value?.let { stringResource(R.string.progress_weight_kg, formatWeight(it)) }
        ?: stringResource(R.string.progress_none)

private fun formatDate(timestamp: Long): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(timestamp))

private fun formatWeight(value: Double): String {
    val rounded = kotlin.math.round(value * 10.0) / 10.0
    return if (rounded % 1.0 == 0.0) rounded.toInt().toString() else rounded.toString()
}
