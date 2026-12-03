package com.app.archeonotex.presentation.util

import androidx.compose.runtime.Composable

sealed interface DriveConsentResult {
    data class Granted(val accessToken: String) : DriveConsentResult
    data object Cancelled : DriveConsentResult
    data object Failed : DriveConsentResult
}


@Composable
expect fun rememberDriveConsent(onResult: (DriveConsentResult) -> Unit): () -> Unit