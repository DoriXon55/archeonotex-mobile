package com.app.archeonotex.presentation.ui.reminder.create

import com.app.archeonotex.domain.model.ReminderType
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.StringResource

data class CreateReminderState(
    val title: String = "",
    val description: String = "",
    val type: ReminderType = ReminderType.CUSTOM,
    val remindAt: LocalDate? = null,
    val daysBefore: Int? = null,
    val titleError: StringResource? = null,
    val remindAtError: StringResource? = null,
    val isSaving: Boolean = false,
    val isEditMode: Boolean = false,
    val isLoading: Boolean = false,
)