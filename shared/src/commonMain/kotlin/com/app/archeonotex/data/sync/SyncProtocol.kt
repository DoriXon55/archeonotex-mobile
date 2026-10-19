package com.app.archeonotex.data.sync

import com.app.archeonotex.domain.error.Error
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

const val SYNC_PROTOCOL_VERSION = 1

@Serializable
data class PushOperation(
    val opId: String,
    val entityType: String,
    val entityId: String,
    val operation: String,
    val baseVersion: Long,
    val payload: JsonObject
)

@Serializable
data class PushRequest(
    val protocol: Int,
    val deviceId: String,
    val operations: List<PushOperation>
)
@Serializable
enum class PushStatus{
    APPLIED, CONFLICT, REJECTED
}
@Serializable data class PushResult(
    val opId: String,
    val status: PushStatus,
    val version: Long? = null,
    val reason: String? = null,
    val serverRecord: SyncRecord? = null
)
@Serializable data class PushResponse(val results: List<PushResult>)

@Serializable
data class PullRequest(
    val protocol: Int,
    val cursor: String?,
    val limit: Int?
)
@Serializable
data class SyncRecord(
    val entityType: String,
    val entityId: String,
    val version: Long,
    val deleted: Boolean,
    val payload: JsonObject
)

@Serializable
data class PullResponse(
    val changes: List<SyncRecord>,
    val nextCursor: String,
    val hasMore: Boolean,
    val resyncRequired: Boolean = false
)

enum class SyncError : Error {
    NO_INTERNET,
    TIMEOUT,
    SERVER_ERROR,

    // HTTP 429.
    RATE_LIMITED,

    UNAUTHORIZED,
    UPGRADE_REQUIRED,
    PROTOCOL,
    LOCAL_STORAGE,
    UNKNOWN;

    val isTransient: Boolean get() = this == NO_INTERNET || this == TIMEOUT || this == SERVER_ERROR || this == RATE_LIMITED || this == UNKNOWN
}