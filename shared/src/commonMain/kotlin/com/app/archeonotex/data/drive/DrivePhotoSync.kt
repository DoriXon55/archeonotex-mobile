package com.app.archeonotex.data.drive

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.app.archeonotex.data.AppPreferences
import com.app.archeonotex.db.ArcheoNoteX
import com.app.archeonotex.domain.error.EmptyResult
import com.app.archeonotex.domain.error.Result
import com.app.archeonotex.domain.photo.DriveProblem
import com.app.archeonotex.domain.photo.DriveStatus
import com.app.archeonotex.domain.photo.PhotoOwner
import com.app.archeonotex.domain.photo.PhotoRef
import com.app.archeonotex.domain.photo.PhotoStorage
import com.app.archeonotex.domain.photo.PhotoSyncRepository
import com.app.archeonotex.domain.photo.PhotoSyncResult
import com.app.archeonotex.domain.repository.artifact.ArtifactPhotoRepository
import com.app.archeonotex.domain.repository.note.NotePhotoRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Clock


class DrivePhotoSync(
    private val db: ArcheoNoteX,
    private val preferences: AppPreferences,
    private val drivePrefs: DrivePreferences,
    private val authorizer: DriveAuthorizer,
    private val api: DriveApi,
    private val storage: PhotoStorage,
    private val notePhotos: NotePhotoRepository,
    private val artifactPhotos: ArtifactPhotoRepository,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val clock: Clock = Clock.System,
) : PhotoSyncRepository {

    private data class RunState(val isRunning: Boolean = false, val lastResult: PhotoSyncResult? = null)

    private val run = MutableStateFlow(RunState())

    private val settingsVersion = MutableStateFlow(0)

    private val downloadsLock = Mutex()
    private val downloading = mutableSetOf<String>()

    override val status: Flow<DriveStatus> = flow {
        val userId = preferences.activeUserId
        if (userId == null) {
            emit(DriveStatus())
            return@flow
        }
        emitAll(
            combine(settingsVersion, pendingCount(userId), run) { _, pending, state ->
                DriveStatus(
                    isEnabled = drivePrefs.isEnabled(userId),
                    accountEmail = drivePrefs.accountEmail(userId),
                    pendingCount = pending,
                    isRunning = state.isRunning,
                    lastResult = state.lastResult,
                )
            }
        )
    }

    private fun pendingCount(userId: String): Flow<Int> = combine(
        db.note_photosQueries.selectNotePhotosToUpload(userId = userId).asFlow().mapToList(ioDispatcher).map { it.size },
        db.artifact_photosQueries.selectArtifactPhotosToUpload(userId = userId).asFlow().mapToList(ioDispatcher).map { it.size },
    ) { notes, artifacts -> notes + artifacts }

    // --------------------------------------------------------------------------------------------------- połączenie

    override suspend fun connect(accessToken: String): EmptyResult<DriveProblem> {
        val userId = preferences.activeUserId ?: return Result.Error(DriveProblem.UNKNOWN)
        val tokenEmail = when (val r = api.accountEmail(accessToken)) {
            is Result.Success -> r.data
            is Result.Error -> return Result.Error(r.error.toProblem())
        }
        val userEmail = withContext(ioDispatcher) {
            db.usersQueries.getUserById(id = userId).executeAsOneOrNull()?.email
        }
        if (!sameAccount(tokenEmail, userEmail)) return Result.Error(DriveProblem.WRONG_ACCOUNT)

        val folderId = when (val r = findOrCreateFolder(accessToken)) {
            is Result.Success -> r.data
            is Result.Error -> return Result.Error(r.error.toProblem())
        }
        drivePrefs.enable(userId, accountEmail = tokenEmail ?: userEmail, folderId = folderId)
        run.update { it.copy(lastResult = null) }
        settingsVersion.update { it + 1 }
        return Result.Success(Unit)
    }

    override fun disconnect() {
        val userId = preferences.activeUserId ?: return
        drivePrefs.disable(userId)
        run.update { it.copy(lastResult = null) }
        settingsVersion.update { it + 1 }
    }

    // ---------------------------------------------------------------------------------------- przebieg synchronizacji


    suspend fun <T> syncAround(dataSync: suspend () -> T): T {
        val userId = preferences.activeUserId
        if (userId == null || !drivePrefs.isEnabled(userId)) {
            val result = dataSync()
            if (userId != null) sweep(userId)
            return result
        }

        run.update { it.copy(isRunning = true) }
        var uploaded = 0
        var failed = 0
        var trashed = 0
        var problem: DriveProblem? = null
        try {
            val session = when (val opened = openSession(userId)) {
                is Result.Success -> opened.data
                is Result.Error -> {
                    problem = opened.error
                    null
                }
            }
            if (session != null) {
                val upload = uploadPending(session)
                uploaded = upload.uploaded
                failed = upload.failed
                problem = upload.problem
            }

            val result = dataSync()

            if (session != null && problem == null) {
                val trash = trashDeleted(session)
                trashed = trash.trashed
                problem = trash.problem
            }
            sweep(userId)
            return result
        } finally {
            val summary = PhotoSyncResult(uploaded, failed, trashed, problem, clock.now())
            run.update { RunState(isRunning = false, lastResult = summary) }
        }
    }

    private class Session(val userId: String, var token: String, var folderId: String)

    private suspend fun openSession(userId: String): Result<Session, DriveProblem> {
        val token = when (val t = authorizer.silentToken()) {
            is DriveToken.Granted -> t.accessToken
            DriveToken.NeedsConsent -> return Result.Error(DriveProblem.NEEDS_CONSENT)
            DriveToken.Unavailable -> return Result.Error(DriveProblem.UNAVAILABLE)
        }
        val session = Session(userId, token, folderId = drivePrefs.folderId(userId).orEmpty())

        val email = when (val r = call(session) { api.accountEmail(it) }) {
            is Result.Success -> r.data
            is Result.Error -> return Result.Error(r.error.toProblem())
        }
        if (!sameAccount(email, drivePrefs.accountEmail(userId))) return Result.Error(DriveProblem.WRONG_ACCOUNT)

        if (session.folderId.isEmpty()) {
            when (val r = call(session) { findOrCreateFolder(it) }) {
                is Result.Success -> session.folderId = r.data.also { drivePrefs.setFolderId(userId, it) }
                is Result.Error -> return Result.Error(r.error.toProblem())
            }
        }
        return Result.Success(session)
    }

    private class UploadSummary(val uploaded: Int, val failed: Int, val problem: DriveProblem?)

    private class Pending(
        val id: String,
        val owner: PhotoOwner,
        val localPath: String?,
        val fileName: String,
        val mimeType: String,
    )

    private suspend fun uploadPending(session: Session): UploadSummary {
        val queue = buildList {
            (notePhotos.getNotePhotosToUpload() as? Result.Success)?.data?.forEach {
                add(Pending(it.id.toString(), PhotoOwner.NOTE, it.localPath, it.fileName, it.mimeType))
            }
            (artifactPhotos.getArtifactPhotosToUpload() as? Result.Success)?.data?.forEach {
                add(Pending(it.id.toString(), PhotoOwner.ARTIFACT, it.localPath, it.fileName, it.mimeType))
            }
        }
        var uploaded = 0
        var failed = 0
        for (photo in queue) {
            when (val outcome = uploadOne(session, photo)) {
                is Result.Success -> {
                    val saved = when (photo.owner) {
                        PhotoOwner.NOTE -> notePhotos.completeNotePhotoUpload(photo.id, outcome.data)
                        PhotoOwner.ARTIFACT -> artifactPhotos.completeArtifactPhotoUpload(photo.id, outcome.data)
                    }
                   if (saved is Result.Success) uploaded++ else failed++
                }
                is Result.Error -> {
                    if (outcome.error.isTransient || outcome.error == DriveError.STORAGE_FULL || outcome.error == DriveError.UNAUTHORIZED) {
                        return UploadSummary(uploaded, failed, outcome.error.toProblem())
                    }
                    markFailed(photo)
                    failed++
                }
            }
        }
        return UploadSummary(uploaded, failed, null)
    }

    private suspend fun uploadOne(session: Session, photo: Pending): DriveResult<String> {
        val path = photo.localPath ?: return Result.Error(DriveError.BAD_RESPONSE)
        val bytes = storage.readBytes(path) ?: return Result.Error(DriveError.BAD_RESPONSE)

        when (val found = call(session) { api.findPhoto(it, photo.id) }) {
            is Result.Success -> found.data?.let { return Result.Success(it) }
            is Result.Error -> if (found.error.isTransient || found.error == DriveError.UNAUTHORIZED) return found
        }

        val first = call(session) { api.uploadPhoto(it, session.folderId, photo.id, photo.fileName, photo.mimeType, bytes) }
        if (first is Result.Error && first.error == DriveError.NOT_FOUND) {
            when (val folder = call(session) { findOrCreateFolder(it) }) {
                is Result.Success -> {
                    session.folderId = folder.data
                    drivePrefs.setFolderId(session.userId, folder.data)
                }
                is Result.Error -> return folder
            }
            return call(session) { api.uploadPhoto(it, session.folderId, photo.id, photo.fileName, photo.mimeType, bytes) }
        }
        return first
    }

    private suspend fun markFailed(photo: Pending) {
        when (photo.owner) {
            PhotoOwner.NOTE -> notePhotos.markNotePhotoUploadFailed(photo.id)
            PhotoOwner.ARTIFACT -> artifactPhotos.markArtifactPhotoUploadFailed(photo.id)
        }
    }

    private class TrashSummary(val trashed: Int, val problem: DriveProblem?)


    private suspend fun trashDeleted(session: Session): TrashSummary {
        val queue = buildList {
            (notePhotos.getNotePhotosToTrash() as? Result.Success)?.data?.forEach { photo ->
                photo.driveFileId?.let { add(Triple(photo.id.toString(), PhotoOwner.NOTE, it)) }
            }
            (artifactPhotos.getArtifactPhotosToTrash() as? Result.Success)?.data?.forEach { photo ->
                photo.driveFileId?.let { add(Triple(photo.id.toString(), PhotoOwner.ARTIFACT, it)) }
            }
        }
        var trashed = 0
        for ((id, owner, driveFileId) in queue) {
            val outcome = call(session) { api.trash(it, driveFileId) }
            val done = outcome is Result.Success ||
                    (outcome is Result.Error && (outcome.error == DriveError.NOT_FOUND || outcome.error == DriveError.FORBIDDEN))
            if (!done) {
                val error = (outcome as Result.Error).error
                if (error.isTransient || error == DriveError.UNAUTHORIZED) return TrashSummary(trashed, error.toProblem())
                continue
            }
            when (owner) {
                PhotoOwner.NOTE -> notePhotos.markNotePhotoTrashed(id)
                PhotoOwner.ARTIFACT -> artifactPhotos.markArtifactPhotoTrashed(id)
            }
            trashed++
        }
        return TrashSummary(trashed, null)
    }

    private suspend fun sweep(userId: String) {
        try {
            storage.sweep(minAgeMillis = SWEEP_MIN_AGE_MILLIS) { photoId ->
                db.note_photosQueries.getNotePhotoById(id = photoId, userId = userId).executeAsOneOrNull() != null ||
                        db.artifact_photosQueries.getArtifactPhotoById(id = photoId, userId = userId).executeAsOneOrNull() != null
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
        }
    }

    // ----------------------------------------------------------------------------------------------------- pobieranie

    override suspend fun ensureLocal(photo: PhotoRef): String? {
        photo.localPath?.let { if (storage.exists(it)) return it }
        val driveFileId = photo.driveFileId ?: return null
        val userId = preferences.activeUserId ?: return null
        if (!drivePrefs.isEnabled(userId)) return null

        val claimed = downloadsLock.withLock { downloading.add(photo.id) }
        if (!claimed) return null
        try {
            val token = (authorizer.silentToken() as? DriveToken.Granted)?.accessToken ?: return null
            val session = Session(userId, token, folderId = "")
            val bytes = when (val r = call(session) { api.download(it, driveFileId) }) {
                is Result.Success -> r.data
                is Result.Error -> return null
            }
            val path = storage.saveDownloaded(photo.id, bytes) ?: return null
            val saved = when (photo.owner) {
                PhotoOwner.NOTE -> notePhotos.setNotePhotoLocalPath(photo.id, path)
                PhotoOwner.ARTIFACT -> artifactPhotos.setArtifactPhotoLocalPath(photo.id, path)
            }
            return if (saved is Result.Success) path else null
        } finally {
            downloadsLock.withLock { downloading.remove(photo.id) }
        }
    }

    override suspend fun downloadMissingForProject(projectId: String) {
        val userId = preferences.activeUserId ?: return
        if (!drivePrefs.isEnabled(userId)) return
        val refs = withContext(ioDispatcher) {
            buildList {
                db.notesQueries.getNotesForProject(projectId = projectId, userId = userId).executeAsList().forEach { note ->
                    db.note_photosQueries.getPhotosForNote(noteId = note.id, userId = userId).executeAsList().forEach {
                        add(PhotoRef(it.id, PhotoOwner.NOTE, it.local_path, it.drive_file_id))
                    }
                }
                db.artifactsQueries.getArtifactsForProject(projectId = projectId, userId = userId).executeAsList().forEach { artifact ->
                    db.artifact_photosQueries.getPhotosForArtifact(artifactId = artifact.id, userId = userId).executeAsList().forEach {
                        add(PhotoRef(it.id, PhotoOwner.ARTIFACT, it.local_path, it.drive_file_id))
                    }
                }
            }
        }
        for (ref in refs) {
            if (ref.driveFileId == null) continue
            try {
                ensureLocal(ref)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }
    }

    // ----------------------------------------------------------------------------------------------------- pomocnicze


    private suspend fun <T> call(session: Session, block: suspend (token: String) -> DriveResult<T>): DriveResult<T> {
        val first = block(session.token)
        if (first !is Result.Error || first.error != DriveError.UNAUTHORIZED) return first
        authorizer.clearToken(session.token)
        val fresh = (authorizer.silentToken() as? DriveToken.Granted)?.accessToken ?: return first
        session.token = fresh
        return block(fresh)
    }

    private suspend fun findOrCreateFolder(token: String): DriveResult<String> =
        when (val found = api.findFolder(token, DriveApi.FOLDER_NAME)) {
            is Result.Error -> found
            is Result.Success -> found.data?.let { Result.Success(it) } ?: api.createFolder(token, DriveApi.FOLDER_NAME)
        }

    private fun sameAccount(a: String?, b: String?): Boolean =
        a == null || b == null || a.trim().equals(b.trim(), ignoreCase = true)

    private fun DriveError.toProblem(): DriveProblem = when (this) {
        DriveError.NO_INTERNET, DriveError.TIMEOUT -> DriveProblem.NO_INTERNET
        DriveError.UNAUTHORIZED -> DriveProblem.NEEDS_CONSENT
        DriveError.STORAGE_FULL -> DriveProblem.STORAGE_FULL
        DriveError.RATE_LIMITED -> DriveProblem.RATE_LIMITED
        DriveError.SERVER_ERROR -> DriveProblem.SERVER_ERROR
        DriveError.FORBIDDEN, DriveError.NOT_FOUND, DriveError.BAD_RESPONSE -> DriveProblem.UNKNOWN
    }

    private companion object {
        const val SWEEP_MIN_AGE_MILLIS = 24L * 60 * 60 * 1000
    }
}