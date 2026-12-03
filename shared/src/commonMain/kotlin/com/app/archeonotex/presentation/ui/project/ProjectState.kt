package com.app.archeonotex.presentation.ui.project

import com.app.archeonotex.presentation.ui.items.ProjectUiItem

data class ProjectState(
    val isLoading: Boolean = true,
    val projects: List<ProjectUiItem> = emptyList(),
    val showArchived: Boolean = false,
    val errorMessage: String? = null
)