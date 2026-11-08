package com.app.archeonotex.domain.repository.sync

import com.app.archeonotex.domain.model.dtos.sync.SyncOverview
import com.app.archeonotex.domain.model.dtos.sync.SyncRun
import kotlinx.coroutines.flow.Flow

interface SyncRepository {
    val overview : Flow<SyncOverview>
    val runState: Flow<SyncRun>
    fun syncNow()
    suspend fun <T> whileNotSyncing(block: suspend () -> T): T?
}