package com.app.archeonotex.presentation.ui.note.create

import com.app.archeonotex.domain.model.GeoPoint
import com.app.archeonotex.domain.model.Note
import kotlin.uuid.Uuid


internal fun CreateNoteState.applyTo(note: Note): Note = note.copy(
    siteId = Uuid.parse(siteId),
    title = title.trim(),
    content = content.trim().ifBlank { null },
    latitude = location?.latitude,
    longitude = location?.longitude,
    altitude = location?.altitude,
    recordedAt = recordedAt,
)

internal fun Note.toFormState(current: CreateNoteState): CreateNoteState {
    val lat = latitude
    val lon = longitude
    return current.copy(
        siteId = siteId.toString(),
        title = title,
        content = content.orEmpty(),
        recordedAt = recordedAt,
        location = if (lat != null && lon != null) GeoPoint(lat, lon, altitude) else null,
        isLoading = false,
    )
}