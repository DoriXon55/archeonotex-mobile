package com.app.archeonotex.presentation.ui.dashboard

import com.app.archeonotex.domain.model.Project
import com.app.archeonotex.domain.model.Reminder
import com.app.archeonotex.presentation.ui.dashboard.model.DashboardPreviewData
import com.app.archeonotex.presentation.ui.dashboard.model.ProjectUiItem
import com.app.archeonotex.presentation.ui.dashboard.model.ReminderUiItem
import kotlin.uuid.ExperimentalUuidApi


data class DashboardState(
    val username: String? = null,
    val isLoading: Boolean = true,
    val recentProjects: List<ProjectUiItem> = emptyList(),
    val activeReminders: List<ReminderUiItem> = emptyList(),
    val errorMessage: String? = null
)