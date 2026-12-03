package com.app.archeonotex.presentation.ui.items

import com.app.archeonotex.domain.model.ArtifactPhoto
import com.app.archeonotex.domain.model.NotePhoto
import com.app.archeonotex.domain.photo.PhotoOwner
import com.app.archeonotex.domain.photo.PhotoRef
import com.app.archeonotex.domain.photo.StoredPhoto


data class PhotoUiItem(
    val id: String,
    val localPath: String?,
    val isOnDrive: Boolean,
)

fun NotePhoto.toPhotoUiItem() = PhotoUiItem(id = id.toString(), localPath = localPath, isOnDrive = driveFileId != null)

fun ArtifactPhoto.toPhotoUiItem() = PhotoUiItem(id = id.toString(), localPath = localPath, isOnDrive = driveFileId != null)

fun StoredPhoto.toPhotoUiItem() = PhotoUiItem(id = id, localPath = localPath, isOnDrive = false)

fun NotePhoto.toPhotoRef() = PhotoRef(id = id.toString(), owner = PhotoOwner.NOTE, localPath = localPath, driveFileId = driveFileId)

fun ArtifactPhoto.toPhotoRef() = PhotoRef(id = id.toString(), owner = PhotoOwner.ARTIFACT, localPath = localPath, driveFileId = driveFileId)