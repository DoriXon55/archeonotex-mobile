package com.app.archeonotex.domain.repository.note

import com.app.archeonotex.domain.error.DataError
import com.app.archeonotex.domain.error.EmptyResult
import com.app.archeonotex.domain.error.Result
import com.app.archeonotex.domain.model.NotePhoto
import kotlinx.coroutines.flow.Flow


interface NotePhotoRepository {
    fun getPhotosForNote(noteId: String) : Flow<List<NotePhoto>>

    suspend fun deleteNotePhoto(id: String) : EmptyResult<DataError.Local>


    suspend fun getNotePhotosToUpload() : Result<List<NotePhoto>, DataError.Local>

    suspend fun completeNotePhotoUpload(id: String, driveFileId: String) : EmptyResult<DataError.Local>

    suspend fun markNotePhotoUploadFailed(id: String) : EmptyResult<DataError.Local>

    suspend fun getNotePhotosToTrash() : Result<List<NotePhoto>, DataError.Local>

    suspend fun markNotePhotoTrashed(id: String) : EmptyResult<DataError.Local>

    suspend fun setNotePhotoLocalPath(id: String, localPath: String) : EmptyResult<DataError.Local>
}