package com.example.myapplication.ui.history

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.myapplication.R
import com.example.myapplication.domain.history.CompletedSessionSummary
import com.example.myapplication.ui.components.AppTopBar
import com.example.myapplication.ui.components.ConfirmDialog
import com.example.myapplication.ui.components.IconAction

@Composable
fun CompletedWorkoutsScreen(
    sessions: List<CompletedSessionSummary>,
    message: String?,
    onMessageShown: () -> Unit,
    onDeleteSession: (Long) -> Unit,
    onSessionClick: (Long) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var menuSession by remember { mutableStateOf<CompletedSessionSummary?>(null) }
    var deletingSession by remember { mutableStateOf<CompletedSessionSummary?>(null) }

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
                title = stringResource(R.string.title_completed_workouts),
                onBack = onBack,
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
            if (sessions.isEmpty()) {
                Text(
                    text = stringResource(R.string.empty_completed_workouts),
                    style = MaterialTheme.typography.bodyMedium,
                )
            } else {
                sessions.forEach { session ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .clickable { onSessionClick(session.sessionId) },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                session.workoutName,
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(session.localDate, style = MaterialTheme.typography.bodySmall)
                        }
                        Box {
                            IconAction(
                                onClick = { menuSession = session },
                                iconRes = R.drawable.ic_more_horiz,
                                contentDescription = stringResource(
                                    R.string.cd_completed_workout_menu,
                                    session.workoutName,
                                ),
                            )
                            DropdownMenu(
                                expanded = menuSession?.sessionId == session.sessionId,
                                onDismissRequest = { menuSession = null },
                            ) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = stringResource(R.string.action_delete),
                                            color = MaterialTheme.colorScheme.error,
                                        )
                                    },
                                    onClick = {
                                        menuSession = null
                                        deletingSession = session
                                    },
                                )
                            }
                        }
                    }
                    HorizontalDivider()
                }
            }
        }
    }

    deletingSession?.let { session ->
        ConfirmDialog(
            title = stringResource(R.string.completed_workout_delete_title),
            text = stringResource(R.string.completed_workout_delete_text),
            confirmLabel = stringResource(R.string.action_delete),
            onConfirm = {
                deletingSession = null
                onDeleteSession(session.sessionId)
            },
            onDismiss = { deletingSession = null },
        )
    }
}
