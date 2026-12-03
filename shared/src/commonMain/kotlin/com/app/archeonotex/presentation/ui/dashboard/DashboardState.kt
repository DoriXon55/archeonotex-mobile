package com.app.archeonotex.presentation.ui.dashboard

import com.app.archeonotex.presentation.ui.items.ProjectUiItem
import com.app.archeonotex.presentation.ui.items.ReminderUiItem

data class ContinueSiteUiItem(
    val siteId: String,
    val siteLabel: String,
    val projectName: String,
)

data class DashboardState(
    val username: String? = null,
    val isLoading: Boolean = true,
    val continueSite: ContinueSiteUiItem? = null,
    val recentProjects: List<ProjectUiItem> = emptyList(),
    val activeReminders: List<ReminderUiItem> = emptyList()
)