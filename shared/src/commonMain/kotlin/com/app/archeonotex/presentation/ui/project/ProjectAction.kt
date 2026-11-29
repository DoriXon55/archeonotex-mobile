package com.app.archeonotex.presentation.ui.project

import com.app.archeonotex.domain.model.Project
import kotlin.uuid.Uuid

sealed interface ProjectAction {
    data class OnProjectClick(val projectId: Uuid) : ProjectAction
    data class AddProject(val project: Project) : ProjectAction
    data class OnFilterChange(val archived: Boolean) : ProjectAction
}