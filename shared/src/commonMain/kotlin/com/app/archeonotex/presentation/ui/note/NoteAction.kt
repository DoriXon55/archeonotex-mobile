package com.app.archeonotex.presentation.ui.note

sealed interface NoteAction {
    data object OnDeleteConfirm : NoteAction
}