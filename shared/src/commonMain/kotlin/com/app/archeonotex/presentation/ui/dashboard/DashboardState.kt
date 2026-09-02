package com.app.archeonotex.presentation.ui.dashboard

import com.app.archeonotex.domain.Project
import com.app.archeonotex.domain.Reminder

data class DashboardState(
    val username: String = "",
    val recentProjects: List<Project> = emptyList(),
    val reminders: List<Reminder>  = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)