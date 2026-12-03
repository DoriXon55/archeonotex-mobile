package com.app.archeonotex.presentation.ui.project.details

sealed interface ProjectDetailsAction {
    data class OnReminderDismiss(val reminderId: String) : ProjectDetailsAction
    data object OnDeleteConfirm : ProjectDetailsAction
    data object OnGenerateReportClick : ProjectDetailsAction
    data object OnArchiveToggle : ProjectDetailsAction
}