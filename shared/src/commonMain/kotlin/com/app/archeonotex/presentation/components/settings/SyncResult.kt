package com.app.archeonotex.presentation.components.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.settings_sync_last_attempt
import archeonotex.shared.generated.resources.settings_sync_needs_google
import archeonotex.shared.generated.resources.settings_sync_result_busy
import archeonotex.shared.generated.resources.settings_sync_result_done
import archeonotex.shared.generated.resources.settings_sync_result_up_to_date
import com.app.archeonotex.data.sync.SyncReport
import com.app.archeonotex.data.sync.SyncStats
import com.app.archeonotex.data.sync.toUiText
import com.app.archeonotex.presentation.theme.AppTheme
import com.app.archeonotex.presentation.ui.settings.toSyncTimeText
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Instant

@Composable
fun SyncResult(report: SyncReport?, at: Instant?, modifier: Modifier = Modifier) {
    if (report == null) return

    val isFailure = report is SyncReport.Failed
    val message = when (report) {
        is SyncReport.Done ->
            if (report.stats.isNothingToReport()) stringResource(Res.string.settings_sync_result_up_to_date)
            else stringResource(
                Res.string.settings_sync_result_done,
                report.stats.pushed.toString(),
                report.stats.pulled.toString(),
            )
        is SyncReport.Failed -> stringResource(report.error.toUiText())
        SyncReport.Busy -> stringResource(Res.string.settings_sync_result_busy)
        SyncReport.Skipped -> stringResource(Res.string.settings_sync_needs_google)
    }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.extraSmall)) {
        if (at != null) {
            Text(
                text = stringResource(Res.string.settings_sync_last_attempt, at.toSyncTimeText()),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = if (isFailure) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
        )
    }
}
internal fun SyncStats.isNothingToReport(): Boolean = pushed + pulled + conflicts + rejected == 0
