package com.app.archeonotex.presentation.components.settings

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.drive_all_uploaded
import archeonotex.shared.generated.resources.drive_connect
import archeonotex.shared.generated.resources.drive_connecting
import archeonotex.shared.generated.resources.drive_disconnect
import archeonotex.shared.generated.resources.drive_last_failed
import archeonotex.shared.generated.resources.drive_last_uploaded
import archeonotex.shared.generated.resources.drive_needs_google
import archeonotex.shared.generated.resources.drive_off_description
import archeonotex.shared.generated.resources.drive_on_description
import archeonotex.shared.generated.resources.drive_pending
import archeonotex.shared.generated.resources.drive_reconnect
import archeonotex.shared.generated.resources.drive_uploading
import com.app.archeonotex.domain.photo.DriveProblem
import com.app.archeonotex.presentation.components.photos.toUiText
import com.app.archeonotex.presentation.theme.AppTheme
import com.app.archeonotex.presentation.ui.settings.SettingsState
import org.jetbrains.compose.resources.stringResource

@Composable
fun DrivePhotosCard(
    state: SettingsState,
    onConnectClick: () -> Unit,
    onDisconnectClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = AppTheme.spacing
    val drive = state.drive

    SettingsCard(modifier = modifier) {
        if (!state.isGoogleAccount) {
            Secondary(stringResource(Res.string.drive_needs_google))
            return@SettingsCard
        }

        if (!drive.isEnabled) {
            Secondary(stringResource(Res.string.drive_off_description))
            state.driveProblem?.let { ErrorText(stringResource(it.toUiText())) }
            ConnectButton(isConnecting = state.isConnectingDrive, label = stringResource(Res.string.drive_connect), onClick = onConnectClick)
            return@SettingsCard
        }

        Secondary(stringResource(Res.string.drive_on_description))
        drive.accountEmail?.let {
            Text(text = it, style = MaterialTheme.typography.bodyMedium)
        }
        Text(
            text = when {
                drive.isRunning -> stringResource(Res.string.drive_uploading)
                drive.pendingCount > 0 -> stringResource(Res.string.drive_pending, drive.pendingCount.toString())
                else -> stringResource(Res.string.drive_all_uploaded)
            },
            style = MaterialTheme.typography.bodyMedium,
        )

        val last = drive.lastResult
        if (last != null && !drive.isRunning) {
            if (last.uploaded > 0) Secondary(stringResource(Res.string.drive_last_uploaded, last.uploaded.toString()))
            if (last.failed > 0) ErrorText(stringResource(Res.string.drive_last_failed, last.failed.toString()))
            last.problem?.let { ErrorText(stringResource(it.toUiText())) }
        }
        state.driveProblem?.let { ErrorText(stringResource(it.toUiText())) }

        val needsConsent = last?.problem == DriveProblem.NEEDS_CONSENT || state.driveProblem == DriveProblem.NEEDS_CONSENT
        if (needsConsent) {
            ConnectButton(isConnecting = state.isConnectingDrive, label = stringResource(Res.string.drive_reconnect), onClick = onConnectClick)
        }

        OutlinedButton(
            onClick = onDisconnectClick,
            enabled = !drive.isRunning && !state.isConnectingDrive,
            modifier = Modifier.fillMaxWidth().height(spacing.buttonHeight),
        ) {
            Text(stringResource(Res.string.drive_disconnect))
        }
    }
}

@Composable
private fun ConnectButton(isConnecting: Boolean, label: String, onClick: () -> Unit) {
    val spacing = AppTheme.spacing
    Button(
        onClick = onClick,
        enabled = !isConnecting,
        modifier = Modifier.fillMaxWidth().height(spacing.buttonHeight),
    ) {
        if (isConnecting) {
            CircularProgressIndicator(
                modifier = Modifier.size(spacing.iconSmall),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onPrimary,
            )
            Spacer(Modifier.width(spacing.small))
            Text(stringResource(Res.string.drive_connecting))
        } else {
            Text(label)
        }
    }
}

@Composable
private fun Secondary(text: String) {
    Text(text = text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun ErrorText(text: String) {
    Text(text = text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
}