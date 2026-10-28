package com.app.archeonotex.presentation.ui.report

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.app.archeonotex.presentation.components.ObserveAsEvents
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ReportRootScreen(
    onNavigateBack: () -> Unit,
    viewModel: ReportViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            ReportEvent.Deleted -> onNavigateBack()
        }
    }

    ReportScreen(
        state = state,
        onAction = viewModel::onAction,
        onNavigateBack = onNavigateBack,
    )
}