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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.myapplication.domain.model.SetKind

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
            TopAppBar(
                title = { Text(if (isNew) "Новое правило" else "Правило прогрессии") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Назад") } },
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
                label = { Text("Название правила") },
                singleLine = true,
                enabled = !form.isSaving,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = form.successes,
                onValueChange = onSuccessesChange,
                label = { Text("Полных тренировок для повышения") },
                singleLine = true,
                enabled = !form.isSaving,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
            )
            Text("Подходы правила", style = MaterialTheme.typography.titleSmall)
            Text(
                "Расчётный подход определяет успех и следующий максимальный вес; " +
                    "обычно это самый тяжёлый подход.",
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
            OutlinedButton(
                onClick = onAddRow,
                enabled = !form.isSaving,
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Добавить подход") }

            form.error?.let { error ->
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            Button(
                onClick = onSave,
                enabled = !form.isSaving,
                modifier = Modifier.fillMaxWidth(),
            ) { Text(if (form.isSaving) "Сохраняем…" else "Сохранить") }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Удалить правило?") },
            text = { Text("Правило будет удалено, если оно не используется упражнениями.") },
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
                Text("Подход ${index + 1}", style = MaterialTheme.typography.titleSmall)
                TextButton(onClick = onRemove, enabled = enabled) { Text("Убрать") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = row.percent,
                    onValueChange = { onChange(row.copy(percent = it)) },
                    label = { Text("Процент от максимума") },
                    supportingText = {
                        Text(
                            "Процент от максимального веса рабочего подхода; " +
                                "100 % — рабочий максимум",
                        )
                    },
                    singleLine = true,
                    enabled = enabled,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = row.reps,
                    onValueChange = { onChange(row.copy(reps = it)) },
                    label = { Text("Повторы") },
                    supportingText = {
                        Text("Число повторов, которое нужно выполнить в подходе")
                    },
                    singleLine = true,
                    enabled = enabled,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = row.kind == SetKind.REQUIRED,
                    onClick = { onKindChange(SetKind.REQUIRED) },
                    enabled = enabled,
                    label = { Text("Обязательный") },
                )
                FilterChip(
                    selected = row.kind == SetKind.CALCULATED,
                    onClick = { onKindChange(SetKind.CALCULATED) },
                    enabled = enabled,
                    label = { Text("Расчётный") },
                )
            }
        }
    }
}
