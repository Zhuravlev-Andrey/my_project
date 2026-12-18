package com.example.myapplication.ui.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.myapplication.R
import com.example.myapplication.domain.catalog.Machine
import com.example.myapplication.domain.catalog.ProgressionRuleSummary
import com.example.myapplication.domain.catalog.ProgressionRuleRow
import com.example.myapplication.domain.catalog.WeightOption
import com.example.myapplication.domain.history.ExerciseHistoryEntry
import com.example.myapplication.domain.model.SetKind
import com.example.myapplication.ui.history.ExerciseHistorySection

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseDetailScreen(
    isNew: Boolean,
    form: ExerciseFormState,
    machines: List<Machine>,
    rules: List<ProgressionRuleSummary>,
    weightOptions: List<WeightOption>? = null,
    history: List<ExerciseHistoryEntry> = emptyList(),
    message: String?,
    onMessageShown: () -> Unit,
    onBack: () -> Unit,
    onNameChange: (String) -> Unit,
    onTechniqueChange: (String) -> Unit,
    onRestSecondsChange: (String) -> Unit,
    onMachineChange: (Long) -> Unit,
    onRuleChange: (Long?) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var confirmDelete by remember { mutableStateOf(false) }
    val selectedRule = rules.firstOrNull { it.id == form.progressionRuleId }
    val noWeightGridForRule = form.progressionRuleId != null &&
        form.machineId != 0L &&
        weightOptions?.isEmpty() == true

    LaunchedEffect(message) {
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            onMessageShown()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(if (isNew) "Новое упражнение" else "Упражнение") },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("Назад") }
                },
                actions = {
                    if (!isNew) {
                        TextButton(onClick = { confirmDelete = true }) { Text("Удалить") }
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = form.name,
                onValueChange = onNameChange,
                label = { Text("Название") },
                singleLine = true,
                enabled = !form.isSaving,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = form.technique,
                onValueChange = onTechniqueChange,
                label = { Text("Техника (необязательно)") },
                enabled = !form.isSaving,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = form.restSeconds,
                onValueChange = onRestSecondsChange,
                label = { Text("Отдых, секунд") },
                singleLine = true,
                enabled = !form.isSaving,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
            )

            MachineSelector(
                machines = machines,
                selectedId = form.machineId,
                enabled = !form.isSaving,
                onSelect = onMachineChange,
            )

            RuleSelector(
                rules = rules,
                selectedId = form.progressionRuleId,
                enabled = !form.isSaving,
                onSelect = onRuleChange,
            )

            if (selectedRule != null) {
                RuleSummaryCard(selectedRule)
            } else {
                Text(
                    text = "Правило не выбрано. Упражнение будет без правила прогрессии.",
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            if (noWeightGridForRule) {
                Text(
                    text = stringResource(R.string.warning_no_weight_grid),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            form.error?.let { error ->
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            Button(onClick = onSave, enabled = !form.isSaving) {
                Text(if (form.isSaving) "Сохраняем…" else "Сохранить")
            }

            if (!isNew) {
                ExerciseHistorySection(entries = history, showEmpty = true)
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Удалить упражнение?") },
            text = {
                Text(
                    "Упражнение будет удалено из справочника и тренировок. " +
                        "История тренировок сохранится.",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmDelete = false
                        onDelete()
                    },
                ) { Text("Удалить") }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("Отмена") }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MachineSelector(
    machines: List<Machine>,
    selectedId: Long,
    enabled: Boolean,
    onSelect: (Long) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val selected = machines.firstOrNull { it.id == selectedId }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { if (enabled) expanded = it },
    ) {
        OutlinedTextField(
            value = selected?.name ?: "Выберите тренажёр",
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text("Тренажёр") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            if (machines.isEmpty()) {
                DropdownMenuItem(
                    text = { Text("Сначала создайте тренажёр") },
                    onClick = { expanded = false },
                )
            }
            machines.forEach { machine ->
                DropdownMenuItem(
                    text = { Text(machine.name) },
                    onClick = {
                        onSelect(machine.id)
                        expanded = false
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RuleSelector(
    rules: List<ProgressionRuleSummary>,
    selectedId: Long?,
    enabled: Boolean,
    onSelect: (Long?) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val selected = rules.firstOrNull { it.id == selectedId }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { if (enabled) expanded = it },
    ) {
        OutlinedTextField(
            value = selected?.name ?: "Без правила",
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text("Правило прогрессии") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            DropdownMenuItem(
                text = { Text("Без правила") },
                onClick = {
                    onSelect(null)
                    expanded = false
                },
            )
            if (rules.isEmpty()) {
                DropdownMenuItem(
                    text = { Text("Правила ещё не созданы") },
                    onClick = { expanded = false },
                )
            }
            rules.forEach { rule ->
                DropdownMenuItem(
                    text = { Text(rule.name) },
                    onClick = {
                        onSelect(rule.id)
                        expanded = false
                    },
                )
            }
        }
    }
}

@Composable
private fun RuleSummaryCard(rule: ProgressionRuleSummary) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text("Сводка правила", style = MaterialTheme.typography.titleSmall)
            Text("Подходов: ${rule.setCount}, успехов: ${rule.successesRequired}")
            HorizontalDivider()
            rule.rows.forEach { row -> RuleRowText(row) }
        }
    }
}

@Composable
private fun RuleRowText(row: ProgressionRuleRow) {
    val kind = if (row.kind == SetKind.CALCULATED) "расчётный" else "обязательный"
    Text(
        text = "${row.setNumber}. ${formatPercent(row.percent)} · ${row.reps} " +
            "повторов · $kind",
        style = MaterialTheme.typography.bodySmall,
    )
}

private fun formatPercent(value: Double): String {
    val text = if (value % 1.0 == 0.0) value.toLong().toString() else value.toString()
    return "$text %"
}
