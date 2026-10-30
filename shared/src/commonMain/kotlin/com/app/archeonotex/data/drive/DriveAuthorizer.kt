package com.app.archeonotex.data.drive

interface DriveAuthorizer {
    suspend fun silentToken(): DriveToken
    suspend fun clearToken(token: String)
}

sealed interface DriveToken {
    data class Granted(val accessToken: String) : DriveToken
    data object NeedsConsent : DriveToken
    data object Unavailable : DriveToken
}

const val DRIVE_FILE_SCOPE = "https://www.googleapis.com/auth/drive.file"