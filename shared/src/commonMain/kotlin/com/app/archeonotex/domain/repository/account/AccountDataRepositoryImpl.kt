package com.app.archeonotex.domain.repository.account

import com.app.archeonotex.data.AppPreferences
import com.app.archeonotex.data.remote.AccountApi
import com.app.archeonotex.data.remote.AuthSession
import com.app.archeonotex.data.remote.RemoteError
import com.app.archeonotex.data.sync.OutboxRecorder
import com.app.archeonotex.data.util.FilesToDelete
import com.app.archeonotex.data.util.deleteAllUserData
import com.app.archeonotex.data.util.detachFromDeletedAccount
import com.app.archeonotex.db.ArcheoNoteX
import com.app.archeonotex.domain.error.AccountError
import com.app.archeonotex.domain.error.EmptyResult
import com.app.archeonotex.domain.error.Result
import com.app.archeonotex.domain.photo.PhotoStorage
import com.app.archeonotex.domain.photo.PhotoSyncRepository
import com.app.archeonotex.domain.report.ReportRenderer
import com.app.archeonotex.domain.repository.sync.SyncRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Clock

class AccountDataRepositoryImpl(
    private val db: ArcheoNoteX,
    private val preferences: AppPreferences,
    private val api: AccountApi,
    private val authSession: AuthSession,
    private val sync: SyncRepository,
    private val photoSync: PhotoSyncRepository,
    private val photoStorage: PhotoStorage,
    private val reportRenderer: ReportRenderer,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val clock: Clock = Clock.System,
    private val outbox: OutboxRecorder = OutboxRecorder(db.sync_outboxQueries, clock),
) : AccountDataRepository {

    override suspend fun deleteServerAccount(): EmptyResult<AccountError> =
        sync.whileNotSyncing { deleteServerAccountNow() } ?: Result.Error(AccountError.SYNC_RUNNING)

    override suspend fun deleteLocalData(): EmptyResult<AccountError> =
        sync.whileNotSyncing { deleteLocalDataNow() } ?: Result.Error(AccountError.SYNC_RUNNING)

    private suspend fun deleteServerAccountNow(): EmptyResult<AccountError> {
        val userId = preferences.activeUserId ?: return Result.Error(AccountError.NO_ACTIVE_USER)
        val user = when (val read = local { db.usersQueries.getUserById(id = userId).executeAsOneOrNull() }) {
            is Result.Error -> return read
            is Result.Success -> read.data ?: return Result.Error(AccountError.NO_ACTIVE_USER)
        }
        if (user.provider != PROVIDER_GOOGLE) return Result.Error(AccountError.NOT_GOOGLE_ACCOUNT)

        when (val server = api.deleteMyAccount()) {
            is Result.Error -> return Result.Error(server.error.toDeletionError())
            is Result.Success -> Unit
        }

        val photos = when (val read = local { livePhotoPaths(userId) }) {
            is Result.Error -> return read
            is Result.Success -> read.data
        }
        val withLocalFile = photos.filter { (_, path) -> path != null && photoStorage.exists(path) }.map { it.first }.toSet()

        val reportFiles = when (val write = local {
            db.transactionWithResult { db.detachFromDeletedAccount(userId, withLocalFile, outbox, clock.now()) }
        }) {
            is Result.Error -> return write
            is Result.Success -> write.data
        }

        authSession.endAfterAccountDeleted()
        photoSync.disconnect()

        deleteFiles(FilesToDelete(photoPaths = emptyList(), reportPaths = reportFiles))
        return Result.Success(Unit)
    }

    private suspend fun deleteLocalDataNow(): EmptyResult<AccountError> {
        val userId = preferences.activeUserId ?: return Result.Error(AccountError.NO_ACTIVE_USER)

        val files = when (val write = local { db.transactionWithResult { db.deleteAllUserData(userId) } }) {
            is Result.Error -> return write
            is Result.Success -> write.data
        }

        preferences.lastSiteId = null
        deleteFiles(files)
        return Result.Success(Unit)
    }

    private fun livePhotoPaths(userId: String): List<Pair<String, String?>> {
        val q = db.account_dataQueries
        return q.selectLiveNotePhotos(userId = userId).executeAsList().map { it.id to it.local_path } +
                q.selectLiveArtifactPhotos(userId = userId).executeAsList().map { it.id to it.local_path }
    }

    private suspend fun deleteFiles(files: FilesToDelete) {
        ignoringErrors { photoStorage.delete(files.photoPaths) }
        files.reportPaths.forEach { path -> ignoringErrors { reportRenderer.deleteFile(path) } }
    }

    private suspend fun ignoringErrors(block: suspend () -> Unit) {
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) { }
    }

    private suspend fun <T> local(block: () -> T): Result<T, AccountError> = withContext(ioDispatcher) {
        try {
            Result.Success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            Result.Error(AccountError.UNKNOWN)
        }
    }

    private fun RemoteError.toDeletionError(): AccountError = when (this) {
        RemoteError.NO_INTERNET, RemoteError.TIMEOUT -> AccountError.SERVER_UNREACHABLE
        RemoteError.UNAUTHORIZED -> AccountError.SESSION_EXPIRED
        RemoteError.RATE_LIMITED, RemoteError.UPGRADE_REQUIRED, RemoteError.BAD_RESPONSE, RemoteError.SERVER_ERROR ->
            AccountError.SERVER_ERROR
    }

    private companion object {
        const val PROVIDER_GOOGLE = "GOOGLE"
    }
}