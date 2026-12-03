package com.app.archeonotex.presentation.components.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.settings_data_cancel
import archeonotex.shared.generated.resources.settings_delete_account_confirm
import archeonotex.shared.generated.resources.settings_delete_account_drive
import archeonotex.shared.generated.resources.settings_delete_account_keep_local
import archeonotex.shared.generated.resources.settings_delete_account_message
import archeonotex.shared.generated.resources.settings_delete_account_title
import archeonotex.shared.generated.resources.settings_delete_local_confirm
import archeonotex.shared.generated.resources.settings_delete_local_message
import archeonotex.shared.generated.resources.settings_delete_local_pending
import archeonotex.shared.generated.resources.settings_delete_local_synced
import archeonotex.shared.generated.resources.settings_delete_local_title
import archeonotex.shared.generated.resources.settings_delete_local_unsynced
import com.app.archeonotex.presentation.theme.AppTheme
import org.jetbrains.compose.resources.stringResource

@Composable
fun DeleteServerAccountDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.settings_delete_account_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.small)) {
                Text(stringResource(Res.string.settings_delete_account_message))
                Text(stringResource(Res.string.settings_delete_account_keep_local))
                Text(stringResource(Res.string.settings_delete_account_drive))
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(Res.string.settings_delete_account_confirm), color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(Res.string.settings_data_cancel)) }
        },
    )
}

@Composable
fun DeleteLocalDataDialog(
    isGoogleAccount: Boolean,
    pendingCount: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.settings_delete_local_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.small)) {
                Text(stringResource(Res.string.settings_delete_local_message))
                if (isGoogleAccount) {
                    Text(stringResource(Res.string.settings_delete_local_synced))
                    if (pendingCount > 0) {
                        Text(
                            text = stringResource(Res.string.settings_delete_local_pending, pendingCount.toString()),
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                } else {
                    Text(
                        text = stringResource(Res.string.settings_delete_local_unsynced),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(Res.string.settings_delete_local_confirm), color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(Res.string.settings_data_cancel)) }
        },
    )
}