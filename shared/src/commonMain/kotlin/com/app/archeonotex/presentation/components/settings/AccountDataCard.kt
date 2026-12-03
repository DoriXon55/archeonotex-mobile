package com.app.archeonotex.presentation.components.settings

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.settings_data_description
import archeonotex.shared.generated.resources.settings_delete_account
import archeonotex.shared.generated.resources.settings_delete_account_needs_session
import archeonotex.shared.generated.resources.settings_delete_account_running
import archeonotex.shared.generated.resources.settings_delete_local
import archeonotex.shared.generated.resources.settings_delete_local_running
import com.app.archeonotex.domain.error.toUiText
import com.app.archeonotex.presentation.theme.AppTheme
import com.app.archeonotex.presentation.ui.settings.SettingsState
import org.jetbrains.compose.resources.stringResource

@Composable
fun AccountDataCard(
    state: SettingsState,
    onDeleteAccountClick: () -> Unit,
    onDeleteLocalDataClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val busy = state.isSyncing || state.isSigningIn || state.isDeletingData

    SettingsCard(modifier = modifier) {
        Text(
            text = stringResource(Res.string.settings_data_description),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        state.dataProblem?.let { problem ->
            Text(
                text = stringResource(problem.toUiText()),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }

        if (state.isGoogleAccount) {
            if (state.sessionExpired) {
                Text(
                    text = stringResource(Res.string.settings_delete_account_needs_session),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            DangerButton(
                label = stringResource(
                    if (state.isDeletingAccount) Res.string.settings_delete_account_running else Res.string.settings_delete_account
                ),
                isRunning = state.isDeletingAccount,
                enabled = !busy && !state.sessionExpired,
                onClick = onDeleteAccountClick,
            )
        }

        DangerButton(
            label = stringResource(
                if (state.isDeletingLocalData) Res.string.settings_delete_local_running else Res.string.settings_delete_local
            ),
            isRunning = state.isDeletingLocalData,
            enabled = !busy,
            onClick = onDeleteLocalDataClick,
        )
    }
}

@Composable
private fun DangerButton(
    label: String,
    isRunning: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val spacing = AppTheme.spacing
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().height(spacing.buttonHeight),
    ) {
        if (isRunning) {
            CircularProgressIndicator(
                modifier = Modifier.size(spacing.iconSmall),
                strokeWidth = 2.dp,
            )
            Spacer(Modifier.width(spacing.small))
        }
        Text(
            text = label,
            color = if (enabled) MaterialTheme.colorScheme.error else LocalContentColor.current,
        )
    }
}