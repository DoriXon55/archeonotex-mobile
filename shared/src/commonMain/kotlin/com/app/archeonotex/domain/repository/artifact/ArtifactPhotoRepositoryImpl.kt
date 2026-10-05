package com.app.archeonotex.domain.repository.artifact

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.app.archeonotex.db.ArcheoNoteX
import com.app.archeonotex.domain.error.DataError
import com.app.archeonotex.domain.error.EmptyResult
import com.app.archeonotex.domain.error.Result
import com.app.archeonotex.domain.model.ArtifactPhoto
import com.app.archeonotex.domain.model.toDomain
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlin.time.Clock
import kotlin.time.Instant

class ArtifactPhotoRepositoryImpl(
    db: ArcheoNoteX,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ArtifactPhotoRepository {

    private val queries = db.artifact_photosQueries

    override fun getPhotosForArtifact(artifactId: String): Flow<List<ArtifactPhoto>>{
        return queries
            .getPhotosForArtifact(
                artifactId = artifactId
            ).asFlow()
            .mapToList(ioDispatcher)
            .map { entities -> entities.map { it.toDomain() } }

    }


    override suspend fun insertArtifactPhoto(artifactPhoto: ArtifactPhoto): EmptyResult<DataError.Local> {
        try {
            queries.insertArtifactPhoto(
                id = artifactPhoto.id.toString(),
                artifact_id = artifactPhoto.artifactId.toString(),
                local_path = artifactPhoto.localPath,
                drive_file_id = artifactPhoto.driveFileId,
                file_name = artifactPhoto.fileName,
                file_size = artifactPhoto.fileSize,
                mime_type = artifactPhoto.mimeType,
                sort_order = artifactPhoto.sortOrder.toLong(), // todo valid
                created_at = artifactPhoto.createdAt
            )
            return Result.Success(Unit)
        } catch (_: Exception){
            return Result.Error(DataError.Local.UNKNOWN)
        }
    }

    override suspend fun updateArtifactPhotoDriveId(
        id: String,
        driveFileId: String
    ): EmptyResult<DataError.Local> {
        try {
            queries.updateArtifactPhotoDriveId(
                driveFileId = driveFileId,
                id = id
            )
            return Result.Success(Unit)
        } catch (_: Exception){
            return Result.Error(DataError.Local.UNKNOWN)
        }
    }

    override suspend fun deleteArtifactPhoto(
        id: String,
        deletedAt: Instant
    ): EmptyResult<DataError.Local>{
        try {
             queries.deleteArtifactPhoto(
                deletedAt = Clock.System.now(),
                id = id
            )
            return Result.Success(Unit)
        } catch (_: Exception){
            return Result.Error(DataError.Local.UNKNOWN)
        }
    }
}