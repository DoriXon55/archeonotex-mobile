package com.app.archeonotex.presentation.ui.note.create

sealed interface CreateNoteAction {
    data class OnTitleChange(val value: String) : CreateNoteAction
    data class OnContentChange(val value: String) : CreateNoteAction
    data class OnLatitudeChange(val value: Double?) : CreateNoteAction
    data class OnLongitudeChange(val value: Double?) : CreateNoteAction
    data class OnAltitudeChange(val value: Double?) : CreateNoteAction
    data object OnSaveClick : CreateNoteAction
}