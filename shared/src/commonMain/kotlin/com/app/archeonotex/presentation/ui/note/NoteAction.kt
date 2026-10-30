package com.app.archeonotex.presentation.ui.note

sealed interface NoteAction {
    data object OnDeleteConfirm : NoteAction

    data class OnDeletePhotoConfirm(val photoId: String) : NoteAction
}