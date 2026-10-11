package com.app.archeonotex.presentation.ui.project.details

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

@Composable
fun ProjectDetailsScreen(
    state: ProjectDetailsState,
    onAction: (ProjectDetailsAction) -> Unit,
    onEditProject: () -> Unit,
    onArtifactClick: (String) -> Unit,
    onNoteClick: (String) -> Unit,
    onAddArtifact: () -> Unit,
    onAddNote: () -> Unit,
    onAddReminder: () -> Unit,
    onEditReminder: (String) -> Unit
){

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

}