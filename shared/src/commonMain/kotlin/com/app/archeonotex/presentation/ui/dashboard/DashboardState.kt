package com.app.archeonotex.presentation.ui.dashboard

import com.app.archeonotex.domain.model.Project
import com.app.archeonotex.domain.model.Reminder
import com.app.archeonotex.presentation.ui.dashboard.model.DashboardPreviewData
import com.app.archeonotex.presentation.ui.dashboard.model.ProjectUiItem
import com.app.archeonotex.presentation.ui.dashboard.model.ReminderUiItem
import kotlin.uuid.ExperimentalUuidApi


@ExperimentalUuidApi
data class DashboardState(
    val username: String = "",
    val recentProjects: List<ProjectUiItem> = DashboardPreviewData.fakeProjects,
    val reminders: List<ReminderUiItem>  = DashboardPreviewData.fakeReminders,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)