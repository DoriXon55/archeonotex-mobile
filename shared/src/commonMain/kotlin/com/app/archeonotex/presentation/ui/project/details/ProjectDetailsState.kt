package com.app.archeonotex.presentation.ui.project.details

import com.app.archeonotex.domain.model.Project
import com.app.archeonotex.presentation.ui.items.ReminderUiItem
import com.app.archeonotex.presentation.ui.items.ReportUiItem
import com.app.archeonotex.presentation.ui.items.SiteUiItem

data class ProjectDetailsState(
    val isLoading: Boolean = true,
    val project: Project? = null,
    val sites: List<SiteUiItem> = emptyList(),
    val reminders: List<ReminderUiItem> = emptyList(),
    val reports: List<ReportUiItem> = emptyList(),
    val isGeneratingReport: Boolean = false,
)