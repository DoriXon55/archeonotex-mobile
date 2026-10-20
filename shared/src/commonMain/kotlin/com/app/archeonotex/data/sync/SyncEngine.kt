package com.app.archeonotex.data.sync

import com.app.archeonotex.domain.error.Result
import kotlinx.coroutines.sync.Mutex
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Clock

data class SyncStats(
    val pushed: Int = 0,
    val conflicts: Int = 0,
    val rejected: Int = 0,
    val retryLater: Int = 0,
    val pulled: Int = 0,
)

sealed interface SyncReport{
    data class Done(val stats: SyncStats) : SyncReport
    data class Failed(val error: SyncError, val stats: SyncStats) : SyncReport
    data object Busy : SyncReport
    data object Skippped : SyncReport
}


class SyncEngine(
    private val api: SyncApi,
    private val store: SyncStore,
    private val deviceId: String,
    private val gate: SyncGate = SyncGate {true},
    private val clock: Clock = Clock.System,
    private val backoff: Backoff = Backoff(),
    private val pushBatchSize: Int = DEFAULT_PUSH_BATCH,
    private val pullPageSize: Int = DEFAULT_PULL_PAGE
){
    private val running = Mutex()

    suspend fun sync(ignoreBackoff: Boolean = false) : SyncReport{
        if(!running.tryLock()) return SyncReport.Busy
        var stats = SyncStats()

        try {
            if (!gate.canSync()) return SyncReport.Skippped
            repeat(MAX_ROUNDS){
                val push = push(stats, ignoreBackoff)
                stats = push.stats
                push.error?.let {return SyncReport.Failed(it, stats) }

                val pull = pull(stats)
                stats = pull.stats
                pull.error?.let {return SyncReport.Failed(it, stats)}

                val waiting = when (val r = store.countPending()){
                    is Result.Success -> r.data
                    is Result.Error -> return SyncReport.Failed(r.error, stats)
                }

                if (waiting == 0 || !hasReady(ignoreBackoff)) return SyncReport.Done(stats)
            }
            return SyncReport.Done(stats)

        } catch (e: CancellationException){
            throw e
        } catch (_: Exception){
            return SyncReport.Failed(SyncError.UNKNOWN, stats)
        } finally {
            running.unlock()
        }


    }
    private suspend fun hasReady(ignoreBackoff: Boolean = false) : Boolean{return true}
    private class Step(val stats: SyncStats, val error: SyncError? = null)


    private suspend fun push(start: SyncStats, ignoreBackoff: Boolean) : Step {
        var stats = start

        repeat(MAX_PUSH_BATCHES) {
            val entries = when (val r = store.readyBatch(pushBatchSize, ignoreBackoff)) {
                is Result.Success -> r.data
                is Result.Error -> return Step(stats, r.error)
            }
            if (entries.isEmpty()) return Step(stats)

            val request = PushRequest(
                protocol = SYNC_PROTOCOL_VERSION,
                deviceId = deviceId,
                operations = entries.map { it.op }
            )

            val response = when (val r = api.push(request))
            {
                is Result.Success -> r.data
                is Result.Error -> {
                    if (r.error != SyncError.UNAUTHORIZED && r.error != SyncError.UPGRADE_REQUIRED){
                        val failure = store.recordPushFailure(entries, r.error.name, retryAt(entries))
                        if (failure is Result.Error) return Step(stats, failure.error)
                    }
                    return Step(stats, r.error)
                }
            }
            val outcome = when(val r = store.applyPushResults(entries, response.results, retryAt(entries))){
                is Result.Success -> r.data
                is Result.Error -> return Step(stats, r.error)
            }
            stats = stats.copy(
                pushed = stats.pushed + outcome.applied,
                conflicts = stats.conflicts + outcome.conflicts,
                rejected = stats.rejected + outcome.rejected,
                retryLater = stats.retryLater + outcome.failed
            )
            if (outcome.failed > 0) return Step(stats, SyncError.PROTOCOL)
            }
        return Step(stats)
        }

    private fun retryAt(entries: List<OutboxEntry>) = clock.now() + backoff.delay((entries.maxOfOrNull { it.attemptCount } ?: 0) + 1)

    private suspend fun pull(start: SyncStats): Step {
        var stats = start
        var cursor = when (val r = store.pullCursor()) {
            is Result.Success -> r.data
            is Result.Error -> return Step(stats, r.error)
        }
        var resynced = false
        repeat(MAX_PULL_PAGES) {
            val response = when (val r = api.pull(PullRequest(protocol = SYNC_PROTOCOL_VERSION, cursor = cursor, limit = pullPageSize))) {
                is Result.Success -> r.data
                is Result.Error -> return Step(stats, r.error)
            }
            if (response.resyncRequired) {
                if (resynced || cursor == null) return Step(stats, SyncError.PROTOCOL)
                resynced = true
                cursor = null
                store.clearPullCursor().let { if (it is Result.Error) return Step(stats, it.error) }
                return@repeat
            }
            if (response.hasMore && response.changes.isEmpty()) return Step(stats, SyncError.PROTOCOL)

            val outcome = when (val r = store.applyPullPage(response.changes, response.nextCursor)) {
                is Result.Success -> r.data
                is Result.Error -> return Step(stats, r.error)
            }
            stats = stats.copy(pulled = stats.pulled + outcome.applied)
            if (!response.hasMore) return Step(stats)
            if (response.nextCursor == cursor) return Step(stats, SyncError.PROTOCOL)
            cursor = response.nextCursor
        }
        return Step(stats)
    }

    companion object {
        const val DEFAULT_PUSH_BATCH = 100
        const val DEFAULT_PULL_PAGE = 200
        private const val MAX_ROUNDS = 3
        private const val MAX_PUSH_BATCHES = 50
        private const val MAX_PULL_PAGES = 500
    }

}
