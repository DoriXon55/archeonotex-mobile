package com.app.archeonotex.presentation.ui.items

import com.app.archeonotex.domain.model.Note
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.uuid.Uuid


data class NoteUiItem (
    val id: Uuid,
    val title: String,
    val formattedDate: String
)

fun Note.toUiItem(): NoteUiItem {
    return NoteUiItem(
        id = this.id,
        title = this.title,
        formattedDate = "${this.updatedAt.toLocalDateTime(TimeZone.currentSystemDefault()).date} ${this.updatedAt.toLocalDateTime(TimeZone.currentSystemDefault()).month} ${this.updatedAt.toLocalDateTime(TimeZone.currentSystemDefault()).year}"
    )
}