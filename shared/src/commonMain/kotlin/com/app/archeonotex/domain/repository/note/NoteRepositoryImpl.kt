package com.app.archeonotex.domain.repository.note

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.app.archeonotex.data.AppPreferences
import com.app.archeonotex.data.sync.OutboxRecorder
import com.app.archeonotex.data.sync.SyncEntityType
import com.app.archeonotex.data.sync.SyncOperation
import com.app.archeonotex.data.util.applyNotePhotoChanges
import com.app.archeonotex.data.util.insertNotePhotos
import com.app.archeonotex.data.util.newEntityId
import com.app.archeonotex.data.util.notFound
import com.app.archeonotex.data.util.softDeleteNoteWithPhotos
import com.app.archeonotex.data.util.withUserFlow
import com.app.archeonotex.data.util.withUserFlowList
import com.app.archeonotex.data.util.writeAsUser
import com.app.archeonotex.db.ArcheoNoteX
import com.app.archeonotex.domain.error.DataError
import com.app.archeonotex.domain.error.EmptyResult
import com.app.archeonotex.domain.model.dtos.note.NewNote
import com.app.archeonotex.domain.model.Note
import com.app.archeonotex.domain.model.toDomain
import com.app.archeonotex.domain.photo.PhotoChanges
import com.app.archeonotex.domain.photo.StoredPhoto
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.time.Clock

class NoteRepositoryImpl(
    private val db: ArcheoNoteX,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val preferences: AppPreferences,
    private val clock: Clock = Clock.System,
    private val outbox: OutboxRecorder = OutboxRecorder(db.sync_outboxQueries)
) : NoteRepository {

    private val queries = db.notesQueries

    override fun getNotesForSite(siteId: String): Flow<List<Note>> =
        preferences.withUserFlowList { userId ->
            queries
                .getNotesForSite(siteId = siteId, userId = userId)
                .asFlow()
                .mapToList(ioDispatcher)
                .map { entities -> entities.map { it.toDomain() } }
        }

    override fun getNotesForProject(projectId: String): Flow<List<Note>> =
        preferences.withUserFlowList { userId ->
            queries
                .getNotesForProject(projectId = projectId, userId = userId)
                .asFlow()
                .mapToList(ioDispatcher)
                .map { entities -> entities.map { it.toDomain() } }
        }

    override fun getNoteById(id: String): Flow<Note?> =
        preferences.withUserFlow { userId ->
            queries
                .getNoteById(id = id, userId = userId)
                .asFlow()
                .mapToOneOrNull(ioDispatcher)
                .map { entity -> entity?.toDomain() }
        }

    override suspend fun createNote(newNote: NewNote, photos: List<StoredPhoto>): EmptyResult<DataError.Local> =
        db.writeAsUser(preferences, ioDispatcher) { userId ->
            val id = newEntityId()
            val now = clock.now()
            db.sitesQueries.getSiteById(id = newNote.siteId, userId = userId).executeAsOneOrNull() ?: notFound()
            queries.insertNote(
                id = id,
                siteId = newNote.siteId,
                userId = userId,
                title = newNote.title,
                content = newNote.content,
                latitude = newNote.location?.latitude,
                longitude = newNote.location?.longitude,
                altitude = newNote.location?.altitude,
                recordedAt = newNote.recordedAt,
                now = now,
            )
            outbox.record(SyncEntityType.NOTE, id, SyncOperation.CREATE)
            db.insertNotePhotos(userId = userId, noteId = id, photos = photos, now = now)
        }

    override suspend fun updateNote(note: Note, photoChanges: PhotoChanges): EmptyResult<DataError.Local> =
        db.writeAsUser(preferences, ioDispatcher) { userId ->
            val id = note.id.toString()
            val now = clock.now()
            queries.getNoteById(id = id, userId = userId).executeAsOneOrNull() ?: notFound()
            db.sitesQueries.getSiteById(id = note.siteId.toString(), userId = userId).executeAsOneOrNull() ?: notFound()
            queries.updateNote(
                id = id,
                userId = userId,
                siteId = note.siteId.toString(),
                title = note.title,
                content = note.content,
                latitude = note.latitude,
                longitude = note.longitude,
                altitude = note.altitude,
                recordedAt = note.recordedAt,
                updatedAt = now,
            )
            outbox.record(SyncEntityType.NOTE, id, SyncOperation.UPDATE)
            db.applyNotePhotoChanges(userId = userId, noteId = id, changes = photoChanges, now = now, outbox = outbox)
        }

    override suspend fun deleteNote(id: String): EmptyResult<DataError.Local> =
        db.writeAsUser(preferences, ioDispatcher) { userId ->
            queries.getNoteById(id = id, userId = userId).executeAsOneOrNull() ?: notFound()
            db.softDeleteNoteWithPhotos(userId = userId, noteId = id, now = clock.now(), outbox = outbox)
        }
}