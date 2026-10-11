package com.app.archeonotex.domain.model

import com.app.archeonotex.presentation.ui.reminder.create.CreateReminderState
import kotlinx.datetime.LocalDate
import kotlin.time.Instant

data class NewReminder (
    val title: String,
    val description: String?,
    val type: ReminderType = ReminderType.CUSTOM,
    val remindAt: LocalDate?,
    val daysBefore: Int?,
)

fun CreateReminderState.toNewReminder() = NewReminder(
    title = title.trim(),
    description = description.trimmedOrNull(),
    type = ReminderType.CUSTOM,
    remindAt = remindAt,
    daysBefore = daysBefore
)

