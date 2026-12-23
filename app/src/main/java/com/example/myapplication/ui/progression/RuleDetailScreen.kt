package com.example.myapplication.ui.progression

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import com.example.myapplication.ui.components.AppOutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.myapplication.R
import com.example.myapplication.domain.model.SetKind
import com.example.myapplication.ui.components.AppTopBar
import com.example.myapplication.ui.components.ConfirmDialog
import com.example.myapplication.ui.components.ImeAwareFieldGroup
import com.example.myapplication.ui.components.PrimaryButton
import com.example.myapplication.ui.components.SecondaryButton
import com.example.myapplication.ui.components.TextAction

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RuleDetailScreen(
    isNew: Boolean,
    form: RuleFormState,
    message: String?,
    onMessageShown: () -> Unit,
    onBack: () -> Unit,
    onNameChange: (String) -> Unit,
    onSuccessesChange: (String) -> Unit,
    onRowChange: (Int, RuleRowFormState) -> Unit,
    onRowKindChange: (Int, SetKind) -> Unit,
    onAddRow: () -> Unit,
    onRemoveRow: (Int) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var confirmDelete by remember { mutableStateOf(false) }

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
                title = stringResource(if (isNew) R.string.title_new_rule else R.string.title_rule),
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
                    label = { Text(stringResource(R.string.rule_name_label)) },
                    singleLine = true,
                    enabled = !form.isSaving,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            ImeAwareFieldGroup(modifier = Modifier.fillMaxWidth()) {
                AppOutlinedTextField(
                    value = form.successes,
                    onValueChange = onSuccessesChange,
                    label = { Text(stringResource(R.string.rule_successes_label)) },
                    singleLine = true,
                    enabled = !form.isSaving,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Text(stringResource(R.string.rule_sets_title), style = MaterialTheme.typography.titleSmall)
            Text(
                stringResource(R.string.rule_calc_hint_text),
                style = MaterialTheme.typography.bodySmall,
            )
            form.rows.forEachIndexed { index, row ->
                RuleRowEditor(
                    index = index,
                    row = row,
                    enabled = !form.isSaving,
                    onChange = { onRowChange(index, it) },
                    onKindChange = { onRowKindChange(index, it) },
                    onRemove = { onRemoveRow(index) },
                )
            }
            SecondaryButton(
                onClick = onAddRow,
                enabled = !form.isSaving,
                modifier = Modifier.fillMaxWidth(),
            ) { Text(stringResource(R.string.session_add_set)) }

            form.error?.let { error ->
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            PrimaryButton(
                onClick = onSave,
                enabled = !form.isSaving,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(if (form.isSaving) R.string.action_saving else R.string.action_save))
            }
        }
    }

    if (confirmDelete) {
        ConfirmDialog(
            title = stringResource(R.string.rule_delete_title),
            text = stringResource(R.string.rule_delete_text),
            confirmLabel = stringResource(R.string.action_delete),
            onConfirm = {
                confirmDelete = false
                onDelete()
            },
            onDismiss = { confirmDelete = false },
        )
    }
}

@Composable
private fun RuleRowEditor(
    index: Int,
    row: RuleRowFormState,
    enabled: Boolean,
    onChange: (RuleRowFormState) -> Unit,
    onKindChange: (SetKind) -> Unit,
    onRemove: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(stringResource(R.string.rule_set_title, index + 1), style = MaterialTheme.typography.titleSmall)
                TextAction(onClick = onRemove, enabled = enabled) { Text(stringResource(R.string.action_remove)) }
            }
            ImeAwareFieldGroup(modifier = Modifier.fillMaxWidth()) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppOutlinedTextField(
                        value = row.percent,
                        onValueChange = { onChange(row.copy(percent = it)) },
                        label = { Text(stringResource(R.string.rule_percent_label)) },
                        supportingText = {
                            Text(stringResource(R.string.rule_percent_max_hint))
                        },
                        singleLine = true,
                        enabled = enabled,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                    )
                    AppOutlinedTextField(
                        value = row.reps,
                        onValueChange = { onChange(row.copy(reps = it)) },
                        label = { Text(stringResource(R.string.label_reps)) },
                        supportingText = {
                            Text(stringResource(R.string.rule_reps_hint))
                        },
                        singleLine = true,
                        enabled = enabled,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = row.kind == SetKind.REQUIRED,
                    onClick = { onKindChange(SetKind.REQUIRED) },
                    enabled = enabled,
                    label = { Text(stringResource(R.string.rule_role_required_chip)) },
                )
                FilterChip(
                    selected = row.kind == SetKind.CALCULATED,
                    onClick = { onKindChange(SetKind.CALCULATED) },
                    enabled = enabled,
                    label = { Text(stringResource(R.string.rule_role_calc_chip)) },
                )
            }
        }
    }
}
