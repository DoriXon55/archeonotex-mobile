package com.app.archeonotex.domain.repository.note

import com.app.archeonotex.domain.error.DataError
import com.app.archeonotex.domain.error.EmptyResult
import com.app.archeonotex.domain.model.NotePhoto
import kotlinx.coroutines.flow.Flow

interface NotePhotoRepository {
    fun getPhotosForNote(noteId: String) : Flow<List<NotePhoto>>
    suspend fun insertNotePhoto(notePhoto: NotePhoto) : EmptyResult<DataError.Local>
    suspend fun updateNotePhotoDriveId(driveFileId: String, id: String) : EmptyResult<DataError.Local>
    suspend fun deleteNotePhoto(id: String) : EmptyResult<DataError.Local>
}