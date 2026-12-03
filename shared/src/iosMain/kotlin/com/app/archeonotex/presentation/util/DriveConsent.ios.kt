package com.app.archeonotex.presentation.util

import androidx.compose.runtime.Composable

@Composable
actual fun rememberDriveConsent(onResult: (DriveConsentResult) -> Unit): () -> Unit =
    { onResult(DriveConsentResult.Failed) }