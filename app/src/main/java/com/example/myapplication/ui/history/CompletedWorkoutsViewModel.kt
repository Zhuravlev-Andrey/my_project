package com.example.myapplication.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.myapplication.domain.history.CompletedSessionSummary
import com.example.myapplication.domain.history.HistoryRepository
import com.example.myapplication.domain.workout.WorkoutRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CompletedWorkoutsViewModel(
    historyRepository: HistoryRepository,
    private val workoutRepository: WorkoutRepository,
) : ViewModel() {

    val sessions: StateFlow<List<CompletedSessionSummary>> =
        historyRepository.observeCompletedSessions()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun deleteSession(sessionId: Long) {
        viewModelScope.launch {
            workoutRepository.deleteCompletedSession(sessionId)
                .onSuccess { _message.value = "Удалено" }
                .onFailure { _message.value = it.message ?: "Не удалось удалить тренировку" }
        }
    }

    fun clearMessage() {
        _message.value = null
    }

    companion object {
        private const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}

fun completedWorkoutsViewModelFactory(
    historyRepository: HistoryRepository,
    workoutRepository: WorkoutRepository,
) = viewModelFactory {
    initializer { CompletedWorkoutsViewModel(historyRepository, workoutRepository) }
}
