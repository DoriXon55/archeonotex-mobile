package com.app.archeonotex.presentation.components.photos

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import com.app.archeonotex.presentation.util.loadPhotoBitmap

const val THUMBNAIL_PX = 384


@Composable
fun PhotoImage(
    path: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    maxPx: Int = THUMBNAIL_PX,
    isOnDrive: Boolean = false,
    contentScale: ContentScale = ContentScale.Crop,
    placeholderBackground: Color = MaterialTheme.colorScheme.surfaceVariant,
) {
    val bitmap by produceState(initialValue = path?.let { ThumbnailCache.get(it, maxPx) }, path, maxPx) {
        if (path == null) {
            value = null
            return@produceState
        }
        value = ThumbnailCache.get(path, maxPx) ?: loadPhotoBitmap(path, maxPx)?.also { ThumbnailCache.put(path, maxPx, it) }
    }

    val image = bitmap
    if (image != null) {
        Image(bitmap = image, contentDescription = contentDescription, modifier = modifier, contentScale = contentScale)
    } else {
        Box(modifier = modifier.background(placeholderBackground), contentAlignment = Alignment.Center) {
            Icon(
                imageVector = if (path == null && isOnDrive) Icons.Outlined.CloudDownload else Icons.Outlined.Image,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}


private object ThumbnailCache {
    private const val MAX_ENTRIES = 48
    private val entries = LinkedHashMap<String, ImageBitmap>()

    fun get(path: String, maxPx: Int): ImageBitmap? {
        if (maxPx > THUMBNAIL_PX) return null
        val key = "$maxPx|$path"
        val bitmap = entries.remove(key) ?: return null
        entries[key] = bitmap
        return bitmap
    }

    fun put(path: String, maxPx: Int, bitmap: ImageBitmap) {
        if (maxPx > THUMBNAIL_PX) return
        entries["$maxPx|$path"] = bitmap
        while (entries.size > MAX_ENTRIES) entries.remove(entries.keys.first())
    }
}