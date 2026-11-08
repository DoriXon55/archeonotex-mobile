@file:OptIn(ExperimentalTime::class)

package com.app.archeonotex.data.sync

import com.app.archeonotex.domain.error.Result
import com.app.archeonotex.domain.model.dtos.note.NewNote
import com.app.archeonotex.domain.repository.note.NoteRepositoryImpl
import com.app.archeonotex.testutil.SITE_ID
import com.app.archeonotex.testutil.T0
import com.app.archeonotex.testutil.TestEnv
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.JsonObject
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours
import kotlin.time.ExperimentalTime


class OfflineSyncTest {

    private val env = TestEnv()
    private val notes = NoteRepositoryImpl(db = env.db, ioDispatcher = Dispatchers.Unconfined, preferences = env.preferences, clock = env.clock)
    private val store = SqlDelightSyncStore(db = env.db, preferences = env.preferences, ioDispatcher = Dispatchers.Unconfined, clock = env.clock)
    private val server = FakeSyncServer()
    private val engine = SyncEngine(api = server, store = store, deviceId = "device-A", gate = SyncGate { true }, clock = env.clock)

    @AfterTest
    fun tearDown() = env.close()

    private suspend fun createNoteOffline(): String {
        notes.createNote(NewNote(siteId = SITE_ID, title = "Notatka z terenu", content = null, location = null, recordedAt = T0))
        return env.outboxRows().single().entity_id
    }

    @Test
    fun `O1 without network the change and its outbox entry stay untouched and wait for a retry`() = runBlocking<Unit> {
        val id = createNoteOffline()
        val opIdBefore = env.outboxRows().single().op_id
        server.failNext = SyncError.NO_INTERNET

        val report = engine.sync()

        assertIs<SyncReport.Failed>(report)
        assertEquals(SyncError.NO_INTERNET, report.error)
        val row = env.outboxRows().single()
        assertEquals(opIdBefore, row.op_id)
        assertEquals(1L, row.attempt_count)
        assertEquals("NO_INTERNET", row.last_error)
        assertTrue(assertNotNull(row.next_retry_at) > T0)
        assertEquals("PENDING", env.note(id).sync_status)
    }

    @Test
    fun `O2 when the network is back the same operation is sent and the record becomes SYNCED`() = runBlocking<Unit> {
        val id = createNoteOffline()
        val opId = env.outboxRows().single().op_id
        server.failNext = SyncError.NO_INTERNET
        engine.sync()

        env.clock.now = T0 + 1.hours // po czasie oczekiwania
        val report = engine.sync()

        assertIs<SyncReport.Done>(report)
        assertEquals(listOf(opId), server.receivedOpIds)
        assertTrue(env.outboxRows().isEmpty())
        assertEquals("SYNCED", env.note(id).sync_status)
        assertEquals(1L, env.note(id).version)
    }

    @Test
    fun `O3 a lost response is retried with the same opId and does not create a second version`() = runBlocking<Unit> {
        val id = createNoteOffline()
        val opId = env.outboxRows().single().op_id
        server.loseNextResponse = true

        val first = engine.sync()
        assertIs<SyncReport.Failed>(first)
        assertEquals(SyncError.TIMEOUT, first.error)
        assertEquals("PENDING", env.note(id).sync_status)

        env.clock.now = T0 + 1.hours
        val second = engine.sync()

        assertIs<SyncReport.Done>(second)
        assertEquals(listOf(opId, opId), server.receivedOpIds) // ta sama operacja dwa razy
        assertEquals(1L, server.records.getValue(id).version) // a na serwerze nadal jedna wersja
        assertEquals("SYNCED", env.note(id).sync_status)
        assertEquals(1L, env.note(id).version)
    }
}

class FakeSyncServer : SyncApi {
    class Stored(val version: Long, val payload: JsonObject)

    var failNext: SyncError? = null

    var loseNextResponse = false

    val records = HashMap<String, Stored>()
    val receivedOpIds = mutableListOf<String>()
    private val appliedOps = HashMap<String, Long>()

    override suspend fun push(request: PushRequest): Result<PushResponse, SyncError> {
        failNext?.let { failNext = null; return Result.Error(it) }

        val results = request.operations.map { op ->
            receivedOpIds += op.opId
            val replayed = appliedOps[op.opId]
            if (replayed != null) {
                PushResult(opId = op.opId, status = PushStatus.APPLIED, version = replayed)
            } else {
                val current = records[op.entityId]
                if (op.baseVersion != (current?.version ?: 0L)) {
                    PushResult(
                        opId = op.opId,
                        status = PushStatus.CONFLICT,
                        serverRecord = SyncRecord(op.entityType, op.entityId, current!!.version, false, current.payload),
                    )
                } else {
                    val version = (current?.version ?: 0L) + 1
                    records[op.entityId] = Stored(version, op.payload)
                    appliedOps[op.opId] = version
                    PushResult(opId = op.opId, status = PushStatus.APPLIED, version = version)
                }
            }
        }

        if (loseNextResponse) {
            loseNextResponse = false
            return Result.Error(SyncError.TIMEOUT)
        }
        return Result.Success(PushResponse(results))
    }

    override suspend fun pull(request: PullRequest): Result<PullResponse, SyncError> =
        Result.Success(PullResponse(changes = emptyList(), nextCursor = request.cursor ?: "0", hasMore = false))
}