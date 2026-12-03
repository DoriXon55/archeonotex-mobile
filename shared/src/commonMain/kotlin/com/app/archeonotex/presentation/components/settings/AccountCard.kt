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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.settings_account_google
import archeonotex.shared.generated.resources.settings_account_local
import archeonotex.shared.generated.resources.settings_account_session_expired
import archeonotex.shared.generated.resources.settings_account_unnamed
import archeonotex.shared.generated.resources.settings_sign_in
import archeonotex.shared.generated.resources.settings_sign_in_running
import archeonotex.shared.generated.resources.settings_sign_out
import com.app.archeonotex.domain.error.toUiText
import com.app.archeonotex.presentation.theme.AppTheme
import com.app.archeonotex.presentation.ui.settings.SettingsState
import org.jetbrains.compose.resources.stringResource

@Composable
fun AccountCard(
    state: SettingsState,
    onSignInClick: () -> Unit,
    onSignOutClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = AppTheme.spacing

    SettingsCard(modifier = modifier) {
        Text(
            text = state.accountName ?: stringResource(Res.string.settings_account_unnamed),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
        state.accountEmail?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            text = stringResource(
                when {
                    state.sessionExpired -> Res.string.settings_account_session_expired
                    state.isGoogleAccount -> Res.string.settings_account_google
                    else -> Res.string.settings_account_local
                }
            ),
            style = MaterialTheme.typography.bodySmall,
            color = if (state.sessionExpired) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
        )

        state.accountProblem?.let { problem ->
            Text(
                text = stringResource(problem.toUiText()),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }

        if (!state.isGoogleAccount || state.sessionExpired) {
            Button(
                onClick = onSignInClick,
                enabled = !state.isSigningIn && !state.isDeletingData,
                modifier = Modifier.fillMaxWidth().height(spacing.buttonHeight),
            ) {
                if (state.isSigningIn) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(spacing.iconSmall),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                    Spacer(Modifier.width(spacing.small))
                    Text(stringResource(Res.string.settings_sign_in_running))
                } else {
                    Text(stringResource(Res.string.settings_sign_in))
                }
            }
        }

        if (state.isGoogleAccount) {
            OutlinedButton(
                onClick = onSignOutClick,
                enabled = !state.isSyncing && !state.isDeletingData,
                modifier = Modifier.fillMaxWidth().height(spacing.buttonHeight),
            ) {
                Text(stringResource(Res.string.settings_sign_out))
            }
        }
    }
}