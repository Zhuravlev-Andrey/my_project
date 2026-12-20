package com.example.myapplication.ui.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.myapplication.domain.progression.BodyWeightEntry
import com.example.myapplication.domain.progression.BodyWeightOverview
import com.example.myapplication.domain.progression.ChartPoint
import com.example.myapplication.domain.progression.ExerciseProgress
import com.example.myapplication.domain.progression.MaxEntry
import com.example.myapplication.domain.progression.ProgressionExercise
import com.example.myapplication.domain.progression.ProgressionRepository
import com.example.myapplication.domain.progression.ProgressPeriod
import com.example.myapplication.domain.progression.ProgressPeriodFilter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

enum class ProgressTab {
    MAXIMA,
    BODY_WEIGHT,
}

data class ProgressMonthOption(
    val yearMonth: String,
    val label: String,
)

data class ProgressUiState(
    val exercises: List<ProgressionExercise> = emptyList(),
    val selectedExerciseId: Long? = null,
    val progress: ExerciseProgress? = null,
    val bodyWeight: BodyWeightOverview = BodyWeightOverview(last = null, history = emptyList()),
    val loading: Boolean = true,
    val selectedTab: ProgressTab = ProgressTab.MAXIMA,
    val period: ProgressPeriod = ProgressPeriod.Last30Days,
    val availableMonths: List<ProgressMonthOption> = emptyList(),
    val visibleMaxHistory: List<MaxEntry> = emptyList(),
    val visibleChartPoints: List<ChartPoint> = emptyList(),
    val visibleBodyWeightHistory: List<BodyWeightEntry> = emptyList(),
)

fun ProgressUiState.recompute(nowMillis: Long): ProgressUiState {
    val months = when (selectedTab) {
        ProgressTab.MAXIMA ->
            ProgressPeriodFilter.maxHistoryMonths(progress?.maxHistory.orEmpty())
        ProgressTab.BODY_WEIGHT ->
            ProgressPeriodFilter.bodyWeightMonths(bodyWeight.history)
    }
    val effectivePeriod = when (val current = period) {
        is ProgressPeriod.Month ->
            if (current.yearMonth in months) current else ProgressPeriod.Last30Days
        else -> current
    }
    return copy(
        period = effectivePeriod,
        availableMonths = months.map { ProgressMonthOption(it, formatMonthLabel(it)) },
        visibleMaxHistory = ProgressPeriodFilter.filterMaxHistory(
            progress?.maxHistory.orEmpty(),
            effectivePeriod,
            nowMillis,
        ),
        visibleChartPoints = ProgressPeriodFilter.filterChartPoints(
            progress?.chartPoints.orEmpty(),
            effectivePeriod,
            nowMillis,
        ),
        visibleBodyWeightHistory = ProgressPeriodFilter.filterBodyWeight(
            bodyWeight.history,
            effectivePeriod,
            nowMillis,
        ),
    )
}

private fun formatMonthLabel(yearMonth: String): String {
    val date = runCatching {
        SimpleDateFormat("yyyy-MM", Locale.US).parse(yearMonth)
    }.getOrNull() ?: return yearMonth
    val locale = Locale.forLanguageTag("ru")
    val raw = SimpleDateFormat("LLLL yyyy", locale).format(date)
    return raw.replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() }
}

class ProgressViewModel(
    private val progressionRepository: ProgressionRepository,
    private val clock: () -> Long = { System.currentTimeMillis() },
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProgressUiState().recompute(clock()))
    val uiState: StateFlow<ProgressUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            progressionRepository.observeExercisesWithMax().collect { exercises ->
                val current = _uiState.value.selectedExerciseId
                val selected = when {
                    current != null && exercises.any { it.id == current } -> current
                    else -> exercises.firstOrNull()?.id
                }
                _uiState.update {
                    it.copy(exercises = exercises, selectedExerciseId = selected).recompute(clock())
                }
                loadProgress(selected)
            }
        }
        viewModelScope.launch {
            progressionRepository.observeBodyWeights().collect { overview ->
                _uiState.update { it.copy(bodyWeight = overview).recompute(clock()) }
            }
        }
    }

    fun selectExercise(exerciseId: Long) {
        _uiState.update {
            it.copy(selectedExerciseId = exerciseId, loading = true).recompute(clock())
        }
        viewModelScope.launch { loadProgress(exerciseId) }
    }

    fun selectTab(tab: ProgressTab) {
        _uiState.update { it.copy(selectedTab = tab).recompute(clock()) }
    }

    fun selectPeriod(period: ProgressPeriod) {
        _uiState.update { it.copy(period = period).recompute(clock()) }
    }

    private suspend fun loadProgress(exerciseId: Long?) {
        if (exerciseId == null) {
            _uiState.update { it.copy(progress = null, loading = false).recompute(clock()) }
            return
        }
        val progress = progressionRepository.loadProgress(exerciseId)
        _uiState.update { it.copy(progress = progress, loading = false).recompute(clock()) }
    }
}

fun progressViewModelFactory(
    progressionRepository: ProgressionRepository,
) = viewModelFactory {
    initializer { ProgressViewModel(progressionRepository) }
}
