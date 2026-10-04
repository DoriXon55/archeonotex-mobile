package com.app.archeonotex.domain.repository.artifact

import com.app.archeonotex.domain.error.DataError
import com.app.archeonotex.domain.error.EmptyResult
import com.app.archeonotex.domain.model.ArtifactPhoto
import kotlinx.coroutines.flow.Flow
import kotlin.time.Instant

interface ArtifactPhotoRepository {
    fun getPhotosForArtifact(artifactId: String) : Flow<List<ArtifactPhoto>>
    suspend fun insertArtifactPhoto(artifactPhoto: ArtifactPhoto) : EmptyResult<DataError.Local>
    suspend fun updateArtifactPhotoDriveId(id: String, driveFileId: String) : EmptyResult<DataError.Local>
    suspend fun deleteArtifactPhoto(id: String, deletedAt: Instant) : EmptyResult<DataError.Local>
}