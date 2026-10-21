package com.app.archeonotex.presentation.ui.dashboard


sealed interface DashboardAction {
    data class OnDismissReminderClick(val reminderId: String) : DashboardAction
}