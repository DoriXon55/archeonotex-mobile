package com.app.archeonotex.presentation.ui.artifact.create

import com.app.archeonotex.domain.model.GeoPoint
import com.app.archeonotex.presentation.ui.items.PhotoUiItem
import com.app.archeonotex.presentation.ui.items.SiteOption
import org.jetbrains.compose.resources.StringResource
import kotlin.time.Clock
import kotlin.time.Instant

data class CreateArtifactState(
    val siteId: String = "",
    val sites: List<SiteOption> = emptyList(),
    val number: String = "",
    val name: String = "",
    val material: String = "",
    val dimensions: String = "",
    val weight: String = "",
    val depth: String = "",
    val condition: String = "",
    val context: String = "",
    val recordedAt: Instant = Clock.System.now(),
    val location: GeoPoint? = null,
    val isLocating: Boolean = false,
    val isSpeechAvailable: Boolean = false,
    val isListening: Boolean = false,
    val numberError: StringResource? = null,
    val nameError: StringResource? = null,
    val weightError: StringResource? = null,
    val depthError: StringResource? = null,
    val isSaving: Boolean = false,
    val isEditMode: Boolean = false,
    val isLoading: Boolean = false,
    val photos: List<PhotoUiItem> = emptyList(),
    val addingPhotos: Int = 0,
) {
    val isAddingPhoto: Boolean get() = addingPhotos > 0
}