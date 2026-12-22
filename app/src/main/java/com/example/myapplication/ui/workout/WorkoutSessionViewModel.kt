package com.example.myapplication.ui.workout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.myapplication.domain.catalog.Exercise
import com.example.myapplication.domain.catalog.ExerciseRepository
import com.example.myapplication.domain.catalog.MachineRepository
import com.example.myapplication.domain.history.ExerciseHistoryEntry
import com.example.myapplication.domain.history.HistoryRepository
import com.example.myapplication.domain.model.ExerciseStatus
import com.example.myapplication.domain.progression.ProgressionRepository
import com.example.myapplication.domain.progression.WeightRecommendation
import com.example.myapplication.domain.workout.RuleRowView
import com.example.myapplication.domain.workout.SaveSetCommand
import com.example.myapplication.domain.workout.SetCompletionPolicy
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
    val focusedExerciseId: Long? = null,
    val machinePhotos: Map<Long, ByteArray> = emptyMap(),
)

enum class SessionStatusKind {
    BELOW,
    NORMAL,
    ABOVE,
    SKIPPED,
    COMPLETED,
}

data class SessionStatusMessage(
    val exerciseName: String,
    val kind: SessionStatusKind,
)

sealed interface WorkoutSessionEvent {
    data object Finished : WorkoutSessionEvent
    data class StatusMessage(val message: SessionStatusMessage) : WorkoutSessionEvent
}

class WorkoutSessionViewModel(
    private val sessionId: Long,
    private val workoutRepository: WorkoutRepository,
    private val exerciseRepository: ExerciseRepository,
    private val historyRepository: HistoryRepository,
    private val progressionRepository: ProgressionRepository,
    private val machineRepository: MachineRepository,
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
        reload()
    }

    private fun reload(
        focusAfterId: Long? = null,
        focusOnId: Long? = null,
    ) {
        viewModelScope.launch {
            val session = workoutRepository.loadSession(sessionId)
            val focused = resolveFocusedExercise(session, focusAfterId, focusOnId)
            val machinePhotos = session?.exercises
                ?.map { it.machineId }
                ?.distinct()
                ?.mapNotNull { machineId ->
                    machineRepository.getMachinePhoto(machineId)?.let { machineId to it }
                }
                ?.toMap()
                .orEmpty()
            _uiState.value = WorkoutSessionUiState(
                session = session,
                loading = false,
                focusedExerciseId = focused,
                machinePhotos = machinePhotos,
            )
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

    private fun resolveFocusedExercise(
        session: WorkoutSession?,
        focusAfterId: Long?,
        focusOnId: Long?,
    ): Long? {
        if (session == null) return null
        if (focusOnId != null && session.exercises.any { it.id == focusOnId }) return focusOnId
        if (focusAfterId != null) {
            val incomplete = session.exercises.filter { !it.isCompleted }
            if (incomplete.isEmpty()) return null
            val currentIndex = session.exercises.indexOfFirst { it.id == focusAfterId }
            val next = session.exercises.drop(currentIndex + 1).firstOrNull { !it.isCompleted }
            return (next ?: incomplete.first()).id
        }
        val previous = _uiState.value.focusedExerciseId
        if (previous != null &&
            session.exercises.any { it.id == previous && !it.isCompleted }
        ) {
            return previous
        }
        return session.exercises.firstOrNull { !it.isCompleted }?.id
            ?: session.exercises.firstOrNull()?.id
    }

    fun saveSet(
        exercise: com.example.myapplication.domain.workout.SessionExerciseView,
        row: RuleRowView,
        weightKg: Double,
        reps: Int,
        existingSetId: Long?,
    ) {
        viewModelScope.launch {
            val hasRuleRow = row.id != 0L
            val command = SaveSetCommand(
                sessionId = sessionId,
                sessionExerciseId = exercise.id,
                setNumber = row.setNumber,
                progressionRuleRowId = row.id.takeIf { hasRuleRow },
                kind = row.kind,
                targetReps = row.reps.takeIf { hasRuleRow },
                plannedPercent = row.percent.takeIf { hasRuleRow },
                plannedWeightKg = row.plannedWeightKg.takeIf { hasRuleRow },
                weightKg = weightKg,
                reps = reps,
                existingSetId = existingSetId,
                baseWeightKg = exercise.baseWeightKg,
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

    fun saveExerciseMax(exerciseId: Long, maxWeightKg: Double) {
        viewModelScope.launch {
            workoutRepository.saveExerciseMax(sessionId, exerciseId, maxWeightKg)
                .onSuccess {
                    _message.value = "Максимальный вес сохранён"
                    refresh()
                }
                .onFailure { _message.value = it.message ?: "Не удалось сохранить максимальный вес" }
        }
    }

    fun addExercise(exerciseId: Long) {
        viewModelScope.launch {
            workoutRepository.addExerciseToSession(sessionId, exerciseId)
                .onSuccess { newId -> reload(focusOnId = newId) }
                .onFailure { _message.value = it.message ?: "Не удалось добавить упражнение" }
        }
    }

    fun addSet(exerciseId: Long) {
        viewModelScope.launch {
            workoutRepository.addSet(sessionId, exerciseId)
                .onSuccess { refresh() }
                .onFailure { _message.value = it.message ?: "Не удалось добавить подход" }
        }
    }

    fun deleteSet(exerciseId: Long, setId: Long?, ruleRowId: Long?) {
        viewModelScope.launch {
            workoutRepository.deleteSet(sessionId, exerciseId, setId, ruleRowId)
                .onSuccess { reload(focusOnId = exerciseId) }
                .onFailure { _message.value = it.message ?: "Не удалось удалить подход" }
        }
    }

    fun updateDescription(exerciseId: Long, description: String) {
        viewModelScope.launch {
            workoutRepository.updateExerciseDescription(sessionId, exerciseId, description)
                .onSuccess { reload(focusOnId = exerciseId) }
                .onFailure { _message.value = it.message ?: "Не удалось сохранить описание" }
        }
    }

    fun selectExercise(exerciseId: Long) {
        _uiState.value = _uiState.value.copy(focusedExerciseId = exerciseId)
    }

    fun completeExercise(exerciseId: Long, description: String) {
        val exercise = _uiState.value.session?.exercises?.firstOrNull { it.id == exerciseId }
        if (exercise == null) {
            _message.value = "Упражнение не найдено"
            return
        }
        if (!SetCompletionPolicy.canComplete(exercise)) {
            _message.value = "Сначала сохраните все подходы"
            return
        }
        viewModelScope.launch {
            workoutRepository.completeExercise(sessionId, exerciseId, description)
                .onSuccess {
                    reloadAfterExerciseAction(exerciseId)
                }
                .onFailure { _message.value = it.message ?: "Не удалось завершить упражнение" }
        }
    }

    fun skipExercise(exerciseId: Long) {
        viewModelScope.launch {
            workoutRepository.skipExercise(exerciseId)
                .onSuccess {
                    reloadAfterExerciseAction(exerciseId)
                }
                .onFailure { _message.value = it.message ?: "Не удалось пропустить упражнение" }
        }
    }

    private suspend fun reloadAfterExerciseAction(exerciseId: Long) {
        val session = workoutRepository.loadSession(sessionId)
        val actionExercise = session?.exercises?.firstOrNull { it.id == exerciseId }
        val hasNext = session != null &&
            session.exercises.any { it.id != exerciseId && !it.isCompleted }
        if (session != null && session.exercises.all { it.isCompleted }) {
            reload(focusOnId = exerciseId)
        } else {
            reload(focusAfterId = exerciseId)
        }
        if (hasNext && actionExercise != null) {
            _events.send(WorkoutSessionEvent.StatusMessage(actionExercise.toStatusMessage()))
        }
    }

    private fun com.example.myapplication.domain.workout.SessionExerciseView.toStatusMessage():
        SessionStatusMessage {
        val effectiveStatus = status ?: computedStatus
        val kind = when {
            skipped -> SessionStatusKind.SKIPPED
            effectiveStatus == ExerciseStatus.BELOW -> SessionStatusKind.BELOW
            effectiveStatus == ExerciseStatus.NORMAL -> SessionStatusKind.NORMAL
            effectiveStatus == ExerciseStatus.ABOVE -> SessionStatusKind.ABOVE
            else -> SessionStatusKind.COMPLETED
        }
        return SessionStatusMessage(exerciseName = name, kind = kind)
    }

    fun finishSession() {
        viewModelScope.launch { finishSessionInternal() }
    }

    private suspend fun finishSessionInternal() {
        workoutRepository.finishSession(sessionId)
            .onSuccess {
                _restStartedAt.value = null
                _message.value = "Тренировка завершена"
                _pendingBodyWeight.value = true
            }
            .onFailure { _message.value = it.message ?: "Не удалось завершить тренировку" }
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
        val sessionStartedAt = _uiState.value.session?.startedAt
        if (sessionStartedAt == null) {
            _message.value = "Не удалось применить рекомендацию"
            return
        }
        viewModelScope.launch {
            progressionRepository.applyRecommendation(exerciseId, sessionStartedAt)
                .onSuccess {
                    _message.value = "Рекомендация применена"
                    refresh()
                }
                .onFailure { _message.value = it.message ?: "Не удалось применить рекомендацию" }
        }
    }

    fun rejectRecommendation(exerciseId: Long, sessionExerciseId: Long) {
        val sessionStartedAt = _uiState.value.session?.startedAt
        if (sessionStartedAt == null) {
            _message.value = "Не удалось отклонить рекомендацию"
            return
        }
        viewModelScope.launch {
            progressionRepository.rejectRecommendation(exerciseId, sessionStartedAt)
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
    machineRepository: MachineRepository,
) = viewModelFactory {
    initializer {
        WorkoutSessionViewModel(
            sessionId,
            workoutRepository,
            exerciseRepository,
            historyRepository,
            progressionRepository,
            machineRepository,
        )
    }
}
