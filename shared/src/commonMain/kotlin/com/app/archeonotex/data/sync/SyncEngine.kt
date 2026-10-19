package com.app.archeonotex.data.sync

import kotlinx.coroutines.sync.Mutex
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
    private val pullPagesSize: Int = DEFAULT_PULL_PAGE
){
    private val running = Mutex()

    suspend fun sync(ignoreBackoff: Boolean = false) : SyncReport{return SyncReport.Done(SyncStats()) }
    private suspend fun hasReady(ignoreBackoff: Boolean = false) : Boolean{return true}


    private suspend fun push(start: SyncGate, ignoreBackoff: Boolean) : Step {}
    private suspend fun pull(start: SyncStats): Step {}

    companion object {
        const val DEFAULT_PUSH_BATCH = 100
        const val DEFAULT_PULL_PAGE = 200
        private const val MAX_ROUNDS = 3
        private const val MAX_PUSH_BATCHES = 50
        private const val MAX_PULL_PAGES = 500
    }

}