package com.app.archeonotex.presentation.components.settings

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.settings_account_google
import archeonotex.shared.generated.resources.settings_account_local
import archeonotex.shared.generated.resources.settings_account_unnamed
import com.app.archeonotex.presentation.ui.settings.SettingsState
import org.jetbrains.compose.resources.stringResource

@Composable
fun AccountCard(state: SettingsState, modifier: Modifier = Modifier) {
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
                if (state.isGoogleAccount) Res.string.settings_account_google else Res.string.settings_account_local
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
