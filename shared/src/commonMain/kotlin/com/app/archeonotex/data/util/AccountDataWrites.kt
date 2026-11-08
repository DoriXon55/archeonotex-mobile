package com.app.archeonotex.data.util

import com.app.archeonotex.data.sync.OutboxRecorder
import com.app.archeonotex.data.sync.SyncEntityType
import com.app.archeonotex.data.sync.SyncOperation
import com.app.archeonotex.db.ArcheoNoteX
import kotlin.time.Instant


internal data class FilesToDelete(
    val photoPaths: List<String>,
    val reportPaths: List<String>,
)


internal fun ArcheoNoteX.detachFromDeletedAccount(
    userId: String,
    photosWithLocalFile: Set<String>,
    outbox: OutboxRecorder,
    now: Instant,
): List<String> {
    val q = account_dataQueries

    q.deleteConflictsOfUser(userId = userId)
    q.deleteOutboxOfUser(userId = userId)

    val reportFiles = q.selectReportsOfDeletedProjects(userId = userId).executeAsList().mapNotNull { it.local_path }
    q.deleteReportsOfDeletedProjects(userId = userId)
    q.deleteDeletedNotePhotos(userId = userId)
    q.deleteDeletedArtifactPhotos(userId = userId)
    q.deleteDeletedNotes(userId = userId)
    q.deleteDeletedArtifacts(userId = userId)
    q.deleteDeletedReminders(userId = userId)
    q.deleteDeletedSites(userId = userId)
    q.deleteDeletedProjects(userId = userId)

    q.resetProjectsOfUser(userId = userId)
    q.resetSitesOfUser(userId = userId)
    q.resetNotesOfUser(userId = userId)
    q.resetArtifactsOfUser(userId = userId)
    q.resetRemindersOfUser(userId = userId)
    q.resetNotePhotosOfUser(userId = userId)
    q.resetArtifactPhotosOfUser(userId = userId)

    q.selectLiveProjectIds(userId = userId).executeAsList().forEach { outbox.record(SyncEntityType.PROJECT, it, SyncOperation.CREATE) }
    q.selectLiveSiteIds(userId = userId).executeAsList().forEach { outbox.record(SyncEntityType.SITE, it, SyncOperation.CREATE) }
    q.selectLiveNoteIds(userId = userId).executeAsList().forEach { outbox.record(SyncEntityType.NOTE, it, SyncOperation.CREATE) }
    q.selectLiveArtifactIds(userId = userId).executeAsList().forEach { outbox.record(SyncEntityType.ARTIFACT, it, SyncOperation.CREATE) }
    q.selectLiveReminderIds(userId = userId).executeAsList().forEach { outbox.record(SyncEntityType.REMINDER, it, SyncOperation.CREATE) }

   q.selectLiveNotePhotos(userId = userId).executeAsList().forEach { photo ->
        when {
            photo.id in photosWithLocalFile -> q.requeueNotePhotoUpload(id = photo.id, userId = userId)
            photo.drive_file_id != null -> outbox.record(SyncEntityType.NOTE_PHOTO, photo.id, SyncOperation.CREATE)
        }
    }
    q.selectLiveArtifactPhotos(userId = userId).executeAsList().forEach { photo ->
        when {
            photo.id in photosWithLocalFile -> q.requeueArtifactPhotoUpload(id = photo.id, userId = userId)
            photo.drive_file_id != null -> outbox.record(SyncEntityType.ARTIFACT_PHOTO, photo.id, SyncOperation.CREATE)
        }
    }

    clearPullState(userId)

    q.detachUserFromGoogle(updatedAt = now, id = userId)

    return reportFiles
}


internal fun ArcheoNoteX.deleteAllUserData(userId: String): FilesToDelete {
    val q = account_dataQueries

    val photoPaths = q.selectAllNotePhotosOfUser(userId = userId).executeAsList().mapNotNull { it.local_path } +
            q.selectAllArtifactPhotosOfUser(userId = userId).executeAsList().mapNotNull { it.local_path }
    val reportPaths = q.selectAllReportsOfUser(userId = userId).executeAsList().mapNotNull { it.local_path }

    q.deleteConflictsOfUser(userId = userId)
    q.deleteOutboxOfUser(userId = userId)

    q.deleteAllNotePhotosOfUser(userId = userId)
    q.deleteAllArtifactPhotosOfUser(userId = userId)
    q.deleteAllNotesOfUser(userId = userId)
    q.deleteAllArtifactsOfUser(userId = userId)
    q.deleteAllRemindersOfUser(userId = userId)
    q.deleteAllReportsOfUser(userId = userId)
    q.deleteAllSitesOfUser(userId = userId)
    q.deleteAllProjectsOfUser(userId = userId)

    clearPullState(userId)

    return FilesToDelete(photoPaths = photoPaths, reportPaths = reportPaths)
}

private fun ArcheoNoteX.clearPullState(userId: String) {
    sync_stateQueries.deleteStateKey(key = "$KEY_PULL_CURSOR:$userId")
    sync_stateQueries.deleteStateKey(key = KEY_LAST_PULL_AT)
}

private const val KEY_PULL_CURSOR = "pull_cursor"
private const val KEY_LAST_PULL_AT = "last_pull_at"