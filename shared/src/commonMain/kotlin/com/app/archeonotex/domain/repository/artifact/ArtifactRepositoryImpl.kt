package com.app.archeonotex.domain.repository.artifact

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.app.archeonotex.data.AppPreferences
import com.app.archeonotex.data.sync.OutboxRecorder
import com.app.archeonotex.data.sync.SyncEntityType
import com.app.archeonotex.data.sync.SyncOperation
import com.app.archeonotex.data.util.applyArtifactPhotoChanges
import com.app.archeonotex.data.util.duplicate
import com.app.archeonotex.data.util.insertArtifactPhotos
import com.app.archeonotex.data.util.newEntityId
import com.app.archeonotex.data.util.notFound
import com.app.archeonotex.data.util.softDeleteArtifactWithPhotos
import com.app.archeonotex.data.util.withUserFlow
import com.app.archeonotex.data.util.withUserFlowList
import com.app.archeonotex.data.util.writeAsUser
import com.app.archeonotex.db.ArcheoNoteX
import com.app.archeonotex.domain.error.DataError
import com.app.archeonotex.domain.error.EmptyResult
import com.app.archeonotex.domain.model.Artifact
import com.app.archeonotex.domain.model.dtos.artifact.NewArtifact
import com.app.archeonotex.domain.model.toDomain
import com.app.archeonotex.domain.photo.PhotoChanges
import com.app.archeonotex.domain.photo.StoredPhoto
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.time.Clock

class ArtifactRepositoryImpl(
    private val db: ArcheoNoteX,
    private val preferences: AppPreferences,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val outbox: OutboxRecorder = OutboxRecorder(db.sync_outboxQueries),
    private val clock: Clock = Clock.System,
) : ArtifactRepository {
    private val queries = db.artifactsQueries


    override fun getArtifactsForSite(siteId: String): Flow<List<Artifact>> =
        preferences.withUserFlowList { userId ->
            queries
                .getArtifactsForSite(siteId = siteId, userId = userId)
                .asFlow()
                .mapToList(ioDispatcher)
                .map { entities -> entities.map { it.toDomain() } }
        }

    override fun getArtifactsForProject(projectId: String): Flow<List<Artifact>> =
        preferences.withUserFlowList { userId ->
            queries
                .getArtifactsForProject(projectId = projectId, userId = userId)
                .asFlow()
                .mapToList(ioDispatcher)
                .map { entities -> entities.map { it.toDomain() } }
        }

    override fun getArtifactById(id: String): Flow<Artifact?> =
        preferences.withUserFlow { userId ->
            queries
                .getArtifactById(id = id, userId = userId)
                .asFlow()
                .mapToOneOrNull(ioDispatcher)
                .map { entity -> entity?.toDomain() }
        }

    override suspend fun createArtifact(newArtifact: NewArtifact, photos: List<StoredPhoto>): EmptyResult<DataError.Local> =
        db.writeAsUser(preferences, ioDispatcher) { userId ->
            val id = newEntityId()
            val now = clock.now()
            db.sitesQueries.getSiteById(id = newArtifact.siteId, userId = userId).executeAsOneOrNull() ?: notFound()
            ensureNumberIsFree(siteId = newArtifact.siteId, number = newArtifact.artifactNumber, userId = userId, excludeId = id)
            queries.insertArtifact(
                id = id,
                siteId = newArtifact.siteId,
                userId = userId,
                artifactNumber = newArtifact.artifactNumber,
                name = newArtifact.name,
                material = newArtifact.material,
                dimensions = newArtifact.dimensions,
                weight = newArtifact.weight,
                conditionState = newArtifact.conditionState,
                context = newArtifact.context,
                depth = newArtifact.depth,
                latitude = newArtifact.location?.latitude,
                longitude = newArtifact.location?.longitude,
                recordedAt = newArtifact.recordedAt,
                now = now,
            )
            outbox.record(SyncEntityType.ARTIFACT, id, SyncOperation.CREATE)
            db.insertArtifactPhotos(userId = userId, artifactId = id, photos = photos, now = now)
        }

    override suspend fun updateArtifact(artifact: Artifact, photoChanges: PhotoChanges): EmptyResult<DataError.Local> =
        db.writeAsUser(preferences, ioDispatcher) { userId ->
            val id = artifact.id.toString()
            val now = clock.now()
            queries.getArtifactById(id = id, userId = userId).executeAsOneOrNull() ?: notFound()
            db.sitesQueries.getSiteById(id = artifact.siteId.toString(), userId = userId).executeAsOneOrNull() ?: notFound()
            ensureNumberIsFree(siteId = artifact.siteId.toString(), number = artifact.artifactNumber, userId = userId, excludeId = id)

            queries.updateArtifact(
                id = id,
                userId = userId,
                siteId = artifact.siteId.toString(),
                artifactNumber = artifact.artifactNumber,
                name = artifact.name,
                material = artifact.material,
                dimensions = artifact.dimensions,
                weight = artifact.weight,
                conditionState = artifact.conditionState,
                context = artifact.context,
                depth = artifact.depth,
                latitude = artifact.latitude,
                longitude = artifact.longitude,
                recordedAt = artifact.recordedAt,
                updatedAt = now,
            )
            outbox.record(SyncEntityType.ARTIFACT, id, SyncOperation.UPDATE)
            db.applyArtifactPhotoChanges(userId = userId, artifactId = id, changes = photoChanges, now = now, outbox = outbox)
        }

    override suspend fun deleteArtifact(id: String): EmptyResult<DataError.Local> =
        db.writeAsUser(preferences, ioDispatcher) { userId ->
            queries.getArtifactById(id = id, userId = userId).executeAsOneOrNull() ?: notFound()
            db.softDeleteArtifactWithPhotos(userId = userId, artifactId = id, now = clock.now(), outbox = outbox)
        }

    private fun ensureNumberIsFree(siteId: String, number: String, userId: String, excludeId: String) {
        val count = queries.countArtifactsWithNumber(
            siteId = siteId,
            userId = userId,
            artifactNumber = number,
            excludeId = excludeId,
        ).executeAsOne()
        if (count > 0) duplicate()
    }
}