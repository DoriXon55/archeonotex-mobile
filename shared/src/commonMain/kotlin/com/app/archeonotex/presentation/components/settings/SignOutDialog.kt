package com.app.archeonotex.presentation.components.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.settings_sign_out_cancel
import archeonotex.shared.generated.resources.settings_sign_out_confirm
import archeonotex.shared.generated.resources.settings_sign_out_message
import archeonotex.shared.generated.resources.settings_sign_out_pending
import archeonotex.shared.generated.resources.settings_sign_out_title
import com.app.archeonotex.presentation.theme.AppTheme
import org.jetbrains.compose.resources.stringResource


@Composable
fun SignOutDialog(
    pendingCount: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.settings_sign_out_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.small)) {
                Text(stringResource(Res.string.settings_sign_out_message))
                if (pendingCount > 0) {
                    Text(stringResource(Res.string.settings_sign_out_pending, pendingCount.toString()))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(stringResource(Res.string.settings_sign_out_confirm)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(Res.string.settings_sign_out_cancel)) }
        },
    )
}