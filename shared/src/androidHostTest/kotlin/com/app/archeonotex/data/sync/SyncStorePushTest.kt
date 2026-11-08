@file:OptIn(ExperimentalTime::class)

package com.app.archeonotex.data.sync

import com.app.archeonotex.domain.error.Result
import com.app.archeonotex.domain.model.dtos.note.NewNote
import com.app.archeonotex.domain.repository.note.NoteRepositoryImpl
import com.app.archeonotex.testutil.SITE_ID
import com.app.archeonotex.testutil.T0
import com.app.archeonotex.testutil.TestEnv
import com.app.archeonotex.testutil.notePayload
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.ExperimentalTime


class SyncStorePushTest {

    private val env = TestEnv()
    private val notes = NoteRepositoryImpl(db = env.db, ioDispatcher = Dispatchers.Unconfined, preferences = env.preferences, clock = env.clock)
    private val store = SqlDelightSyncStore(db = env.db, preferences = env.preferences, ioDispatcher = Dispatchers.Unconfined, clock = env.clock)

    @AfterTest
    fun tearDown() = env.close()

    private suspend fun createAndBatch(title: String): OutboxEntry {
        notes.createNote(NewNote(siteId = SITE_ID, title = title, content = null, location = null, recordedAt = T0))
        val batch = (store.readyBatch(limit = 100) as Result.Success).data
        return batch.single()
    }

    @Test
    fun `new record is sent as CREATE with base version 0`() = runBlocking<Unit> {
        val entry = createAndBatch("Notatka")

        assertEquals("note", entry.op.entityType)
        assertEquals("CREATE", entry.op.operation)
        assertEquals(0L, entry.op.baseVersion)
        assertEquals("Notatka", entry.op.payload["title"]?.jsonPrimitive?.content)
    }

    @Test
    fun `APPLIED removes the outbox entry and marks the record SYNCED with the server version`() = runBlocking<Unit> {
        val entry = createAndBatch("Notatka")

        store.applyPushResults(
            entries = listOf(entry),
            results = listOf(PushResult(opId = entry.op.opId, status = PushStatus.APPLIED, version = 1)),
            retryAt = T0,
        )

        assertTrue(env.outboxRows().isEmpty())
        val note = env.note(entry.op.entityId)
        assertEquals("SYNCED", note.sync_status)
        assertEquals(1L, note.version)
    }

    @Test
    fun `REJECTED parks the entry with the reason and it is not sent again`() = runBlocking<Unit> {
        val entry = createAndBatch("Notatka bez projektu")

        store.applyPushResults(
            entries = listOf(entry),
            results = listOf(PushResult(opId = entry.op.opId, status = PushStatus.REJECTED, reason = "PARENT_MISSING")),
            retryAt = T0,
        )

        val row = env.outboxRows().single()
        assertEquals("REJECTED", row.status)
        assertEquals("PARENT_MISSING", row.last_error)
        assertEquals("PENDING", env.note(entry.op.entityId).sync_status) // zmiana nie zniknęła po cichu
        assertTrue((store.readyBatch(limit = 100) as Result.Success).data.isEmpty())
    }

    @Test
    fun `CONFLICT keeps a copy of the local version and applies the server version`() = runBlocking<Unit> {
        val entry = createAndBatch("Tytuł z telefonu")
        val server = SyncRecord(
            entityType = "note",
            entityId = entry.op.entityId,
            version = 3,
            deleted = false,
            payload = notePayload(title = "Tytuł z serwera"),
        )

        store.applyPushResults(
            entries = listOf(entry),
            results = listOf(
                PushResult(opId = entry.op.opId, status = PushStatus.CONFLICT, reason = "VERSION_CONFLICT", serverRecord = server),
            ),
            retryAt = T0,
        )

        val note = env.note(entry.op.entityId)
        assertEquals("Tytuł z serwera", note.title)
        assertEquals(3L, note.version)
        assertEquals("SYNCED", note.sync_status)
        assertTrue(env.outboxRows().isEmpty())

        val conflict = env.db.sync_conflictsQueries.selectUnresolved().executeAsList().single()
        assertEquals("note", conflict.entity_type)
        assertEquals(entry.op.entityId, conflict.entity_id)
        assertEquals(3L, conflict.server_version)
        assertTrue("Tytuł z telefonu" in conflict.local_payload)
    }
}