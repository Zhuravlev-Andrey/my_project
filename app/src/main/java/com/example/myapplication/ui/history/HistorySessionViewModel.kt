package com.example.myapplication.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.myapplication.domain.history.HistoryRepository
import com.example.myapplication.domain.history.HistorySession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HistorySessionUiState(
    val session: HistorySession? = null,
    val loading: Boolean = true,
)

class HistorySessionViewModel(
    private val sessionId: Long,
    private val historyRepository: HistoryRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistorySessionUiState())
    val uiState: StateFlow<HistorySessionUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            val session = historyRepository.loadSessionDetails(sessionId)
            _uiState.value = HistorySessionUiState(session = session, loading = false)
        }
    }
}

fun historySessionViewModelFactory(
    sessionId: Long,
    historyRepository: HistoryRepository,
) = viewModelFactory {
    initializer { HistorySessionViewModel(sessionId, historyRepository) }
}
