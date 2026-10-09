package com.app.archeonotex.presentation.ui.dashboard


sealed interface DashboardAction {

    data class OnProjectClick(val projectId: String) : DashboardAction
    data class OnDismissReminderClick(val reminderId: String, val userId: String) : DashboardAction
}