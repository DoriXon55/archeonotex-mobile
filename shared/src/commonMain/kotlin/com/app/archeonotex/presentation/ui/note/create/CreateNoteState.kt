package com.app.archeonotex.presentation.ui.note.create

import com.app.archeonotex.domain.model.GeoPoint
import com.app.archeonotex.presentation.ui.items.PhotoUiItem
import com.app.archeonotex.presentation.ui.items.SiteOption
import org.jetbrains.compose.resources.StringResource
import kotlin.time.Clock
import kotlin.time.Instant

data class CreateNoteState(
    val siteId: String = "",
    val sites: List<SiteOption> = emptyList(),
    val title: String = "",
    val content: String = "",
    val recordedAt: Instant = Clock.System.now(),
    val location: GeoPoint? = null,
    val isLocating: Boolean = false,
    val isSpeechAvailable: Boolean = false,
    val isListening: Boolean = false,
    val titleError: StringResource? = null,
    val isSaving: Boolean = false,
    val isEditMode: Boolean = false,
    val isLoading: Boolean = false,
    val photos: List<PhotoUiItem> = emptyList(),
    val addingPhotos: Int = 0,
) {
    val isAddingPhoto: Boolean get() = addingPhotos > 0
}