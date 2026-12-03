package com.app.archeonotex.domain.repository.artifact

import com.app.archeonotex.domain.error.DataError
import com.app.archeonotex.domain.error.EmptyResult
import com.app.archeonotex.domain.error.Result
import com.app.archeonotex.domain.model.ArtifactPhoto
import kotlinx.coroutines.flow.Flow

interface ArtifactPhotoRepository {
    fun getPhotosForArtifact(artifactId: String) : Flow<List<ArtifactPhoto>>

    suspend fun deleteArtifactPhoto(id: String) : EmptyResult<DataError.Local>


    suspend fun getArtifactPhotosToUpload() : Result<List<ArtifactPhoto>, DataError.Local>

    suspend fun completeArtifactPhotoUpload(id: String, driveFileId: String) : EmptyResult<DataError.Local>

    suspend fun markArtifactPhotoUploadFailed(id: String) : EmptyResult<DataError.Local>

    suspend fun getArtifactPhotosToTrash() : Result<List<ArtifactPhoto>, DataError.Local>

    suspend fun markArtifactPhotoTrashed(id: String) : EmptyResult<DataError.Local>

    suspend fun setArtifactPhotoLocalPath(id: String, localPath: String) : EmptyResult<DataError.Local>
}