package com.app.archeonotex.data.sync

import com.app.archeonotex.domain.error.Result

interface SyncApi{
    suspend fun push(request: PushRequest) : Result<PushResponse, SyncError>
    suspend fun pull(request: PullRequest) : Result<PullResponse, SyncError>
}