package com.example.myapplication.ui.progression

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.myapplication.domain.catalog.ProgressionRuleRepository
import com.example.myapplication.domain.catalog.ProgressionRuleSummary
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.launch

sealed interface RuleListEvent {
    data object Create : RuleListEvent
    data class Open(val ruleId: Long) : RuleListEvent
}

class RuleListViewModel(
    private val ruleRepository: ProgressionRuleRepository,
) : ViewModel() {

    val rules: StateFlow<List<ProgressionRuleSummary>> = ruleRepository.observeRules()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    private val _events = Channel<RuleListEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun create() {
        viewModelScope.launch { _events.send(RuleListEvent.Create) }
    }

    fun open(ruleId: Long) {
        viewModelScope.launch { _events.send(RuleListEvent.Open(ruleId)) }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}

fun ruleListViewModelFactory(
    ruleRepository: ProgressionRuleRepository,
) = viewModelFactory {
    initializer { RuleListViewModel(ruleRepository) }
}
