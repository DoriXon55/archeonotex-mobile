package com.app.archeonotex.presentation.ui.note.create

import kotlinx.datetime.LocalDate

sealed interface CreateNoteAction {
    data class OnTitleChange(val value: String) : CreateNoteAction
    data class OnContentChange(val value: String) : CreateNoteAction

    data object OnAddLocationClick : CreateNoteAction
    data object OnMicClick : CreateNoteAction

    data object OnRemoveLocationClick: CreateNoteAction

    data class OnRecordedDateChange(val date: LocalDate) : CreateNoteAction

    data object OnSaveClick : CreateNoteAction
}