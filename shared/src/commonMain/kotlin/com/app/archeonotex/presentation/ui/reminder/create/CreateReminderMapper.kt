package com.app.archeonotex.presentation.ui.reminder.create

import com.app.archeonotex.domain.model.Reminder
import com.app.archeonotex.domain.model.ReminderType
import com.app.archeonotex.domain.model.dtos.reminder.NewReminder

internal fun Reminder.toFormState(current: CreateReminderState): CreateReminderState = current.copy(
    title = title,
    description = description.orEmpty(),
    type = type,
    remindAt = remindAt,
    daysBefore = daysBefore,
    isLoading = false,
)

internal fun CreateReminderState.toNewReminderOrNull(projectId: String): NewReminder? {
    val date = remindAt ?: return null
    return NewReminder(
        projectId = projectId,
        title = title.trim(),
        description = description.trim().ifEmpty { null },
        type = ReminderType.CUSTOM,
        remindAt = date,
        daysBefore = null,
    )
}

internal fun CreateReminderState.applyTo(reminder: Reminder): Reminder? {
    val date = remindAt ?: return null
    return reminder.copy(
        title = title.trim(),
        description = description.trim().ifEmpty { null },
        remindAt = date,
    )
}