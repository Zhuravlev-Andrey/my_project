package com.example.myapplication.ui.progression

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.myapplication.domain.catalog.ProgressionRuleDraft
import com.example.myapplication.domain.catalog.ProgressionRuleRepository
import com.example.myapplication.domain.catalog.ProgressionRuleRowDraft
import com.example.myapplication.domain.catalog.ProgressionRuleSummary
import com.example.myapplication.domain.model.SetKind
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RuleRowFormState(
    val percent: String,
    val repsMin: String,
    val repsMax: String,
    val kind: SetKind,
)

data class RuleFormState(
    val name: String = "",
    val successes: String = "2",
    val rows: List<RuleRowFormState> = listOf(
        RuleRowFormState(percent = "100", repsMin = "8", repsMax = "10", kind = SetKind.CALCULATED),
    ),
    val error: String? = null,
    val isSaving: Boolean = false,
)

sealed interface RuleDetailEvent {
    data object Deleted : RuleDetailEvent
    data object Saved : RuleDetailEvent
}

class RuleDetailViewModel(
    private val ruleId: Long,
    private val ruleRepository: ProgressionRuleRepository,
) : ViewModel() {

    private val _isNew = MutableStateFlow(ruleId == 0L)
    val isNew: StateFlow<Boolean> = _isNew.asStateFlow()

    private val _form = MutableStateFlow(RuleFormState())
    val form: StateFlow<RuleFormState> = _form.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _events = Channel<RuleDetailEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        if (ruleId != 0L) {
            viewModelScope.launch {
                ruleRepository.getRule(ruleId)?.let { rule ->
                    _form.value = rule.toForm()
                }
            }
        }
    }

    fun onNameChange(value: String) = _form.update { it.copy(name = value, error = null) }

    fun onSuccessesChange(value: String) = _form.update { it.copy(successes = value, error = null) }

    fun onRowChange(index: Int, row: RuleRowFormState) {
        _form.update { state ->
            val rows = state.rows.toMutableList()
            if (index in rows.indices) rows[index] = row
            state.copy(rows = rows, error = null)
        }
    }

    fun onRowKindChange(index: Int, kind: SetKind) {
        _form.update { state ->
            val rows = state.rows.toMutableList()
            if (kind == SetKind.CALCULATED) {
                for (i in rows.indices) {
                    rows[i] = rows[i].copy(
                        kind = if (i == index) SetKind.CALCULATED else SetKind.REQUIRED,
                    )
                }
            } else if (index in rows.indices) {
                rows[index] = rows[index].copy(kind = SetKind.REQUIRED)
            }
            state.copy(rows = rows, error = null)
        }
    }

    fun addRow() {
        _form.update { state ->
            state.copy(
                rows = state.rows + RuleRowFormState(
                    percent = "70",
                    repsMin = "8",
                    repsMax = "10",
                    kind = SetKind.REQUIRED,
                ),
                error = null,
            )
        }
    }

    fun removeRow(index: Int) {
        _form.update { state ->
            if (state.rows.size <= 1) {
                state.copy(error = "В правиле должен остаться хотя бы один подход")
            } else {
                state.copy(rows = state.rows.filterIndexed { i, _ -> i != index }, error = null)
            }
        }
    }

    fun save() {
        val current = _form.value
        if (current.isSaving) return
        val draft = current.toDraft() ?: return
        _form.update { it.copy(isSaving = true, error = null) }
        viewModelScope.launch {
            val result = if (_isNew.value) {
                ruleRepository.createRule(draft).map { }
            } else {
                ruleRepository.updateRule(ruleId, draft)
            }
            result
                .onSuccess { _events.send(RuleDetailEvent.Saved) }
                .onFailure { error ->
                    _form.update {
                        it.copy(
                            isSaving = false,
                            error = error.message ?: "Не удалось сохранить правило",
                        )
                    }
                }
        }
    }

    fun delete() {
        if (_isNew.value) {
            viewModelScope.launch { _events.send(RuleDetailEvent.Deleted) }
            return
        }
        viewModelScope.launch {
            ruleRepository.deleteRule(ruleId)
                .onSuccess { _events.send(RuleDetailEvent.Deleted) }
                .onFailure { _message.value = it.message ?: "Не удалось удалить правило" }
        }
    }

    fun clearMessage() {
        _message.value = null
    }

    private fun RuleFormState.toDraft(): ProgressionRuleDraft? {
        val parsedSuccesses = successes.trim().toIntOrNull()
        if (parsedSuccesses == null) {
            _form.update { it.copy(error = "Введите число успехов целым числом") }
            return null
        }
        val parsedRows = rows.map { row ->
            val percent = row.percent.trim().toDoubleOrNull()
            val repsMin = row.repsMin.trim().toIntOrNull()
            val repsMax = row.repsMax.trim().toIntOrNull()
            if (percent == null || repsMin == null || repsMax == null) {
                _form.update { it.copy(error = "Проверьте проценты и повторы в подходах") }
                return null
            }
            ProgressionRuleRowDraft(
                setNumber = 0,
                percent = percent,
                repsMin = repsMin,
                repsMax = repsMax,
                kind = row.kind,
            )
        }
        return ProgressionRuleDraft(
            name = name,
            successesRequired = parsedSuccesses,
            rows = parsedRows,
        )
    }

    private fun ProgressionRuleSummary.toForm(): RuleFormState = RuleFormState(
        name = name,
        successes = successesRequired.toString(),
        rows = rows.map { row ->
            RuleRowFormState(
                percent = row.percent.toDisplay(),
                repsMin = row.repsMin.toString(),
                repsMax = row.repsMax.toString(),
                kind = row.kind,
            )
        },
    )

    private fun Double.toDisplay(): String =
        if (this % 1.0 == 0.0) toLong().toString() else toString()
}

fun ruleDetailViewModelFactory(
    ruleId: Long,
    ruleRepository: ProgressionRuleRepository,
) = viewModelFactory {
    initializer { RuleDetailViewModel(ruleId, ruleRepository) }
}
