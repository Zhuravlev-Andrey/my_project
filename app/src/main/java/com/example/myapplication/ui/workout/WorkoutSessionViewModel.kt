package com.example.myapplication.ui.workout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.myapplication.domain.catalog.Exercise
import com.example.myapplication.domain.catalog.ExerciseRepository
import com.example.myapplication.domain.history.ExerciseHistoryEntry
import com.example.myapplication.domain.history.HistoryRepository
import com.example.myapplication.domain.progression.ProgressionRepository
import com.example.myapplication.domain.progression.WeightRecommendation
import com.example.myapplication.domain.workout.RuleRowView
import com.example.myapplication.domain.workout.SaveSetCommand
import com.example.myapplication.domain.workout.WorkoutRepository
import com.example.myapplication.domain.workout.WorkoutSession
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

data class WorkoutSessionUiState(
    val session: WorkoutSession? = null,
    val loading: Boolean = true,
)

sealed interface WorkoutSessionEvent {
    data object Finished : WorkoutSessionEvent
}

class WorkoutSessionViewModel(
    private val sessionId: Long,
    private val workoutRepository: WorkoutRepository,
    private val exerciseRepository: ExerciseRepository,
    private val historyRepository: HistoryRepository,
    private val progressionRepository: ProgressionRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(WorkoutSessionUiState())
    val uiState: StateFlow<WorkoutSessionUiState> = _uiState.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _exercises = MutableStateFlow<List<Exercise>>(emptyList())
    val exercises: StateFlow<List<Exercise>> = _exercises.asStateFlow()

    private val _restSeconds = MutableStateFlow<Int?>(null)
    val restSeconds: StateFlow<Int?> = _restSeconds.asStateFlow()

    private val _restStartedAt = MutableStateFlow<Long?>(null)
    val restStartedAt: StateFlow<Long?> = _restStartedAt.asStateFlow()

    private val _pendingBodyWeight = MutableStateFlow(false)
    val pendingBodyWeight: StateFlow<Boolean> = _pendingBodyWeight.asStateFlow()

    private val _exerciseHistory = MutableStateFlow<Map<Long, List<ExerciseHistoryEntry>>>(emptyMap())
    val exerciseHistory: StateFlow<Map<Long, List<ExerciseHistoryEntry>>> =
        _exerciseHistory.asStateFlow()

    private val _recommendations = MutableStateFlow<Map<Long, WeightRecommendation>>(emptyMap())
    val recommendations: StateFlow<Map<Long, WeightRecommendation>> =
        _recommendations.asStateFlow()

    private val _events = Channel<WorkoutSessionEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            exerciseRepository.observeExercises().collect { list ->
                _exercises.value = list
            }
        }
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            val session = workoutRepository.loadSession(sessionId)
            _uiState.value = WorkoutSessionUiState(session = session, loading = false)
            if (session != null) {
                _exerciseHistory.value = session.exercises.associate { exercise ->
                    exercise.id to historyRepository.loadExerciseHistory(
                        exerciseId = exercise.exerciseId,
                        excludeSessionId = sessionId,
                    )
                }
                val recommendations = mutableMapOf<Long, WeightRecommendation>()
                session.exercises.forEach { exercise ->
                    if (exercise.sets.isEmpty() && !exercise.isCompleted && !exercise.skipped) {
                        progressionRepository.recommendationFor(exercise.exerciseId)
                            ?.let { recommendations[exercise.id] = it }
                    }
                }
                _recommendations.value = recommendations
            }
        }
    }

    fun saveSet(
        exercise: com.example.myapplication.domain.workout.SessionExerciseView,
        row: RuleRowView,
        weightKg: Double,
        reps: Int,
        existingSetId: Long?,
        startingWeightKg: Double?,
    ) {
        viewModelScope.launch {
            val command = SaveSetCommand(
                sessionId = sessionId,
                sessionExerciseId = exercise.id,
                setNumber = row.setNumber,
                progressionRuleRowId = row.id,
                kind = row.kind,
                targetRepsMin = row.repsMin,
                targetRepsMax = row.repsMax,
                plannedPercent = row.percent,
                plannedWeightKg = row.plannedWeightKg,
                weightKg = weightKg,
                reps = reps,
                existingSetId = existingSetId,
                baseWeightKg = exercise.baseWeightKg,
                startingWeightKg = startingWeightKg,
            )
            workoutRepository.saveSet(command)
                .onSuccess {
                    _restSeconds.value = exercise.restSeconds
                    _restStartedAt.value = System.currentTimeMillis()
                    refresh()
                }
                .onFailure { _message.value = it.message ?: "Не удалось сохранить подход" }
        }
    }

    fun addSet(exerciseId: Long) {
        viewModelScope.launch {
            workoutRepository.addSet(sessionId, exerciseId)
                .onSuccess { refresh() }
                .onFailure { _message.value = it.message ?: "Не удалось добавить подход" }
        }
    }

    fun completeExercise(exerciseId: Long, description: String) {
        viewModelScope.launch {
            workoutRepository.completeExercise(sessionId, exerciseId, description)
                .onSuccess { refresh() }
                .onFailure { _message.value = it.message ?: "Не удалось завершить упражнение" }
        }
    }

    fun skipExercise(exerciseId: Long) {
        viewModelScope.launch {
            workoutRepository.skipExercise(exerciseId)
                .onSuccess { refresh() }
                .onFailure { _message.value = it.message ?: "Не удалось пропустить упражнение" }
        }
    }

    fun replaceExercise(exerciseId: Long, newExerciseId: Long) {
        viewModelScope.launch {
            workoutRepository.replaceExercise(sessionId, exerciseId, newExerciseId)
                .onSuccess { refresh() }
                .onFailure { _message.value = it.message ?: "Не удалось заменить упражнение" }
        }
    }

    fun finishSession() {
        viewModelScope.launch {
            workoutRepository.finishSession(sessionId)
                .onSuccess {
                    _restStartedAt.value = null
                    _pendingBodyWeight.value = true
                }
                .onFailure { _message.value = it.message ?: "Не удалось завершить тренировку" }
        }
    }

    fun saveBodyWeight(weightKg: Double) {
        val localDate = _uiState.value.session?.localDate ?: return
        viewModelScope.launch {
            workoutRepository.saveBodyWeight(sessionId, weightKg, localDate)
                .onSuccess {
                    _pendingBodyWeight.value = false
                    _events.send(WorkoutSessionEvent.Finished)
                }
                .onFailure { _message.value = it.message ?: "Не удалось сохранить вес тела" }
        }
    }

    fun skipBodyWeight() {
        _pendingBodyWeight.value = false
        viewModelScope.launch { _events.send(WorkoutSessionEvent.Finished) }
    }

    fun applyRecommendation(exerciseId: Long) {
        viewModelScope.launch {
            progressionRepository.applyRecommendation(exerciseId)
                .onSuccess {
                    _message.value = "Рекомендация применена"
                    refresh()
                }
                .onFailure { _message.value = it.message ?: "Не удалось применить рекомендацию" }
        }
    }

    fun rejectRecommendation(exerciseId: Long, sessionExerciseId: Long) {
        viewModelScope.launch {
            progressionRepository.rejectRecommendation(exerciseId)
                .onSuccess {
                    _recommendations.value = _recommendations.value - sessionExerciseId
                    refresh()
                }
                .onFailure { _message.value = it.message ?: "Не удалось отклонить рекомендацию" }
        }
    }

    fun stopRestTimer() {
        _restStartedAt.value = null
        _restSeconds.value = null
    }

    fun clearMessage() {
        _message.value = null
    }
}

fun workoutSessionViewModelFactory(
    sessionId: Long,
    workoutRepository: WorkoutRepository,
    exerciseRepository: ExerciseRepository,
    historyRepository: HistoryRepository,
    progressionRepository: ProgressionRepository,
) = viewModelFactory {
    initializer {
        WorkoutSessionViewModel(
            sessionId,
            workoutRepository,
            exerciseRepository,
            historyRepository,
            progressionRepository,
        )
    }
}
