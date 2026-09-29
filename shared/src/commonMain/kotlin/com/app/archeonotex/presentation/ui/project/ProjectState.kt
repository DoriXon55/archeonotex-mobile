package com.app.archeonotex.presentation.ui.project

import com.app.archeonotex.presentation.ui.dashboard.model.ProjectUiItem

data class ProjectState(
    val isLoading: Boolean = true,
    val projects: List<ProjectUiItem> = emptyList(),
    val errorMessage: String? = null
)