package com.app.archeonotex.presentation.util

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat


@Composable
actual fun rememberPermissionRequester(
    permission: AppPermission,
    onResult: (granted: Boolean) -> Unit
): () -> Unit {
    val context = LocalContext.current

    val currentOnResult by rememberUpdatedState(onResult)

    val permissions: Array<String> = when(permission)
    {
        AppPermission.FINE_LOCATION -> arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        AppPermission.RECORD_AUDIO -> arrayOf(
            Manifest.permission.RECORD_AUDIO
        )
    }
    val required = permissions.first()

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        result -> currentOnResult(result[required] == true)
    }

    return remember(permission) {
        {
            val alreadyGranted =
                ContextCompat.checkSelfPermission(context, required) == PackageManager.PERMISSION_GRANTED
            if (alreadyGranted) currentOnResult(true) else launcher.launch(permissions)
        }
    }



}