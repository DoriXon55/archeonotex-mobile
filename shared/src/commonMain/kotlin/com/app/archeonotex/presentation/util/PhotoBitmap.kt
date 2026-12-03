package com.app.archeonotex.presentation.util

import androidx.compose.ui.graphics.ImageBitmap


expect suspend fun loadPhotoBitmap(path: String, maxPx: Int): ImageBitmap?