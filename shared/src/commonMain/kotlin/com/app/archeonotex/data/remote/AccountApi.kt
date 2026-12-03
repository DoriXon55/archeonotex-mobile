package com.app.archeonotex.data.remote

import com.app.archeonotex.domain.error.EmptyResult
import com.app.archeonotex.domain.error.Result

interface AccountApi {
    suspend fun deleteMyAccount(): EmptyResult<RemoteError>
}

class RestAccountApi(
    private val transport: HttpTransport,
    private val session: AuthSession,
) : AccountApi {

    override suspend fun deleteMyAccount(): EmptyResult<RemoteError> {
        val token = session.accessToken() ?: return Result.Error(RemoteError.UNAUTHORIZED)

        var outcome = transport.delete(PATH, token)
        if (outcome is HttpOutcome.Response && outcome.status == 401) {
            when (val refreshed = session.refresh(rejectedAccessToken = token)) {
                is Result.Success -> outcome = transport.delete(PATH, refreshed.data)
                is Result.Error -> return Result.Error(refreshed.error)
            }
        }

        return when (outcome) {
            is HttpOutcome.Unreachable -> Result.Error(outcome.toRemoteError())
            is HttpOutcome.Response ->
                if (outcome.status in 200..299) Result.Success(Unit) else Result.Error(httpStatusToError(outcome.status))
        }
    }

    private companion object {
        const val PATH = "/users/me"
    }
}