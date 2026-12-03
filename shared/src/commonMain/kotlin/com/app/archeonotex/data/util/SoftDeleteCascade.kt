package com.app.archeonotex.data.util

import com.app.archeonotex.data.sync.OutboxRecorder
import com.app.archeonotex.data.sync.SyncEntityType
import com.app.archeonotex.data.sync.SyncOperation
import com.app.archeonotex.db.ArcheoNoteX
import kotlin.time.Instant


internal fun ArcheoNoteX.softDeleteProjectChildren(userId: String, projectId: String, now: Instant, outbox: OutboxRecorder) {
    sitesQueries.getSitesForProject(projectId = projectId, userId = userId).executeAsList().forEach { site ->
        softDeleteSiteWithChildren(userId, site.id, now, outbox)
    }
    remindersQueries.getRemindersForProject(projectId = projectId, userId = userId).executeAsList().forEach { reminder ->
        remindersQueries.softDeleteReminder(deletedAt = now, updatedAt = now, id = reminder.id, userId = userId)
        outbox.record(SyncEntityType.REMINDER, reminder.id, SyncOperation.DELETE)
    }
}

internal fun ArcheoNoteX.softDeleteNoteWithPhotos(userId: String, noteId: String, now: Instant, outbox: OutboxRecorder) {
    note_photosQueries.getPhotosForNote(noteId = noteId, userId = userId).executeAsList().forEach { photo ->
        note_photosQueries.softDeleteNotePhoto(deletedAt = now, updatedAt = now, id = photo.id, userId = userId)
        if (photo.drive_file_id != null) outbox.record(SyncEntityType.NOTE_PHOTO, photo.id, SyncOperation.DELETE)
    }
    notesQueries.softDeleteNote(deletedAt = now, updatedAt = now, id = noteId, userId = userId)
    outbox.record(SyncEntityType.NOTE, noteId, SyncOperation.DELETE)
}

internal fun ArcheoNoteX.softDeleteArtifactWithPhotos(userId: String, artifactId: String, now: Instant, outbox: OutboxRecorder) {
    artifact_photosQueries.getPhotosForArtifact(artifactId = artifactId, userId = userId).executeAsList().forEach { photo ->
        artifact_photosQueries.softDeleteArtifactPhoto(deletedAt = now, updatedAt = now, id = photo.id, userId = userId)
        if (photo.drive_file_id != null) outbox.record(SyncEntityType.ARTIFACT_PHOTO, photo.id, SyncOperation.DELETE)
    }
    artifactsQueries.softDeleteArtifact(deletedAt = now, updatedAt = now, id = artifactId, userId = userId)
    outbox.record(SyncEntityType.ARTIFACT, artifactId, SyncOperation.DELETE)
}

internal fun ArcheoNoteX.softDeleteSiteWithChildren(userId: String, siteId: String, now: Instant, outbox: OutboxRecorder) {
    sitesQueries.softDeleteSite(deletedAt = now, updatedAt = now, id = siteId, userId = userId)
    outbox.record(SyncEntityType.SITE, siteId, SyncOperation.DELETE)
    notesQueries.getNotesForSite(siteId = siteId, userId = userId).executeAsList().forEach { note ->
        softDeleteNoteWithPhotos(userId, note.id, now, outbox)
    }
    artifactsQueries.getArtifactsForSite(siteId = siteId, userId = userId).executeAsList().forEach { artifact ->
        softDeleteArtifactWithPhotos(userId, artifact.id, now, outbox)
    }
}