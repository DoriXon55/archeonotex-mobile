package com.app.archeonotex.presentation.util

import androidx.compose.runtime.Composable

@Composable
actual fun rememberPermissionRequester(
    permission: AppPermission,
    onResult: (granted: Boolean) -> Unit,
): () -> Unit = { onResult(false) }