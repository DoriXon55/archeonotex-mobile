package com.app.archeonotex.presentation.ui.site.details

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.app.archeonotex.presentation.components.ObserveAsEvents
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SiteDetailsRootScreen(
    onNavigateToNoteScreen: (String) -> Unit,
    onNavigateToArtifactScreen: (String) -> Unit,
    onNavigateToCreateNoteScreen: () -> Unit,
    onNavigateToCreateArtifactScreen: () -> Unit,
    onEditSite: (projectId: String) -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: SiteDetailsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            SiteDetailsEvent.Deleted -> onNavigateBack()
        }
    }

    SiteDetailsScreen(
        state = state,
        onAction = viewModel::onAction,
        onNoteClick = onNavigateToNoteScreen,
        onArtifactClick = onNavigateToArtifactScreen,
        onAddNote = onNavigateToCreateNoteScreen,
        onAddArtifact = onNavigateToCreateArtifactScreen,
        onEditSite = { state.site?.let { onEditSite(it.projectId.toString()) } },
        onNavigateBack = onNavigateBack,
    )
}