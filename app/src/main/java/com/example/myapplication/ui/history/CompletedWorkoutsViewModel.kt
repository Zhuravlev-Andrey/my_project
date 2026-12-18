package com.example.myapplication.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.myapplication.domain.history.CompletedSessionSummary
import com.example.myapplication.domain.history.HistoryRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class CompletedWorkoutsViewModel(
    historyRepository: HistoryRepository,
) : ViewModel() {

    val sessions: StateFlow<List<CompletedSessionSummary>> =
        historyRepository.observeCompletedSessions()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    companion object {
        private const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}

fun completedWorkoutsViewModelFactory(
    historyRepository: HistoryRepository,
) = viewModelFactory {
    initializer { CompletedWorkoutsViewModel(historyRepository) }
}
