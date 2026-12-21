package com.example.myapplication.ui.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.myapplication.domain.catalog.Machine
import com.example.myapplication.domain.catalog.MachinePhotoProcessor
import com.example.myapplication.domain.catalog.MachineRepository
import com.example.myapplication.domain.catalog.MachineValidation
import com.example.myapplication.domain.catalog.WeightOption
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MachineDetailFormState(
    val name: String = "",
    val baseWeight: String = "",
    val note: String = "",
    val error: String? = null,
    val isSaving: Boolean = false,
    val photoJpeg: ByteArray? = null,
    val isProcessingPhoto: Boolean = false,
)

sealed interface MachineDetailEvent {
    data object Deleted : MachineDetailEvent
    data object Saved : MachineDetailEvent
}

@OptIn(ExperimentalCoroutinesApi::class)
class MachineDetailViewModel(
    machineId: Long,
    private val repository: MachineRepository,
    private val photoProcessor: MachinePhotoProcessor,
) : ViewModel() {

    private val currentId = MutableStateFlow(machineId)
    private val _isNew = MutableStateFlow(machineId == 0L)
    val isNew: StateFlow<Boolean> = _isNew.asStateFlow()

    val machine: StateFlow<Machine?> = currentId
        .flatMapLatest { id -> if (id == 0L) flowOf(null) else repository.observeMachine(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

    val weightOptions: StateFlow<List<WeightOption>> = currentId
        .flatMapLatest { id ->
            if (id == 0L) flowOf(emptyList()) else repository.observeWeightOptions(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    private val _form = MutableStateFlow(MachineDetailFormState())
    val form: StateFlow<MachineDetailFormState> = _form.asStateFlow()

    private val _newWeight = MutableStateFlow("")
    val newWeight: StateFlow<String> = _newWeight.asStateFlow()

    private val _weightError = MutableStateFlow<String?>(null)
    val weightError: StateFlow<String?> = _weightError.asStateFlow()

    private val _events = MutableSharedFlow<MachineDetailEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<MachineDetailEvent> = _events.asSharedFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    init {
        if (machineId != 0L) {
            viewModelScope.launch {
                repository.observeMachine(machineId)
                    .filterNotNull()
                    .filter { _form.value.name.isEmpty() }
                    .collect { machine ->
                        _form.update {
                            it.copy(
                                name = machine.name,
                                baseWeight = formatWeight(machine.baseWeightKg),
                                note = machine.note.orEmpty(),
                            )
                        }
                    }
            }
            viewModelScope.launch {
                repository.observeMachinePhoto(machineId).collect { jpeg ->
                    _form.update { it.copy(photoJpeg = jpeg) }
                }
            }
        }
    }

    fun onNameChange(value: String) = _form.update { it.copy(name = value, error = null) }

    fun onBaseWeightChange(value: String) = _form.update { it.copy(baseWeight = value, error = null) }

    fun onNoteChange(value: String) = _form.update { it.copy(note = value, error = null) }

    fun onNewWeightChange(value: String) {
        _newWeight.value = value
        _weightError.value = null
    }

    fun save() {
        val current = _form.value
        if (current.isSaving) return
        val weight = if (current.baseWeight.isBlank()) 0.0 else parseWeight(current.baseWeight)
        if (weight == null) {
            _form.update { it.copy(error = "Введите базовый вес числом") }
            return
        }
        val validationError = MachineValidation.validate(current.name, weight)
        if (validationError != null) {
            _form.update { it.copy(error = validationError) }
            return
        }
        _form.update { it.copy(isSaving = true, error = null) }
        viewModelScope.launch {
            if (currentId.value == 0L) {
                repository.addMachine(current.name, weight, current.note, current.photoJpeg)
                    .onSuccess { newId ->
                        currentId.value = newId
                        _isNew.value = false
                        _form.update { it.copy(isSaving = false) }
                        _message.value = "Тренажёр создан"
                    }
                    .onFailure { error ->
                        _form.update {
                            it.copy(
                                isSaving = false,
                                error = error.message ?: "Не удалось сохранить тренажёр",
                            )
                        }
                    }
            } else {
                repository.updateMachine(currentId.value, current.name, weight, current.note)
                    .onSuccess {
                        _form.update { it.copy(isSaving = false) }
                        _events.tryEmit(MachineDetailEvent.Saved)
                    }
                    .onFailure { error ->
                        _form.update {
                            it.copy(
                                isSaving = false,
                                error = error.message ?: "Не удалось сохранить тренажёр",
                            )
                        }
                    }
            }
        }
    }

    fun addWeightOption() {
        if (currentId.value == 0L) {
            _weightError.value = "Сначала сохраните тренажёр"
            return
        }
        val weight = parseWeight(_newWeight.value)
        if (weight == null) {
            _weightError.value = "Введите вес ступени числом"
            return
        }
        viewModelScope.launch {
            repository.addWeightOption(currentId.value, weight)
                .onSuccess { _newWeight.value = "" }
                .onFailure { error ->
                    _weightError.value = error.message ?: "Не удалось добавить ступень"
                }
        }
    }

    fun updateWeightOption(optionId: Long, rawValue: String) {
        val weight = parseWeight(rawValue)
        if (weight == null) {
            _weightError.value = "Введите вес ступени числом"
            return
        }
        viewModelScope.launch {
            repository.updateWeightOption(currentId.value, optionId, weight)
                .onFailure { error ->
                    _weightError.value = error.message ?: "Не удалось изменить ступень"
                }
        }
    }

    fun deleteWeightOption(optionId: Long) {
        viewModelScope.launch {
            repository.deleteWeightOption(currentId.value, optionId)
                .onFailure { error ->
                    _weightError.value = error.message ?: "Не удалось удалить ступень"
                }
        }
    }

    fun onPhotoSelected(raw: ByteArray) {
        if (_form.value.isProcessingPhoto) return
        _form.update { it.copy(isProcessingPhoto = true) }
        viewModelScope.launch {
            photoProcessor.process(raw)
                .onSuccess { jpeg ->
                    val id = currentId.value
                    if (id == 0L) {
                        _form.update {
                            it.copy(photoJpeg = jpeg, isProcessingPhoto = false)
                        }
                    } else {
                        repository.saveMachinePhoto(id, jpeg)
                            .onSuccess {
                                _form.update {
                                    it.copy(photoJpeg = jpeg, isProcessingPhoto = false)
                                }
                            }
                            .onFailure { error ->
                                _form.update { it.copy(isProcessingPhoto = false) }
                                _message.value =
                                    error.message ?: "Не удалось сохранить фото"
                            }
                    }
                }
                .onFailure { error ->
                    _form.update { it.copy(isProcessingPhoto = false) }
                    _message.value = error.message ?: "Не удалось обработать изображение"
                }
        }
    }

    fun onPhotoError(message: String) {
        _message.value = message
    }

    fun deletePhoto() {
        if (_form.value.isProcessingPhoto) return
        if (currentId.value == 0L) {
            _form.update { it.copy(photoJpeg = null) }
            return
        }
        viewModelScope.launch {
            repository.deleteMachinePhoto(currentId.value)
                .onSuccess {
                    _form.update { it.copy(photoJpeg = null) }
                }
                .onFailure { error ->
                    _message.value = error.message ?: "Не удалось удалить фото"
                }
        }
    }

    fun deleteMachine() {
        if (currentId.value == 0L) {
            _events.tryEmit(MachineDetailEvent.Deleted)
            return
        }
        viewModelScope.launch {
            repository.deleteMachine(currentId.value)
                .onSuccess { _events.tryEmit(MachineDetailEvent.Deleted) }
                .onFailure { error ->
                    _message.value = error.message ?: "Не удалось удалить тренажёр"
                }
        }
    }

    fun clearMessage() {
        _message.value = null
    }

    companion object {
        internal fun formatWeight(value: Double): String =
            if (value % 1.0 == 0.0) value.toLong().toString() else value.toString()

        private fun parseWeight(raw: String): Double? =
            raw.trim().replace(',', '.').toDoubleOrNull()
    }
}

fun machineDetailViewModelFactory(
    machineId: Long,
    repository: MachineRepository,
    photoProcessor: MachinePhotoProcessor,
) = viewModelFactory {
    initializer { MachineDetailViewModel(machineId, repository, photoProcessor) }
}

private const val STOP_TIMEOUT_MILLIS = 5_000L
