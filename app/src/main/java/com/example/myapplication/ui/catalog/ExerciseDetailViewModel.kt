package com.example.myapplication.ui.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.myapplication.domain.catalog.Exercise
import com.example.myapplication.domain.catalog.ExerciseRepository
import com.example.myapplication.domain.catalog.ExerciseValidation
import com.example.myapplication.domain.catalog.Machine
import com.example.myapplication.domain.catalog.MachineRepository
import com.example.myapplication.domain.catalog.ProgressionRuleRepository
import com.example.myapplication.domain.catalog.ProgressionRuleSummary
import com.example.myapplication.domain.catalog.WeightOption
import com.example.myapplication.domain.history.ExerciseHistoryEntry
import com.example.myapplication.domain.history.HistoryRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ExerciseFormState(
    val name: String = "",
    val technique: String = "",
    val restSeconds: String = "60",
    val machineId: Long = 0L,
    val progressionRuleId: Long? = null,
    val error: String? = null,
    val isSaving: Boolean = false,
)

sealed interface ExerciseDetailEvent {
    data object Deleted : ExerciseDetailEvent
    data class Saved(val exerciseId: Long) : ExerciseDetailEvent
}

@OptIn(ExperimentalCoroutinesApi::class)
class ExerciseDetailViewModel(
    exerciseId: Long,
    private val exerciseRepository: ExerciseRepository,
    private val machineRepository: MachineRepository,
    progressionRuleRepository: ProgressionRuleRepository,
    private val historyRepository: HistoryRepository,
) : ViewModel() {

    private val currentId = MutableStateFlow(exerciseId)
    private val _isNew = MutableStateFlow(exerciseId == 0L)
    val isNew: StateFlow<Boolean> = _isNew.asStateFlow()

    val machines: StateFlow<List<Machine>> = machineRepository.observeMachines()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val rules: StateFlow<List<ProgressionRuleSummary>> = progressionRuleRepository.observeRules()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    private val _form = MutableStateFlow(ExerciseFormState())
    val form: StateFlow<ExerciseFormState> = _form.asStateFlow()

    val weightOptions: StateFlow<List<WeightOption>?> = _form
        .map { it.machineId }
        .distinctUntilChanged()
        .flatMapLatest { machineId ->
            if (machineId == 0L) flowOf(emptyList()) else machineRepository.observeWeightOptions(machineId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

    private val _events = MutableSharedFlow<ExerciseDetailEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<ExerciseDetailEvent> = _events.asSharedFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _history = MutableStateFlow<List<ExerciseHistoryEntry>>(emptyList())
    val history: StateFlow<List<ExerciseHistoryEntry>> = _history.asStateFlow()

    init {
        if (exerciseId != 0L) {
            viewModelScope.launch {
                _history.value = historyRepository.loadExerciseHistory(exerciseId)
            }
            viewModelScope.launch {
                exerciseRepository.observeExercise(exerciseId)
                    .filterNotNull()
                    .filter { _form.value.name.isEmpty() }
                    .collect { exercise -> _form.value = exercise.toForm() }
            }
        }
    }

    private suspend fun refreshHistory(id: Long) {
        if (id != 0L) _history.value = historyRepository.loadExerciseHistory(id)
    }

    val selectedRule: ProgressionRuleSummary?
        get() = rules.value.firstOrNull { it.id == _form.value.progressionRuleId }

    fun onNameChange(value: String) = _form.update { it.copy(name = value, error = null) }

    fun onTechniqueChange(value: String) = _form.update { it.copy(technique = value, error = null) }

    fun onRestSecondsChange(value: String) = _form.update { it.copy(restSeconds = value, error = null) }

    fun onMachineChange(machineId: Long) = _form.update { it.copy(machineId = machineId, error = null) }

    fun onRuleChange(ruleId: Long?) = _form.update { it.copy(progressionRuleId = ruleId, error = null) }

    fun save() {
        val current = _form.value
        if (current.isSaving) return
        val restSeconds = current.restSeconds.trim().toIntOrNull()
        if (restSeconds == null) {
            _form.update { it.copy(error = "Введите время отдыха целым числом") }
            return
        }
        val validationError = ExerciseValidation.validate(current.name, restSeconds)
        if (validationError != null) {
            _form.update { it.copy(error = validationError) }
            return
        }
        if (current.machineId == 0L) {
            _form.update { it.copy(error = "Выберите тренажёр") }
            return
        }
        _form.update { it.copy(isSaving = true, error = null) }
        viewModelScope.launch {
            if (currentId.value == 0L) {
                exerciseRepository.addExercise(
                    machineId = current.machineId,
                    name = current.name,
                    technique = current.technique,
                    restSeconds = restSeconds,
                    progressionRuleId = current.progressionRuleId,
                )
                    .onSuccess { newId ->
                        currentId.value = newId
                        _isNew.value = false
                        _form.update { it.copy(isSaving = false) }
                        _message.value = "Упражнение создано"
                        _events.tryEmit(ExerciseDetailEvent.Saved(newId))
                    }
                    .onFailure { error ->
                        _form.update {
                            it.copy(
                                isSaving = false,
                                error = error.message ?: "Не удалось сохранить упражнение",
                            )
                        }
                    }
            } else {
                exerciseRepository.updateExercise(
                    id = currentId.value,
                    machineId = current.machineId,
                    name = current.name,
                    technique = current.technique,
                    restSeconds = restSeconds,
                    progressionRuleId = current.progressionRuleId,
                )
                    .onSuccess {
                        _form.update { it.copy(isSaving = false) }
                        _message.value = "Изменения сохранены"
                        refreshHistory(currentId.value)
                        _events.tryEmit(ExerciseDetailEvent.Saved(currentId.value))
                    }
                    .onFailure { error ->
                        _form.update {
                            it.copy(
                                isSaving = false,
                                error = error.message ?: "Не удалось сохранить упражнение",
                            )
                        }
                    }
            }
        }
    }

    fun deleteExercise() {
        if (currentId.value == 0L) {
            _events.tryEmit(ExerciseDetailEvent.Deleted)
            return
        }
        viewModelScope.launch {
            exerciseRepository.deleteExercise(currentId.value)
                .onSuccess { _events.tryEmit(ExerciseDetailEvent.Deleted) }
                .onFailure { error ->
                    _message.value = error.message ?: "Не удалось удалить упражнение"
                }
        }
    }

    fun clearMessage() {
        _message.value = null
    }

    private fun Exercise.toForm(): ExerciseFormState = ExerciseFormState(
        name = name,
        technique = technique.orEmpty(),
        restSeconds = restSeconds.toString(),
        machineId = machineId,
        progressionRuleId = progressionRuleId,
    )

    companion object {
        private const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}

fun exerciseDetailViewModelFactory(
    exerciseId: Long,
    exerciseRepository: ExerciseRepository,
    machineRepository: MachineRepository,
    progressionRuleRepository: ProgressionRuleRepository,
    historyRepository: HistoryRepository,
) = viewModelFactory {
    initializer {
        ExerciseDetailViewModel(
            exerciseId = exerciseId,
            exerciseRepository = exerciseRepository,
            machineRepository = machineRepository,
            progressionRuleRepository = progressionRuleRepository,
            historyRepository = historyRepository,
        )
    }
}
