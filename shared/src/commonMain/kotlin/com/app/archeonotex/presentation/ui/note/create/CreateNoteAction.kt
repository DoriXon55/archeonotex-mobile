package com.app.archeonotex.presentation.ui.note.create

import com.app.archeonotex.domain.photo.PhotoError
import com.app.archeonotex.domain.photo.PickedPhoto
import kotlinx.datetime.LocalDate

sealed interface CreateNoteAction {
    data class OnSiteSelect(val siteId: String) : CreateNoteAction
    data class OnTitleChange(val value: String) : CreateNoteAction
    data class OnContentChange(val value: String) : CreateNoteAction

    data object OnAddLocationClick : CreateNoteAction
    data object OnMicClick : CreateNoteAction

    data object OnRemoveLocationClick: CreateNoteAction

    data class OnRecordedDateChange(val date: LocalDate) : CreateNoteAction

    data object OnSaveClick : CreateNoteAction

    data object OnTakePhotoClick : CreateNoteAction
    data object OnPickPhotosClick : CreateNoteAction
    data class OnPhotosPicked(val photos: List<PickedPhoto>) : CreateNoteAction
    data class OnPhotoPickFailed(val error: PhotoError) : CreateNoteAction
    data class OnRemovePhotoClick(val photoId: String) : CreateNoteAction
}