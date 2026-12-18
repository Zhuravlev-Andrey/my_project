package com.example.myapplication.ui.program

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.myapplication.domain.catalog.Exercise
import com.example.myapplication.domain.catalog.ExerciseRepository
import com.example.myapplication.domain.program.ProgramRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ExercisePickerEvent {
    data object Added : ExercisePickerEvent
}

class ExercisePickerViewModel(
    private val workoutId: Long,
    private val programRepository: ProgramRepository,
    exerciseRepository: ExerciseRepository,
) : ViewModel() {

    val exercises: StateFlow<List<Exercise>> = exerciseRepository.observeExercises()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _events = MutableSharedFlow<ExercisePickerEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<ExercisePickerEvent> = _events.asSharedFlow()

    fun addExercise(exerciseId: Long) {
        viewModelScope.launch {
            programRepository.addExercise(workoutId, exerciseId)
                .onSuccess { _events.tryEmit(ExercisePickerEvent.Added) }
                .onFailure { _message.value = it.message ?: "Не удалось добавить упражнение" }
        }
    }

    fun clearMessage() {
        _message.value = null
    }

    companion object {
        private const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}

fun exercisePickerViewModelFactory(
    workoutId: Long,
    programRepository: ProgramRepository,
    exerciseRepository: ExerciseRepository,
) = viewModelFactory {
    initializer {
        ExercisePickerViewModel(workoutId, programRepository, exerciseRepository)
    }
}
