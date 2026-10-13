package com.app.archeonotex.domain.repository.note

import com.app.archeonotex.domain.error.DataError
import com.app.archeonotex.domain.error.EmptyResult
import com.app.archeonotex.domain.model.NewNote
import com.app.archeonotex.domain.model.Note
import kotlinx.coroutines.flow.Flow
import kotlin.time.Instant

interface NoteRepository {
    fun getNotesForProject(projectId: String) : Flow<List<Note>>
    fun getNoteById(id: String) : Flow<Note?>
    suspend fun createNote(newNote: NewNote) : EmptyResult<DataError.Local>
    suspend fun updateNote(note: Note) : EmptyResult<DataError.Local>
    suspend fun deleteNote(deletedAt: Instant, id: String) : EmptyResult<DataError.Local>
}