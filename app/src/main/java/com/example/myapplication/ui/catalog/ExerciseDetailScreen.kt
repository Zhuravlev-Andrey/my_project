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
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import com.example.myapplication.ui.components.AppOutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.myapplication.R
import com.example.myapplication.domain.catalog.Machine
import com.example.myapplication.domain.catalog.ProgressionRuleSummary
import com.example.myapplication.domain.catalog.ProgressionRuleRow
import com.example.myapplication.domain.catalog.WeightOption
import com.example.myapplication.domain.history.ExerciseHistoryEntry
import com.example.myapplication.domain.model.SetKind
import com.example.myapplication.ui.components.AppTopBar
import com.example.myapplication.ui.components.ConfirmDialog
import com.example.myapplication.ui.components.ImeAwareFieldGroup
import com.example.myapplication.ui.components.PrimaryButton
import com.example.myapplication.ui.components.TextAction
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
    onOpenMachines: () -> Unit = {},
    onOpenRules: () -> Unit = {},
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
            AppTopBar(
                title = stringResource(if (isNew) R.string.title_new_exercise else R.string.title_exercise),
                onBack = onBack,
                actions = {
                    if (!isNew) {
                        TextAction(
                            onClick = { confirmDelete = true },
                            destructive = true,
                        ) { Text(stringResource(R.string.action_delete)) }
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
            ImeAwareFieldGroup(modifier = Modifier.fillMaxWidth()) {
                AppOutlinedTextField(
                    value = form.name,
                    onValueChange = onNameChange,
                    label = { Text(stringResource(R.string.label_name)) },
                    singleLine = true,
                    enabled = !form.isSaving,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            ImeAwareFieldGroup(modifier = Modifier.fillMaxWidth()) {
                AppOutlinedTextField(
                    value = form.technique,
                    onValueChange = onTechniqueChange,
                    label = { Text(stringResource(R.string.exercise_technique_label)) },
                    enabled = !form.isSaving,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            ImeAwareFieldGroup(modifier = Modifier.fillMaxWidth()) {
                AppOutlinedTextField(
                    value = form.restSeconds,
                    onValueChange = onRestSecondsChange,
                    label = { Text(stringResource(R.string.exercise_rest_label)) },
                    singleLine = true,
                    enabled = !form.isSaving,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            MachineSelector(
                machines = machines,
                selectedId = form.machineId,
                enabled = !form.isSaving,
                onSelect = onMachineChange,
                onOpenMachines = onOpenMachines,
            )

            RuleSelector(
                rules = rules,
                selectedId = form.progressionRuleId,
                enabled = !form.isSaving,
                onSelect = onRuleChange,
                onOpenRules = onOpenRules,
            )

            if (selectedRule != null) {
                RuleSummaryCard(selectedRule)
            } else {
                Text(
                    text = stringResource(R.string.exercise_no_rule_message),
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

            PrimaryButton(onClick = onSave, enabled = !form.isSaving) {
                Text(stringResource(if (form.isSaving) R.string.action_saving else R.string.action_save))
            }

            if (!isNew) {
                ExerciseHistorySection(entries = history, showEmpty = true)
            }
        }
    }

    if (confirmDelete) {
        ConfirmDialog(
            title = stringResource(R.string.exercise_delete_title),
            text = stringResource(R.string.exercise_delete_text),
            confirmLabel = stringResource(R.string.action_delete),
            onConfirm = {
                confirmDelete = false
                onDelete()
            },
            onDismiss = { confirmDelete = false },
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
    onOpenMachines: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val selected = machines.firstOrNull { it.id == selectedId }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { if (enabled) expanded = it },
    ) {
        AppOutlinedTextField(
            value = selected?.name ?: stringResource(R.string.exercise_pick_machine_hint),
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text(stringResource(R.string.label_machine)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("exercise_machine_selector")
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            if (machines.isEmpty()) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.machine_create_first)) },
                    onClick = {
                        expanded = false
                        onOpenMachines()
                    },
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
    onOpenRules: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val selected = rules.firstOrNull { it.id == selectedId }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { if (enabled) expanded = it },
    ) {
        AppOutlinedTextField(
            value = selected?.name ?: stringResource(R.string.exercise_no_rule_option),
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text(stringResource(R.string.label_rule)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("exercise_rule_selector")
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.exercise_no_rule_option)) },
                onClick = {
                    onSelect(null)
                    expanded = false
                },
            )
            if (rules.isEmpty()) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.rule_not_created)) },
                    onClick = {
                        expanded = false
                        onOpenRules()
                    },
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
            Text(stringResource(R.string.rule_summary_title), style = MaterialTheme.typography.titleSmall)
            val sets = pluralStringResource(R.plurals.set_count, rule.setCount, rule.setCount)
            Text(stringResource(R.string.workout_rule_summary_counts, sets, rule.successesRequired))
            HorizontalDivider()
            rule.rows.forEach { row -> RuleRowText(row) }
        }
    }
}

@Composable
private fun RuleRowText(row: ProgressionRuleRow) {
    val kind = stringResource(
        if (row.kind == SetKind.CALCULATED) R.string.rule_role_calc
        else R.string.rule_role_required,
    )
    val reps = pluralStringResource(R.plurals.rep_count, row.reps, row.reps)
    Text(
        text = stringResource(
            R.string.rule_row_summary,
            row.setNumber,
            formatPercent(row.percent),
            reps,
            kind,
        ),
        style = MaterialTheme.typography.bodySmall,
    )
}

private fun formatPercent(value: Double): String {
    val text = if (value % 1.0 == 0.0) value.toLong().toString() else value.toString()
    return "$text %"
}
