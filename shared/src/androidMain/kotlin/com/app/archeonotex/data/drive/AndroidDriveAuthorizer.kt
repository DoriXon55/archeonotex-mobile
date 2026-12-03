package com.app.archeonotex.data.drive

import android.content.Context
import android.util.Log
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.ClearTokenRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import com.google.android.gms.tasks.Task
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.cancellation.CancellationException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

private const val TAG = "DriveAuthorizer"

internal fun driveAuthorizationRequest(): AuthorizationRequest =
    AuthorizationRequest.builder()
        .setRequestedScopes(listOf(Scope(DRIVE_FILE_SCOPE)))
        .build()


class AndroidDriveAuthorizer(context: Context) : DriveAuthorizer {

    private val client = Identity.getAuthorizationClient(context.applicationContext)

    override suspend fun silentToken(): DriveToken =
        try {
            val result = client.authorize(driveAuthorizationRequest()).await()
            val token = result.accessToken
            when {
                result.hasResolution() -> DriveToken.NeedsConsent
                token != null -> DriveToken.Granted(token)
                else -> DriveToken.Unavailable
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Drive authorization failed: ${e.message}")
            DriveToken.Unavailable
        }

    override suspend fun clearToken(token: String) {
        try {
            client.clearToken(ClearTokenRequest.builder().setToken(token).build()).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Clearing Drive token failed: ${e.message}")
        }
    }
}

internal suspend fun <T> Task<T>.await(): T = suspendCancellableCoroutine { continuation ->
    addOnSuccessListener { value -> if (continuation.isActive) continuation.resume(value) }
    addOnFailureListener { error -> if (continuation.isActive) continuation.resumeWithException(error) }
    addOnCanceledListener { continuation.cancel() }
}