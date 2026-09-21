package com.app.archeonotex.domain.repository.project

import com.app.archeonotex.domain.model.Project
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class ProjectRepositoryImpl : ProjectRepository {
    override fun getRecentProjects(): Flow<List<Project>> {
        return flowOf(emptyList())
    }


}