package com.app.archeonotex.data.report

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.exifinterface.media.ExifInterface
import android.net.Uri
import java.io.File
import java.io.FileInputStream
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream


class AndroidPhotoEncoder(private val context: Context) : PhotoEncoder {

    override fun measure(path: String, maxPx: Int): PhotoSize? {
        val bounds = readBounds(path) ?: return null
        val rotation = rotationDegrees(path)
        return PhotoMath.fit(PhotoMath.rotated(bounds, rotation), maxPx)
    }

    override fun encodeJpeg(path: String, maxPx: Int, out: OutputStream) {
        val bounds = readBounds(path) ?: throw IOException("Nie da się odczytać zdjęcia: $path")
        val options = BitmapFactory.Options().apply { inSampleSize = PhotoMath.sampleSize(bounds, maxPx) }
        val decoded = open(path)?.use { BitmapFactory.decodeStream(it, null, options) }
            ?: throw IOException("Nie da się zdekodować zdjęcia: $path")

        val scale = PhotoMath.scaleFactor(PhotoSize(decoded.width, decoded.height), maxPx)
        val rotation = rotationDegrees(path)
        val matrix = Matrix().apply {
            if (scale < 1f) postScale(scale, scale)
            if (rotation != 0) postRotate(rotation.toFloat())
        }
        val result = if (matrix.isIdentity) decoded
        else Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
        try {
            if (!result.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)) throw IOException("Nie udało się zapisać JPEG: $path")
        } finally {
            if (result !== decoded) result.recycle()
            decoded.recycle()
        }
    }

    private fun readBounds(path: String): PhotoSize? {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        val stream = open(path) ?: return null
        stream.use { BitmapFactory.decodeStream(it, null, options) }
        if (options.outWidth <= 0 || options.outHeight <= 0) return null
        return PhotoSize(options.outWidth, options.outHeight)
    }

    private fun rotationDegrees(path: String): Int =
        try {
            open(path)?.use { stream ->
                PhotoMath.rotationFor(ExifInterface(stream).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL))
            } ?: 0
        } catch (_: IOException) {
            0
        }

    private fun open(path: String): InputStream? =
        try {
            when {
                path.startsWith("content://") -> context.contentResolver.openInputStream(Uri.parse(path))
                path.startsWith("file://") -> FileInputStream(File(Uri.parse(path).path ?: return null))
                else -> FileInputStream(File(path))
            }
        } catch (_: IOException) {
            null
        } catch (_: SecurityException) {
            null
        }

    private companion object {
        const val JPEG_QUALITY = 82
    }
}

object PhotoMath {

    fun rotationFor(exifOrientation: Int): Int = when (exifOrientation) {
        6 -> 90
        3 -> 180
        8 -> 270
        else -> 0
    }

    fun rotated(size: PhotoSize, rotation: Int): PhotoSize =
        if (rotation == 90 || rotation == 270) PhotoSize(size.height, size.width) else size

    fun sampleSize(size: PhotoSize, maxPx: Int): Int {
        var sample = 1
        val longer = maxOf(size.width, size.height)
        while (longer / (sample * 2) >= maxPx) sample *= 2
        return sample
    }

    fun scaleFactor(size: PhotoSize, maxPx: Int): Float {
        val longer = maxOf(size.width, size.height)
        return if (longer <= maxPx) 1f else maxPx.toFloat() / longer
    }

    fun fit(size: PhotoSize, maxPx: Int): PhotoSize {
        val scale = scaleFactor(size, maxPx)
        if (scale >= 1f) return size
        return PhotoSize(
            width = maxOf(1, (size.width * scale).toInt()),
            height = maxOf(1, (size.height * scale).toInt()),
        )
    }
}