package com.app.archeonotex.presentation.ui.conflicts

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ConflictsRootScreen(
    onNavigateBack: () -> Unit,
    viewModel: ConflictsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ConflictsScreen(state = state, onAction = viewModel::onAction, onNavigateBack = onNavigateBack)
}