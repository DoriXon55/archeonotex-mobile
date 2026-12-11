package com.app.archeonotex.presentation.components.settings

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.PhonelinkErase
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.settings_data_description
import archeonotex.shared.generated.resources.settings_delete_account
import archeonotex.shared.generated.resources.settings_delete_account_needs_session
import archeonotex.shared.generated.resources.settings_delete_account_running
import archeonotex.shared.generated.resources.settings_delete_local
import archeonotex.shared.generated.resources.settings_delete_local_running
import com.app.archeonotex.domain.error.toUiText
import com.app.archeonotex.presentation.components.AppDangerButton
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
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }

        if (state.isGoogleAccount) {
            if (state.sessionExpired) {
                Text(
                    text = stringResource(Res.string.settings_delete_account_needs_session),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            AppDangerButton(
                text = stringResource(
                    if (state.isDeletingAccount) Res.string.settings_delete_account_running else Res.string.settings_delete_account
                ),
                icon = Icons.Outlined.DeleteOutline,
                loading = state.isDeletingAccount,
                enabled = !busy && !state.sessionExpired,
                onClick = onDeleteAccountClick,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        AppDangerButton(
            text = stringResource(
                if (state.isDeletingLocalData) Res.string.settings_delete_local_running else Res.string.settings_delete_local
            ),
            icon = Icons.Outlined.PhonelinkErase,
            loading = state.isDeletingLocalData,
            enabled = !busy,
            onClick = onDeleteLocalDataClick,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}