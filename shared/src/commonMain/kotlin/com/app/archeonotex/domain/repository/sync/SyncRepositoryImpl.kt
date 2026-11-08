package com.app.archeonotex.domain.repository.sync

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToOne
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.app.archeonotex.data.AppPreferences
import com.app.archeonotex.data.drive.DrivePhotoSync
import com.app.archeonotex.data.remote.AuthSession
import com.app.archeonotex.data.sync.SyncEngine
import com.app.archeonotex.data.sync.SyncGate
import com.app.archeonotex.data.sync.SyncReport
import com.app.archeonotex.db.ArcheoNoteX
import com.app.archeonotex.domain.model.dtos.sync.SyncOverview
import com.app.archeonotex.domain.model.dtos.sync.SyncRun
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlin.time.Clock
import kotlin.time.Instant

class SyncRepositoryImpl(
    db: ArcheoNoteX,
    private val preferences: AppPreferences,
    private val engine: SyncEngine,
    private val gate: SyncGate,
    private val authSession: AuthSession,
    private val photoSync: DrivePhotoSync? = null,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val clock: Clock = Clock.System
) : SyncRepository {
    private val outbox = db.sync_outboxQueries
    private val conflicts = db.sync_conflictsQueries
    private val syncState = db.sync_stateQueries
    private val users = db.usersQueries

    private val exclusive = Mutex()

    private val _runState = MutableStateFlow(SyncRun())
    override val runState: Flow<SyncRun> = _runState.asStateFlow()

    override val overview: Flow<SyncOverview> = flow {
        emitAll(
            combine(
                outbox.countPending().asFlow().mapToOne(ioDispatcher),
                outbox.countRejected().asFlow().mapToOne(ioDispatcher),
                conflicts.countUnresolved().asFlow().mapToOne(ioDispatcher),
                syncState.getStateValue(key = KEY_LAST_PULL_AT).asFlow().mapToOneOrNull(ioDispatcher),
                canSyncFlow(),
            ){
                    pending, rejected, conflicts, lastPullAt, canSync ->
                SyncOverview(
                    canSync = canSync,
                    pendingCount = pending.toInt(),
                    rejectedCount = rejected.toInt(),
                    conflictCount = conflicts.toInt(),
                    lastSyncAt = lastPullAt?.let(::parseInstant)
                )
            }
        )
    }

    override fun syncNow() {
        if (!exclusive.tryLock()) return
        _runState.update { it.copy(isRunning = true) }
        scope.launch {
            var report: SyncReport? = null
            try {
                report = photoSync?.syncAround { engine.sync(ignoreBackoff = true) } ?: engine.sync(ignoreBackoff = true)
            } finally {
                _runState.update { previous ->
                    if (report == null) previous.copy(isRunning = false)
                    else SyncRun(isRunning = false, lastReport = report, finishedAt = clock.now())
                }
                exclusive.unlock()
            }
        }
    }

    override suspend fun <T> whileNotSyncing(block: suspend () -> T): T? {
        if (!exclusive.tryLock()) return null
        try {
            return block()
        } finally {
            exclusive.unlock()
        }
    }




    private fun canSyncFlow(): Flow<Boolean> = flow {
        val userId = preferences.activeUserId
        if (userId == null) {
            emit(false)
        } else {
            emitAll(
                combine(
                    users.getUserById(id = userId).asFlow().mapToOneOrNull(ioDispatcher),
                    authSession.isActive,
                ) { _, _ -> gate.canSync() }
            )
        }
    }

    private fun parseInstant(value: String): Instant? = runCatching { Instant.parse(value) }.getOrNull()

    private companion object {
        const val KEY_LAST_PULL_AT = "last_pull_at"
    }




}