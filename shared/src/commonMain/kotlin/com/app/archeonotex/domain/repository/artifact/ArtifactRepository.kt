package com.app.archeonotex.domain.repository.artifact

import com.app.archeonotex.domain.error.DataError
import com.app.archeonotex.domain.error.EmptyResult
import com.app.archeonotex.domain.model.Artifact
import com.app.archeonotex.domain.photo.PhotoChanges
import com.app.archeonotex.domain.photo.StoredPhoto
import com.app.archeonotex.domain.model.dtos.artifact.NewArtifact
import kotlinx.coroutines.flow.Flow

interface ArtifactRepository {
    fun getArtifactsForSite(siteId: String) : Flow<List<Artifact>>

    fun getArtifactsForProject(projectId: String) : Flow<List<Artifact>>
    fun getArtifactById(id: String) : Flow<Artifact?>
    suspend fun createArtifact(newArtifact: NewArtifact, photos: List<StoredPhoto> = emptyList()) : EmptyResult<DataError.Local>
    suspend fun updateArtifact(artifact: Artifact, photoChanges: PhotoChanges = PhotoChanges()) : EmptyResult<DataError.Local>
    suspend fun deleteArtifact(id: String) : EmptyResult<DataError.Local>
}