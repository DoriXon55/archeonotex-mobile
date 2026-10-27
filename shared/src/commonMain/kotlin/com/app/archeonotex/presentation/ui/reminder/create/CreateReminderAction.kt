package com.app.archeonotex.presentation.ui.reminder.create

import kotlinx.datetime.LocalDate

sealed interface CreateReminderAction {
    data class OnTitleChange(val value: String) : CreateReminderAction
    data class OnDescriptionChange(val value: String) : CreateReminderAction
    data class OnRemindAtChange(val value: LocalDate?) : CreateReminderAction
    data object OnSaveClick : CreateReminderAction
    data object OnDeleteConfirm : CreateReminderAction
}