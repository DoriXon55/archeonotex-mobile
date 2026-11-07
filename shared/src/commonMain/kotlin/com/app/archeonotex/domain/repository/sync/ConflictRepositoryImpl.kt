package com.app.archeonotex.domain.repository.sync

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.app.archeonotex.data.AppPreferences
import com.app.archeonotex.db.ArcheoNoteX
import com.app.archeonotex.db.Sync_conflicts
import com.app.archeonotex.domain.error.DataError
import com.app.archeonotex.domain.error.EmptyResult
import com.app.archeonotex.domain.error.Result
import com.app.archeonotex.domain.model.ConflictEntity
import com.app.archeonotex.domain.model.ConflictError
import com.app.archeonotex.domain.model.SyncConflict
import com.app.archeonotex.domain.repository.artifact.ArtifactPhotoRepository
import com.app.archeonotex.domain.repository.artifact.ArtifactRepository
import com.app.archeonotex.domain.repository.note.NotePhotoRepository
import com.app.archeonotex.domain.repository.note.NoteRepository
import com.app.archeonotex.domain.repository.project.ProjectRepository
import com.app.archeonotex.domain.repository.reminder.ReminderRepository
import com.app.archeonotex.domain.repository.report.ReportRepository
import com.app.archeonotex.domain.repository.site.SiteRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDate
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.uuid.Uuid

class ConflictRepositoryImpl(
    private val db: ArcheoNoteX,
    private val preferences: AppPreferences,
    private val notes: NoteRepository,
    private val artifacts: ArtifactRepository,
    private val projects: ProjectRepository,
    private val sites: SiteRepository,
    private val reminders: ReminderRepository,
    private val notePhotos: NotePhotoRepository,
    private val artifactPhotos: ArtifactPhotoRepository,
    private val reports: ReportRepository,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val clock: Clock = Clock.System,
) : ConflictRepository {

    private val queries = db.sync_conflictsQueries

    override fun getUnresolvedConflicts(): Flow<List<SyncConflict>> {
        val userId = preferences.activeUserId ?: return flowOf(emptyList())
        return queries.selectUnresolved()
            .asFlow()
            .mapToList(ioDispatcher)
            .map { rows -> withContext(ioDispatcher) { rows.map { it.toDomain(userId) } } }
    }

    override suspend fun keepServerVersion(conflictId: Long): EmptyResult<ConflictError> {
        val row = findUnresolved(conflictId) ?: return Result.Error(ConflictError.NOT_FOUND)
        return closeAllFor(row)
    }

    override suspend fun restoreLocalVersion(conflictId: Long): EmptyResult<ConflictError> {
        val userId = preferences.activeUserId ?: return Result.Error(ConflictError.UNKNOWN)
        val row = findUnresolved(conflictId) ?: return Result.Error(ConflictError.NOT_FOUND)
        val conflict = withContext(ioDispatcher) { row.toDomain(userId) }
        if (!conflict.canRestore) {
            return Result.Error(if (conflict.serverDeleted) ConflictError.DELETED_ON_SERVER else ConflictError.UNKNOWN)
        }
        val local = Fields(parse(row.local_payload))
        val restored = try {
            if (conflict.localDeleted) deleteAgain(conflict) else editAgain(conflict, local)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            Result.Error(ConflictError.UNKNOWN)
        }
        if (restored is Result.Error) return restored
        return closeAllFor(row)
    }


    private suspend fun deleteAgain(conflict: SyncConflict): EmptyResult<ConflictError> {
        val id = conflict.entityId
        val result = when (conflict.entity) {
            ConflictEntity.NOTE -> notes.deleteNote(id)
            ConflictEntity.ARTIFACT -> artifacts.deleteArtifact(id)
            ConflictEntity.PROJECT -> projects.deleteProject(id).also {
                if (it is Result.Success) reports.deleteReportsForProject(id)
            }
            ConflictEntity.SITE -> sites.deleteSite(id)
            ConflictEntity.REMINDER -> reminders.deleteReminder(id)
            ConflictEntity.NOTE_PHOTO -> notePhotos.deleteNotePhoto(id)
            ConflictEntity.ARTIFACT_PHOTO -> artifactPhotos.deleteArtifactPhoto(id)
            ConflictEntity.OTHER -> return Result.Error(ConflictError.UNKNOWN)
        }
        return when (result) {
            is Result.Success -> Result.Success(Unit)
            is Result.Error -> if (result.error == DataError.Local.NOT_FOUND) Result.Success(Unit) else Result.Error(ConflictError.UNKNOWN)
        }
    }

    private suspend fun editAgain(conflict: SyncConflict, l: Fields): EmptyResult<ConflictError> {
        val id = conflict.entityId
        val result: EmptyResult<DataError.Local> = when (conflict.entity) {
            ConflictEntity.NOTE -> {
                val current = notes.getNoteById(id).first() ?: return Result.Error(ConflictError.DELETED_ON_SERVER)
                notes.updateNote(
                    current.copy(
                        siteId = l.uuid("siteId") ?: current.siteId,
                        title = l.string("title") ?: current.title,
                        content = l.string("content"),
                        latitude = l.double("latitude"),
                        longitude = l.double("longitude"),
                        altitude = l.double("altitude"),
                        recordedAt = l.instant("recordedAt") ?: current.recordedAt,
                    )
                )
            }
            ConflictEntity.ARTIFACT -> {
                val current = artifacts.getArtifactById(id).first() ?: return Result.Error(ConflictError.DELETED_ON_SERVER)
                artifacts.updateArtifact(
                    current.copy(
                        siteId = l.uuid("siteId") ?: current.siteId,
                        artifactNumber = l.string("artifactNumber") ?: current.artifactNumber,
                        name = l.string("name") ?: current.name,
                        material = l.string("material"),
                        dimensions = l.string("dimensions"),
                        weight = l.double("weight"),
                        conditionState = l.string("conditionState"),
                        context = l.string("context"),
                        depth = l.double("depth"),
                        latitude = l.double("latitude"),
                        longitude = l.double("longitude"),
                        recordedAt = l.instant("recordedAt") ?: current.recordedAt,
                    )
                )
            }
            ConflictEntity.PROJECT -> {
                val current = projects.getProjectById(id).first() ?: return Result.Error(ConflictError.DELETED_ON_SERVER)
                projects.updateProject(
                    current.copy(
                        name = l.string("name") ?: current.name,
                        description = l.string("description"),
                        permitNumber = l.string("permitNumber"),
                        permitIssuedAt = l.date("permitIssuedAt"),
                        permitExpiresAt = l.date("permitExpiresAt"),
                        reportDeadlineAt = l.date("reportDeadlineAt"),
                        latitude = l.double("latitude"),
                        longitude = l.double("longitude"),
                        locationName = l.string("locationName"),
                        isArchived = l.bool("isArchived") ?: current.isArchived,
                    )
                )
            }
            ConflictEntity.SITE -> {
                val current = sites.getSiteById(id).first() ?: return Result.Error(ConflictError.DELETED_ON_SERVER)
                sites.updateSite(
                    current.copy(
                        locality = l.string("locality") ?: current.locality,
                        name = l.string("name"),
                        localityNumber = l.string("localityNumber"),
                        azpArea = l.string("azpArea"),
                        azpNumber = l.string("azpNumber"),
                        description = l.string("description"),
                        latitude = l.double("latitude"),
                        longitude = l.double("longitude"),
                    )
                )
            }
            ConflictEntity.REMINDER -> {
                val current = reminders.getReminderById(id).first() ?: return Result.Error(ConflictError.DELETED_ON_SERVER)
                reminders.updateReminder(
                    current.copy(
                        title = l.string("title") ?: current.title,
                        description = l.string("description"),
                        remindAt = l.date("remindAt") ?: current.remindAt,
                        daysBefore = l.long("daysBefore")?.toInt(),
                        isDismissed = l.bool("isDismissed") ?: current.isDismissed,
                    )
                )
            }
            ConflictEntity.NOTE_PHOTO, ConflictEntity.ARTIFACT_PHOTO, ConflictEntity.OTHER -> return Result.Error(ConflictError.UNKNOWN)
        }
        return when (result) {
            is Result.Success -> Result.Success(Unit)
            is Result.Error -> Result.Error(if (result.error == DataError.Local.NOT_FOUND) ConflictError.DELETED_ON_SERVER else ConflictError.UNKNOWN)
        }
    }


    private suspend fun findUnresolved(id: Long): Sync_conflicts? = withContext(ioDispatcher) {
        queries.selectUnresolved().executeAsList().firstOrNull { it.id == id }
    }


    private suspend fun closeAllFor(row: Sync_conflicts): EmptyResult<ConflictError> = withContext(ioDispatcher) {
        try {
            val now = clock.now()
            db.transaction {
                queries.selectUnresolved().executeAsList()
                    .filter { it.entity_type == row.entity_type && it.entity_id == row.entity_id }
                    .forEach { queries.markConflictResolved(resolvedAt = now, id = it.id) }
            }
            Result.Success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            Result.Error(ConflictError.UNKNOWN)
        }
    }

    private fun Sync_conflicts.toDomain(userId: String): SyncConflict {
        val entity = ConflictEntity.fromWire(entity_type)
        val local = parse(local_payload)
        val server = server_payload?.let(::parse) ?: emptyMap()
        return SyncConflict(
            id = id,
            entity = entity,
            entityId = entity_id,
            reason = reason,
            local = local,
            server = server,
            localDeleted = local["deletedAt"] != null,
            serverDeleted = server["deletedAt"] != null || isDeletedHere(entity, entity_id, userId),
            createdAt = created_at,
        )
    }

    private fun isDeletedHere(entity: ConflictEntity, id: String, userId: String): Boolean = when (entity) {
        ConflictEntity.NOTE -> db.notesQueries.getNoteForSync(id = id, userId = userId).executeAsOneOrNull()?.deleted_at
        ConflictEntity.ARTIFACT -> db.artifactsQueries.getArtifactForSync(id = id, userId = userId).executeAsOneOrNull()?.deleted_at
        ConflictEntity.PROJECT -> db.projectQueries.getProjectForSync(id = id, userId = userId).executeAsOneOrNull()?.deleted_at
        ConflictEntity.SITE -> db.sitesQueries.getSiteForSync(id = id, userId = userId).executeAsOneOrNull()?.deleted_at
        ConflictEntity.REMINDER -> db.remindersQueries.getReminderForSync(id = id, userId = userId).executeAsOneOrNull()?.deleted_at
        ConflictEntity.NOTE_PHOTO -> db.note_photosQueries.getNotePhotoForSync(id = id, userId = userId).executeAsOneOrNull()?.deleted_at
        ConflictEntity.ARTIFACT_PHOTO -> db.artifact_photosQueries.getArtifactPhotoForSync(id = id, userId = userId).executeAsOneOrNull()?.deleted_at
        ConflictEntity.OTHER -> null
    } != null

    private fun parse(payload: String): Map<String, String?> = try {
        Json.parseToJsonElement(payload).jsonObject.mapValues { (_, v) ->
            when (v) {
                is JsonNull -> null
                is JsonPrimitive -> v.content
                else -> v.toString()
            }
        }
    } catch (_: Exception) {
        emptyMap()
    }

    private class Fields(private val m: Map<String, String?>) {
        fun string(key: String): String? = m[key]
        fun double(key: String): Double? = m[key]?.toDoubleOrNull()
        fun long(key: String): Long? = m[key]?.toLongOrNull()
        fun bool(key: String): Boolean? = m[key]?.toBooleanStrictOrNull()
        fun instant(key: String): Instant? = m[key]?.let { runCatching { Instant.parse(it) }.getOrNull() }
        fun date(key: String): LocalDate? = m[key]?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
        fun uuid(key: String): Uuid? = m[key]?.let { runCatching { Uuid.parse(it) }.getOrNull() }
    }
}