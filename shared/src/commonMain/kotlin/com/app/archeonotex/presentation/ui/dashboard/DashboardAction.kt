package com.app.archeonotex.presentation.ui.dashboard

import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

sealed interface DashboardAction {

    data class OnProjectClick(val projectId: Uuid): DashboardAction
    sealed class OnSettingsClick: DashboardAction
    sealed class OnReminderClick: DashboardAction
    sealed class OnDismissReminder: DashboardAction
    sealed class OnRefresh: DashboardAction
}