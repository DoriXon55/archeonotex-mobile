package com.app.archeonotex.domain.repository.artifact

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.app.archeonotex.data.AppPreferences
import com.app.archeonotex.data.sync.OutboxRecorder
import com.app.archeonotex.data.sync.SyncEntityType
import com.app.archeonotex.data.sync.SyncOperation
import com.app.archeonotex.data.util.notFound
import com.app.archeonotex.data.util.readAsUser
import com.app.archeonotex.data.util.softDeleteArtifactPhoto
import com.app.archeonotex.data.util.withUserFlowList
import com.app.archeonotex.data.util.writeAsUser
import com.app.archeonotex.db.ArcheoNoteX
import com.app.archeonotex.domain.error.DataError
import com.app.archeonotex.domain.error.EmptyResult
import com.app.archeonotex.domain.error.Result
import com.app.archeonotex.domain.model.ArtifactPhoto
import com.app.archeonotex.domain.model.UploadStatus
import com.app.archeonotex.domain.model.toDomain
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.time.Clock

class ArtifactPhotoRepositoryImpl(
    private val db: ArcheoNoteX,
    private val preferences: AppPreferences,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val outbox: OutboxRecorder = OutboxRecorder(db.sync_outboxQueries),
    private val clock: Clock = Clock.System,
) : ArtifactPhotoRepository {

    private val queries = db.artifact_photosQueries


    override fun getPhotosForArtifact(artifactId: String): Flow<List<ArtifactPhoto>> =
        preferences.withUserFlowList { userId ->
            queries
                .getPhotosForArtifact(artifactId = artifactId, userId = userId)
                .asFlow()
                .mapToList(ioDispatcher)
                .map { entities -> entities.map { it.toDomain() } }
        }

    override suspend fun getArtifactPhotosToUpload(): Result<List<ArtifactPhoto>, DataError.Local> =
        readAsUser(preferences, ioDispatcher) { userId ->
            queries.selectArtifactPhotosToUpload(userId = userId).executeAsList().map { it.toDomain() }
        }

    override suspend fun getArtifactPhotosToTrash(): Result<List<ArtifactPhoto>, DataError.Local> =
        readAsUser(preferences, ioDispatcher) { userId ->
            queries.selectArtifactPhotosToTrash(userId = userId).executeAsList().map { it.toDomain() }
        }

    override suspend fun deleteArtifactPhoto(id: String): EmptyResult<DataError.Local> =
        db.writeAsUser(preferences, ioDispatcher) { userId ->
            queries.getArtifactPhotoById(id = id, userId = userId).executeAsOneOrNull() ?: notFound()
            db.softDeleteArtifactPhoto(userId = userId, photoId = id, now = clock.now(), outbox = outbox)
        }

    override suspend fun completeArtifactPhotoUpload(id: String, driveFileId: String): EmptyResult<DataError.Local> =
        db.writeAsUser(preferences, ioDispatcher) { userId ->
            val photo = queries.getArtifactPhotoForSync(id = id, userId = userId).executeAsOneOrNull() ?: notFound()
            queries.completeArtifactPhotoUpload(driveFileId = driveFileId, updatedAt = clock.now(), id = id, userId = userId)
            outbox.record(SyncEntityType.ARTIFACT_PHOTO, id, SyncOperation.CREATE)
            if (photo.deleted_at != null) {
                outbox.record(SyncEntityType.ARTIFACT_PHOTO, id, SyncOperation.DELETE)
            }
        }

    override suspend fun markArtifactPhotoUploadFailed(id: String): EmptyResult<DataError.Local> =
        db.writeAsUser(preferences, ioDispatcher) { userId ->
            queries.getArtifactPhotoForSync(id = id, userId = userId).executeAsOneOrNull() ?: notFound()
            queries.setArtifactPhotoUploadStatus(uploadStatus = UploadStatus.FAILED.name, id = id, userId = userId)
        }

    override suspend fun markArtifactPhotoTrashed(id: String): EmptyResult<DataError.Local> =
        db.writeAsUser(preferences, ioDispatcher) { userId ->
            queries.getArtifactPhotoForSync(id = id, userId = userId).executeAsOneOrNull() ?: notFound()
            queries.markArtifactPhotoTrashed(trashedAt = clock.now(), id = id, userId = userId)
        }

    override suspend fun setArtifactPhotoLocalPath(id: String, localPath: String): EmptyResult<DataError.Local> =
        db.writeAsUser(preferences, ioDispatcher) { userId ->
            queries.getArtifactPhotoForSync(id = id, userId = userId).executeAsOneOrNull() ?: notFound()
            queries.setArtifactPhotoLocalPath(localPath = localPath, id = id, userId = userId)
        }
}