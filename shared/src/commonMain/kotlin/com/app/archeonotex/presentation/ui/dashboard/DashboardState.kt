package com.app.archeonotex.presentation.ui.dashboard

import com.app.archeonotex.presentation.ui.items.ProjectUiItem
import com.app.archeonotex.presentation.ui.items.ReminderUiItem


data class DashboardState(
    val username: String? = null,
    val isLoading: Boolean = true,
    val recentProjects: List<ProjectUiItem> = emptyList(),
    val activeReminders: List<ReminderUiItem> = emptyList(),
    val errorMessage: String? = null
)