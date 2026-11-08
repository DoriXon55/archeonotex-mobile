@file:OptIn(ExperimentalTime::class)

package com.app.archeonotex.domain.repository.account

import com.app.archeonotex.data.remote.AccountApi
import com.app.archeonotex.data.remote.AuthApi
import com.app.archeonotex.data.remote.AuthSession
import com.app.archeonotex.data.remote.AuthTokens
import com.app.archeonotex.data.remote.MemoryTokenStore
import com.app.archeonotex.data.remote.RemoteError
import com.app.archeonotex.data.remote.ScriptedTransport
import com.app.archeonotex.data.sync.FakeSyncServer
import com.app.archeonotex.data.sync.OutboxRecorder
import com.app.archeonotex.data.sync.SqlDelightSyncStore
import com.app.archeonotex.data.sync.SyncEngine
import com.app.archeonotex.data.sync.SyncEntityType
import com.app.archeonotex.data.sync.SyncGate
import com.app.archeonotex.data.sync.SyncOperation
import com.app.archeonotex.data.sync.SyncReport
import com.app.archeonotex.domain.error.AccountError
import com.app.archeonotex.domain.error.EmptyResult
import com.app.archeonotex.domain.error.Result
import com.app.archeonotex.domain.model.ReminderType
import com.app.archeonotex.domain.model.dtos.artifact.NewArtifact
import com.app.archeonotex.domain.model.dtos.note.NewNote
import com.app.archeonotex.domain.model.dtos.reminder.NewReminder
import com.app.archeonotex.domain.model.dtos.sync.SyncOverview
import com.app.archeonotex.domain.model.dtos.sync.SyncRun
import com.app.archeonotex.domain.photo.DriveProblem
import com.app.archeonotex.domain.photo.DriveStatus
import com.app.archeonotex.domain.photo.PhotoError
import com.app.archeonotex.domain.photo.PhotoRef
import com.app.archeonotex.domain.photo.PhotoStorage
import com.app.archeonotex.domain.photo.PhotoSyncRepository
import com.app.archeonotex.domain.photo.PickedPhoto
import com.app.archeonotex.domain.photo.StoredPhoto
import com.app.archeonotex.domain.report.ReportRenderer
import com.app.archeonotex.domain.report.ReportTemplateData
import com.app.archeonotex.domain.repository.artifact.ArtifactPhotoRepositoryImpl
import com.app.archeonotex.domain.repository.artifact.ArtifactRepositoryImpl
import com.app.archeonotex.domain.repository.note.NotePhotoRepositoryImpl
import com.app.archeonotex.domain.repository.note.NoteRepositoryImpl
import com.app.archeonotex.domain.repository.reminder.ReminderRepositoryImpl
import com.app.archeonotex.domain.repository.sync.SyncRepository
import com.app.archeonotex.testutil.PROJECT_ID
import com.app.archeonotex.testutil.SITE_ID
import com.app.archeonotex.testutil.T0
import com.app.archeonotex.testutil.TestEnv
import com.app.archeonotex.testutil.USER_ID
import com.app.archeonotex.testutil.storedPhoto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.ExperimentalTime

class AccountDataRepositoryTest {

    private val env = TestEnv()
    private val io = Dispatchers.Unconfined
    private val notes = NoteRepositoryImpl(db = env.db, ioDispatcher = io, preferences = env.preferences, clock = env.clock)
    private val notePhotos = NotePhotoRepositoryImpl(db = env.db, preferences = env.preferences, ioDispatcher = io, clock = env.clock)
    private val artifacts = ArtifactRepositoryImpl(db = env.db, preferences = env.preferences, ioDispatcher = io, clock = env.clock)
    private val artifactPhotos = ArtifactPhotoRepositoryImpl(db = env.db, preferences = env.preferences, ioDispatcher = io, clock = env.clock)
    private val reminders = ReminderRepositoryImpl(db = env.db, preferences = env.preferences, ioDispatcher = io, clock = env.clock)

    private val store = SqlDelightSyncStore(db = env.db, preferences = env.preferences, ioDispatcher = io, clock = env.clock)
    private val oldServer = FakeSyncServer()
    private val engine = SyncEngine(api = oldServer, store = store, deviceId = "device-A", gate = SyncGate { true }, clock = env.clock)

    private val tokens = MemoryTokenStore(AuthTokens(accessToken = "access-1", refreshToken = "refresh-1"))
    private val session = AuthSession(api = AuthApi(ScriptedTransport()), store = tokens)
    private val accountApi = FakeAccountApi()
    private val sync = FakeSyncRepository()
    private val drive = FakePhotoSync()
    private val photoFiles = FakePhotoFiles()
    private val reportFiles = FakeReportFiles()

    private val repository = AccountDataRepositoryImpl(
        db = env.db,
        preferences = env.preferences,
        api = accountApi,
        authSession = session,
        sync = sync,
        photoSync = drive,
        photoStorage = photoFiles,
        reportRenderer = reportFiles,
        ioDispatcher = io,
        clock = env.clock,
    )

    @AfterTest
    fun tearDown() = env.close()

    @Test
    fun `A1 after the server deletes the account the data stays and is queued again for a new account`() = runBlocking<Unit> {
        val outbox = OutboxRecorder(env.db.sync_outboxQueries, env.clock)
        outbox.record(SyncEntityType.PROJECT, PROJECT_ID, SyncOperation.CREATE)
        outbox.record(SyncEntityType.SITE, SITE_ID, SyncOperation.CREATE)
        val kept = createNote("Zostaje")
        val deleted = createNote("Usunięta")
        assertIs<SyncReport.Done>(engine.sync())
        notes.deleteNote(deleted)
        assertIs<SyncReport.Done>(engine.sync())
        notes.updateNote(notes.getNoteById(kept).first()!!.copy(title = "Zmiana bez sieci"))
        addConflict(kept)
        assertEquals("0", pullCursor())

        val result = repository.deleteServerAccount()

        assertEquals(Result.Success(Unit), result)
        assertEquals(1, accountApi.calls)

        assertNull(env.db.notesQueries.getNoteForSync(id = deleted, userId = USER_ID).executeAsOneOrNull())
        assertEquals("Zmiana bez sieci", env.note(kept).title)
        assertEquals(0L to "PENDING", env.note(kept).version to env.note(kept).sync_status)
        val project = env.db.projectQueries.getProjectForSync(id = PROJECT_ID, userId = USER_ID).executeAsOne()
        assertEquals(0L to "PENDING", project.version to project.sync_status)

        assertEquals(
            listOf("project" to PROJECT_ID, "site" to SITE_ID, "note" to kept),
            env.outboxRows().map { it.entity_type to it.entity_id },
        )
        assertTrue(env.outboxRows().all { it.operation == "CREATE" })
        assertTrue(env.db.sync_conflictsQueries.selectUnresolved().executeAsList().isEmpty())
        assertNull(pullCursor())
        assertNull(env.db.sync_stateQueries.getStateValue(key = "last_pull_at").executeAsOneOrNull())

        val user = env.db.usersQueries.getUserById(id = USER_ID).executeAsOne()
        assertEquals("LOCAL", user.provider)
        assertNull(user.provider_id)
        assertNull(tokens.load())
        assertFalse(session.isActive.value)
        assertEquals(1, drive.disconnectCalls)

        val newServer = FakeSyncServer()
        val newEngine = SyncEngine(api = newServer, store = store, deviceId = "device-A", gate = SyncGate { true }, clock = env.clock)
        assertIs<SyncReport.Done>(newEngine.sync())
        assertEquals(setOf(PROJECT_ID, SITE_ID, kept), newServer.records.keys)
        assertTrue(newServer.records.values.all { it.version == 1L })
        assertEquals(1L to "SYNCED", env.note(kept).version to env.note(kept).sync_status)
    }

    @Test
    fun `A2 a photo with its file on the phone is uploaded again and a photo without the file keeps its Drive id`() = runBlocking<Unit> {
        val note = createNote("Profil wschodni", photos = listOf(storedPhoto(PHOTO_WITH_FILE), storedPhoto(PHOTO_WITHOUT_FILE)))
        notePhotos.completeNotePhotoUpload(PHOTO_WITH_FILE, driveFileId = "drive-1")
        notePhotos.completeNotePhotoUpload(PHOTO_WITHOUT_FILE, driveFileId = "drive-2")
        artifacts.createArtifact(newArtifact(), photos = listOf(storedPhoto(ARTIFACT_PHOTO)))
        artifactPhotos.completeArtifactPhotoUpload(ARTIFACT_PHOTO, driveFileId = "drive-3")
        assertIs<SyncReport.Done>(engine.sync())
        photoFiles.existing += storedPhoto(PHOTO_WITH_FILE).localPath
        photoFiles.existing += storedPhoto(ARTIFACT_PHOTO).localPath

        assertEquals(Result.Success(Unit), repository.deleteServerAccount())

        val withFile = env.db.note_photosQueries.getNotePhotoForSync(id = PHOTO_WITH_FILE, userId = USER_ID).executeAsOne()
        assertNull(withFile.drive_file_id)
        assertEquals("QUEUED", withFile.upload_status)
        assertEquals(listOf(PHOTO_WITH_FILE), (notePhotos.getNotePhotosToUpload() as Result.Success).data.map { it.id.toString() })
        val artifactPhoto = env.db.artifact_photosQueries.getArtifactPhotoForSync(id = ARTIFACT_PHOTO, userId = USER_ID).executeAsOne()
        assertNull(artifactPhoto.drive_file_id)
        assertEquals("QUEUED", artifactPhoto.upload_status)

        val withoutFile = env.db.note_photosQueries.getNotePhotoForSync(id = PHOTO_WITHOUT_FILE, userId = USER_ID).executeAsOne()
        assertEquals("drive-2", withoutFile.drive_file_id)
        assertEquals(0L, withoutFile.version)

        val queued = env.outboxRows()
        assertEquals(listOf("project", "site", "note", "artifact", "note_photo"), queued.map { it.entity_type })
        assertEquals(note, queued[2].entity_id)
        assertEquals(PHOTO_WITHOUT_FILE, queued.last().entity_id)
    }

    @Test
    fun `A3 when the server does not confirm the deletion nothing changes on the phone`() = runBlocking<Unit> {
        val note = createNote("Wykop 1")
        assertIs<SyncReport.Done>(engine.sync())
        accountApi.result = Result.Error(RemoteError.NO_INTERNET)

        val result = repository.deleteServerAccount()

        assertEquals(Result.Error(AccountError.SERVER_UNREACHABLE), result)
        assertEquals(1L to "SYNCED", env.note(note).version to env.note(note).sync_status)
        assertTrue(env.outboxRows().isEmpty())
        assertEquals("0", pullCursor())
        val user = env.db.usersQueries.getUserById(id = USER_ID).executeAsOne()
        assertEquals("GOOGLE" to "google-sub-1", user.provider to user.provider_id)
        assertEquals("access-1", tokens.load()?.accessToken)
        assertEquals(0, drive.disconnectCalls)
    }

    @Test
    fun `A4 nothing is deleted while a sync is running or when the account is not a Google account`() = runBlocking<Unit> {
        sync.running = true

        assertEquals(Result.Error(AccountError.SYNC_RUNNING), repository.deleteServerAccount())
        assertEquals(Result.Error(AccountError.SYNC_RUNNING), repository.deleteLocalData())
        assertEquals(0, accountApi.calls)
        assertEquals(PROJECT_ID, env.db.projectQueries.getProjectForSync(id = PROJECT_ID, userId = USER_ID).executeAsOne().id)

        sync.running = false
        env.db.usersQueries.downgradeUserToLocal(updatedAt = T0, id = USER_ID)

        assertEquals(Result.Error(AccountError.NOT_GOOGLE_ACCOUNT), repository.deleteServerAccount())
        assertEquals(0, accountApi.calls)
    }

    @Test
    fun `A5 deleting the data from the phone removes records, files and the cursor but keeps the account`() = runBlocking<Unit> {
        val note = createNote("Warstwa I", photos = listOf(storedPhoto(PHOTO_WITH_FILE)))
        artifacts.createArtifact(newArtifact())
        reminders.createReminder(
            NewReminder(projectId = PROJECT_ID, title = "Termin sprawozdania", description = null,
                type = ReminderType.CUSTOM, remindAt = LocalDate(2026, 12, 1), daysBefore = null),
        )
        val artifact = env.outboxRows().single { it.entity_type == "artifact" }.entity_id
        val reminder = env.outboxRows().single { it.entity_type == "reminder" }.entity_id
        env.db.reportsQueries.insertReport(
            id = REPORT_ID, projectId = PROJECT_ID, userId = USER_ID, title = "Sprawozdanie", localPath = "/reports/r1.docx",
            status = "GENERATED", generatedAt = T0, createdAt = T0, updatedAt = T0,
        )
        addConflict(note)
        env.db.sync_stateQueries.setStateValue(key = "pull_cursor:$USER_ID", value = "7")
        env.db.sync_stateQueries.setStateValue(key = "last_pull_at", value = T0.toString())
        env.preferences.lastSiteId = SITE_ID

        val result = repository.deleteLocalData()

        assertEquals(Result.Success(Unit), result)
        assertNull(env.db.projectQueries.getProjectForSync(id = PROJECT_ID, userId = USER_ID).executeAsOneOrNull())
        assertNull(env.db.sitesQueries.getSiteForSync(id = SITE_ID, userId = USER_ID).executeAsOneOrNull())
        assertNull(env.db.notesQueries.getNoteForSync(id = note, userId = USER_ID).executeAsOneOrNull())
        assertNull(env.db.artifactsQueries.getArtifactForSync(id = artifact, userId = USER_ID).executeAsOneOrNull())
        assertNull(env.db.remindersQueries.getReminderForSync(id = reminder, userId = USER_ID).executeAsOneOrNull())
        assertNull(env.db.note_photosQueries.getNotePhotoForSync(id = PHOTO_WITH_FILE, userId = USER_ID).executeAsOneOrNull())
        assertNull(env.db.reportsQueries.getReportById(id = REPORT_ID, userId = USER_ID).executeAsOneOrNull())
        assertTrue(env.outboxRows().isEmpty())
        assertTrue(env.db.sync_conflictsQueries.selectUnresolved().executeAsList().isEmpty())
        assertNull(pullCursor())
        assertNull(env.db.sync_stateQueries.getStateValue(key = "last_pull_at").executeAsOneOrNull())
        assertNull(env.preferences.lastSiteId)

        assertEquals(listOf(storedPhoto(PHOTO_WITH_FILE).localPath), photoFiles.deleted)
        assertEquals(listOf("/reports/r1.docx"), reportFiles.deleted)

        val user = env.db.usersQueries.getUserById(id = USER_ID).executeAsOne()
        assertEquals("GOOGLE" to "google-sub-1", user.provider to user.provider_id)
        assertEquals("access-1", tokens.load()?.accessToken)
        assertEquals(0, drive.disconnectCalls)
    }

    // ------------------------------------------------------------------------------------------------ pomocnicze

    private suspend fun createNote(title: String, photos: List<StoredPhoto> = emptyList()): String {
        val before = env.outboxRows().map { it.entity_id }.toSet()
        notes.createNote(NewNote(siteId = SITE_ID, title = title, content = null, location = null, recordedAt = T0), photos)
        return env.outboxRows().single { it.entity_type == "note" && it.entity_id !in before }.entity_id
    }

    private fun newArtifact() = NewArtifact(
        siteId = SITE_ID, artifactNumber = "A-1", name = "Fragment naczynia", material = "Ceramika", dimensions = null,
        weight = null, depth = null, conditionState = null, context = null, location = null, recordedAt = T0,
    )

    private fun addConflict(noteId: String) = env.db.sync_conflictsQueries.insertConflict(
        entityType = "note", entityId = noteId, reason = "VERSION_CONFLICT", localPayload = "{}",
        serverPayload = "{}", serverVersion = 2, createdAt = T0,
    )

    private fun pullCursor(): String? =
        env.db.sync_stateQueries.getStateValue(key = "pull_cursor:$USER_ID").executeAsOneOrNull()

    private companion object {
        const val PHOTO_WITH_FILE = "a1111111-1111-4111-8111-111111111111"
        const val PHOTO_WITHOUT_FILE = "a2222222-2222-4222-8222-222222222222"
        const val ARTIFACT_PHOTO = "a3333333-3333-4333-8333-333333333333"
        const val REPORT_ID = "b1111111-1111-4111-8111-111111111111"
    }
}

private class FakeAccountApi : AccountApi {
    var result: EmptyResult<RemoteError> = Result.Success(Unit)
    var calls = 0

    override suspend fun deleteMyAccount(): EmptyResult<RemoteError> {
        calls++
        return result
    }
}

private class FakeSyncRepository : SyncRepository {
    var running = false
    override val overview: Flow<SyncOverview> = MutableStateFlow(SyncOverview())
    override val runState: Flow<SyncRun> = MutableStateFlow(SyncRun())
    override fun syncNow() = Unit
    override suspend fun <T> whileNotSyncing(block: suspend () -> T): T? = if (running) null else block()
}

private class FakePhotoSync : PhotoSyncRepository {
    var disconnectCalls = 0
    override val status: Flow<DriveStatus> = MutableStateFlow(DriveStatus())
    override suspend fun connect(accessToken: String): EmptyResult<DriveProblem> = Result.Success(Unit)
    override fun disconnect() { disconnectCalls++ }
    override suspend fun ensureLocal(photo: PhotoRef): String? = null
    override suspend fun downloadMissingForProject(projectId: String) = Unit
}

private class FakePhotoFiles : PhotoStorage {
    val existing = mutableSetOf<String>()
    val deleted = mutableListOf<String>()
    override suspend fun exists(localPath: String): Boolean = localPath in existing
    override suspend fun delete(localPaths: List<String>) { deleted += localPaths }
    override suspend fun import(picked: PickedPhoto): Result<StoredPhoto, PhotoError> = error("nieużywane w tym teście")
    override suspend fun readBytes(localPath: String): ByteArray? = null
    override suspend fun saveDownloaded(photoId: String, bytes: ByteArray): String? = null
    override fun discard(localPaths: List<String>) = Unit
    override suspend fun sweep(minAgeMillis: Long, isLive: (photoId: String) -> Boolean): Int = 0
}

private class FakeReportFiles : ReportRenderer {
    val deleted = mutableListOf<String>()
    override suspend fun render(reportId: String, fileTitle: String, template: ByteArray, data: ReportTemplateData): String =
        error("nieużywane w tym teście")
    override suspend fun deleteFile(path: String) { deleted += path }
}