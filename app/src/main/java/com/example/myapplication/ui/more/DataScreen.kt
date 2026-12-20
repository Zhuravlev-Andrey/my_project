package com.example.myapplication.ui.more

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.myapplication.R
import com.example.myapplication.ui.components.AppTopBar
import com.example.myapplication.ui.components.ConfirmDialog
import com.example.myapplication.ui.components.TextAction

private enum class DataAction {
    CLEAR_COMPLETED,
    CLEAR_BODY_WEIGHT,
    RESET_PROGRESS,
}

@Composable
fun DataScreen(
    completedSessionsCount: Int,
    message: String?,
    onMessageShown: () -> Unit,
    onExport: () -> Unit,
    onImport: () -> Unit,
    onConfirmImport: () -> Unit,
    onCancelImport: () -> Unit,
    onClearCompletedSessions: () -> Unit,
    onClearBodyWeights: () -> Unit,
    onResetProgress: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    isBusy: Boolean = false,
    pendingImportTotal: Int? = null,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var pendingAction by remember { mutableStateOf<DataAction?>(null) }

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
                title = stringResource(R.string.title_data),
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
        ) {
            Text(stringResource(R.string.data_local_only))
            Text(
                text = stringResource(R.string.data_backup_title),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 24.dp),
            )
            Text(
                text = stringResource(R.string.data_backup_description),
                modifier = Modifier.padding(top = 4.dp, bottom = 8.dp),
            )
            TextAction(
                onClick = onExport,
                modifier = Modifier.fillMaxWidth(),
                enabled = !isBusy,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_upload),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.data_export))
            }
            TextAction(
                onClick = onImport,
                modifier = Modifier.fillMaxWidth(),
                enabled = !isBusy,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_download),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.data_import))
            }
            if (isBusy) {
                Row(
                    modifier = Modifier.padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .size(24.dp)
                            .testTag("data_progress"),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.data_busy),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
            Text(
                text = stringResource(R.string.data_actions_title),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 24.dp),
            )
            TextAction(
                onClick = { pendingAction = DataAction.CLEAR_COMPLETED },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isBusy,
                destructive = true,
            ) { Text(stringResource(R.string.data_clear_completed)) }
            TextAction(
                onClick = { pendingAction = DataAction.CLEAR_BODY_WEIGHT },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isBusy,
                destructive = true,
            ) { Text(stringResource(R.string.data_clear_body_weight)) }
            TextAction(
                onClick = { pendingAction = DataAction.RESET_PROGRESS },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isBusy,
                destructive = true,
            ) { Text(stringResource(R.string.data_reset_progress)) }
        }
    }

    pendingAction?.let { action ->
        when (action) {
            DataAction.CLEAR_COMPLETED -> ConfirmDialog(
                title = stringResource(R.string.data_clear_completed_confirm_title),
                text = stringResource(
                    R.string.data_clear_completed_confirm_text,
                    completedSessionsCount,
                ),
                confirmLabel = stringResource(R.string.action_clear),
                onConfirm = {
                    pendingAction = null
                    onClearCompletedSessions()
                },
                onDismiss = { pendingAction = null },
            )

            DataAction.CLEAR_BODY_WEIGHT -> ConfirmDialog(
                title = stringResource(R.string.data_clear_body_weight_confirm_title),
                text = stringResource(R.string.data_clear_body_weight_confirm_text),
                confirmLabel = stringResource(R.string.action_clear),
                onConfirm = {
                    pendingAction = null
                    onClearBodyWeights()
                },
                onDismiss = { pendingAction = null },
            )

            DataAction.RESET_PROGRESS -> ConfirmDialog(
                title = stringResource(R.string.data_reset_progress_confirm_title),
                text = stringResource(R.string.data_reset_progress_confirm_text),
                confirmLabel = stringResource(R.string.action_reset),
                onConfirm = {
                    pendingAction = null
                    onResetProgress()
                },
                onDismiss = { pendingAction = null },
            )
        }
    }

    pendingImportTotal?.let { total ->
        ConfirmDialog(
            title = stringResource(R.string.data_import_confirm_title),
            text = stringResource(R.string.data_import_confirm_text, total),
            confirmLabel = stringResource(R.string.action_import),
            onConfirm = onConfirmImport,
            onDismiss = onCancelImport,
        )
    }
}
