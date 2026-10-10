package com.app.archeonotex.presentation.ui.project.details

sealed interface ProjectDetailsAction {
    data class OnDeleteProjectClick(val projectId: String) : ProjectDetailsAction
    data class OnEditProjectClick(val projectId: String) : ProjectDetailsAction
    data class OnDeleteNoteClick(val noteId: String) : ProjectDetailsAction
    data class OnDeleteArtifactClick(val artifactId: String) : ProjectDetailsAction
    data class OnTabSelected(val tabIndex: Int) : ProjectDetailsAction
    data class OnCreateNoteClick(val projectId: String) : ProjectDetailsAction
    data class OnCreateArtifactClick(val projectId: String) : ProjectDetailsAction
}