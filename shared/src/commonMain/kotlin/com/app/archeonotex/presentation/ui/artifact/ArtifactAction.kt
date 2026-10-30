package com.app.archeonotex.presentation.ui.artifact

sealed interface ArtifactAction {
    data object OnDeleteConfirm : ArtifactAction

    data class OnDeletePhotoConfirm(val photoId: String) : ArtifactAction
}