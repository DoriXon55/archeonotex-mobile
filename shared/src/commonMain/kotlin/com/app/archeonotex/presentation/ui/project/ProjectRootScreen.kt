package com.app.archeonotex.presentation.ui.project

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ProjectRootScreen(
    onNavigateToProjectDetailsScreen: (String) -> Unit,
    onNavigateToCreateProject: () -> Unit,
    viewModel: ProjectViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ProjectScreen(
        state = state,
        onAction = {action ->
            when(action)
            {
                //is ProjectAction.AddProject -> onNavigateToCreateProjectScreen(action.project.id.toString())
                is ProjectAction.OnProjectClick -> onNavigateToProjectDetailsScreen
                else -> viewModel.onAction(action)
            }
        }
    )


}