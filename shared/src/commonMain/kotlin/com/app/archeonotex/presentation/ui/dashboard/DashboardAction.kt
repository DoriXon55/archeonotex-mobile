package com.app.archeonotex.presentation.ui.dashboard

import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

sealed interface DashboardAction {

    data class OnProjectClick(val projectId: String) : DashboardAction // TODO maybe add userId
    data class OnDismissReminderClick(val reminderId: String, val userId: String) : DashboardAction
    data object OnSyncClick : DashboardAction
    data object OnCreateNewProjectClick : DashboardAction
}