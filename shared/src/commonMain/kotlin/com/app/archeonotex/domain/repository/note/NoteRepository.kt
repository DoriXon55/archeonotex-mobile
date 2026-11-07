package com.app.archeonotex.domain.repository.note

import com.app.archeonotex.domain.error.DataError
import com.app.archeonotex.domain.error.EmptyResult
import com.app.archeonotex.domain.model.dtos.note.NewNote
import com.app.archeonotex.domain.model.Note
import com.app.archeonotex.domain.photo.PhotoChanges
import com.app.archeonotex.domain.photo.StoredPhoto
import kotlinx.coroutines.flow.Flow

interface NoteRepository {
    fun getNotesForSite(siteId: String) : Flow<List<Note>>

    fun getNotesForProject(projectId: String) : Flow<List<Note>>
    fun getNoteById(id: String) : Flow<Note?>
    suspend fun createNote(newNote: NewNote, photos: List<StoredPhoto> = emptyList()) : EmptyResult<DataError.Local>
    suspend fun updateNote(note: Note, photoChanges: PhotoChanges = PhotoChanges()) : EmptyResult<DataError.Local>
    suspend fun deleteNote(id: String) : EmptyResult<DataError.Local>
}