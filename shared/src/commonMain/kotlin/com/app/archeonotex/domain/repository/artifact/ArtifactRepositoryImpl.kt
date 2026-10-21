package com.app.archeonotex.domain.repository.artifact

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.app.archeonotex.data.AppPreferences
import com.app.archeonotex.data.sync.OutboxRecorder
import com.app.archeonotex.data.sync.SyncEntityType
import com.app.archeonotex.data.sync.SyncOperation
import com.app.archeonotex.data.util.newEntityId
import com.app.archeonotex.data.util.notFound
import com.app.archeonotex.data.util.withUserFlow
import com.app.archeonotex.data.util.withUserFlowList
import com.app.archeonotex.data.util.writeAsUser
import com.app.archeonotex.db.ArcheoNoteX
import com.app.archeonotex.domain.error.DataError
import com.app.archeonotex.domain.error.EmptyResult
import com.app.archeonotex.domain.model.Artifact
import com.app.archeonotex.domain.model.dtos.artifact.NewArtifact
import com.app.archeonotex.domain.model.toDomain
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

    override suspend fun createArtifact(newArtifact: NewArtifact): EmptyResult<DataError.Local> =
        db.writeAsUser(preferences, ioDispatcher) { userId ->
            val id = newEntityId()
            queries.insertArtifact(
                id = id,
                projectId = newArtifact.projectId,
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
                now = clock.now(),
            )
            outbox.record(SyncEntityType.ARTIFACT, id, SyncOperation.CREATE)
        }

    override suspend fun updateArtifact(artifact: Artifact): EmptyResult<DataError.Local> =
        db.writeAsUser(preferences, ioDispatcher) { userId ->
            val id = artifact.id.toString()
            queries.getArtifactById(id = id, userId = userId).executeAsOneOrNull() ?: notFound()

            queries.updateArtifact(
                id = id,
                userId = userId,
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
                updatedAt = clock.now(),
            )
            outbox.record(SyncEntityType.ARTIFACT, id, SyncOperation.UPDATE)
        }

    override suspend fun deleteArtifact(id: String): EmptyResult<DataError.Local> =
        db.writeAsUser(preferences, ioDispatcher) { userId ->
            queries.getArtifactById(id = id, userId = userId).executeAsOneOrNull() ?: notFound()
            val now = clock.now()
            queries.softDeleteArtifact(deletedAt = now, updatedAt = now, id = id, userId = userId)
            outbox.record(SyncEntityType.ARTIFACT, id, SyncOperation.DELETE)
        }
}