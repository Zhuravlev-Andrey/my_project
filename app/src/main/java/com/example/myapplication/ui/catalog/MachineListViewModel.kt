package com.example.myapplication.ui.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.myapplication.domain.catalog.Machine
import com.example.myapplication.domain.catalog.MachineRepository
import com.example.myapplication.domain.catalog.MachineValidation
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface MachineListUiState {
    data object Loading : MachineListUiState
    data object Empty : MachineListUiState
    data class Content(val machines: List<Machine>) : MachineListUiState
    data class Error(val message: String) : MachineListUiState
}

data class MachineFormState(
    val name: String = "",
    val baseWeight: String = "",
    val note: String = "",
    val error: String? = null,
    val isSaving: Boolean = false,
)

sealed interface MachineListEvent {
    data object Saved : MachineListEvent
}

class MachineListViewModel(
    private val repository: MachineRepository,
) : ViewModel() {

    val uiState: StateFlow<MachineListUiState> = repository.observeMachines()
        .map { machines ->
            if (machines.isEmpty()) MachineListUiState.Empty else MachineListUiState.Content(machines)
        }
        .catch { error ->
            emit(MachineListUiState.Error(error.message ?: "Не удалось загрузить тренажёры"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = MachineListUiState.Loading,
        )

    private val _formState = MutableStateFlow(MachineFormState())
    val formState: StateFlow<MachineFormState> = _formState.asStateFlow()

    private val _events = MutableSharedFlow<MachineListEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<MachineListEvent> = _events.asSharedFlow()

    fun onNameChange(value: String) = _formState.update { it.copy(name = value, error = null) }

    fun onBaseWeightChange(value: String) =
        _formState.update { it.copy(baseWeight = value, error = null) }

    fun onNoteChange(value: String) = _formState.update { it.copy(note = value, error = null) }

    fun save() {
        val current = _formState.value
        if (current.isSaving) return
        val weight = current.baseWeight.trim().replace(',', '.').toDoubleOrNull()
            ?: run {
                _formState.update { it.copy(error = "Введите базовый вес числом") }
                return
            }
        val validationError = MachineValidation.validate(current.name, weight)
        if (validationError != null) {
            _formState.update { it.copy(error = validationError) }
            return
        }
        _formState.update { it.copy(isSaving = true, error = null) }
        viewModelScope.launch {
            repository.addMachine(
                name = current.name,
                baseWeightKg = weight,
                note = current.note,
            )
                .onSuccess {
                    _formState.value = MachineFormState()
                    _events.tryEmit(MachineListEvent.Saved)
                }
                .onFailure { error ->
                    _formState.update {
                        it.copy(
                            isSaving = false,
                            error = error.message ?: "Не удалось сохранить тренажёр",
                        )
                    }
                }
        }
    }
}

fun machineListViewModelFactory(repository: MachineRepository) = viewModelFactory {
    initializer { MachineListViewModel(repository) }
}

private const val STOP_TIMEOUT_MILLIS = 5_000L
