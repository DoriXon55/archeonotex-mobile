package com.app.archeonotex.data.util

import com.app.archeonotex.data.sync.OutboxRecorder
import com.app.archeonotex.data.sync.SyncEntityType
import com.app.archeonotex.data.sync.SyncOperation
import com.app.archeonotex.db.ArcheoNoteX
import com.app.archeonotex.domain.photo.PhotoChanges
import com.app.archeonotex.domain.photo.StoredPhoto
import kotlin.time.Instant


internal fun ArcheoNoteX.insertNotePhotos(userId: String, noteId: String, photos: List<StoredPhoto>, now: Instant) {
    if (photos.isEmpty()) return
    var sortOrder = (note_photosQueries.getPhotosForNote(noteId = noteId, userId = userId).executeAsList()
        .maxOfOrNull { it.sort_order } ?: -1L) + 1L
    for ((id, localPath, fileName, fileSize, mimeType) in photos) {
        note_photosQueries.insertNotePhoto(
            id = id,
            noteId = noteId,
            userId = userId,
            localPath = localPath,
            fileName = fileName,
            fileSize = fileSize,
            mimeType = mimeType,
            sortOrder = sortOrder++,
            now = now,
        )
    }
}


internal fun ArcheoNoteX.softDeleteNotePhoto(userId: String, photoId: String, now: Instant, outbox: OutboxRecorder) {
    val photo = note_photosQueries.getNotePhotoById(id = photoId, userId = userId).executeAsOneOrNull() ?: return
    note_photosQueries.softDeleteNotePhoto(deletedAt = now, updatedAt = now, id = photoId, userId = userId)
    if (photo.drive_file_id != null) outbox.record(SyncEntityType.NOTE_PHOTO, photoId, SyncOperation.DELETE)
}

internal fun ArcheoNoteX.applyNotePhotoChanges(
    userId: String,
    noteId: String,
    changes: PhotoChanges,
    now: Instant,
    outbox: OutboxRecorder,
) {
    for (id in changes.removedIds) {
        val photo = note_photosQueries.getNotePhotoById(id = id, userId = userId).executeAsOneOrNull() ?: continue
        if (photo.note_id == noteId) softDeleteNotePhoto(userId, id, now, outbox)
    }
    insertNotePhotos(userId, noteId, changes.added, now)
}

internal fun ArcheoNoteX.insertArtifactPhotos(userId: String, artifactId: String, photos: List<StoredPhoto>, now: Instant) {
    if (photos.isEmpty()) return
    var sortOrder = (artifact_photosQueries.getPhotosForArtifact(artifactId = artifactId, userId = userId).executeAsList()
        .maxOfOrNull { it.sort_order } ?: -1L) + 1L
    for ((id, localPath, fileName, fileSize, mimeType) in photos) {
        artifact_photosQueries.insertArtifactPhoto(
            id = id,
            artifactId = artifactId,
            userId = userId,
            localPath = localPath,
            fileName = fileName,
            fileSize = fileSize,
            mimeType = mimeType,
            sortOrder = sortOrder++,
            now = now,
        )
    }
}

internal fun ArcheoNoteX.softDeleteArtifactPhoto(userId: String, photoId: String, now: Instant, outbox: OutboxRecorder) {
    val photo = artifact_photosQueries.getArtifactPhotoById(id = photoId, userId = userId).executeAsOneOrNull() ?: return
    artifact_photosQueries.softDeleteArtifactPhoto(deletedAt = now, updatedAt = now, id = photoId, userId = userId)
    if (photo.drive_file_id != null) outbox.record(SyncEntityType.ARTIFACT_PHOTO, photoId, SyncOperation.DELETE)
}

internal fun ArcheoNoteX.applyArtifactPhotoChanges(
    userId: String,
    artifactId: String,
    changes: PhotoChanges,
    now: Instant,
    outbox: OutboxRecorder,
) {
    for (id in changes.removedIds) {
        val photo = artifact_photosQueries.getArtifactPhotoById(id = id, userId = userId).executeAsOneOrNull() ?: continue
        if (photo.artifact_id == artifactId) softDeleteArtifactPhoto(userId, id, now, outbox)
    }
    insertArtifactPhotos(userId, artifactId, changes.added, now)
}