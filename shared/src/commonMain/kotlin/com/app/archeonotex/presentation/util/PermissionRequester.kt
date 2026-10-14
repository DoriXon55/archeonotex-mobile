package com.app.archeonotex.presentation.util

import androidx.compose.runtime.Composable

enum class AppPermission{
    FINE_LOCATION,
    RECORD_AUDIO
}


@Composable
expect fun rememberPermissionRequester(
    permission: AppPermission,
    onResult: (granted: Boolean) -> Unit
): () -> Unit