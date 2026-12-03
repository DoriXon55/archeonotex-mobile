package com.app.archeonotex.presentation.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.conflicts_open
import archeonotex.shared.generated.resources.nav_settings
import archeonotex.shared.generated.resources.settings_section_account
import archeonotex.shared.generated.resources.settings_section_drive
import archeonotex.shared.generated.resources.settings_section_sync
import com.app.archeonotex.data.sync.SyncReport
import com.app.archeonotex.data.sync.SyncStats
import com.app.archeonotex.presentation.components.settings.AccountCard
import com.app.archeonotex.presentation.components.settings.DrivePhotosCard
import com.app.archeonotex.presentation.components.settings.SettingsSection
import com.app.archeonotex.presentation.components.settings.SignOutDialog
import com.app.archeonotex.presentation.components.settings.SyncCard
import com.app.archeonotex.presentation.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Instant


@Preview
@Composable

private fun SettingsScreenPreview() {
    AppTheme {
        SettingsScreen(
            state = SettingsState(
                isLoading = false,
                accountName = "Anna Kowalska",
                accountEmail = "anna@example.com",
                isGoogleAccount = true,
                canSync = true,
                pendingCount = 3,
                conflictCount = 1,
                lastSyncAt = Instant.fromEpochMilliseconds(1_760_000_000_000),
                lastReport = SyncReport.Done(SyncStats(pushed = 3, pulled = 5)),
                lastReportAt = Instant.fromEpochMilliseconds(1_760_000_100_000),
            ),
            onAction = {},
        )
    }
}



@Composable
fun SettingsScreen(
    state: SettingsState,
    onAction: (SettingsAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = AppTheme.spacing

    Scaffold(
        modifier, containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        if (state.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) { CircularProgressIndicator() }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = spacing.screenHorizontal),
                verticalArrangement = Arrangement.spacedBy(spacing.large),
            ) {
                Text(
                    text = stringResource(Res.string.nav_settings),
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = spacing.large),
                )

                SettingsSection(title = stringResource(Res.string.settings_section_account)) {
                    AccountCard(
                        state = state,
                        onSignInClick = { onAction(SettingsAction.OnSignInClick) },
                        onSignOutClick = { onAction(SettingsAction.OnSignOutClick) },
                    )
                }


                SettingsSection(title = stringResource(Res.string.settings_section_sync)) {
                    SyncCard(
                        state = state,
                        onSyncClick = { onAction(SettingsAction.OnSyncNowClick) })
                    if (state.conflictCount > 0) {
                        OutlinedButton(
                            onClick = { onAction(SettingsAction.OnOpenConflictsClick) },
                            modifier = Modifier.fillMaxWidth().padding(top = spacing.small),
                        ) {
                            Text(stringResource(Res.string.conflicts_open, state.conflictCount.toString()))
                        }
                    }
                }

                SettingsSection(title = stringResource(Res.string.settings_section_drive)) {
                    DrivePhotosCard(
                        state = state,
                        onConnectClick = { onAction(SettingsAction.OnConnectDriveClick) },
                        onDisconnectClick = { onAction(SettingsAction.OnDisconnectDriveClick) },
                    )
                }

                Spacer(Modifier.height(spacing.large))


            }

            if (state.showSignOutDialog) {
                SignOutDialog(
                    pendingCount = state.pendingCount,
                    onConfirm = { onAction(SettingsAction.OnSignOutConfirm) },
                    onDismiss = { onAction(SettingsAction.OnSignOutDismiss) },
                )
            }
        }
    }
}