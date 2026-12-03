package com.app.archeonotex.domain.repository.project

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.reminder_type_permit_expiry
import archeonotex.shared.generated.resources.reminder_type_report_deadline
import com.app.archeonotex.data.AppPreferences
import com.app.archeonotex.data.sync.OutboxRecorder
import com.app.archeonotex.data.sync.SyncEntityType
import com.app.archeonotex.data.sync.SyncOperation
import com.app.archeonotex.data.util.newEntityId
import com.app.archeonotex.data.util.notFound
import com.app.archeonotex.data.util.softDeleteProjectChildren
import com.app.archeonotex.data.util.withUserFlow
import com.app.archeonotex.data.util.withUserFlowList
import com.app.archeonotex.data.util.writeAsUser
import com.app.archeonotex.db.ArcheoNoteX
import com.app.archeonotex.domain.error.DataError
import com.app.archeonotex.domain.error.EmptyResult
import com.app.archeonotex.domain.error.Result
import com.app.archeonotex.domain.error.map
import com.app.archeonotex.domain.model.dtos.project.NewProject
import com.app.archeonotex.domain.model.Project
import com.app.archeonotex.domain.model.toDomain
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.getString
import kotlin.time.Clock

class ProjectRepositoryImpl(
    private val db: ArcheoNoteX,
    private val preferences: AppPreferences,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val outbox: OutboxRecorder = OutboxRecorder(db.sync_outboxQueries),
    private val clock: Clock = Clock.System,
    private val deadlineTitles: suspend () -> DeadlineTitles = {
        DeadlineTitles(
            permitExpiry = getString(Res.string.reminder_type_permit_expiry),
            reportDeadline = getString(Res.string.reminder_type_report_deadline),
        )
    },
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

    override fun getProjectById(id: String): Flow<Project?> =
        preferences.withUserFlow { userId ->
            queries
                .getProjectById(userId = userId, id = id)
                .asFlow()
                .mapToOneOrNull(ioDispatcher)
                .map { entity -> entity?.toDomain() }
        }

    override fun getAllProjects(): Flow<List<Project>> =
        preferences.withUserFlowList { userId ->
            queries
                .getAllProjects(userId = userId)
                .asFlow()
                .mapToList(ioDispatcher)
                .map { entities -> entities.map { it.toDomain() } }
        }

    override fun getArchivedProjects(): Flow<List<Project>> =
        preferences.withUserFlowList { userId ->
            queries
                .getArchivedProjects(userId = userId)
                .asFlow()
                .mapToList(ioDispatcher)
                .map { entities -> entities.map { it.toDomain() } }
        }



    override suspend fun createProject(newProject: NewProject): Result<String, DataError.Local> {
        val titles = deadlineTitles()
        val id = newEntityId()
        return db.writeAsUser(preferences, ioDispatcher) { userId ->
            val now = clock.now()
            queries.insertProject(
                id = id,
                userId = userId,
                name = newProject.name,
                description = newProject.description,
                permitNumber = newProject.permitNumber,
                permitIssuedAt = newProject.permitIssuedAt,
                permitExpiresAt = newProject.permitExpiresAt,
                reportDeadlineAt = newProject.reportDeadlineAt,
                latitude = newProject.latitude,
                longitude = newProject.longitude,
                locationName = newProject.locationName,
                now = now,
            )
            outbox.record(SyncEntityType.PROJECT, id, SyncOperation.CREATE)
            db.syncDeadlineReminders(
                userId = userId,
                projectId = id,
                permitExpiresAt = newProject.permitExpiresAt,
                reportDeadlineAt = newProject.reportDeadlineAt,
                titles = titles,
                now = now,
                outbox = outbox,
            )
        }.map { id }
    }

    override suspend fun updateProject(project: Project): EmptyResult<DataError.Local> {
        val titles = deadlineTitles()
        return db.writeAsUser(preferences, ioDispatcher) { userId ->
            val id = project.id.toString()
            val now = clock.now()
            queries.getProjectById(userId = userId, id = id).executeAsOneOrNull() ?: notFound()
            queries.updateProject(
                id = id,
                userId = userId,
                name = project.name,
                description = project.description,
                permitNumber = project.permitNumber,
                permitIssuedAt = project.permitIssuedAt,
                permitExpiresAt = project.permitExpiresAt,
                reportDeadlineAt = project.reportDeadlineAt,
                latitude = project.latitude,
                longitude = project.longitude,
                locationName = project.locationName,
                isArchived = project.isArchived,
                updatedAt = now,
            )
            outbox.record(SyncEntityType.PROJECT, id, SyncOperation.UPDATE)
            db.syncDeadlineReminders(
                userId = userId,
                projectId = id,
                permitExpiresAt = project.permitExpiresAt,
                reportDeadlineAt = project.reportDeadlineAt,
                titles = titles,
                now = now,
                outbox = outbox,
            )
        }
    }

    override suspend fun deleteProject(id: String): EmptyResult<DataError.Local> =
        db.writeAsUser(preferences, ioDispatcher) { userId ->
            queries.getProjectById(userId = userId, id = id).executeAsOneOrNull() ?: notFound()
            val now = clock.now()
            queries.softDeleteProject(deletedAt = now, updatedAt = now, id = id, userId = userId)
            outbox.record(SyncEntityType.PROJECT, id, SyncOperation.DELETE)
            db.softDeleteProjectChildren(userId = userId, projectId = id, now = now, outbox = outbox)
        }



}