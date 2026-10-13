package com.app.archeonotex.presentation.ui.note.create

import com.app.archeonotex.domain.model.GeoPoint
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.StringResource
import kotlin.time.Clock
import kotlin.time.Instant

data class CreateNoteState(
    val title: String = "",
    val content: String = "",
    val recordedAt: Instant = Clock.System.now(),
    val location: GeoPoint? = null,
    val isLocating: Boolean = false,
    val titleError: StringResource? = null,
    val isSaving: Boolean = false
)