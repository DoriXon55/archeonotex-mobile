package com.app.archeonotex.data.sync

import com.app.archeonotex.domain.error.Result

class UnavailableSyncApi : SyncApi {
    override suspend fun push(request: PushRequest): Result<PushResponse, SyncError> {
        return Result.Error(SyncError.SERVER_ERROR)
    }

    override suspend fun pull(request: PullRequest): Result<PullResponse, SyncError> {
        return Result.Error(SyncError.SERVER_ERROR)
    }
}