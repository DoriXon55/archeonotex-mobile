package com.app.archeonotex.presentation.util

import android.content.Context
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.Credential
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.GetCredentialInterruptedException
import androidx.credentials.exceptions.GetCredentialProviderConfigurationException
import androidx.credentials.exceptions.GetCredentialUnsupportedException
import androidx.credentials.exceptions.NoCredentialException
import com.app.archeonotex.data.google.GoogleSignInConfig
import com.app.archeonotex.data.google.googleIdentityFromToken
import com.app.archeonotex.domain.error.AccountError
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.cancellation.CancellationException


private const val TAG = "GoogleSignIn"



@Composable
actual fun rememberGoogleSignIn(onResult: (GoogleSignInResult) -> Unit): () -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val currentOnResult by rememberUpdatedState(onResult)

    val inFlight = remember { AtomicBoolean(false) }

    return remember(context) {
        {
            if (inFlight.compareAndSet(false, true)) {
                scope.launch {
                    val result = try {
                        requestGoogleSignIn(context)
                    } catch (e: CancellationException) {
                        inFlight.set(false)
                        currentOnResult(GoogleSignInResult.Cancelled)
                        throw e
                    }
                    inFlight.set(false)
                    currentOnResult(result)
                }
            }
        }
    }
}

private suspend fun requestGoogleSignIn(context: Context) : GoogleSignInResult {
    if (!GoogleSignInConfig.isConfigured) {
        Log.w(TAG, "Google sign-in is not configured: set the Web client ID in GoogleSignInConfig.WEB_CLIENT_ID.")
        return GoogleSignInResult.Failed(AccountError.NOT_CONFIGURED)
    }

    val request = GetCredentialRequest.Builder()
        .addCredentialOption(
            GetSignInWithGoogleOption.Builder(GoogleSignInConfig.WEB_CLIENT_ID).build()
        )
        .build()

    return try {
        val response = CredentialManager.create(context).getCredential(context, request)
        response.credential.toSignInResult()
    } catch (e: CancellationException) {
        throw e
    } catch (e: GetCredentialException) {
        Log.w(TAG, "Google sign-in failed: ${e.type}: ${e.message}")
        when (e) {
            is GetCredentialCancellationException -> GoogleSignInResult.Cancelled
            is NoCredentialException -> GoogleSignInResult.Failed(AccountError.NO_GOOGLE_ACCOUNT)
            is GetCredentialInterruptedException,
            is GetCredentialProviderConfigurationException,
            is GetCredentialUnsupportedException -> GoogleSignInResult.Failed(AccountError.UNAVAILABLE)

            else -> GoogleSignInResult.Failed(AccountError.UNKNOWN)
        }
    } catch (e: Exception) {
        Log.w(TAG, "Google sign-in: unexpected exception", e)
        GoogleSignInResult.Failed(AccountError.UNKNOWN)
    }
}

private fun Credential.toSignInResult(): GoogleSignInResult {
    if (this !is CustomCredential || type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL){
        return GoogleSignInResult.Failed(AccountError.UNKNOWN)
    }
    val google = try {
        GoogleIdTokenCredential.createFrom(data)
    } catch (_: GoogleIdTokenParsingException){
        return GoogleSignInResult.Failed(AccountError.INVALID_TOKEN)
    }
    val identity = googleIdentityFromToken(
        idToken = google.idToken,
        fallbackEmail = google.id,
        fallbackName = google.displayName,
    ) ?: return GoogleSignInResult.Failed(AccountError.INVALID_TOKEN)
    return GoogleSignInResult.Success(identity)
}