package com.example.myapplication.ui.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.myapplication.R
import com.example.myapplication.domain.catalog.WeightOption
import com.example.myapplication.ui.components.AppTopBar
import com.example.myapplication.ui.components.ConfirmDialog
import com.example.myapplication.ui.components.IconAction
import com.example.myapplication.ui.components.PrimaryButton
import com.example.myapplication.ui.components.TextAction
import com.example.myapplication.ui.theme.MyApplicationTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MachineDetailScreen(
    isNew: Boolean,
    form: MachineDetailFormState,
    weightOptions: List<WeightOption>,
    newWeight: String,
    weightError: String?,
    message: String?,
    onMessageShown: () -> Unit,
    onBack: () -> Unit,
    onNameChange: (String) -> Unit,
    onBaseWeightChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onSave: () -> Unit,
    onNewWeightChange: (String) -> Unit,
    onAddWeight: () -> Unit,
    onUpdateWeight: (Long, String) -> Unit,
    onDeleteWeight: (Long) -> Unit,
    onDeleteMachine: () -> Unit,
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
                title = stringResource(if (isNew) R.string.title_new_machine else R.string.title_machine),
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
            OutlinedTextField(
                value = form.name,
                onValueChange = onNameChange,
                label = { Text(stringResource(R.string.label_name)) },
                singleLine = true,
                enabled = !form.isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("machine_name_field")
                    .bringIntoViewOnIme(),
            )
            OutlinedTextField(
                value = form.baseWeight,
                onValueChange = onBaseWeightChange,
                label = { Text(stringResource(R.string.machine_base_weight_label)) },
                singleLine = true,
                enabled = !form.isSaving,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth().bringIntoViewOnIme(),
            )
            OutlinedTextField(
                value = form.note,
                onValueChange = onNoteChange,
                label = { Text(stringResource(R.string.machine_note_label)) },
                enabled = !form.isSaving,
                modifier = Modifier.fillMaxWidth().bringIntoViewOnIme(),
            )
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

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            Text(stringResource(R.string.machine_grid_title), style = MaterialTheme.typography.titleMedium)

            if (isNew) {
                Text(
                    text = stringResource(R.string.machine_grid_new_hint),
                    style = MaterialTheme.typography.bodyMedium,
                )
            } else {
                if (weightOptions.isEmpty()) {
                    Text(
                        text = stringResource(R.string.machine_grid_empty_hint),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                weightOptions.forEachIndexed { index, option ->
                    WeightOptionRow(
                        option = option,
                        number = index + 1,
                        onUpdate = { value -> onUpdateWeight(option.id, value) },
                        onDelete = { onDeleteWeight(option.id) },
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = newWeight,
                        onValueChange = onNewWeightChange,
                        label = { Text(stringResource(R.string.machine_new_step_label)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("new_weight_option_field")
                            .bringIntoViewOnIme(),
                    )
                    PrimaryButton(onClick = onAddWeight) { Text(stringResource(R.string.action_add)) }
                }
                weightError?.let { error ->
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
    }

    if (confirmDelete) {
        ConfirmDialog(
            title = stringResource(R.string.machine_delete_title),
            text = stringResource(R.string.machine_delete_text),
            confirmLabel = stringResource(R.string.action_delete),
            onConfirm = {
                confirmDelete = false
                onDeleteMachine()
            },
            onDismiss = { confirmDelete = false },
        )
    }
}

@Composable
private fun Modifier.bringIntoViewOnIme(): Modifier {
    val requester = remember { BringIntoViewRequester() }
    val imeBottom = WindowInsets.ime.getBottom(LocalDensity.current)
    var focused by remember { mutableStateOf(false) }
    LaunchedEffect(imeBottom, focused) {
        if (focused && imeBottom > 0) {
            requester.bringIntoView()
        }
    }
    return this
        .onFocusChanged { focused = it.isFocused }
        .bringIntoViewRequester(requester)
}

@Composable
private fun WeightOptionRow(
    option: WeightOption,
    number: Int,
    onUpdate: (String) -> Unit,
    onDelete: () -> Unit,
) {
    val initial = MachineDetailViewModel.formatWeight(option.valueKg)
    var value by remember(option.id, option.valueKg) { mutableStateOf(initial) }
    var wasFocused by remember(option.id) { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = { value = it },
            label = { Text(stringResource(R.string.machine_step_label, number)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
            modifier = Modifier
                .weight(1f)
                .testTag("weight_option_field_$number")
                .bringIntoViewOnIme()
                .onFocusChanged { state ->
                    if (wasFocused && !state.isFocused && value != initial) {
                        onUpdate(value)
                    }
                    wasFocused = state.isFocused
                },
        )
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.size(48.dp),
        ) {
            IconAction(
                onClick = onDelete,
                iconRes = R.drawable.ic_delete,
                contentDescription = stringResource(R.string.cd_delete_weight_step, number),
                modifier = Modifier.testTag("weight_option_delete_$number"),
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun MachineWeightGridPreview() {
    MyApplicationTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            WeightOptionRow(
                option = WeightOption(id = 1, machineId = 1, valueKg = 20.0, position = 1),
                number = 1,
                onUpdate = {},
                onDelete = {},
            )
            WeightOptionRow(
                option = WeightOption(id = 2, machineId = 1, valueKg = 25.0, position = 2),
                number = 2,
                onUpdate = {},
                onDelete = {},
            )
        }
    }
}
