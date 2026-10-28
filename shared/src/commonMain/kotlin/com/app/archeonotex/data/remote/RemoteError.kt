package com.app.archeonotex.data.remote

import com.app.archeonotex.data.sync.SyncError
import com.app.archeonotex.domain.error.AccountError
import com.app.archeonotex.domain.error.Error
import kotlinx.serialization.json.Json


enum class RemoteError : Error {
    NO_INTERNET,
    TIMEOUT,

    UNAUTHORIZED,

    RATE_LIMITED,

    UPGRADE_REQUIRED,


    BAD_RESPONSE,

    SERVER_ERROR,
}


internal val RemoteJson: Json = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
}

internal fun HttpOutcome.Unreachable.toRemoteError(): RemoteError =
    if (timeout) RemoteError.TIMEOUT else RemoteError.NO_INTERNET

internal fun httpStatusToError(status: Int): RemoteError = when (status) {
    401 -> RemoteError.UNAUTHORIZED
    403 -> RemoteError.UNAUTHORIZED
    426 -> RemoteError.UPGRADE_REQUIRED
    429 -> RemoteError.RATE_LIMITED
    in 500..599 -> RemoteError.SERVER_ERROR
    else -> RemoteError.BAD_RESPONSE
}

internal fun RemoteError.toSyncError(): SyncError = when (this) {
    RemoteError.NO_INTERNET -> SyncError.NO_INTERNET
    RemoteError.TIMEOUT -> SyncError.TIMEOUT
    RemoteError.UNAUTHORIZED -> SyncError.UNAUTHORIZED
    RemoteError.RATE_LIMITED -> SyncError.RATE_LIMITED
    RemoteError.UPGRADE_REQUIRED -> SyncError.UPGRADE_REQUIRED
    RemoteError.BAD_RESPONSE -> SyncError.PROTOCOL
    RemoteError.SERVER_ERROR -> SyncError.SERVER_ERROR
}

internal fun RemoteError.toAccountError(): AccountError = when (this) {
    RemoteError.NO_INTERNET, RemoteError.TIMEOUT -> AccountError.SERVER_UNREACHABLE
    RemoteError.UNAUTHORIZED -> AccountError.SERVER_REJECTED
    RemoteError.RATE_LIMITED, RemoteError.UPGRADE_REQUIRED, RemoteError.BAD_RESPONSE, RemoteError.SERVER_ERROR ->
        AccountError.SERVER_ERROR
}