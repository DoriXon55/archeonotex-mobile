package com.app.archeonotex.presentation.ui.items

import com.app.archeonotex.domain.model.Reminder
import com.app.archeonotex.domain.model.ReminderType
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.todayIn
import kotlin.time.Clock
import kotlin.uuid.Uuid


data class ReminderUiItem (
    val id: Uuid,
    val title: String,
    val type: ReminderType,
    val dateText: String,
    val isOverdue: Boolean = false
)

fun Reminder.toUiItem(
    today: LocalDate = Clock.System.todayIn(TimeZone.currentSystemDefault())
): ReminderUiItem {

    val date = when(type)
    {
        ReminderType.CUSTOM -> remindAt
        ReminderType.PERMIT_EXPIRY, ReminderType.REPORT_DEADLINE -> remindAt.plus(daysBefore ?: 0,
            DateTimeUnit.DAY)
    }


    return ReminderUiItem(
        id = this.id,
        title = this.title,
        type = this.type,
        dateText = date.toDisplayDate(),
        isOverdue = date < today
    )
}