package com.example.myapplication.ui.program

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.myapplication.domain.program.ProgramRepository
import com.example.myapplication.domain.program.ProgramValidation
import com.example.myapplication.domain.program.WorkoutDetail
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WorkoutDetailFormState(
    val name: String = "",
    val error: String? = null,
    val isSaving: Boolean = false,
)

sealed interface WorkoutDetailEvent {
    data object Deleted : WorkoutDetailEvent
}

class WorkoutDetailViewModel(
    private val workoutId: Long,
    private val repository: ProgramRepository,
) : ViewModel() {

    val workout: StateFlow<WorkoutDetail?> = repository.observeWorkout(workoutId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

    private val _form = MutableStateFlow(WorkoutDetailFormState())
    val form: StateFlow<WorkoutDetailFormState> = _form.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _events = MutableSharedFlow<WorkoutDetailEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<WorkoutDetailEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.observeWorkout(workoutId)
                .filterNotNull()
                .first()
                .let { detail ->
                    _form.update { it.copy(name = detail.name) }
                }
        }
    }

    fun onNameChange(value: String) = _form.update { it.copy(name = value, error = null) }

    fun saveName() {
        val current = _form.value
        if (current.isSaving) return
        val error = ProgramValidation.validateWorkoutName(current.name)
        if (error != null) {
            _form.update { it.copy(error = error) }
            return
        }
        _form.update { it.copy(isSaving = true, error = null) }
        viewModelScope.launch {
            repository.renameWorkout(workoutId, current.name)
                .onSuccess {
                    _form.update { it.copy(isSaving = false) }
                    _message.value = "Изменения сохранены"
                }
                .onFailure { failure ->
                    _form.update {
                        it.copy(
                            isSaving = false,
                            error = failure.message ?: "Не удалось сохранить тренировку",
                        )
                    }
                }
        }
    }

    fun removeExercise(workoutExerciseId: Long) {
        viewModelScope.launch {
            repository.removeExercise(workoutId, workoutExerciseId)
                .onFailure { _message.value = it.message ?: "Не удалось убрать упражнение" }
        }
    }

    fun moveExercise(workoutExerciseId: Long, offset: Int) {
        viewModelScope.launch {
            repository.moveExercise(workoutId, workoutExerciseId, offset)
                .onFailure { _message.value = it.message ?: "Не удалось переставить упражнение" }
        }
    }

    fun deleteWorkout() {
        viewModelScope.launch {
            repository.deleteWorkout(workoutId)
                .onSuccess { _events.tryEmit(WorkoutDetailEvent.Deleted) }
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

fun workoutDetailViewModelFactory(
    workoutId: Long,
    repository: ProgramRepository,
) = viewModelFactory {
    initializer { WorkoutDetailViewModel(workoutId, repository) }
}
