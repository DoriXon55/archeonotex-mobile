package com.app.archeonotex.presentation.ui.project.details

import com.app.archeonotex.domain.model.Project
import com.app.archeonotex.presentation.ui.items.ArtifactUiItem
import com.app.archeonotex.presentation.ui.items.NoteUiItem
import com.app.archeonotex.presentation.ui.items.ReminderUiItem
import com.app.archeonotex.presentation.ui.items.ReportUiItem

data class ProjectDetailsState(
    val isLoading: Boolean = true,
    val project: Project? = null,
    val artifacts: List<ArtifactUiItem> = emptyList(),
    val notes: List<NoteUiItem> = emptyList(),
    val reminders: List<ReminderUiItem> = emptyList(),
    val reports: List<ReportUiItem> = emptyList(),
    val isGeneratingReport: Boolean = false,
)