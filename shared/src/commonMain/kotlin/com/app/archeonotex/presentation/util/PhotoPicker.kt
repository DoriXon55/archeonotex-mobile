package com.app.archeonotex.presentation.util

import androidx.compose.runtime.Composable
import com.app.archeonotex.domain.photo.PhotoError
import com.app.archeonotex.domain.photo.PickedPhoto

class PhotoPickerLauncher(
    val takePhoto: () -> Unit,
    val pickFromGallery: () -> Unit,
)


@Composable
expect fun rememberPhotoPicker(
    onPicked: (List<PickedPhoto>) -> Unit,
    onError: (PhotoError) -> Unit,
): PhotoPickerLauncher