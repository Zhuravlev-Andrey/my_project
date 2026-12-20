package com.example.myapplication.ui.more

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.myapplication.domain.history.HistoryRepository
import com.example.myapplication.domain.progression.ProgressionRepository
import com.example.myapplication.domain.workout.WorkoutRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DataUiState(
    val completedSessionsCount: Int = 0,
)

class DataViewModel(
    private val workoutRepository: WorkoutRepository,
    private val progressionRepository: ProgressionRepository,
    historyRepository: HistoryRepository,
) : ViewModel() {

    val uiState: StateFlow<DataUiState> =
        historyRepository.observeCompletedSessions()
            .map { DataUiState(completedSessionsCount = it.size) }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                DataUiState(),
            )

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun clearCompletedSessions() {
        viewModelScope.launch {
            workoutRepository.clearCompletedSessions()
                .onSuccess { _message.value = "Удалено" }
                .onFailure { _message.value = it.message ?: "Не удалось очистить тренировки" }
        }
    }

    fun clearBodyWeights() {
        viewModelScope.launch {
            progressionRepository.deleteAllBodyWeights()
                .onSuccess { _message.value = "Вес тела очищен" }
                .onFailure { _message.value = it.message ?: "Не удалось очистить вес тела" }
        }
    }

    fun resetProgress() {
        viewModelScope.launch {
            progressionRepository.deleteAllExerciseMax()
                .onSuccess { _message.value = "Прогресс сброшен" }
                .onFailure { _message.value = it.message ?: "Не удалось сбросить прогресс" }
        }
    }

    fun clearMessage() {
        _message.value = null
    }

    companion object {
        private const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}

fun dataViewModelFactory(
    workoutRepository: WorkoutRepository,
    progressionRepository: ProgressionRepository,
    historyRepository: HistoryRepository,
) = viewModelFactory {
    initializer {
        DataViewModel(workoutRepository, progressionRepository, historyRepository)
    }
}
