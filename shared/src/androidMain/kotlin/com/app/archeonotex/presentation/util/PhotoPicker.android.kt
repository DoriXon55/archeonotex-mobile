package com.app.archeonotex.presentation.util

import android.content.ActivityNotFoundException
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import com.app.archeonotex.data.photo.AndroidPhotoStorage
import com.app.archeonotex.domain.photo.PhotoError
import com.app.archeonotex.domain.photo.PickedPhoto
import java.io.File
import java.io.IOException
import kotlin.uuid.Uuid

private const val MAX_GALLERY_PHOTOS = 10

@Composable
actual fun rememberPhotoPicker(
    onPicked: (List<PickedPhoto>) -> Unit,
    onError: (PhotoError) -> Unit,
): PhotoPickerLauncher {
    val context = LocalContext.current
    val currentOnPicked by rememberUpdatedState(onPicked)
    val currentOnError by rememberUpdatedState(onError)

    var pendingCapture by rememberSaveable { mutableStateOf<String?>(null) }

    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { saved ->
        val path = pendingCapture
        pendingCapture = null
        if (path != null) {
            val file = File(path)
            if (saved && file.length() > 0) currentOnPicked(listOf(PickedPhoto(uri = path, deleteAfterImport = true)))
            else file.delete()
        }
    }

    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(MAX_GALLERY_PHOTOS)) { uris ->
        if (uris.isNotEmpty()) currentOnPicked(uris.map { PickedPhoto(uri = it.toString()) })
    }

    return remember(context) {
        PhotoPickerLauncher(
            takePhoto = {
                val file = try {
                    newCaptureFile(context)
                } catch (_: IOException) {
                    null
                }
                if (file == null) {
                    currentOnError(PhotoError.UNKNOWN)
                } else {
                    val uri = FileProvider.getUriForFile(context, "${context.packageName}.reports", file)
                    pendingCapture = file.absolutePath
                    try {
                        camera.launch(uri)
                    } catch (_: ActivityNotFoundException) {
                        pendingCapture = null
                        file.delete()
                        currentOnError(PhotoError.NO_APP)
                    } catch (_: SecurityException) {
                        pendingCapture = null
                        file.delete()
                        currentOnError(PhotoError.NO_APP)
                    }
                }
            },
            pickFromGallery = {
                try {
                    gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                } catch (_: ActivityNotFoundException) {
                    currentOnError(PhotoError.NO_APP)
                }
            },
        )
    }
}

private fun newCaptureFile(context: Context): File {
    val dir = File(context.cacheDir, AndroidPhotoStorage.CAMERA_DIR)
    if (!dir.exists() && !dir.mkdirs()) throw IOException("Unable to create camera directory")
    return File(dir, "capture_${Uuid.random()}.jpg").apply { createNewFile() }
}