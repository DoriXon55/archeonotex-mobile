package com.app.archeonotex.presentation.ui.reminder.create

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CreateReminderRootScreen(
    onNavigateBack: () -> Unit,
    viewModel: CreateReminderViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                CreateReminderEvent.Saved, CreateReminderEvent.Close -> onNavigateBack()
            }
        }
    }

    CreateReminderScreen(
        state = state,
        onAction = viewModel::onAction,
        onBackClick = onNavigateBack,
    )
}