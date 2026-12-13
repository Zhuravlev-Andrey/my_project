package com.example.myapplication.ui.progression

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.domain.catalog.ProgressionRuleSummary
import com.example.myapplication.domain.model.SetKind

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RuleListScreen(
    rules: List<ProgressionRuleSummary>,
    onBack: () -> Unit,
    onCreate: () -> Unit,
    onOpen: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Правила прогрессии") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Назад") } },
            )
        },
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            Button(
                onClick = onCreate,
                modifier = Modifier.fillMaxWidth().padding(16.dp),
            ) { Text("Создать правило") }

            if (rules.isEmpty()) {
                Text(
                    text = "Правил ещё нет. Создайте правило, чтобы упражнения прогрессировали.",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyMedium,
                )
            } else {
                LazyColumn(
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(rules, key = { it.id }) { rule ->
                        RuleCard(rule = rule, onClick = { onOpen(rule.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun RuleCard(rule: ProgressionRuleSummary, onClick: () -> Unit) {
    val calculatedPercent = rule.rows.firstOrNull { it.kind == SetKind.CALCULATED }?.percent
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(rule.name, style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Подходов: ${rule.setCount}, успехов: ${rule.successesRequired}" +
                    (calculatedPercent?.let { ", расчётный: ${formatPercent(it)}" } ?: ""),
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

private fun formatPercent(value: Double): String {
    val text = if (value % 1.0 == 0.0) value.toLong().toString() else value.toString()
    return "$text %"
}
