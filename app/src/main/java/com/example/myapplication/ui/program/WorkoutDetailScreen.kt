package com.example.myapplication.ui.program

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.unit.dp
import com.example.myapplication.R
import com.example.myapplication.domain.program.WorkoutDetail
import com.example.myapplication.domain.program.WorkoutExerciseItem
import com.example.myapplication.ui.components.AppTopBar
import com.example.myapplication.ui.components.ConfirmDialog
import com.example.myapplication.ui.components.IconAction
import com.example.myapplication.ui.components.ImeAwareFieldGroup
import com.example.myapplication.ui.components.TextAction

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutDetailScreen(
    workout: WorkoutDetail?,
    form: WorkoutDetailFormState,
    message: String?,
    onMessageShown: () -> Unit,
    onBack: () -> Unit,
    onNameChange: (String) -> Unit,
    onSaveName: () -> Unit,
    onAddExercise: () -> Unit,
    onEditExercise: (Long) -> Unit,
    onRemoveExercise: (Long) -> Unit,
    onMoveExercise: (Long, Int) -> Unit,
    onDeleteWorkout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var menuExercise by remember { mutableStateOf<WorkoutExerciseItem?>(null) }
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
                title = stringResource(R.string.title_workout),
                onBack = onBack,
                actions = {
                    TextAction(onClick = onSaveName) { Text(stringResource(R.string.action_save)) }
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
            form.error?.let { error ->
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(stringResource(R.string.nav_exercises), style = MaterialTheme.typography.titleMedium)
                TextAction(onClick = onAddExercise) { Text(stringResource(R.string.workout_add_exercise)) }
            }

            val exercises = workout?.exercises.orEmpty()
            if (exercises.isEmpty()) {
                Text(
                    text = stringResource(R.string.empty_workout_exercises),
                    style = MaterialTheme.typography.bodyMedium,
                )
            } else {
                exercises.forEachIndexed { index, item ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onEditExercise(item.exerciseId) },
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${index + 1}. ${item.name}",
                                    style = MaterialTheme.typography.bodyLarge,
                                )
                                Text(
                                    text = item.progressionRuleName ?: stringResource(R.string.workout_no_rule),
                                    style = MaterialTheme.typography.bodySmall,
                                )
                                if (item.machineName.isNotBlank()) {
                                    Text(
                                        text = stringResource(R.string.exercise_machine_label, item.machineName),
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                            }
                            Box {
                                IconAction(
                                    onClick = { menuExercise = item },
                                    iconRes = R.drawable.ic_more_vert,
                                    contentDescription = stringResource(
                                        R.string.cd_exercise_menu,
                                        item.name,
                                    ),
                                )
                                DropdownMenu(
                                    expanded = menuExercise?.id == item.id,
                                    onDismissRequest = { menuExercise = null },
                                ) {
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = stringResource(R.string.action_remove),
                                                color = MaterialTheme.colorScheme.error,
                                            )
                                        },
                                        onClick = {
                                            menuExercise = null
                                            onRemoveExercise(item.id)
                                        },
                                    )
                                }
                            }
                        }
                        HorizontalDivider()
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            TextAction(onClick = { confirmDelete = true }, destructive = true) {
                Text(stringResource(R.string.action_delete_workout))
            }
        }
    }

    if (confirmDelete) {
        ConfirmDialog(
            title = stringResource(R.string.workout_delete_title),
            text = stringResource(R.string.workout_delete_text),
            confirmLabel = stringResource(R.string.action_delete),
            onConfirm = {
                confirmDelete = false
                onDeleteWorkout()
            },
            onDismiss = { confirmDelete = false },
        )
    }
}
