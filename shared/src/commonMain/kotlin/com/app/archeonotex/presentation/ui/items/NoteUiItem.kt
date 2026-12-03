package com.app.archeonotex.presentation.ui.items

import com.app.archeonotex.domain.model.Note
import com.app.archeonotex.presentation.util.toListDateText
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
        formattedDate = this.updatedAt.toListDateText()
    )
}