package com.app.archeonotex.presentation.ui.project.details

import com.app.archeonotex.presentation.ui.items.ArtifactUiItem
import com.app.archeonotex.presentation.ui.items.NoteUiItem
import com.app.archeonotex.presentation.ui.items.ProjectUiItem

data class ProjectDetailsState(
    val isLoading: Boolean = true,
    val project: ProjectUiItem? = null,
    val artifacts: List<ArtifactUiItem> = emptyList(),
    val notes: List<NoteUiItem> = emptyList(),
    val selectedTabIndex: Int = 0
)
