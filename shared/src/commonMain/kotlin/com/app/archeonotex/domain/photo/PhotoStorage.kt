package com.app.archeonotex.domain.photo

import com.app.archeonotex.domain.error.Result

interface PhotoStorage {

    suspend fun import(picked: PickedPhoto): Result<StoredPhoto, PhotoError>

    suspend fun readBytes(localPath: String): ByteArray?

    suspend fun saveDownloaded(photoId: String, bytes: ByteArray): String?

    suspend fun exists(localPath: String): Boolean

    suspend fun delete(localPaths: List<String>)

    fun discard(localPaths: List<String>)

    suspend fun sweep(minAgeMillis: Long, isLive: (photoId: String) -> Boolean): Int

    companion object {
        const val MAX_PHOTO_PX = 2048
        const val MIME_JPEG = "image/jpeg"
    }
}