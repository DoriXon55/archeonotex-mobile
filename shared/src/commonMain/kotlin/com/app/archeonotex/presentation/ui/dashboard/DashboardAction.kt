package com.app.archeonotex.presentation.ui.dashboard

import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

sealed interface DashboardAction {

    data class OnProjectClick(val projectId: Uuid) : DashboardAction
    data class OnDismissReminderClick(val reminderId: Uuid) : DashboardAction
    data object OnSyncClick : DashboardAction
    data object OnCreateNewProjectClick : DashboardAction
}