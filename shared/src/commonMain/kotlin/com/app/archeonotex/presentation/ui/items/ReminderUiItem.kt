package com.app.archeonotex.presentation.ui.items

import com.app.archeonotex.domain.model.Reminder
import com.app.archeonotex.domain.model.ReminderType
import kotlin.uuid.Uuid


data class ReminderUiItem (
    val id: Uuid,
    val title: String,
    val type: ReminderType
)

fun Reminder.toUiItem(): ReminderUiItem {
    return ReminderUiItem(
        id = this.id,
        title = this.title,
        type = this.type
    )
}