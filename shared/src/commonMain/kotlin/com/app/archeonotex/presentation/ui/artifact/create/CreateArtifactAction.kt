package com.app.archeonotex.presentation.ui.artifact.create

import com.app.archeonotex.domain.photo.PhotoError
import com.app.archeonotex.domain.photo.PickedPhoto
import kotlinx.datetime.LocalDate

sealed interface CreateArtifactAction{
    data class OnSiteSelect(val siteId: String) : CreateArtifactAction
    data class OnNumberChange(val value: String) : CreateArtifactAction
    data class OnNameChange(val value: String) : CreateArtifactAction
    data class OnMaterialChange(val value: String) : CreateArtifactAction
    data class OnDimensionsChange(val value: String) : CreateArtifactAction
    data class OnWeightChange(val value: String) : CreateArtifactAction
    data class OnDepthChange(val value: String) : CreateArtifactAction
    data class OnConditionChange(val value: String) : CreateArtifactAction
    data class OnContextChange(val value: String) : CreateArtifactAction
    data class OnRecordedDateChange(val date: LocalDate) : CreateArtifactAction
    data object OnAddLocationClick : CreateArtifactAction
    data object OnRemoveLocationClick : CreateArtifactAction
    data object OnMicClick : CreateArtifactAction
    data object OnSaveClick : CreateArtifactAction

    data object OnTakePhotoClick : CreateArtifactAction
    data object OnPickPhotosClick : CreateArtifactAction
    data class OnPhotosPicked(val photos: List<PickedPhoto>) : CreateArtifactAction
    data class OnPhotoPickFailed(val error: PhotoError) : CreateArtifactAction
    data class OnRemovePhotoClick(val photoId: String) : CreateArtifactAction
}