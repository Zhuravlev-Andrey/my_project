package com.example.myapplication.ui.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.myapplication.domain.catalog.Machine
import com.example.myapplication.domain.catalog.MachineRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface MachineListUiState {
    data object Loading : MachineListUiState
    data object Empty : MachineListUiState
    data class Content(
        val machines: List<Machine>,
        val photos: Map<Long, ByteArray> = emptyMap(),
    ) : MachineListUiState
    data class Error(val message: String) : MachineListUiState
}

sealed interface MachineListEvent {
    data class Message(val text: String) : MachineListEvent
}

class MachineListViewModel(
    private val repository: MachineRepository,
) : ViewModel() {

    val uiState: StateFlow<MachineListUiState> = combine(
        repository.observeMachines(),
        repository.observeMachinePhotos(),
    ) { machines, photos ->
        if (machines.isEmpty()) {
            MachineListUiState.Empty
        } else {
            MachineListUiState.Content(machines = machines, photos = photos)
        }
    }
        .catch { error ->
            emit(MachineListUiState.Error(error.message ?: "Не удалось загрузить тренажёры"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = MachineListUiState.Loading,
        )

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _events = MutableSharedFlow<MachineListEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<MachineListEvent> = _events.asSharedFlow()

    fun deleteMachine(id: Long) {
        viewModelScope.launch {
            repository.deleteMachine(id)
                .onFailure { error ->
                    val text = error.message ?: "Не удалось удалить тренажёр"
                    _message.value = text
                    _events.emit(MachineListEvent.Message(text))
                }
        }
    }

    fun clearMessage() {
        _message.value = null
    }
}

fun machineListViewModelFactory(repository: MachineRepository) = viewModelFactory {
    initializer { MachineListViewModel(repository) }
}

private const val STOP_TIMEOUT_MILLIS = 5_000L
