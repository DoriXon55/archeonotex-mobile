package com.app.archeonotex.presentation.ui.project.details

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel





@Composable
fun ProjectDetailsRootScreen(
    onNavigateToArtifactScreen: (String) -> Unit,
    onNavigateToNoteScreen: (String) -> Unit,
    onNavigateToCreateArtifactScreen: () -> Unit,
    onNavigateToCreateNoteScreen: () -> Unit,
    onNavigateToCreateReminderScreen: () -> Unit,
    onEditReminder: (String) -> Unit,
    onEditProject: () -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: ProjectDetailsViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ProjectDetailsScreen(
        state = state,
        onAction = viewModel::onAction,
        onEditProject = onEditProject,
        onArtifactClick = onNavigateToArtifactScreen,
        onNoteClick = onNavigateToNoteScreen,
        onAddArtifact = onNavigateToCreateArtifactScreen,
        onAddNote = onNavigateToCreateNoteScreen,
        onAddReminder = onNavigateToCreateReminderScreen,
        onEditReminder = onEditReminder,
        onNavigateBack = onNavigateBack,
    )



}