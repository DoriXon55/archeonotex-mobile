package com.app.archeonotex.domain.repository

import com.app.archeonotex.domain.model.Project
import kotlinx.coroutines.flow.Flow

interface ProjectRepository {
    fun getRecentProjects(): Flow<List<Project>>
}