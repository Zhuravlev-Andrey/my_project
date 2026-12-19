package com.example.myapplication.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.myapplication.R

@Composable
fun ConfirmDialog(
    title: String,
    text: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    dismissLabel: String = stringResource(R.string.action_cancel),
    destructive: Boolean = true,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = {
            if (destructive) {
                DestructiveButton(onClick = onConfirm) { Text(confirmLabel) }
            } else {
                PrimaryButton(onClick = onConfirm) { Text(confirmLabel) }
            }
        },
        dismissButton = {
            TextAction(onClick = onDismiss) { Text(dismissLabel) }
        },
    )
}
