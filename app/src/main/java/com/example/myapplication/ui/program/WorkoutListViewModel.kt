package com.example.myapplication.ui.program

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.myapplication.domain.history.CompletedSessionSummary
import com.example.myapplication.domain.history.HistoryRepository
import com.example.myapplication.domain.program.Program
import com.example.myapplication.domain.program.ProgramRepository
import com.example.myapplication.domain.program.WorkoutSummary
import com.example.myapplication.domain.workout.OpenSessionInfo
import com.example.myapplication.domain.workout.WorkoutRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class WorkoutListUiState(
    val programs: List<Program> = emptyList(),
    val selectedProgramId: Long = 0L,
    val workouts: List<WorkoutSummary> = emptyList(),
    val completedSessions: List<CompletedSessionSummary> = emptyList(),
) {
    val selectedProgram: Program? get() = programs.firstOrNull { it.id == selectedProgramId }
}

sealed interface WorkoutListEvent {
    data class SessionOpened(val sessionId: Long) : WorkoutListEvent
    data class HistorySessionOpened(val sessionId: Long) : WorkoutListEvent
}

@OptIn(ExperimentalCoroutinesApi::class)
class WorkoutListViewModel(
    private val repository: ProgramRepository,
    private val workoutRepository: WorkoutRepository,
    private val historyRepository: HistoryRepository,
) : ViewModel() {

    private val selectedProgramId = MutableStateFlow(0L)

    private val programs: StateFlow<List<Program>> = repository.observePrograms()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    private val workouts: StateFlow<List<WorkoutSummary>> = selectedProgramId
        .flatMapLatest { id ->
            if (id == 0L) flowOf(emptyList()) else repository.observeWorkouts(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    private val completedSessions: StateFlow<List<CompletedSessionSummary>> = selectedProgramId
        .flatMapLatest { id ->
            if (id == 0L) flowOf(emptyList()) else historyRepository.observeCompletedSessions(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val uiState: StateFlow<WorkoutListUiState> =
        combine(programs, selectedProgramId, workouts, completedSessions) {
                programs, selected, workouts, completed ->
            WorkoutListUiState(programs, selected, workouts, completed)
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            WorkoutListUiState(),
        )

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    val openSession: StateFlow<OpenSessionInfo?> = workoutRepository.observeOpenSession()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

    private val _events = Channel<WorkoutListEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            programs.collect { list ->
                if (list.isNotEmpty() && list.none { it.id == selectedProgramId.value }) {
                    selectedProgramId.value = list.first().id
                }
            }
        }
    }

    fun selectProgram(id: Long) {
        selectedProgramId.value = id
    }

    fun createProgram(name: String) {
        viewModelScope.launch {
            repository.createProgram(name)
                .onSuccess { newId ->
                    selectedProgramId.value = newId
                    _message.value = "Программа создана"
                }
                .onFailure { _message.value = it.message ?: "Не удалось создать программу" }
        }
    }

    fun renameProgram(id: Long, name: String) {
        viewModelScope.launch {
            repository.renameProgram(id, name)
                .onSuccess { _message.value = "Название сохранено" }
                .onFailure { _message.value = it.message ?: "Не удалось переименовать программу" }
        }
    }

    fun deleteProgram(id: Long) {
        viewModelScope.launch {
            repository.deleteProgram(id)
                .onSuccess { _message.value = "Программа удалена" }
                .onFailure { _message.value = it.message ?: "Не удалось удалить программу" }
        }
    }

    fun createWorkout(name: String) {
        val planId = selectedProgramId.value
        if (planId == 0L) return
        viewModelScope.launch {
            repository.createWorkout(planId, name)
                .onSuccess { _message.value = "Тренировка создана" }
                .onFailure { _message.value = it.message ?: "Не удалось создать тренировку" }
        }
    }

    fun renameWorkout(id: Long, name: String) {
        viewModelScope.launch {
            repository.renameWorkout(id, name)
                .onSuccess { _message.value = "Название сохранено" }
                .onFailure { _message.value = it.message ?: "Не удалось переименовать тренировку" }
        }
    }

    fun deleteWorkout(id: Long) {
        viewModelScope.launch {
            repository.deleteWorkout(id)
                .onSuccess { _message.value = "Тренировка удалена" }
                .onFailure { _message.value = it.message ?: "Не удалось удалить тренировку" }
        }
    }

    fun moveWorkout(id: Long, offset: Int) {
        val planId = selectedProgramId.value
        if (planId == 0L) return
        viewModelScope.launch {
            repository.moveWorkout(planId, id, offset)
                .onFailure { _message.value = it.message ?: "Не удалось переставить тренировку" }
        }
    }

    fun setCurrentWorkout(id: Long) {
        val planId = selectedProgramId.value
        if (planId == 0L) return
        viewModelScope.launch {
            repository.setCurrentWorkout(planId, id)
                .onSuccess { _message.value = "Текущая тренировка изменена" }
                .onFailure { _message.value = it.message ?: "Не удалось выбрать тренировку" }
        }
    }

    fun startWorkout() {
        val planId = selectedProgramId.value
        if (planId == 0L) return
        viewModelScope.launch {
            workoutRepository.startCurrentWorkout(planId)
                .onSuccess { _events.send(WorkoutListEvent.SessionOpened(it)) }
                .onFailure { _message.value = it.message ?: "Не удалось начать тренировку" }
        }
    }

    fun openCurrentSession() {
        val id = openSession.value?.id ?: return
        viewModelScope.launch { _events.send(WorkoutListEvent.SessionOpened(id)) }
    }

    fun deleteOpenSession() {
        val id = openSession.value?.id ?: return
        viewModelScope.launch {
            workoutRepository.deleteSession(id)
                .onSuccess { _message.value = "Незавершённая тренировка удалена" }
                .onFailure { _message.value = it.message ?: "Не удалось удалить сессию" }
        }
    }

    fun clearMessage() {
        _message.value = null
    }

    fun openHistorySession(sessionId: Long) {
        viewModelScope.launch { _events.send(WorkoutListEvent.HistorySessionOpened(sessionId)) }
    }

    companion object {
        private const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}

fun workoutListViewModelFactory(
    repository: ProgramRepository,
    workoutRepository: WorkoutRepository,
    historyRepository: HistoryRepository,
) = viewModelFactory {
    initializer { WorkoutListViewModel(repository, workoutRepository, historyRepository) }
}
