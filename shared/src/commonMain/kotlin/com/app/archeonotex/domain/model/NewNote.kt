package com.app.archeonotex.domain.model

import com.app.archeonotex.presentation.ui.note.create.CreateNoteState
import kotlin.time.Instant


data class NewNote(
    val projectId: String,
    val title: String,
    val content: String?,
    val location: GeoPoint?,
    val recordedAt: Instant
)

fun CreateNoteState.toNewNote(projectId: String) = NewNote(
    projectId = projectId, title = title,
    content = content.ifBlank { null },
    location = location,
    recordedAt = recordedAt
)
