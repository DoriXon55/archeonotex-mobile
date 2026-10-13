package com.app.archeonotex.presentation.ui.note.create

import org.jetbrains.compose.resources.StringResource

data class CreateNoteState(
    val title: String = "",
    val content: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val altitude: Double? = null,
    val titleError: StringResource? = null,
    val isSaving: Boolean = false
)