@file:OptIn(ExperimentalTime::class)

package com.app.archeonotex.data.sync

import com.app.archeonotex.domain.error.Result
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import kotlinx.serialization.json.JsonObject
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

class SyncEngineTest {

    private val store = MemorySyncStore()
    private val api = ScriptedSyncApi()
    private val engine = SyncEngine(api = api, store = store, deviceId = "device-A", gate = SyncGate { true })

    @Test
    fun `E1 without a Google session the sync is skipped and nothing is sent`() = runBlocking<Unit> {
        store.add("note-1")
        val engine = SyncEngine(api = api, store = store, deviceId = "device-A", gate = SyncGate { false })

        val report = engine.sync()

        assertIs<SyncReport.Skipped>(report)
        assertTrue(api.calls.isEmpty())
        assertEquals(1, store.pending.size)
    }

    @Test
    fun `E2 local changes are sent first and then the server changes are downloaded`() = runBlocking<Unit> {
        store.add("note-1")
        store.add("note-2")
        api.pullPages += PullResponse(changes = listOf(record("note-9")), nextCursor = "3", hasMore = false)

        val report = engine.sync()

        assertIs<SyncReport.Done>(report)
        assertEquals(listOf("push", "pull"), api.calls)
        assertEquals(2, report.stats.pushed)
        assertEquals(1, report.stats.pulled)
        assertTrue(store.pending.isEmpty())
        assertEquals("3", store.cursor)
        assertEquals(listOf("note-9"), store.pulled)
    }

    @Test
    fun `E3 pull goes page by page and every request starts at the cursor from the previous page`() = runBlocking<Unit> {
        store.cursor = "10"
        api.pullPages += PullResponse(changes = listOf(record("a"), record("b")), nextCursor = "12", hasMore = true)
        api.pullPages += PullResponse(changes = listOf(record("c")), nextCursor = "13", hasMore = false)

        val report = engine.sync()

        assertIs<SyncReport.Done>(report)
        assertEquals(listOf<String?>("10", "12"), api.pullCursors)
        assertEquals(listOf("a", "b", "c"), store.pulled)
        assertEquals("13", store.cursor)
    }

    @Test
    fun `E4 when the server asks for a resync the cursor is cleared and pull starts from the beginning`() = runBlocking<Unit> {
        store.cursor = "50"
        api.pullPages += PullResponse(changes = emptyList(), nextCursor = "0", hasMore = false, resyncRequired = true)
        api.pullPages += PullResponse(changes = listOf(record("a")), nextCursor = "1", hasMore = false)

        val report = engine.sync()

        assertIs<SyncReport.Done>(report)
        assertEquals(listOf<String?>("50", null), api.pullCursors)
        assertEquals(1, store.clearCalls)
        assertEquals("1", store.cursor)
    }

    @Test
    fun `E5 a second sync started while the first one is running returns Busy`() = runBlocking<Unit> {
        store.add("note-1")
        val gate = CompletableDeferred<Unit>()
        api.beforePush = { gate.await() }

        var first: SyncReport? = null
        val job = launch { first = engine.sync() }
        yield()

        val second = engine.sync()
        gate.complete(Unit)
        job.join()

        assertIs<SyncReport.Busy>(second)
        assertIs<SyncReport.Done>(first)
        assertEquals(1, api.calls.count { it == "push" })
    }

    private fun record(id: String) =
        SyncRecord(entityType = "note", entityId = id, version = 1, deleted = false, payload = JsonObject(emptyMap()))
}

class MemorySyncStore : SyncStore {
    val pending = mutableListOf<OutboxEntry>()
    val pulled = mutableListOf<String>()
    var cursor: String? = null
    var clearCalls = 0
    private var nextId = 1L

    fun add(entityId: String) {
        val id = nextId++
        pending += OutboxEntry(
            outboxId = id,
            userId = "user-1",
            attemptCount = 0,
            op = PushOperation(
                opId = "op-$id", entityType = "note", entityId = entityId, operation = "CREATE",
                baseVersion = 0, payload = JsonObject(emptyMap()),
            ),
        )
    }

    override suspend fun readyBatch(limit: Int, ignoreBackoff: Boolean): Result<List<OutboxEntry>, SyncError> =
        Result.Success(pending.take(limit))

    override suspend fun countPending(): Result<Int, SyncError> = Result.Success(pending.size)

    override suspend fun applyPushResults(
        entries: List<OutboxEntry>,
        results: List<PushResult>,
        retryAt: Instant,
    ): Result<PushOutcome, SyncError> {
        val applied = results.filter { it.status == PushStatus.APPLIED }.map { it.opId }.toSet()
        pending.removeAll { it.op.opId in applied }
        return Result.Success(PushOutcome(applied = applied.size, conflicts = 0, rejected = 0, failed = 0))
    }

    override suspend fun pullCursor(): Result<String?, SyncError> = Result.Success(cursor)

    override suspend fun recordPushFailure(entries: List<OutboxEntry>, error: String, retryAt: Instant): Result<Unit, SyncError> =
        Result.Success(Unit)

    override suspend fun applyPullPage(changes: List<SyncRecord>, nextCursor: String): Result<PullOutcome, SyncError> {
        pulled += changes.map { it.entityId }
        cursor = nextCursor
        return Result.Success(PullOutcome(applied = changes.size, skipped = 0))
    }

    override suspend fun clearPullCursor(): Result<Unit, SyncError> {
        clearCalls++
        cursor = null
        return Result.Success(Unit)
    }
}

class ScriptedSyncApi : SyncApi {
    val calls = mutableListOf<String>()
    val pullCursors = mutableListOf<String?>()
    val pullPages = ArrayDeque<PullResponse>()
    var beforePush: suspend () -> Unit = {}
    private var version = 0L

    override suspend fun push(request: PushRequest): Result<PushResponse, SyncError> {
        calls += "push"
        beforePush()
        return Result.Success(
            PushResponse(request.operations.map { PushResult(opId = it.opId, status = PushStatus.APPLIED, version = ++version) }),
        )
    }

    override suspend fun pull(request: PullRequest): Result<PullResponse, SyncError> {
        calls += "pull"
        pullCursors += request.cursor
        val page = pullPages.removeFirstOrNull()
            ?: PullResponse(changes = emptyList(), nextCursor = request.cursor ?: "0", hasMore = false)
        return Result.Success(page)
    }
}