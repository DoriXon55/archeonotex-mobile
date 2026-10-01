package com.app.archeonotex.domain.repository.project

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.app.archeonotex.data.AppPreferences
import com.app.archeonotex.data.util.withUser
import com.app.archeonotex.data.util.withUserFlow
import com.app.archeonotex.data.util.withUserFlowList
import com.app.archeonotex.db.ArcheoNoteX
import com.app.archeonotex.domain.error.DataError
import com.app.archeonotex.domain.error.EmptyResult
import com.app.archeonotex.domain.model.Project
import com.app.archeonotex.domain.model.toDomain
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlin.time.Clock
import kotlin.uuid.Uuid

class ProjectRepositoryImpl(
    db: ArcheoNoteX,
    private val preferences: AppPreferences,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    ) : ProjectRepository {

    private val queries = db.projectQueries



    override fun getRecentProjects(): Flow<List<Project>> =
        preferences.withUserFlowList { userId ->
            queries
                .getRecentProjects(userId = userId)
                .asFlow()
                .mapToList(ioDispatcher)
                .map { entities -> entities.map { it.toDomain() } }
        }

    override fun getProjectById(id: Uuid): Flow<Project?> = preferences.withUserFlow {
        userId ->
        queries
            .getProjectById(userId = userId, id.toString())
            .asFlow()
            .mapToOneOrNull(ioDispatcher)
            .map { entity -> entity?.toDomain() }

    }

    override fun getAllProjects(): Flow<List<Project>> = preferences.withUserFlowList {
        userId -> queries
        .getAllProjects(userId)
        .asFlow()
        .mapToList(ioDispatcher)
        .map { entities -> entities.map { it.toDomain() } }
    }

    override fun getArchivedProjects(): Flow<List<Project>> = preferences.withUserFlowList {
            userId -> queries
        .getArchivedProjects(userId)
        .asFlow()
        .mapToList(ioDispatcher)
        .map { entities -> entities.map { it.toDomain() } }
    }


    override suspend fun createProject(project: Project): EmptyResult<DataError.Local> = withContext(ioDispatcher) {
        preferences.withUser { userId ->
            try {
                queries.createProject(
                    id = project.id.toString(),
                    user_id = userId,
                    name = project.name,
                    description = project.description,
                    azp_number = project.azpNumber,
                    permit_number = project.permitNumber,
                    permit_issued_at = project.permitIssuedAt,
                    permit_expires_at = project.permitExpiresAt,
                    report_deadline_at = project.reportDeadlineAt,
                    latitude = project.latitude,
                    longitude = project.longitude,
                    location_name = project.locationName,

                    created_at = project.createdAt.toInstant(TimeZone.currentSystemDefault()),
                    updated_at = project.updatedAt.toInstant(TimeZone.currentSystemDefault()),

                    version = 1L
                )
                com.app.archeonotex.domain.error.Result.Success(Unit)
            } catch (_: Exception) {
                com.app.archeonotex.domain.error.Result.Error(DataError.Local.UNKNOWN)
            }
        }
    }

    override suspend fun updateProject(project: Project): EmptyResult<DataError.Local> = withContext(ioDispatcher) {
        preferences.withUser { userId ->
            try {
                queries.updateProject(
                    name = project.name,
                    description = project.description,
                    azp_number = project.azpNumber,
                    permit_number = project.permitNumber,
                    permit_issued_at = project.permitIssuedAt,
                    permit_expires_at = project.permitExpiresAt,
                    report_deadline_at = project.reportDeadlineAt,
                    latitude = project.latitude,
                    longitude = project.longitude,
                    location_name = project.locationName,

                    is_archived = project.isArchived,

                    updated_at = Clock.System.now(),

                    version = project.version,

                    id = project.id.toString(),
                    user_id = userId
                )
                com.app.archeonotex.domain.error.Result.Success(Unit)
            } catch (_: Exception) {
                com.app.archeonotex.domain.error.Result.Error(DataError.Local.UNKNOWN)
            }
        }
    }


    override suspend fun deleteProject(id: Uuid): EmptyResult<DataError.Local> = withContext(ioDispatcher) {
        preferences.withUser { userId ->
            try {
                queries.deleteProject(
                    deletedAt = Clock.System.now(),
                    userId = userId,
                    id = id.toString()
                )
                com.app.archeonotex.domain.error.Result.Success(Unit)
            } catch (_: Exception) {
                com.app.archeonotex.domain.error.Result.Error(DataError.Local.UNKNOWN)
            }
        }
    }


}