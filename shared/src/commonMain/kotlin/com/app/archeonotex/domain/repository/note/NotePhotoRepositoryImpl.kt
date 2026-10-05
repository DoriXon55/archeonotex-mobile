package com.app.archeonotex.domain.repository.note

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.app.archeonotex.db.ArcheoNoteX
import com.app.archeonotex.domain.error.DataError
import com.app.archeonotex.domain.error.EmptyResult
import com.app.archeonotex.domain.error.Result
import com.app.archeonotex.domain.model.NotePhoto
import com.app.archeonotex.domain.model.toDomain
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.time.Clock

class NotePhotoRepositoryImpl(
    db: ArcheoNoteX,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : NotePhotoRepository {
    private val queries = db.note_photosQueries
    override fun getPhotosForNote(noteId: String): Flow<List<NotePhoto>> {
        return queries
            .getPhotosForNote(noteId)
            .asFlow()
            .mapToList(ioDispatcher)
            .map { entities -> entities.map {it.toDomain()} }
    }

    override suspend fun insertNotePhoto(notePhoto: NotePhoto): EmptyResult<DataError.Local> {
        try {
            queries.insertNotePhoto(
                id = notePhoto.id.toString(),
                note_id = notePhoto.noteId.toString(),
                local_path = notePhoto.localPath,
                drive_file_id = notePhoto.driveFileId,
                file_name = notePhoto.fileName,
                file_size = notePhoto.fileSize,
                mime_type = notePhoto.mimeType,
                sort_order = notePhoto.sortOrder.toLong(),
                created_at = notePhoto.createdAt
            )
            return Result.Success(Unit)

        } catch (_: Exception){
            return Result.Error(DataError.Local.UNKNOWN)
        }
    }

    override suspend fun updateNotePhotoDriveId(driveFileId: String, id: String): EmptyResult<DataError.Local> {
        try {
            queries.updateNotePhotoDriveId(
                driveFileId = driveFileId,
                id = id
            )
            return Result.Success(Unit)

        } catch (_: Exception){
            return Result.Error(DataError.Local.UNKNOWN)
        }
    }

    override suspend fun deleteNotePhoto(id: String): EmptyResult<DataError.Local> {
        try {
            queries.deleteNotePhoto(
                deletedAt = Clock.System.now(),
                id = id
            )
            return Result.Success(Unit)

        } catch (_: Exception){
            return Result.Error(DataError.Local.UNKNOWN)
        }
    }
}