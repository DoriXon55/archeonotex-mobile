package com.app.archeonotex.data.photo

import android.content.Context

import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import com.app.archeonotex.data.AppPreferences
import com.app.archeonotex.data.report.AndroidPhotoEncoder
import com.app.archeonotex.data.report.PhotoEncoder
import com.app.archeonotex.domain.error.Result
import com.app.archeonotex.domain.photo.PhotoError
import com.app.archeonotex.domain.photo.PhotoStorage
import com.app.archeonotex.domain.photo.PickedPhoto
import com.app.archeonotex.domain.photo.StoredPhoto
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.coroutines.cancellation.CancellationException
import kotlin.uuid.Uuid


class AndroidPhotoStorage(
    private val context: Context,
    private val preferences: AppPreferences,
    private val encoder: PhotoEncoder = AndroidPhotoEncoder(context),
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val now: () -> Long = { System.currentTimeMillis() },
) : PhotoStorage {

    private val backgroundScope = CoroutineScope(SupervisorJob() + ioDispatcher)

    override suspend fun import(picked: PickedPhoto): Result<StoredPhoto, PhotoError> = withContext(ioDispatcher) {
        val dir = userDir() ?: return@withContext Result.Error(PhotoError.UNKNOWN)
        val id = Uuid.random().toString()
        val target = File(dir, "$id.jpg")
        val temp = File(dir, "$id.jpg.tmp")
        try {
            if (!dir.exists() && !dir.mkdirs()) return@withContext Result.Error(PhotoError.UNKNOWN)
            FileOutputStream(temp).use { out -> encoder.encodeJpeg(picked.uri, PhotoStorage.MAX_PHOTO_PX, out) }
            copyExif(picked.uri, temp)
            if (!temp.renameTo(target)) throw IOException("Nie udało się przenieść pliku zdjęcia")
            if (picked.deleteAfterImport) deleteSource(picked.uri)
            Result.Success(
                StoredPhoto(
                    id = id,
                    localPath = target.absolutePath,
                    fileName = displayName(id),
                    fileSize = target.length(),
                    mimeType = PhotoStorage.MIME_JPEG,
                )
            )
        } catch (e: CancellationException) {
            temp.delete()
            target.delete()
            throw e
        } catch (e: Exception) {
            temp.delete()
            target.delete()
            Result.Error(if (e.isDiskFull()) PhotoError.NO_SPACE else if (e is IOException) PhotoError.UNREADABLE else PhotoError.UNKNOWN)
        }
    }

    override suspend fun readBytes(localPath: String): ByteArray? = withContext(ioDispatcher) {
        try {
            File(localPath).takeIf { it.isFile }?.readBytes()
        } catch (_: IOException) {
            null
        }
    }

    override suspend fun saveDownloaded(photoId: String, bytes: ByteArray): String? = withContext(ioDispatcher) {
        val dir = userDir() ?: return@withContext null
        val target = File(dir, "$photoId.jpg")
        val temp = File(dir, "$photoId.jpg.tmp")
        try {
            if (!dir.exists() && !dir.mkdirs()) return@withContext null
            temp.writeBytes(bytes)
            if (target.exists()) target.delete()
            if (!temp.renameTo(target)) throw IOException("Nie udało się przenieść pobranego pliku")
            target.absolutePath
        } catch (_: IOException) {
            temp.delete()
            null
        }
    }

    override suspend fun exists(localPath: String): Boolean = withContext(ioDispatcher) { File(localPath).isFile }

    override suspend fun delete(localPaths: List<String>) {
        withContext(ioDispatcher) { localPaths.forEach { deleteOwnFile(it) } }
    }

    override fun discard(localPaths: List<String>) {
        if (localPaths.isEmpty()) return
        backgroundScope.launch { localPaths.forEach { deleteOwnFile(it) } }
    }

    override suspend fun sweep(minAgeMillis: Long, isLive: (photoId: String) -> Boolean): Int = withContext(ioDispatcher) {
        val dir = userDir() ?: return@withContext 0
        val files = dir.listFiles() ?: return@withContext 0
        var removed = 0
        for (file in files) {
            if (!file.isFile || now() - file.lastModified() < minAgeMillis) continue
            val name = file.name
            val photoId = when {
                name.endsWith(".jpg.tmp") -> null // przerwany zapis: zawsze do usunięcia
                name.endsWith(".jpg") -> name.removeSuffix(".jpg")
                else -> continue
            }
            if (photoId == null || !isLive(photoId)) {
                if (file.delete()) removed++
            }
        }
        removed
    }

    // ------------------------------------------------------------------------------------------------------------

    private fun photosRoot() = File(context.filesDir, "photos")

    private fun userDir(): File? = preferences.activeUserId?.let { File(photosRoot(), it) }

    private fun deleteOwnFile(path: String) {
        val file = File(path)
        val root = photosRoot().canonicalFile
        if (file.canonicalFile.startsWith(root)) file.delete()
    }

    private fun deleteSource(uri: String) {
        if (uri.startsWith("content://")) return
        val file = File(if (uri.startsWith("file://")) Uri.parse(uri).path ?: return else uri)
        if (file.canonicalFile.startsWith(File(context.cacheDir, CAMERA_DIR).canonicalFile)) file.delete()
    }

    private fun copyExif(source: String, target: File) {
        try {
            val original = open(source)?.use { ExifInterface(it) } ?: return
            val copy = ExifInterface(target.absolutePath)
            for (tag in EXIF_TAGS) {
                original.getAttribute(tag)?.let { copy.setAttribute(tag, it) }
            }
            copy.setAttribute(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL.toString())
            copy.saveAttributes()
        } catch (_: IOException) {
        } catch (_: RuntimeException) {
        }
    }

    private fun open(path: String): InputStream? = try {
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

    private fun displayName(id: String): String {
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date(now()))
        return "ArcheoNoteX_${stamp}_${id.take(8)}.jpg"
    }

    private fun Throwable.isDiskFull(): Boolean =
        generateSequence(this) { it.cause }.take(8).any { it.message?.contains("ENOSPC") == true }

    companion object {
        const val CAMERA_DIR = "camera"

        private val EXIF_TAGS = listOf(
            ExifInterface.TAG_DATETIME,
            ExifInterface.TAG_DATETIME_ORIGINAL,
            ExifInterface.TAG_DATETIME_DIGITIZED,
            ExifInterface.TAG_MAKE,
            ExifInterface.TAG_MODEL,
            ExifInterface.TAG_GPS_LATITUDE,
            ExifInterface.TAG_GPS_LATITUDE_REF,
            ExifInterface.TAG_GPS_LONGITUDE,
            ExifInterface.TAG_GPS_LONGITUDE_REF,
            ExifInterface.TAG_GPS_ALTITUDE,
            ExifInterface.TAG_GPS_ALTITUDE_REF,
            ExifInterface.TAG_GPS_DATESTAMP,
            ExifInterface.TAG_GPS_TIMESTAMP,
        )
    }
}