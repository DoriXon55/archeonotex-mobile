package com.app.archeonotex.presentation.ui.dashboard

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun DashboardRootScreen(
    onNavigateToProject: (String) -> Unit,
    onNavigateToSite: (String) -> Unit,
    onNavigateToCreateProject: () -> Unit,
    onNavigateToCreateSite: (projectId: String) -> Unit,
    onNavigateToCreateNote: (siteId: String) -> Unit,
    onNavigateToCreateArtifact: (siteId: String) -> Unit,
    onNavigateToSettings: () -> Unit,
    viewModel: DashboardViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    DashboardScreen(
        state = state,
        onAction = viewModel::onAction,
        onProjectClick = onNavigateToProject,
        onSiteClick = onNavigateToSite,
        onCreateProjectClick = onNavigateToCreateProject,
        onAddSiteClick = onNavigateToCreateSite,
        onAddNoteClick = onNavigateToCreateNote,
        onAddArtifactClick = onNavigateToCreateArtifact,
        onPendingChangesClick = onNavigateToSettings,
    )
}