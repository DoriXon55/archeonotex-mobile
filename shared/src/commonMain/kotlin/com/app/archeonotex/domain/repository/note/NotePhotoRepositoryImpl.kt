package com.app.archeonotex.domain.repository.note

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.app.archeonotex.data.AppPreferences
import com.app.archeonotex.data.sync.OutboxRecorder
import com.app.archeonotex.data.sync.SyncEntityType
import com.app.archeonotex.data.sync.SyncOperation
import com.app.archeonotex.data.util.newEntityId
import com.app.archeonotex.data.util.notFound
import com.app.archeonotex.data.util.readAsUser
import com.app.archeonotex.data.util.withUserFlowList
import com.app.archeonotex.data.util.writeAsUser
import com.app.archeonotex.db.ArcheoNoteX
import com.app.archeonotex.domain.error.DataError
import com.app.archeonotex.domain.error.EmptyResult
import com.app.archeonotex.domain.error.Result
import com.app.archeonotex.domain.model.NotePhoto
import com.app.archeonotex.domain.model.UploadStatus
import com.app.archeonotex.domain.model.dtos.NewNotePhoto
import com.app.archeonotex.domain.model.toDomain
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.time.Clock

class NotePhotoRepositoryImpl(
    private val db: ArcheoNoteX,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val preferences: AppPreferences,
    private val clock: Clock = Clock.System,
    private val outbox: OutboxRecorder = OutboxRecorder(db.sync_outboxQueries)
) : NotePhotoRepository {

    private val queries = db.note_photosQueries


    override fun getPhotosForNote(noteId: String): Flow<List<NotePhoto>> =
        preferences.withUserFlowList { userId ->
            queries
                .getPhotosForNote(noteId = noteId, userId = userId)
                .asFlow()
                .mapToList(ioDispatcher)
                .map { entities -> entities.map { it.toDomain() } }
        }

    override suspend fun getNotePhotosToUpload(): Result<List<NotePhoto>, DataError.Local> =
        readAsUser(preferences, ioDispatcher) { userId ->
            queries.selectNotePhotosToUpload(userId = userId).executeAsList().map { it.toDomain() }
        }

    override suspend fun getNotePhotosToTrash(): Result<List<NotePhoto>, DataError.Local> =
        readAsUser(preferences, ioDispatcher) { userId ->
            queries.selectNotePhotosToTrash(userId = userId).executeAsList().map { it.toDomain() }
        }


    override suspend fun createNotePhoto(newPhoto: NewNotePhoto): EmptyResult<DataError.Local> =
        db.writeAsUser(preferences, ioDispatcher) { userId ->
            val sortOrder = (queries
                .getPhotosForNote(noteId = newPhoto.noteId, userId = userId)
                .executeAsList()
                .maxOfOrNull { it.sort_order } ?: -1L) + 1L
            queries.insertNotePhoto(
                id = newEntityId(),
                noteId = newPhoto.noteId,
                userId = userId,
                localPath = newPhoto.localPath,
                fileName = newPhoto.fileName,
                fileSize = newPhoto.fileSize,
                mimeType = newPhoto.mimeType,
                sortOrder = sortOrder,
                now = clock.now(),
            )
        }

    override suspend fun deleteNotePhoto(id: String): EmptyResult<DataError.Local> =
        db.writeAsUser(preferences, ioDispatcher) { userId ->
            val photo = queries.getNotePhotoById(id = id, userId = userId).executeAsOneOrNull() ?: notFound()
            val now = clock.now()
            queries.softDeleteNotePhoto(deletedAt = now, updatedAt = now, id = id, userId = userId)
            if (photo.drive_file_id != null) {
                outbox.record(SyncEntityType.NOTE_PHOTO, id, SyncOperation.DELETE)
            }
        }

    override suspend fun completeNotePhotoUpload(id: String, driveFileId: String): EmptyResult<DataError.Local> =
        db.writeAsUser(preferences, ioDispatcher) { userId ->
            val photo = queries.getNotePhotoForSync(id = id, userId = userId).executeAsOneOrNull() ?: notFound()
            queries.completeNotePhotoUpload(driveFileId = driveFileId, updatedAt = clock.now(), id = id, userId = userId)
            outbox.record(SyncEntityType.NOTE_PHOTO, id, SyncOperation.CREATE)
            if (photo.deleted_at != null) {
                outbox.record(SyncEntityType.NOTE_PHOTO, id, SyncOperation.DELETE)
            }
        }

    override suspend fun markNotePhotoUploadFailed(id: String): EmptyResult<DataError.Local> =
        db.writeAsUser(preferences, ioDispatcher) { userId ->
            queries.getNotePhotoForSync(id = id, userId = userId).executeAsOneOrNull() ?: notFound()
            queries.setNotePhotoUploadStatus(uploadStatus = UploadStatus.FAILED.name, updatedAt = clock.now(), id = id, userId = userId)
        }

    override suspend fun markNotePhotoTrashed(id: String): EmptyResult<DataError.Local> =
        db.writeAsUser(preferences, ioDispatcher) { userId ->
            queries.getNotePhotoForSync(id = id, userId = userId).executeAsOneOrNull() ?: notFound()
            queries.markNotePhotoTrashed(trashedAt = clock.now(), id = id, userId = userId)
        }
}