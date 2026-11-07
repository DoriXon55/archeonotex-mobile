package com.app.archeonotex.domain.model.dtos.note

import com.app.archeonotex.domain.model.GeoPoint
import com.app.archeonotex.presentation.ui.note.create.CreateNoteState
import kotlin.time.Instant


data class NewNote(
    val siteId: String,
    val title: String,
    val content: String?,
    val location: GeoPoint?,
    val recordedAt: Instant
)

fun CreateNoteState.toNewNote(siteId: String) = NewNote(
    siteId = siteId, title = title.trim(),
    content = content.trim().ifBlank { null },
    location = location,
    recordedAt = recordedAt
)