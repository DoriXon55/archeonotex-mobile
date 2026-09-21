package com.app.archeonotex.presentation.ui.dashboard

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import kotlin.uuid.Uuid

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
                is DashboardAction.OnProjectClick -> onNavigateToProject(action.projectId.toString())
                else -> viewModel.onAction(action)
            }},
    )

}
