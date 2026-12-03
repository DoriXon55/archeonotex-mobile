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
        onProjectClick = onNavigateToProjectDetailsScreen,
        onAddProjectClick = onNavigateToCreateProject,
        onFilterChange = { archived -> viewModel.onAction(ProjectAction.OnFilterChange(archived)) }
    )


}