package com.app.archeonotex.domain.repository.note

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
import com.app.archeonotex.domain.error.Result
import com.app.archeonotex.domain.model.NewNote
import com.app.archeonotex.domain.model.Note
import com.app.archeonotex.domain.model.toDomain
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.uuid.Uuid

class NoteRepositoryImpl(
    db: ArcheoNoteX,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val preferences: AppPreferences
) : NoteRepository {

    private val queries = db.notesQueries

    override fun getNotesForProject(projectId: String): Flow<List<Note>> = preferences.withUserFlowList {
        userId -> return queries.getNotesForProject(
        projectId = projectId,
        userId = userId
    ).asFlow().mapToList(ioDispatcher).map { entities -> entities.map { it.toDomain() } }
    }

    override fun getNoteById(id: String): Flow<Note?> = preferences.withUserFlow {
        userId -> return queries.getNoteById(
        id = id,
        userId = userId
    ).asFlow().mapToOneOrNull(ioDispatcher).map { entity -> entity?.toDomain() }
    }

    override suspend fun createNote(newNote: NewNote): EmptyResult<DataError.Local> = withContext(ioDispatcher){
        preferences.withUser {
            userId ->
            val now = Clock.System.now()
            try {
                queries.createNote(
                    id = Uuid.random().toString(),
                    project_id = newNote.projectId,
                    user_id = userId,
                    title = newNote.title,
                    content = newNote.content,
                    latitude = newNote.location?.latitude,
                    longitude = newNote.location?.longitude,
                    altitude = newNote.location?.altitude,
                    recorded_at = newNote.recordedAt,
                    created_at = now,
                    updated_at = now,
                    version = 0L
                )
            Result.Success(Unit)
            } catch (_: Exception){
                Result.Error(DataError.Local.UNKNOWN)
            }
        }
    }

    override suspend fun updateNote(note: Note): EmptyResult<DataError.Local> = withContext(ioDispatcher){
        preferences.withUser {
                userId -> try {
            queries.updateNote(
                title = note.title,
                content = note.content,
                latitude = note.latitude,
                longitude = note.longitude,
                altitude = note.altitude,
                recorded_at = note.recordedAt,
                updated_at = note.updatedAt,
                id = note.id.toString(),
                user_id = note.userId.toString()
            )
            Result.Success(Unit)
        } catch (_: Exception){
            Result.Error(DataError.Local.UNKNOWN)
        }
        }
    }

    override suspend fun deleteNote(
        deletedAt: Instant,
        id: String
    ): EmptyResult<DataError.Local> = withContext(ioDispatcher){
        preferences.withUser {
                userId -> try {
            queries.deleteNote(
                deletedAt = Clock.System.now(),
                id = id,
                userId = userId
            )
            Result.Success(Unit)
        } catch (_: Exception){
            Result.Error(DataError.Local.UNKNOWN)
        }
        }
    }
}