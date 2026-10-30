package com.app.archeonotex.presentation.util

import androidx.compose.runtime.Composable
import com.app.archeonotex.domain.photo.PhotoError
import com.app.archeonotex.domain.photo.PickedPhoto


@Composable
actual fun rememberPhotoPicker(
    onPicked: (List<PickedPhoto>) -> Unit,
    onError: (PhotoError) -> Unit,
): PhotoPickerLauncher = PhotoPickerLauncher(
    takePhoto = { onError(PhotoError.NO_APP) },
    pickFromGallery = { onError(PhotoError.NO_APP) },
)