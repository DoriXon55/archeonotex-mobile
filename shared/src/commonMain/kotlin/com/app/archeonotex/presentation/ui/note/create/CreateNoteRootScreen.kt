package com.app.archeonotex.presentation.ui.note.create

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel


@Composable
fun CreateNoteRootScreen(
    onNavigateBack: () -> Unit,
    viewModel: CreateNoteViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit)
    {
        viewModel.events.collect {
            event -> when(event){
                CreateNoteEvent.Saved -> onNavigateBack()
            }
        }
    }

    CreateNoteScreen(state = state, onAction = viewModel::onAction, onBackClick = onNavigateBack)

}