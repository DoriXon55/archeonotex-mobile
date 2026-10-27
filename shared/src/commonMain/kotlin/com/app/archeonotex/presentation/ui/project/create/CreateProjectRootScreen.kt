package com.app.archeonotex.presentation.ui.project.create

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.app.archeonotex.presentation.components.ObserveAsEvents
import org.koin.compose.viewmodel.koinViewModel


@Composable
fun CreateProjectRootScreen(
    onNavigateBack: () -> Unit,
    viewModel: CreateProjectViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ObserveAsEvents(viewModel.events) {
            event -> when(event){
        CreateProjectEvent.Saved, CreateProjectEvent.Close -> onNavigateBack()
    }
    }

    CreateProjectScreen(
        state = state,
        onAction = viewModel::onAction,
        onBackClick = onNavigateBack
    )



}