package com.app.archeonotex.presentation.components.settings

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.settings_sync_button
import archeonotex.shared.generated.resources.settings_sync_conflicts
import archeonotex.shared.generated.resources.settings_sync_conflicts_hint
import archeonotex.shared.generated.resources.settings_sync_last
import archeonotex.shared.generated.resources.settings_sync_needs_google
import archeonotex.shared.generated.resources.settings_sync_never
import archeonotex.shared.generated.resources.settings_sync_pending
import archeonotex.shared.generated.resources.settings_sync_rejected
import archeonotex.shared.generated.resources.settings_sync_rejected_hint
import archeonotex.shared.generated.resources.settings_sync_running
import com.app.archeonotex.presentation.components.AppPrimaryButton
import com.app.archeonotex.presentation.ui.settings.SettingsState
import com.app.archeonotex.presentation.ui.settings.toSyncTimeText
import org.jetbrains.compose.resources.stringResource

@Composable
fun SyncCard(
    state: SettingsState,
    onSyncClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SettingsCard(modifier = modifier) {
        InfoRow(
            label = stringResource(Res.string.settings_sync_pending),
            value = state.pendingCount.toString(),
        )
        InfoRow(
            label = stringResource(Res.string.settings_sync_last),
            value = state.lastSyncAt?.toSyncTimeText() ?: stringResource(Res.string.settings_sync_never),
        )
        if (state.rejectedCount > 0) {
            AttentionRow(
                label = stringResource(Res.string.settings_sync_rejected),
                count = state.rejectedCount,
                hint = stringResource(Res.string.settings_sync_rejected_hint),
                color = MaterialTheme.colorScheme.error,
            )
        }
        if (state.conflictCount > 0) {
            AttentionRow(
                label = stringResource(Res.string.settings_sync_conflicts),
                count = state.conflictCount,
                hint = stringResource(Res.string.settings_sync_conflicts_hint),
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        SyncResult(report = state.lastReport, at = state.lastReportAt)

        if (!state.canSync) {
            Text(
                text = stringResource(Res.string.settings_sync_needs_google),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        AppPrimaryButton(
            text = stringResource(
                if (state.isSyncing) Res.string.settings_sync_running else Res.string.settings_sync_button
            ),
            icon = Icons.Outlined.Sync,
            onClick = onSyncClick,
            enabled = state.canSync,
            loading = state.isSyncing,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}