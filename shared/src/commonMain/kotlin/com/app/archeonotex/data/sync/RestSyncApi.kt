package com.app.archeonotex.data.sync

import com.app.archeonotex.data.remote.AuthSession
import com.app.archeonotex.data.remote.HttpOutcome
import com.app.archeonotex.data.remote.HttpTransport
import com.app.archeonotex.data.remote.RemoteJson
import com.app.archeonotex.data.remote.httpStatusToError
import com.app.archeonotex.data.remote.toRemoteError
import com.app.archeonotex.data.remote.toSyncError
import com.app.archeonotex.domain.error.Result
import kotlinx.serialization.DeserializationStrategy


class RestSyncApi(
    private val transport: HttpTransport,
    private val session: AuthSession,
) : SyncApi {

    override suspend fun push(request: PushRequest): Result<PushResponse, SyncError> =
        call("/sync/push", RemoteJson.encodeToString(PushRequest.serializer(), request), PushResponse.serializer())

    override suspend fun pull(request: PullRequest): Result<PullResponse, SyncError> =
        call("/sync/pull", RemoteJson.encodeToString(PullRequest.serializer(), request), PullResponse.serializer())

    private suspend fun <T> call(
        path: String,
        body: String,
        deserializer: DeserializationStrategy<T>,
    ): Result<T, SyncError> {
        val token = session.accessToken() ?: return Result.Error(SyncError.UNAUTHORIZED)

        var outcome = transport.post(path, body, token)
        if (outcome is HttpOutcome.Response && outcome.status == 401) {
            when (val refreshed = session.refresh(rejectedAccessToken = token)) {
                is Result.Success -> outcome = transport.post(path, body, refreshed.data)
                is Result.Error -> return Result.Error(refreshed.error.toSyncError())
            }
        }

        return when (outcome) {
            is HttpOutcome.Unreachable -> Result.Error(outcome.toRemoteError().toSyncError())
            is HttpOutcome.Response -> {
                if (outcome.status !in 200..299) {
                    Result.Error(httpStatusToError(outcome.status).toSyncError())
                } else {
                    try {
                        Result.Success(RemoteJson.decodeFromString(deserializer, outcome.body))
                    } catch (_: IllegalArgumentException) {
                        Result.Error(SyncError.PROTOCOL)
                    }
                }
            }
        }
    }
}