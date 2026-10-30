package com.app.archeonotex.domain.repository.sync

import com.app.archeonotex.domain.error.EmptyResult
import com.app.archeonotex.domain.model.ConflictError
import com.app.archeonotex.domain.model.SyncConflict
import kotlinx.coroutines.flow.Flow


interface ConflictRepository {
    fun getUnresolvedConflicts(): Flow<List<SyncConflict>>

    suspend fun keepServerVersion(conflictId: Long): EmptyResult<ConflictError>

    suspend fun restoreLocalVersion(conflictId: Long): EmptyResult<ConflictError>
}