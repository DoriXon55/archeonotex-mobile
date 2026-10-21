package com.app.archeonotex.domain.model.dtos.reminder

import com.app.archeonotex.domain.model.ReminderType
import com.app.archeonotex.domain.model.dtos.project.trimmedOrNull
import com.app.archeonotex.presentation.ui.reminder.create.CreateReminderState
import kotlinx.datetime.LocalDate

data class NewReminder(
    val projectId: String,
    val title: String,
    val description: String?,
    val type: ReminderType = ReminderType.CUSTOM,
    val remindAt: LocalDate,
    val daysBefore: Int?,
)


fun CreateReminderState.toNewReminder(projectId: String): NewReminder? {
    val date = remindAt ?: return null
    return NewReminder(
        projectId = projectId,
        title = title.trim(),
        description = description.trimmedOrNull(),
        type = ReminderType.CUSTOM,
        remindAt = date,
        daysBefore = daysBefore,
    )
}

