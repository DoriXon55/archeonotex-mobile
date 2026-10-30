package com.app.archeonotex.presentation.util

import android.app.Activity
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import com.app.archeonotex.data.drive.await
import com.app.archeonotex.data.drive.driveAuthorizationRequest
import com.google.android.gms.auth.api.identity.Identity
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

private const val TAG = "DriveConsent"

@Composable
actual fun rememberDriveConsent(onResult: (DriveConsentResult) -> Unit): () -> Unit {
    // Okno zgody musi wystartować z Activity. W setContent LocalContext to właśnie ona.
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentOnResult by rememberUpdatedState(onResult)

    // Wynik okna zgody: token wyciągamy z intencji. Wg dokumentacji AuthorizationClient: getAuthorizationResultFromIntent.
    val consentWindow = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { activityResult ->
        if (activityResult.resultCode != Activity.RESULT_OK) {
            currentOnResult(DriveConsentResult.Cancelled)
            return@rememberLauncherForActivityResult
        }
        val result = try {
            val token = Identity.getAuthorizationClient(context).getAuthorizationResultFromIntent(activityResult.data).accessToken
            if (token != null) DriveConsentResult.Granted(token) else DriveConsentResult.Failed
        } catch (e: Exception) {
            Log.w(TAG, "Reading Drive consent result failed: ${e.message}")
            DriveConsentResult.Failed
        }
        currentOnResult(result)
    }

    return remember(context) {
        {
            scope.launch {
                val authorization = try {
                    Identity.getAuthorizationClient(context).authorize(driveAuthorizationRequest()).await()
                } catch (e: CancellationException) {
                    currentOnResult(DriveConsentResult.Cancelled)
                    throw e
                } catch (e: Exception) {
                    // Typ i opis błędu w logcat: tak najłatwiej znaleźć błąd konfiguracji (Drive API, ekran zgody).
                    Log.w(TAG, "Drive authorization failed: ${e.message}")
                    currentOnResult(DriveConsentResult.Failed)
                    return@launch
                }
                val pendingIntent = authorization.pendingIntent
                val token = authorization.accessToken
                when {
                    authorization.hasResolution() && pendingIntent != null ->
                        consentWindow.launch(IntentSenderRequest.Builder(pendingIntent.intentSender).build())
                    token != null -> currentOnResult(DriveConsentResult.Granted(token))
                    else -> currentOnResult(DriveConsentResult.Failed)
                }
            }
        }
    }
}