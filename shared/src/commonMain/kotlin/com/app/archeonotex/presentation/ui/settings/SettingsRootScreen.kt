package com.app.archeonotex.presentation.ui.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.app.archeonotex.presentation.util.rememberGoogleSignIn
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SettingsRootScreen(
    viewModel: SettingsViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    val launchGoogleSignIn = rememberGoogleSignIn { result ->
        viewModel.onAction(SettingsAction.OnGoogleSignInResult(result))
    }

    SettingsScreen(
        state = state,
        onAction = { action ->
            when (action) {
                SettingsAction.OnSignInClick -> {
                    viewModel.onAction(action)
                    launchGoogleSignIn()
                }
                else -> viewModel.onAction(action)
            }
        }
    )



}