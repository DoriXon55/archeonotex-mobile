@file:OptIn(ExperimentalTime::class)

package com.app.archeonotex.domain.repository.note

import com.app.archeonotex.domain.error.Result
import com.app.archeonotex.domain.model.GeoPoint
import com.app.archeonotex.domain.model.dtos.note.NewNote
import com.app.archeonotex.domain.model.toDomain
import com.app.archeonotex.testutil.SITE_ID
import com.app.archeonotex.testutil.T0
import com.app.archeonotex.testutil.TestEnv
import com.app.archeonotex.testutil.USER_ID
import com.app.archeonotex.testutil.storedPhoto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.ExperimentalTime


class LocalWriteTest {

    private val env = TestEnv()
    private val repository = NoteRepositoryImpl(
        db = env.db,
        ioDispatcher = Dispatchers.Unconfined,
        preferences = env.preferences,
        clock = env.clock,
    )

    @AfterTest
    fun tearDown() = env.close()

    private fun newNote(title: String) = NewNote(
        siteId = SITE_ID,
        title = title,
        content = "Warstwa humusu, ceramika",
        location = GeoPoint(latitude = 50.06, longitude = 19.94, altitude = 220.0),
        recordedAt = T0,
    )

    @Test
    fun `K1 new note is saved with GPS, a CREATE entry in the outbox and queued photos`() = runBlocking<Unit> {
        val result = repository.createNote(newNote("Wykop 1"), photos = listOf(storedPhoto("photo-1")))

        assertIs<Result.Success<Unit>>(result)
        val note = env.db.notesQueries.getNotesForSite(siteId = SITE_ID, userId = USER_ID).executeAsList().single()
        assertEquals("PENDING", note.sync_status)
        assertEquals(0L, note.version)
        assertEquals(50.06, note.latitude)
        assertEquals(19.94, note.longitude)

        val outbox = env.outboxRows().single()
        assertEquals("note", outbox.entity_type)
        assertEquals(note.id, outbox.entity_id)
        assertEquals("CREATE", outbox.operation)
        assertEquals("PENDING", outbox.status)

        val photo = env.db.note_photosQueries.getPhotosForNote(noteId = note.id, userId = USER_ID).executeAsList().single()
        assertEquals("QUEUED", photo.upload_status)
        assertTrue(env.outboxRows().none { it.entity_type == "note_photo" })
    }

    @Test
    fun `K1 editing before sync keeps one outbox entry with CREATE and a new opId`() = runBlocking<Unit> {
        repository.createNote(newNote("Wykop 1"))
        val before = env.outboxRows().single()

        val note = env.note(before.entity_id).toDomain()
        val result = repository.updateNote(note.copy(title = "Wykop 1 – poprawiony"))

        assertIs<Result.Success<Unit>>(result)
        val after = env.outboxRows().single()
        assertEquals(before.id, after.id)
        assertEquals("CREATE", after.operation)
        assertNotEquals(before.op_id, after.op_id)
        assertEquals("Wykop 1 – poprawiony", env.note(before.entity_id).title)
    }

    @Test
    fun `K2 a failure inside the write rolls back both the note and the outbox entry`() = runBlocking<Unit> {
        val result = repository.createNote(
            newNote("Wykop 2"),
            photos = listOf(storedPhoto("duplicate"), storedPhoto("duplicate")),
        )

        assertIs<Result.Error<*>>(result)
        assertTrue(env.db.notesQueries.getNotesForSite(siteId = SITE_ID, userId = USER_ID).executeAsList().isEmpty())
        assertTrue(env.outboxRows().isEmpty())
        assertNull(env.db.note_photosQueries.getNotePhotoForSync(id = "duplicate", userId = USER_ID).executeAsOneOrNull())
    }

    @Test
    fun `a note cannot be saved under a site that does not exist`() = runBlocking<Unit> {
        val result = repository.createNote(newNote("Wykop 3").copy(siteId = "99999999-9999-4999-8999-999999999999"))

        assertIs<Result.Error<*>>(result)
        assertTrue(env.outboxRows().isEmpty())
    }
}