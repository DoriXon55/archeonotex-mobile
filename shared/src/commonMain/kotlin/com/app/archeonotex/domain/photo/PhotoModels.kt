package com.app.archeonotex.domain.photo

import com.app.archeonotex.domain.error.Error

data class PickedPhoto(
    val uri: String,
    val deleteAfterImport: Boolean = false,
)

data class StoredPhoto(
    val id: String,
    val localPath: String,
    val fileName: String,
    val fileSize: Long,
    val mimeType: String,
)

data class PhotoChanges(
    val added: List<StoredPhoto> = emptyList(),
    val removedIds: List<String> = emptyList(),
) {
    val isEmpty: Boolean get() = added.isEmpty() && removedIds.isEmpty()
}

enum class PhotoOwner { NOTE, ARTIFACT }

data class PhotoRef(
    val id: String,
    val owner: PhotoOwner,
    val localPath: String?,
    val driveFileId: String?,
)

enum class PhotoError : Error {
    UNREADABLE,

    NO_SPACE,

    NO_APP,

    UNKNOWN,
}