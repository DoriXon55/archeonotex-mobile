package com.app.archeonotex.presentation.ui.artifact

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ArtifactRootScreen(
    onEditArtifact: (artifactId: String, projectId: String) -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: ArtifactViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                ArtifactEvent.Deleted -> onNavigateBack()
            }
        }
    }

    ArtifactScreen(
        state = state,
        onAction = viewModel::onAction,
        onEditClick = {
            state.artifact?.let { artifact -> onEditArtifact(artifact.id.toString(), artifact.projectId.toString()) }
        },
        onNavigateBack = onNavigateBack,
    )
}