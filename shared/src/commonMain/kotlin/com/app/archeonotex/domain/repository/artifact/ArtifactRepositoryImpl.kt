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
import com.app.archeonotex.domain.model.toDomain
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlin.time.Clock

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

    override suspend fun insertArtifact(artifact: Artifact): EmptyResult<DataError.Local> =
        withContext(ioDispatcher){
            preferences.withUser { userId ->
                try {
                    queries.insertArtifact(
                        id = artifact.id.toString(),
                        note_id = artifact.noteId.toString(),
                        project_id = artifact.projectId.toString(),
                        user_id = artifact.userId.toString(),
                        artifact_number = artifact.artifactNumber,
                        name = artifact.name,
                        material = artifact.material,
                        dimensions = artifact.dimensions,
                        weight = artifact.weight,
                        condition_state = artifact.conditionState,
                        context = artifact.context,
                        depth = artifact.depth,
                        latitude = artifact.latitude,
                        longitude = artifact.longitude,
                        recorded_at = artifact.recordedAt,
                        created_at = artifact.createdAt,
                        updated_at = artifact.updatedAt,
                        version = artifact.version
                    )
                    Result.Success(Unit)
                } catch (_: Exception)
                {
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
                    note_id = artifact.noteId.toString(),
                    updated_at = artifact.updatedAt,
                    version = artifact.version,
                    id = artifact.id.toString(),
                    user_id = artifact.userId.toString()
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