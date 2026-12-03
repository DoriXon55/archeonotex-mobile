package com.app.archeonotex.domain.photo

import com.app.archeonotex.domain.error.EmptyResult
import com.app.archeonotex.domain.error.Error
import kotlinx.coroutines.flow.Flow
import kotlin.time.Instant


interface PhotoSyncRepository {

    val status: Flow<DriveStatus>

    suspend fun connect(accessToken: String): EmptyResult<DriveProblem>

    fun disconnect()

    suspend fun ensureLocal(photo: PhotoRef): String?

    suspend fun downloadMissingForProject(projectId: String)
}

data class DriveStatus(
    val isEnabled: Boolean = false,
    val accountEmail: String? = null,
    val pendingCount: Int = 0,
    val isRunning: Boolean = false,
    val lastResult: PhotoSyncResult? = null,
)

data class PhotoSyncResult(
    val uploaded: Int,
    val failed: Int,
    val trashed: Int,
    val problem: DriveProblem?,
    val finishedAt: Instant,
)

enum class DriveProblem : Error {
    NEEDS_CONSENT,

    WRONG_ACCOUNT,
    NO_INTERNET,
    STORAGE_FULL,
    RATE_LIMITED,
    SERVER_ERROR,

    UNAVAILABLE,
    UNKNOWN,
}