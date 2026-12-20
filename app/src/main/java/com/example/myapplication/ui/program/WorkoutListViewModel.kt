package com.example.myapplication.ui.program

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.myapplication.domain.history.ExerciseHistoryEntry
import com.example.myapplication.domain.history.HistoryRepository
import com.example.myapplication.domain.program.ProgramRepository
import com.example.myapplication.domain.program.WorkoutDetail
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
    val workouts: List<WorkoutSummary> = emptyList(),
    val selectedWorkoutId: Long = 0L,
    val selectedWorkout: WorkoutDetail? = null,
    val exerciseHistory: Map<Long, List<ExerciseHistoryEntry>> = emptyMap(),
)

sealed interface WorkoutListEvent {
    data class SessionOpened(val sessionId: Long) : WorkoutListEvent
}

@OptIn(ExperimentalCoroutinesApi::class)
class WorkoutListViewModel(
    private val repository: ProgramRepository,
    private val workoutRepository: WorkoutRepository,
    private val historyRepository: HistoryRepository,
) : ViewModel() {

    private val selectedWorkoutId = MutableStateFlow(0L)

    private val workouts: StateFlow<List<WorkoutSummary>> = repository.observeWorkouts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    private val selectedWorkout: StateFlow<WorkoutDetail?> = selectedWorkoutId
        .flatMapLatest { id ->
            if (id == 0L) flowOf(null) else repository.observeWorkout(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

    private val exerciseHistory = MutableStateFlow<Map<Long, List<ExerciseHistoryEntry>>>(emptyMap())

    val uiState: StateFlow<WorkoutListUiState> =
        combine(workouts, selectedWorkoutId, selectedWorkout, exerciseHistory) {
                list, selected, detail, history ->
            WorkoutListUiState(list, selected, detail, history)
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
            var lastCurrentId: Long? = null
            var initialized = false
            workouts.collect { list ->
                val currentId = list.firstOrNull { it.isCurrent }?.id
                val selection = selectedWorkoutId.value
                val selectionExists = list.any { it.id == selection }
                when {
                    !initialized -> {
                        initialized = true
                        selectedWorkoutId.value = currentId
                            ?: list.firstOrNull()?.id
                            ?: 0L
                    }

                    currentId != lastCurrentId && currentId != null -> {
                        if (currentId != selection) {
                            selectedWorkoutId.value = currentId
                        }
                    }

                    !selectionExists -> {
                        selectedWorkoutId.value = currentId
                            ?: list.firstOrNull()?.id
                            ?: 0L
                    }
                }
                lastCurrentId = currentId
            }
        }
        viewModelScope.launch {
            selectedWorkout.collect { detail ->
                exerciseHistory.value = if (detail == null) {
                    emptyMap()
                } else {
                    detail.exercises.associate { item ->
                        item.exerciseId to historyRepository.loadExerciseHistory(item.exerciseId)
                    }
                }
            }
        }
    }

    fun selectWorkout(id: Long) {
        selectedWorkoutId.value = id
    }

    fun createWorkout(name: String) {
        viewModelScope.launch {
            repository.createWorkout(name)
                .onSuccess { newId ->
                    selectedWorkoutId.value = newId
                    _message.value = "Тренировка создана"
                }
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
        viewModelScope.launch {
            repository.moveWorkout(id, offset)
                .onFailure { _message.value = it.message ?: "Не удалось переставить тренировку" }
        }
    }

    fun setCurrentWorkout(id: Long) {
        viewModelScope.launch {
            repository.setCurrentWorkout(id)
                .onSuccess { _message.value = "Текущая тренировка изменена" }
                .onFailure { _message.value = it.message ?: "Не удалось выбрать тренировку" }
        }
    }

    fun removeExercise(workoutExerciseId: Long) {
        val workoutId = selectedWorkoutId.value
        if (workoutId == 0L) return
        viewModelScope.launch {
            repository.removeExercise(workoutId, workoutExerciseId)
                .onFailure { _message.value = it.message ?: "Не удалось убрать упражнение" }
        }
    }

    fun moveExercise(workoutExerciseId: Long, offset: Int) {
        val workoutId = selectedWorkoutId.value
        if (workoutId == 0L) return
        viewModelScope.launch {
            repository.moveExercise(workoutId, workoutExerciseId, offset)
                .onFailure { _message.value = it.message ?: "Не удалось переставить упражнение" }
        }
    }

    fun startWorkout() {
        val workoutId = selectedWorkoutId.value
        if (workoutId == 0L) {
            _message.value = "Выберите тренировку"
            return
        }
        viewModelScope.launch {
            workoutRepository.startWorkout(workoutId)
                .onSuccess { _events.send(WorkoutListEvent.SessionOpened(it)) }
                .onFailure { _message.value = it.message ?: "Не удалось начать тренировку" }
        }
    }

    fun openCurrentSession() {
        val id = openSession.value?.id ?: return
        viewModelScope.launch {
            workoutRepository.continueSession(id)
                .onSuccess { sessionId ->
                    _events.send(WorkoutListEvent.SessionOpened(sessionId))
                }
                .onFailure { _message.value = it.message ?: "Не удалось продолжить тренировку" }
        }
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
