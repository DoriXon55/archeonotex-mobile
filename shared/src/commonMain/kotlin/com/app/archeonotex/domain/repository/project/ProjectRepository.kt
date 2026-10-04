package com.app.archeonotex.domain.repository.project

import com.app.archeonotex.domain.error.DataError
import com.app.archeonotex.domain.error.EmptyResult
import com.app.archeonotex.domain.model.Project
import kotlinx.coroutines.flow.Flow
import kotlin.uuid.Uuid

interface ProjectRepository {
    fun getRecentProjects(): Flow<List<Project>>
    fun getProjectById(id: String) : Flow<Project?>
    fun getAllProjects(): Flow<List<Project>>

    fun getArchivedProjects(): Flow<List<Project>>


    suspend fun createProject(project: Project) : EmptyResult<DataError.Local>
    suspend fun updateProject(project: Project) : EmptyResult<DataError.Local>
    suspend fun deleteProject(id: String) : EmptyResult<DataError.Local>

}