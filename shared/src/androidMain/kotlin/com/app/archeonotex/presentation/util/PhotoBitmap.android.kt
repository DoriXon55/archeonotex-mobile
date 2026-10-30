package com.app.archeonotex.presentation.util

import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.app.archeonotex.data.report.PhotoMath
import com.app.archeonotex.data.report.PhotoSize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Pliki zdjęć w aplikacji są już obrócone przy imporcie, więc EXIF nie jest tu potrzebny.
actual suspend fun loadPhotoBitmap(path: String, maxPx: Int): ImageBitmap? = withContext(Dispatchers.IO) {
    try {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@withContext null
        val options = BitmapFactory.Options().apply {
            inSampleSize = PhotoMath.sampleSize(PhotoSize(bounds.outWidth, bounds.outHeight), maxPx)
        }
        BitmapFactory.decodeFile(path, options)?.asImageBitmap()
    } catch (_: OutOfMemoryError) {
        null
    } catch (_: Exception) {
        null
    }
}