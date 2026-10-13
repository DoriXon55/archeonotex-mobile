package com.app.archeonotex.domain.model

import com.app.archeonotex.presentation.ui.note.create.CreateNoteState


data class NewNote(

    val title: String,
    val content: String?,
    val latitude: Double?,
    val longitude: Double?,
    val altitude: Double?,
)

fun CreateNoteState.toNewNote() = NewNote(
    title = title,
    content = content,
    latitude = latitude,
    longitude = longitude,
    altitude = altitude,
)
