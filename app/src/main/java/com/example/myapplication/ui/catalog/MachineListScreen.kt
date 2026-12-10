package com.example.myapplication.ui.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import com.example.myapplication.domain.catalog.Machine

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MachineListScreen(
    uiState: MachineListUiState,
    formState: MachineFormState,
    showForm: Boolean,
    onAddClick: () -> Unit,
    onDismissForm: () -> Unit,
    onNameChange: (String) -> Unit,
    onBaseWeightChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text("Тренажёры") }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = onAddClick) {
                Text("Добавить")
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when (uiState) {
                MachineListUiState.Loading -> CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                )

                MachineListUiState.Empty -> Text(
                    text = "Пока нет тренажёров. Добавьте первый.",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp),
                )

                is MachineListUiState.Error -> Text(
                    text = uiState.message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp),
                )

                is MachineListUiState.Content -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(uiState.machines, key = { it.id }) { machine ->
                        MachineRow(machine)
                    }
                }
            }
        }
    }

    if (showForm) {
        MachineFormDialog(
            formState = formState,
            onNameChange = onNameChange,
            onBaseWeightChange = onBaseWeightChange,
            onNoteChange = onNoteChange,
            onSave = onSave,
            onDismiss = onDismissForm,
        )
    }
}

@Composable
private fun MachineRow(machine: Machine) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(machine.name, style = MaterialTheme.typography.titleMedium)
            Text(
                text = "база ${formatWeight(machine.baseWeightKg)}",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        machine.note?.let { note ->
            Text(
                text = note,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
        HorizontalDivider(modifier = Modifier.padding(top = 12.dp))
    }
}

@Composable
private fun MachineFormDialog(
    formState: MachineFormState,
    onNameChange: (String) -> Unit,
    onBaseWeightChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Новый тренажёр") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = formState.name,
                    onValueChange = onNameChange,
                    label = { Text("Название") },
                    singleLine = true,
                    enabled = !formState.isSaving,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = formState.baseWeight,
                    onValueChange = onBaseWeightChange,
                    label = { Text("Базовый вес, кг") },
                    singleLine = true,
                    enabled = !formState.isSaving,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = formState.note,
                    onValueChange = onNoteChange,
                    label = { Text("Заметка") },
                    enabled = !formState.isSaving,
                    modifier = Modifier.fillMaxWidth(),
                )
                formState.error?.let { error ->
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onSave, enabled = !formState.isSaving) {
                Text(if (formState.isSaving) "Сохраняем…" else "Сохранить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !formState.isSaving) {
                Text("Отмена")
            }
        },
    )
}

private fun formatWeight(value: Double): String {
    val text = if (value % 1.0 == 0.0) value.toLong().toString() else value.toString()
    return "$text кг"
}
