package com.app.archeonotex.presentation.ui.dashboard

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun DashboardRootScreen(
    onNavigateToProject: (String) -> Unit,
    viewModel: DashboardViewModel = koinViewModel(),

    ){
    val state by viewModel.state.collectAsStateWithLifecycle()
    DashboardScreen(
        state = state,
        onAction = { action ->
            when(action){
                is DashboardAction.OnProjectClick -> onNavigateToProject(action.projectId)
                else -> viewModel.onAction(action)
            }},
    )

}
