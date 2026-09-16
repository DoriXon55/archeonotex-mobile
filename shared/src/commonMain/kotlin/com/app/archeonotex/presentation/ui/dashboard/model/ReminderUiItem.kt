package com.app.archeonotex.presentation.ui.dashboard.model

import com.app.archeonotex.domain.model.Reminder
import kotlin.uuid.Uuid


data class ReminderUiItem (
    val id: Uuid,
    val title: String,
    val type: String
)

fun Reminder.toUiItem(): ReminderUiItem {
    return ReminderUiItem(
        id = this.id,
        title = this.title,
        type = this.type
    )
}