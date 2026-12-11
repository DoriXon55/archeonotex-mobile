package com.app.archeonotex.presentation.components.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextOverflow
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
import com.app.archeonotex.presentation.components.AppPrimaryButton
import com.app.archeonotex.presentation.components.AppTextButton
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
    val name = state.accountName ?: stringResource(Res.string.settings_account_unnamed)

    SettingsCard(modifier = modifier) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(spacing.medium),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Initials(name = name)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                state.accountEmail?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (state.isGoogleAccount) {
                AppTextButton(
                    text = stringResource(Res.string.settings_sign_out),
                    onClick = onSignOutClick,
                    enabled = !state.isSyncing && !state.isDeletingData
                )
            }
        }

        Text(
            text = stringResource(
                when {
                    state.sessionExpired -> Res.string.settings_account_session_expired
                    state.isGoogleAccount -> Res.string.settings_account_google
                    else -> Res.string.settings_account_local
                }
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = if (state.sessionExpired) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
        )

        state.accountProblem?.let { problem ->
            Text(
                text = stringResource(problem.toUiText()),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }

        if (!state.isGoogleAccount || state.sessionExpired) {
            AppPrimaryButton(
                text = stringResource(
                    if (state.isSigningIn) Res.string.settings_sign_in_running else Res.string.settings_sign_in
                ),
                onClick = onSignInClick,
                enabled = !state.isDeletingData,
                loading = state.isSigningIn,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun Initials(name: String) {
    val initials = name.split(' ', '-')
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifEmpty { "?" }

    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clearAndSetSemantics { },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}