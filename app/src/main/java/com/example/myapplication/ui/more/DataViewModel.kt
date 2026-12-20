package com.example.myapplication.ui.more

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.myapplication.domain.backup.BackupRepository
import com.example.myapplication.domain.history.HistoryRepository
import com.example.myapplication.domain.progression.ProgressionRepository
import com.example.myapplication.domain.workout.WorkoutRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DataUiState(
    val completedSessionsCount: Int = 0,
    val isBusy: Boolean = false,
    val pendingImportTotal: Int? = null,
)

sealed interface DataEvent {
    data class ExportReady(val json: String) : DataEvent
}

private data class OperationState(
    val isBusy: Boolean = false,
    val pendingImportTotal: Int? = null,
)

class DataViewModel(
    private val workoutRepository: WorkoutRepository,
    private val progressionRepository: ProgressionRepository,
    private val historyRepository: HistoryRepository,
    private val backupRepository: BackupRepository,
) : ViewModel() {

    private val operationState = MutableStateFlow(OperationState())

    val uiState: StateFlow<DataUiState> =
        combine(historyRepository.observeCompletedSessions(), operationState) { sessions, operation ->
            DataUiState(
                completedSessionsCount = sessions.size,
                isBusy = operation.isBusy,
                pendingImportTotal = operation.pendingImportTotal,
            )
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            DataUiState(),
        )

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _events = MutableSharedFlow<DataEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<DataEvent> = _events.asSharedFlow()

    private var pendingImportJson: String? = null

    fun exportData() {
        if (isBusy()) return
        operationState.update { it.copy(isBusy = true) }
        viewModelScope.launch {
            backupRepository.exportToJson()
                .onSuccess { json -> _events.emit(DataEvent.ExportReady(json)) }
                .onFailure {
                    operationState.update { it.copy(isBusy = false) }
                    _message.value = it.message ?: "Не удалось подготовить экспорт"
                }
        }
    }

    fun finishExport(success: Boolean, errorMessage: String? = null) {
        operationState.update { it.copy(isBusy = false) }
        _message.value = if (success) "Данные экспортированы" else errorMessage ?: "Не удалось сохранить файл"
    }

    fun previewImport(json: String) {
        if (isBusy()) return
        operationState.update { it.copy(isBusy = true, pendingImportTotal = null) }
        viewModelScope.launch {
            backupRepository.previewImport(json)
                .onSuccess { preview ->
                    pendingImportJson = json
                    operationState.update {
                        it.copy(isBusy = false, pendingImportTotal = preview.totalRecords)
                    }
                }
                .onFailure {
                    operationState.update { it.copy(isBusy = false) }
                    _message.value = it.message ?: "Не удалось импортировать данные"
                }
        }
    }

    fun reportImportReadError() {
        _message.value = "Не удалось прочитать файл"
    }

    fun confirmImport() {
        val json = pendingImportJson ?: return
        if (isBusy()) return
        pendingImportJson = null
        operationState.update { it.copy(isBusy = true, pendingImportTotal = null) }
        viewModelScope.launch {
            backupRepository.importFromJson(json)
                .onSuccess { _message.value = "Данные импортированы" }
                .onFailure { _message.value = it.message ?: "Не удалось импортировать данные" }
            operationState.update { it.copy(isBusy = false) }
        }
    }

    fun cancelImport() {
        if (isBusy()) return
        pendingImportJson = null
        operationState.update { it.copy(pendingImportTotal = null) }
    }

    fun clearCompletedSessions() {
        if (isBusy()) return
        viewModelScope.launch {
            workoutRepository.clearCompletedSessions()
                .onSuccess { _message.value = "Удалено" }
                .onFailure { _message.value = it.message ?: "Не удалось очистить тренировки" }
        }
    }

    fun clearBodyWeights() {
        if (isBusy()) return
        viewModelScope.launch {
            progressionRepository.deleteAllBodyWeights()
                .onSuccess { _message.value = "Вес тела очищен" }
                .onFailure { _message.value = it.message ?: "Не удалось очистить вес тела" }
        }
    }

    fun resetProgress() {
        if (isBusy()) return
        viewModelScope.launch {
            progressionRepository.deleteAllExerciseMax()
                .onSuccess { _message.value = "Прогресс сброшен" }
                .onFailure { _message.value = it.message ?: "Не удалось сбросить прогресс" }
        }
    }

    fun clearMessage() {
        _message.value = null
    }

    private fun isBusy(): Boolean = operationState.value.isBusy

    companion object {
        private const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}

fun dataViewModelFactory(
    workoutRepository: WorkoutRepository,
    progressionRepository: ProgressionRepository,
    historyRepository: HistoryRepository,
    backupRepository: BackupRepository,
) = viewModelFactory {
    initializer {
        DataViewModel(
            workoutRepository,
            progressionRepository,
            historyRepository,
            backupRepository,
        )
    }
}
