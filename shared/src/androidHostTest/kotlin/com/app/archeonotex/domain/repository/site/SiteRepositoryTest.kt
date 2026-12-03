@file:OptIn(ExperimentalTime::class)

package com.app.archeonotex.domain.repository.site

import com.app.archeonotex.domain.error.Result
import com.app.archeonotex.domain.model.dtos.artifact.NewArtifact
import com.app.archeonotex.domain.model.dtos.note.NewNote
import com.app.archeonotex.domain.model.dtos.site.NewSite
import com.app.archeonotex.domain.model.toDomain
import com.app.archeonotex.domain.repository.artifact.ArtifactRepositoryImpl
import com.app.archeonotex.domain.repository.note.NoteRepositoryImpl
import com.app.archeonotex.testutil.PROJECT_ID
import com.app.archeonotex.testutil.SITE2_ID
import com.app.archeonotex.testutil.SITE_ID
import com.app.archeonotex.testutil.T0
import com.app.archeonotex.testutil.TestEnv
import com.app.archeonotex.testutil.USER_ID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.time.ExperimentalTime
import kotlin.uuid.Uuid


class SiteRepositoryTest {

    private val env = TestEnv()
    private val sites = SiteRepositoryImpl(db = env.db, preferences = env.preferences, ioDispatcher = Dispatchers.Unconfined, clock = env.clock)
    private val notes = NoteRepositoryImpl(db = env.db, ioDispatcher = Dispatchers.Unconfined, preferences = env.preferences, clock = env.clock)
    private val artifacts = ArtifactRepositoryImpl(db = env.db, ioDispatcher = Dispatchers.Unconfined, preferences = env.preferences, clock = env.clock)

    @AfterTest
    fun tearDown() = env.close()

    private fun newNote(siteId: String, title: String) = NewNote(siteId = siteId, title = title, content = null, location = null, recordedAt = T0)

    private fun newArtifact(siteId: String, number: String) = NewArtifact(
        siteId = siteId, artifactNumber = number, name = "Fragment naczynia", material = "ceramika", dimensions = null,
        weight = null, depth = null, conditionState = null, context = null, location = null, recordedAt = T0,
    )

    @Test
    fun `a new site is saved with its numbers and a CREATE entry in the outbox`() = runBlocking<Unit> {
        val result = sites.createSite(NewSite(projectId = PROJECT_ID, locality = "Tczew", name = "Stare Miasto", localityNumber = "14", azpArea = "17-45", azpNumber = "80"))

        val id = (result as Result.Success).data
        val site = env.db.sitesQueries.getSiteById(id = id, userId = USER_ID).executeAsOne().toDomain()
        assertEquals("Tczew – Stare Miasto 14 (AZP 17-45/80)", site.fullLabel)
        val outbox = env.outboxRows().single()
        assertEquals("site", outbox.entity_type)
        assertEquals("CREATE", outbox.operation)
    }

    @Test
    fun `a site needs an existing project`() = runBlocking<Unit> {
        val result = sites.createSite(NewSite(projectId = "99999999-9999-4999-8999-999999999999", locality = "Tczew"))

        assertIs<Result.Error<*>>(result)
        assertTrue(env.outboxRows().isEmpty())
    }

    @Test
    fun `deleting a site deletes its notes and artifacts and leaves other sites untouched`() = runBlocking<Unit> {
        env.addSite(SITE2_ID, locality = "Kraków", localityNumber = "46", azpArea = "102-56", azpNumber = "46")
        notes.createNote(newNote(SITE_ID, "Na usuwanym stanowisku"))
        artifacts.createArtifact(newArtifact(SITE_ID, "1"))
        notes.createNote(newNote(SITE2_ID, "Na drugim stanowisku"))

        assertIs<Result.Success<Unit>>(sites.deleteSite(SITE_ID))

        assertTrue(env.db.sitesQueries.getSiteById(id = SITE_ID, userId = USER_ID).executeAsOneOrNull() == null)
        assertTrue(env.db.notesQueries.getNotesForSite(siteId = SITE_ID, userId = USER_ID).executeAsList().isEmpty())
        assertTrue(env.db.artifactsQueries.getArtifactsForSite(siteId = SITE_ID, userId = USER_ID).executeAsList().isEmpty())
        assertEquals(1, env.db.notesQueries.getNotesForSite(siteId = SITE2_ID, userId = USER_ID).executeAsList().size)

        val ops = env.outboxRows().groupBy({ it.entity_type }, { it.operation })
        assertEquals(listOf("DELETE"), ops["site"])
        assertEquals(listOf("DELETE"), ops["artifact"])
        assertEquals(listOf("DELETE", "CREATE"), ops["note"])
    }

    @Test
    fun `a note can be moved to another site of the project`() = runBlocking<Unit> {
        env.addSite(SITE2_ID, locality = "Kraków", localityNumber = "46", azpArea = "102-56", azpNumber = "46")
        notes.createNote(newNote(SITE_ID, "Wykop 1"))
        val note = env.db.notesQueries.getNotesForSite(siteId = SITE_ID, userId = USER_ID).executeAsOne().toDomain()

        assertIs<Result.Success<Unit>>(notes.updateNote(note.copy(siteId = Uuid.parse(SITE2_ID))))

        assertEquals(SITE2_ID, env.note(note.id.toString()).site_id)
    }
}