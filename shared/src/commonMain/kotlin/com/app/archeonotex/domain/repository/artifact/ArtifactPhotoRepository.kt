package com.app.archeonotex.domain.repository.artifact

import com.app.archeonotex.domain.error.DataError
import com.app.archeonotex.domain.error.EmptyResult
import com.app.archeonotex.domain.error.Result
import com.app.archeonotex.domain.model.ArtifactPhoto
import com.app.archeonotex.domain.model.dtos.artifact.NewArtifactPhoto
import kotlinx.coroutines.flow.Flow

/**
 * Metadane zdjęć. Sam plik jedzie osobną drogą (prosto na Dysk Google, kolejką wysyłki); repozytorium dotyka
 * wyłącznie bazy – plików lokalnych nie kasuje (robi to warstwa wyżej).
 *
 * Cykl życia zdjęcia dodanego na tym urządzeniu:
 *  createArtifactPhoto -> QUEUED (jeszcze BEZ wpisu w outboxie: serwer nie ma wiedzieć o zdjęciu, którego pliku nie ma na Dysku)
 *  -> completeArtifactPhotoUpload (plik na Dysku; dopiero teraz wpis CREATE w outboxie)
 *  -> deleteArtifactPhoto (wpis DELETE) -> po potwierdzeniu przez serwer: markArtifactPhotoTrashed (plik w koszu na Dysku).
 */
interface ArtifactPhotoRepository {
    fun getPhotosForArtifact(artifactId: String) : Flow<List<ArtifactPhoto>>

    suspend fun createArtifactPhoto(newPhoto: NewArtifactPhoto) : EmptyResult<DataError.Local>

    suspend fun deleteArtifactPhoto(id: String) : EmptyResult<DataError.Local>


    suspend fun getArtifactPhotosToUpload() : Result<List<ArtifactPhoto>, DataError.Local>

    suspend fun completeArtifactPhotoUpload(id: String, driveFileId: String) : EmptyResult<DataError.Local>

    suspend fun markArtifactPhotoUploadFailed(id: String) : EmptyResult<DataError.Local>

    suspend fun getArtifactPhotosToTrash() : Result<List<ArtifactPhoto>, DataError.Local>

    suspend fun markArtifactPhotoTrashed(id: String) : EmptyResult<DataError.Local>
}