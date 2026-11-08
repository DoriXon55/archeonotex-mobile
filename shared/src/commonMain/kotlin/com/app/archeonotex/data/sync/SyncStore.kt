package com.app.archeonotex.data.sync

import com.app.archeonotex.data.AppPreferences
import com.app.archeonotex.db.ArcheoNoteX
import com.app.archeonotex.domain.error.Result
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import kotlin.time.Clock
import kotlin.time.Instant

data class OutboxEntry(
    val outboxId: Long,
    val userId: String,
    val attemptCount: Int,
    val op: PushOperation
)

data class PushOutcome(val applied: Int, val conflicts: Int, val rejected: Int, val failed: Int)

data class PullOutcome(val applied: Int, val skipped: Int)

interface SyncStore {
    suspend fun readyBatch(limit: Int, ignoreBackoff: Boolean = false) : Result<List<OutboxEntry>, SyncError>
    suspend fun countPending(): Result<Int, SyncError>
    suspend fun applyPushResults(entries: List<OutboxEntry>, results: List<PushResult>, retryAt: Instant) : Result<PushOutcome, SyncError>
    suspend fun pullCursor() : Result<String?, SyncError>
    suspend fun recordPushFailure(entries: List<OutboxEntry>, error: String, retryAt: Instant) : Result<Unit, SyncError>
    suspend fun applyPullPage(changes: List<SyncRecord>, nextCursor: String) : Result<PullOutcome, SyncError>
    suspend fun clearPullCursor(): Result<Unit, SyncError>
}

private class NoActiveUserException : RuntimeException()

class SqlDelightSyncStore(
    private val db: ArcheoNoteX,
    private val preferences: AppPreferences,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val clock: Clock = Clock.System
) : SyncStore {

    private val outbox = db.sync_outboxQueries
    private val state = db.sync_stateQueries
    private val conflicts = db.sync_conflictsQueries
    private val adapters: Map<String, EntitySyncAdapter> = allSyncAdapters(db).associateBy { it.type.wire }



    private suspend fun <T> io(block: () -> T) : Result<T, SyncError> = withContext(ioDispatcher){
        try {
            Result.Success(block())
        } catch (e: CancellationException){
            throw e
        } catch (_ : NoActiveUserException){
            Result.Error(SyncError.UNAUTHORIZED)
        } catch (_ : MalformedRecordException){
            Result.Error(SyncError.PROTOCOL)
        } catch (_: Exception){
            Result.Error(SyncError.LOCAL_STORAGE)
        }
    }

    private fun activeUser() : String = preferences.activeUserId ?: throw NoActiveUserException()
    private fun cursorKey(userId: String) = "$KEY_PULL_CURSOR:$userId"


    override suspend fun readyBatch(
        limit: Int,
        ignoreBackoff: Boolean
    ): Result<List<OutboxEntry>, SyncError> = io {
        val userId = activeUser()
        val now = clock.now()
        val batch = ArrayList<OutboxEntry>()
        db.transaction {
            val pending = outbox.selectAll().executeAsList().filter { it.status == STATUS_PENDING }
            for (row in pending){
                if (batch.size >= limit) break
                val retryAt = row.next_retry_at
                if (!ignoreBackoff && retryAt != null && retryAt > now) break

                val adapter = adapters[row.entity_type]
                val snapshot = adapter?.snapshot(row.entity_id, userId)

                if (adapter == null || snapshot == null){
                    outbox.markRejected(
                        reason = if (adapter == null) "UNKNOWN_ENTITY_TYPE" else "ENTITY_MISSING",
                        id = row.id,
                        opId = row.op_id
                    )
                    continue
                }
                batch += OutboxEntry(
                    outboxId = row.id,
                    userId = userId,
                    attemptCount = row.attempt_count.toInt(),
                    op = PushOperation(
                        opId = row.op_id,
                        entityType = row.entity_type,
                        entityId = row.entity_id,
                        operation = wireOperation(row.operation, snapshot.version),
                        baseVersion = snapshot.version,
                        payload = snapshot.payload
                ),
                )
            }
        }
        batch
    }

    private fun wireOperation(stored: String, baseVersion: Long) : String = when{
        stored == SyncOperation.DELETE.name -> stored
        baseVersion == 0L -> SyncOperation.CREATE.name
        else -> SyncOperation.UPDATE.name
    }

    override suspend fun countPending(): Result<Int, SyncError> = io {
        outbox.countPending().executeAsOne().toInt()
    }

    override suspend fun applyPushResults(
        entries: List<OutboxEntry>,
        results: List<PushResult>,
        retryAt: Instant,
    ): Result<PushOutcome, SyncError> = io {
        val byOp = HashMap<String, PushResult>()
        results.forEach { byOp[it.opId] = it }
        var applied = 0
        var conflicted = 0
        var rejected = 0
        var failed = 0
        db.transaction {
            for (entry in entries) {
                val result = byOp[entry.op.opId]
                val problem = if (result == null) "NO_RESULT" else contractProblem(entry, result)
                if (result == null || problem != null) {
                    failEntry(entry, problem ?: "NO_RESULT", retryAt)
                    failed++
                    continue
                }
                when (result.status) {
                    PushStatus.APPLIED -> { ack(entry, result.version!!, result.serverRecord); applied++ }
                    PushStatus.CONFLICT -> { resolveConflict(entry, result); conflicted++ }
                    PushStatus.REJECTED -> {
                        outbox.markRejected(reason = result.reason ?: "REJECTED", id = entry.outboxId, opId = entry.op.opId)
                        rejected++
                    }
                }
            }
        }
        PushOutcome(applied = applied, conflicts = conflicted, rejected = rejected, failed = failed)
    }

    override suspend fun pullCursor(): Result<String?, SyncError> = io {
        state.getStateValue(cursorKey(activeUser())).executeAsOneOrNull()
    }



    override suspend fun recordPushFailure(
        entries: List<OutboxEntry>,
        error: String,
        retryAt: Instant
    ): Result<Unit, SyncError> = io {
        db.transaction {
            entries.forEach {
                failEntry(it, error, retryAt)
            }
        }
    }

    private fun failEntry(entry: OutboxEntry, error: String, retryAt: Instant) {
        val row = outbox.selectById(entry.outboxId).executeAsOneOrNull() ?: return
        if (row.op_id != entry.op.opId) return
        outbox.recordFailure(error = error, nextRetryAt = retryAt, id = row.id)
    }


    override suspend fun applyPullPage(changes: List<SyncRecord>, nextCursor: String): Result<PullOutcome, SyncError> = io {
        val userId = activeUser()
        var applied = 0
        var skipped = 0
        db.transaction {
            for (change in changes) {
                val adapter = adapters[change.entityType]
                if (adapter == null) {
                    // Typ, którego ta wersja aplikacji nie zna (nowszy serwer): pomijamy, ale kursor i tak przesuwamy.
                    skipped++
                    continue
                }
                adapter.applyRemote(change, userId)
                applied++
            }
            state.setStateValue(key = cursorKey(userId), value = nextCursor)
            state.setStateValue(key = KEY_LAST_PULL_AT, value = clock.now().toString())
        }
        PullOutcome(applied = applied, skipped = skipped)
    }


    override suspend fun clearPullCursor(): Result<Unit, SyncError> = io {
        state.deleteStateKey(key = cursorKey(activeUser()))
    }

    private fun contractProblem(entry: OutboxEntry, result: PushResult): String? = when (result.status) {
        PushStatus.APPLIED -> {
            val newer = result.serverRecord
            when {
                result.version == null || result.version <= 0L -> "BAD_RESULT: APPLIED without a version"
                newer != null && (newer.entityType != entry.op.entityType || newer.entityId != entry.op.entityId || newer.version <= result.version) ->
                    "BAD_RESULT: record attached to APPLIED is not newer"
                else -> null
            }
        }
        PushStatus.CONFLICT -> {
            val server = result.serverRecord
            val local = adapters[entry.op.entityType]?.snapshot(entry.op.entityId, entry.userId)
            when {
                server == null -> "BAD_RESULT: CONFLICT without a server record"
                server.entityType != entry.op.entityType || server.entityId != entry.op.entityId ->
                    "BAD_RESULT: server record belongs to a different entity"
                local != null && server.version <= local.version -> "BAD_RESULT: server version is not newer than the local one"
                else -> null
            }
        }
        PushStatus.REJECTED -> null
    }

    private fun ack(entry: OutboxEntry, version: Long, newer: SyncRecord?) {
        val adapter = adapters.getValue(entry.op.entityType)
        val row = outbox.selectById(entry.outboxId).executeAsOneOrNull()
        if (row != null && row.op_id == entry.op.opId) {
            outbox.deleteIfOpMatches(id = row.id, opId = row.op_id)
            adapter.markSynced(entry.op.entityId, entry.userId, version)
            if (newer != null) adapter.applyRemote(newer, entry.userId)
            return
        }
        adapter.setServerVersion(entry.op.entityId, entry.userId, version)
    }

    private fun resolveConflict(entry: OutboxEntry, result: PushResult) {
        val server = result.serverRecord!!
        val adapter = adapters.getValue(entry.op.entityType)
        val local = adapter.snapshot(entry.op.entityId, entry.userId)
        val bothDeleted = entry.op.operation == SyncOperation.DELETE.name && server.deleted
        if (!bothDeleted) {
            conflicts.insertConflict(
                entityType = entry.op.entityType,
                entityId = entry.op.entityId,
                reason = result.reason ?: "VERSION_CONFLICT",
                localPayload = (local?.payload ?: entry.op.payload).toString(),
                serverPayload = server.payload.toString(),
                serverVersion = server.version,
                createdAt = clock.now(),
            )
        }
        val row = outbox.selectById(entry.outboxId).executeAsOneOrNull()
        if (row != null) outbox.deleteIfOpMatches(id = row.id, opId = row.op_id)
        if (local != null) adapter.markSynced(entry.op.entityId, entry.userId, local.version)
        adapter.applyRemote(server, entry.userId)
    }



    private companion object {
        const val STATUS_PENDING = "PENDING"
        const val KEY_PULL_CURSOR = "pull_cursor"
        const val KEY_LAST_PULL_AT = "last_pull_at"
    }


}