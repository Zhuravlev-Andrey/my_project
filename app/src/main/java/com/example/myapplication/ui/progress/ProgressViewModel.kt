package com.example.myapplication.ui.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.myapplication.domain.progression.BodyWeightOverview
import com.example.myapplication.domain.progression.ExerciseProgress
import com.example.myapplication.domain.progression.ProgressionExercise
import com.example.myapplication.domain.progression.ProgressionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProgressUiState(
    val exercises: List<ProgressionExercise> = emptyList(),
    val selectedExerciseId: Long? = null,
    val progress: ExerciseProgress? = null,
    val bodyWeight: BodyWeightOverview = BodyWeightOverview(last = null, history = emptyList()),
    val loading: Boolean = true,
)

class ProgressViewModel(
    private val progressionRepository: ProgressionRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProgressUiState())
    val uiState: StateFlow<ProgressUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            progressionRepository.observeExercisesWithMax().collect { exercises ->
                val current = _uiState.value.selectedExerciseId
                val selected = when {
                    current != null && exercises.any { it.id == current } -> current
                    else -> exercises.firstOrNull()?.id
                }
                _uiState.update {
                    it.copy(exercises = exercises, selectedExerciseId = selected)
                }
                loadProgress(selected)
            }
        }
        viewModelScope.launch {
            progressionRepository.observeBodyWeights().collect { overview ->
                _uiState.update { it.copy(bodyWeight = overview) }
            }
        }
    }

    fun selectExercise(exerciseId: Long) {
        _uiState.update { it.copy(selectedExerciseId = exerciseId, loading = true) }
        viewModelScope.launch { loadProgress(exerciseId) }
    }

    private suspend fun loadProgress(exerciseId: Long?) {
        if (exerciseId == null) {
            _uiState.update { it.copy(progress = null, loading = false) }
            return
        }
        val progress = progressionRepository.loadProgress(exerciseId)
        _uiState.update { it.copy(progress = progress, loading = false) }
    }
}

fun progressViewModelFactory(
    progressionRepository: ProgressionRepository,
) = viewModelFactory {
    initializer { ProgressViewModel(progressionRepository) }
}
