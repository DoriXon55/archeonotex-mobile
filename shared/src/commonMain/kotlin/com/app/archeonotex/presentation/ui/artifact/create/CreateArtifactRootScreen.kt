package com.app.archeonotex.presentation.ui.artifact.create

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CreateArtifactRootScreen(
    onNavigateBack: () -> Unit,
    viewModel: CreateArtifactViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit)
    {
        viewModel.events.collect {
                event -> when(event){
            CreateArtifactEvent.Saved, CreateArtifactEvent.Close -> onNavigateBack()
        }
        }
    }

    CreateArtifactScreen(state = state, onAction = viewModel::onAction, onBackClick = onNavigateBack)

}