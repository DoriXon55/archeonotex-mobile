package com.app.archeonotex.domain.repository.artifact

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.app.archeonotex.data.AppPreferences
import com.app.archeonotex.data.util.withUser
import com.app.archeonotex.data.util.withUserFlow
import com.app.archeonotex.data.util.withUserFlowList
import com.app.archeonotex.db.ArcheoNoteX
import com.app.archeonotex.domain.error.DataError
import com.app.archeonotex.domain.error.EmptyResult
import com.app.archeonotex.domain.error.Result
import com.app.archeonotex.domain.model.Artifact
import com.app.archeonotex.domain.model.NewArtifact
import com.app.archeonotex.domain.model.toDomain
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlin.time.Clock
import kotlin.uuid.Uuid

class ArtifactRepositoryImpl(
    db: ArcheoNoteX,
    private val preferences: AppPreferences,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ArtifactRepository {
    private val queries = db.artifactsQueries


    override fun getArtifactsForProject(projectId: String): Flow<List<Artifact>> = preferences.withUserFlowList {
        userId -> queries
        .getArtifactsForProject(projectId, userId)
        .asFlow()
        .mapToList(ioDispatcher)
        .map { entities -> entities.map { it.toDomain() } }
    }

    override fun getArtifactById(id: String): Flow<Artifact?> = preferences.withUserFlow {
        userId -> queries
        .getArtifactById(id, userId)
        .asFlow()
        .mapToOneOrNull(ioDispatcher)
        .map { entity -> entity?.toDomain() }
    }

    override suspend fun createArtifact(newArtifact: NewArtifact): EmptyResult<DataError.Local> =
        withContext(ioDispatcher) {
            preferences.withUser { userId ->
                try {
                    val now = Clock.System.now()
                    queries.createArtifact(
                        id = Uuid.random().toString(),
                        project_id = newArtifact.projectId,
                        user_id = userId,
                        artifact_number = newArtifact.artifactNumber,
                        name = newArtifact.name,
                        material = newArtifact.material,
                        dimensions = newArtifact.dimensions,
                        weight = newArtifact.weight,
                        condition_state = newArtifact.conditionState,
                        context = newArtifact.context,
                        depth = newArtifact.depth,
                        latitude = newArtifact.location?.latitude,
                        longitude = newArtifact.location?.longitude,
                        recorded_at = newArtifact.recordedAt,
                        created_at = now,
                        updated_at = now,
                        version = 0L,
                    )
                    Result.Success(Unit)
                } catch (_: Exception) {
                    Result.Error(DataError.Local.UNKNOWN)
                }
            }
        }

    override suspend fun updateArtifact(artifact: Artifact): EmptyResult<DataError.Local>
    = withContext(ioDispatcher){
        preferences.withUser {
            userId -> try {
                queries.updateArtifact(
                    name = artifact.name,
                    material = artifact.material,
                    dimensions = artifact.dimensions,
                    weight = artifact.weight,
                    condition_state = artifact.conditionState,
                    context = artifact.context,
                    depth = artifact.depth,
                    latitude = artifact.latitude,
                    longitude = artifact.longitude,
                    updated_at = artifact.updatedAt,
                    version = artifact.version,
                    id = artifact.id.toString(),
                    user_id = userId
                )
            Result.Success(Unit)
            } catch (_: Exception){
                Result.Error(DataError.Local.UNKNOWN)
            }
        }
    }

    override suspend fun deleteArtifact(id: String): EmptyResult<DataError.Local> =
        withContext(ioDispatcher){
            preferences.withUser { userId ->
              try {
                  queries.deleteArtifact(
                      deletedAt = Clock.System.now(),
                      id = id,
                      userId = userId,
                  )
                  Result.Success(Unit)
              } catch (_: Exception) {
                  Result.Error(DataError.Local.UNKNOWN)
              }
            }
        }
}