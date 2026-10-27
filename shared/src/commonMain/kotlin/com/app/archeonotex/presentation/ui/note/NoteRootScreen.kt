package com.app.archeonotex.presentation.ui.note

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun NoteRootScreen(
    onEditNote: (noteId: String, projectId: String) -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: NoteViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                NoteEvent.Deleted -> onNavigateBack()
            }
        }
    }

    NoteScreen(
        state = state,
        onAction = viewModel::onAction,
        onEditClick = {
            state.note?.let { note -> onEditNote(note.id.toString(), note.projectId.toString()) }
        },
        onNavigateBack = onNavigateBack,
    )
}