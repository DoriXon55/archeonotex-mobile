@file:OptIn(ExperimentalTime::class)

package com.app.archeonotex.domain.repository.sync

import com.app.archeonotex.data.sync.FakeSyncServer
import com.app.archeonotex.data.sync.SqlDelightSyncStore
import com.app.archeonotex.data.sync.SyncEngine
import com.app.archeonotex.data.sync.SyncGate
import com.app.archeonotex.data.sync.SyncReport
import com.app.archeonotex.domain.error.Result
import com.app.archeonotex.domain.model.dtos.note.NewNote
import com.app.archeonotex.domain.report.ReportRenderer
import com.app.archeonotex.domain.report.ReportTemplateData
import com.app.archeonotex.domain.repository.artifact.ArtifactPhotoRepositoryImpl
import com.app.archeonotex.domain.repository.artifact.ArtifactRepositoryImpl
import com.app.archeonotex.domain.repository.note.NotePhotoRepositoryImpl
import com.app.archeonotex.domain.repository.note.NoteRepositoryImpl
import com.app.archeonotex.domain.repository.project.ProjectRepositoryImpl
import com.app.archeonotex.domain.repository.reminder.ReminderRepositoryImpl
import com.app.archeonotex.domain.repository.report.ReportRepositoryImpl
import com.app.archeonotex.domain.repository.site.SiteRepositoryImpl
import com.app.archeonotex.testutil.SITE_ID
import com.app.archeonotex.testutil.T0
import com.app.archeonotex.testutil.TestEnv
import com.app.archeonotex.testutil.notePayload
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.time.ExperimentalTime

class ConflictResolutionTest {

    private val env = TestEnv()
    private val io = Dispatchers.Unconfined
    private val notes = NoteRepositoryImpl(db = env.db, ioDispatcher = io, preferences = env.preferences, clock = env.clock)
    private val store = SqlDelightSyncStore(db = env.db, preferences = env.preferences, ioDispatcher = io, clock = env.clock)
    private val server = FakeSyncServer()
    private val engine = SyncEngine(api = server, store = store, deviceId = "device-A", gate = SyncGate { true }, clock = env.clock)

    private val conflicts = ConflictRepositoryImpl(
        db = env.db,
        preferences = env.preferences,
        notes = notes,
        artifacts = ArtifactRepositoryImpl(db = env.db, preferences = env.preferences, ioDispatcher = io, clock = env.clock),
        projects = ProjectRepositoryImpl(db = env.db, preferences = env.preferences, ioDispatcher = io, clock = env.clock),
        sites = SiteRepositoryImpl(db = env.db, preferences = env.preferences, ioDispatcher = io, clock = env.clock),
        reminders = ReminderRepositoryImpl(db = env.db, preferences = env.preferences, ioDispatcher = io, clock = env.clock),
        notePhotos = NotePhotoRepositoryImpl(db = env.db, preferences = env.preferences, ioDispatcher = io, clock = env.clock),
        artifactPhotos = ArtifactPhotoRepositoryImpl(db = env.db, preferences = env.preferences, ioDispatcher = io, clock = env.clock),
        reports = ReportRepositoryImpl(db = env.db, preferences = env.preferences, renderer = NoReportFiles, ioDispatcher = io, clock = env.clock),
        ioDispatcher = io,
        clock = env.clock,
    )

    @AfterTest
    fun tearDown() = env.close()

    private suspend fun conflictOnNote(): Pair<String, Long> {
        notes.createNote(NewNote(siteId = SITE_ID, title = "Wersja 1", content = null, location = null, recordedAt = T0))
        val id = env.outboxRows().single().entity_id
        assertIs<SyncReport.Done>(engine.sync())
        assertEquals(1L, env.note(id).version)

        server.records[id] = FakeSyncServer.Stored(version = 2, payload = notePayload(title = "Z tabletu")) // inne urządzenie
        val current = notes.getNoteById(id).first()!!
        notes.updateNote(current.copy(title = "Z telefonu"))

        val report = engine.sync()

        assertIs<SyncReport.Done>(report)
        assertEquals(1, report.stats.conflicts)
        val conflict = env.db.sync_conflictsQueries.selectUnresolved().executeAsList().single()
        return id to conflict.id
    }

    @Test
    fun `C1 after a conflict the server version is shown and keeping it closes the conflict`() = runBlocking<Unit> {
        val (id, conflictId) = conflictOnNote()
        assertEquals("Z tabletu", env.note(id).title)
        assertEquals(2L, env.note(id).version)

        val result = conflicts.keepServerVersion(conflictId)

        assertEquals(Result.Success(Unit), result)
        assertTrue(env.db.sync_conflictsQueries.selectUnresolved().executeAsList().isEmpty())
        assertEquals("Z tabletu", env.note(id).title)
        assertTrue(env.outboxRows().isEmpty())
    }

    @Test
    fun `C2 restoring my version saves it again and the next sync sends it on top of the server version`() = runBlocking<Unit> {
        val (id, conflictId) = conflictOnNote()

        val result = conflicts.restoreLocalVersion(conflictId)

        assertEquals(Result.Success(Unit), result)
        assertTrue(env.db.sync_conflictsQueries.selectUnresolved().executeAsList().isEmpty())
        assertEquals("Z telefonu", env.note(id).title)
        assertEquals("PENDING", env.note(id).sync_status)
        assertEquals("UPDATE", env.outboxRows().single().operation)

        assertIs<SyncReport.Done>(engine.sync())

        assertEquals(3L, server.records.getValue(id).version)
        assertEquals("Z telefonu", server.records.getValue(id).payload["title"]?.jsonPrimitive?.content)
        assertEquals("SYNCED", env.note(id).sync_status)
        assertEquals(3L, env.note(id).version)
    }
}

private object NoReportFiles : ReportRenderer {
    override suspend fun render(reportId: String, fileTitle: String, template: ByteArray, data: ReportTemplateData): String =
        error("Ten test nie generuje sprawozdań")

    override suspend fun deleteFile(path: String) = Unit
}