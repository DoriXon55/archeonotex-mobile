@file:OptIn(ExperimentalTime::class)

package com.app.archeonotex.data.sync

import com.app.archeonotex.domain.error.Result
import com.app.archeonotex.domain.model.dtos.note.NewNote
import com.app.archeonotex.domain.repository.note.NoteRepositoryImpl
import com.app.archeonotex.testutil.PROJECT_ID
import com.app.archeonotex.testutil.SITE_ID
import com.app.archeonotex.testutil.USER_ID
import com.app.archeonotex.testutil.T0
import com.app.archeonotex.testutil.TestEnv
import com.app.archeonotex.testutil.notePayload
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.ExperimentalTime


class SyncStorePullTest {

    private val env = TestEnv()
    private val notes = NoteRepositoryImpl(db = env.db, ioDispatcher = Dispatchers.Unconfined, preferences = env.preferences, clock = env.clock)
    private val store = SqlDelightSyncStore(db = env.db, preferences = env.preferences, ioDispatcher = Dispatchers.Unconfined, clock = env.clock)

    @AfterTest
    fun tearDown() = env.close()

    private fun remoteNote(id: String, version: Long, title: String) =
        SyncRecord(entityType = "note", entityId = id, version = version, deleted = false, payload = notePayload(title))

    @Test
    fun `a record from another device is inserted as SYNCED and the cursor is saved`() = runBlocking<Unit> {
        val id = "22222222-2222-4222-8222-222222222222"

        store.applyPullPage(changes = listOf(remoteNote(id, version = 2, title = "Z tabletu")), nextCursor = "10")

        val note = env.note(id)
        assertEquals("Z tabletu", note.title)
        assertEquals(2L, note.version)
        assertEquals("SYNCED", note.sync_status)
        assertEquals("10", (store.pullCursor() as Result.Success).data)
    }

    @Test
    fun `a newer server version replaces an older SYNCED record`() = runBlocking<Unit> {
        val id = "33333333-3333-4333-8333-333333333333"
        store.applyPullPage(listOf(remoteNote(id, version = 1, title = "Wersja 1")), nextCursor = "1")

        store.applyPullPage(listOf(remoteNote(id, version = 2, title = "Wersja 2")), nextCursor = "2")

        assertEquals("Wersja 2", env.note(id).title)
        assertEquals(2L, env.note(id).version)
    }

    @Test
    fun `pull does not overwrite a local change that is waiting to be sent`() = runBlocking<Unit> {
        notes.createNote(NewNote(siteId = SITE_ID, title = "Zmiana z terenu", content = null, location = null, recordedAt = T0))
        val id = env.outboxRows().single().entity_id

        store.applyPullPage(listOf(remoteNote(id, version = 5, title = "Wersja z serwera")), nextCursor = "5")

        val note = env.note(id)
        assertEquals("Zmiana z terenu", note.title)
        assertEquals("PENDING", note.sync_status)
        assertEquals(0L, note.version)
    }

    @Test
    fun `applying the same page twice gives the same result`() = runBlocking<Unit> {
        val id = "44444444-4444-4444-8444-444444444444"
        val page = listOf(remoteNote(id, version = 4, title = "Raz"))

        store.applyPullPage(page, nextCursor = "4")
        val first = env.note(id)
        store.applyPullPage(page, nextCursor = "4")

        assertEquals(first, env.note(id))
        assertEquals("4", (store.pullCursor() as Result.Success).data)
    }

    @Test
    fun `a site from another device is inserted with its numbers`() = runBlocking<Unit> {
        val id = "77777777-7777-4777-8777-777777777777"
        val payload = buildJsonObject {
            put("projectId", PROJECT_ID)
            put("locality", "Tczew")
            put("localityNumber", "34")
            put("azpArea", "17-45")
            put("azpNumber", "100")
            put("createdAt", T0.toString())
            put("updatedAt", T0.toString())
        }

        store.applyPullPage(listOf(SyncRecord(entityType = "site", entityId = id, version = 1, deleted = false, payload = payload)), nextCursor = "3")

        val site = env.db.sitesQueries.getSiteForSync(id = id, userId = USER_ID).executeAsOne()
        assertEquals(PROJECT_ID, site.project_id)
        assertEquals("34", site.locality_number)
        assertEquals("100", site.azp_number)
        assertEquals("SYNCED", site.sync_status)
    }

    @Test
    fun `clearing the cursor makes the next pull start from the beginning and keeps local data`() = runBlocking<Unit> {
        val id = "88888888-8888-4888-8888-888888888888"
        store.applyPullPage(listOf(remoteNote(id, version = 1, title = "Zostaje")), nextCursor = "50")

        val cleared = store.clearPullCursor()

        assertEquals(Result.Success(Unit), cleared)
        assertEquals(null, (store.pullCursor() as Result.Success).data)
        assertEquals("Zostaje", env.note(id).title) // czyszczony jest tylko kursor, nie dane
    }
}