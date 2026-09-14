package com.app.archeonotex.presentation.ui.dashboard

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import kotlin.uuid.Uuid

@Composable
fun DashboardRootScreen(
    viewModel: DashboardViewModel = koinViewModel(),
    onProjectClick: (Uuid) -> Unit,
    modifier: Modifier = Modifier
){
    val state by viewModel.state.collectAsStateWithLifecycle()
    DashboardScreen(
        state = state,
        onAction = { action ->
            when(action){
                is DashboardAction.OnProjectClick -> onProjectClick(action.projectId)
            }},
        modifier = modifier
    )

}
