package com.example.myapplication.ui.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.myapplication.domain.catalog.Exercise
import com.example.myapplication.domain.catalog.ExerciseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ExerciseListUiState {
    data object Loading : ExerciseListUiState
    data object Empty : ExerciseListUiState
    data class Content(val exercises: List<Exercise>) : ExerciseListUiState
    data class Error(val message: String) : ExerciseListUiState
}

class ExerciseListViewModel(
    private val repository: ExerciseRepository,
) : ViewModel() {

    val uiState: StateFlow<ExerciseListUiState> = repository.observeExercises()
        .map { exercises ->
            if (exercises.isEmpty()) ExerciseListUiState.Empty else ExerciseListUiState.Content(exercises)
        }
        .catch { error ->
            emit(ExerciseListUiState.Error(error.message ?: "Не удалось загрузить упражнения"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = ExerciseListUiState.Loading,
        )

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun deleteExercise(id: Long) {
        viewModelScope.launch {
            repository.deleteExercise(id)
                .onFailure { error ->
                    _message.value = error.message ?: "Не удалось удалить упражнение"
                }
        }
    }

    fun clearMessage() {
        _message.value = null
    }
}

fun exerciseListViewModelFactory(repository: ExerciseRepository) = viewModelFactory {
    initializer { ExerciseListViewModel(repository) }
}

private const val STOP_TIMEOUT_MILLIS = 5_000L
