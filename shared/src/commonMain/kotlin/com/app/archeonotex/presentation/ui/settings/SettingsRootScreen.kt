package com.app.archeonotex.presentation.ui.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.app.archeonotex.presentation.util.rememberDriveConsent
import com.app.archeonotex.presentation.util.rememberGoogleSignIn
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SettingsRootScreen(
    onNavigateToConflicts: () -> Unit,
    viewModel: SettingsViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    val launchGoogleSignIn = rememberGoogleSignIn { result ->
        viewModel.onAction(SettingsAction.OnGoogleSignInResult(result))
    }

    val launchDriveConsent = rememberDriveConsent { result ->
        viewModel.onAction(SettingsAction.OnDriveConsentResult(result))
    }

    SettingsScreen(
        state = state,
        onAction = { action ->
            when (action) {
                SettingsAction.OnSignInClick -> {
                    viewModel.onAction(action)
                    launchGoogleSignIn()
                }
                SettingsAction.OnOpenConflictsClick -> onNavigateToConflicts()
                SettingsAction.OnConnectDriveClick -> {
                    viewModel.onAction(action)
                    launchDriveConsent()
                }
                else -> viewModel.onAction(action)
            }
        }
    )



}