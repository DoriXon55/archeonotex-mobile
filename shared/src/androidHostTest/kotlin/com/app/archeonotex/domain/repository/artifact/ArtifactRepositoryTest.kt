@file:OptIn(ExperimentalTime::class)

package com.app.archeonotex.domain.repository.artifact

import com.app.archeonotex.domain.error.DataError
import com.app.archeonotex.domain.error.Result
import com.app.archeonotex.domain.model.dtos.artifact.NewArtifact
import com.app.archeonotex.domain.photo.PhotoChanges
import com.app.archeonotex.testutil.SITE2_ID
import com.app.archeonotex.testutil.SITE_ID
import com.app.archeonotex.testutil.T0
import com.app.archeonotex.testutil.TestEnv
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.time.ExperimentalTime

class ArtifactRepositoryTest {

    private val env = TestEnv()
    private val repository = ArtifactRepositoryImpl(
        db = env.db,
        preferences = env.preferences,
        ioDispatcher = Dispatchers.Unconfined,
        clock = env.clock,
    )

    @AfterTest
    fun tearDown() = env.close()

    @Test
    fun `artifact with a number already used on the site is not saved`() = runBlocking<Unit> {
        assertIs<Result.Success<*>>(repository.createArtifact(newArtifact("12/1")))

        val result = repository.createArtifact(newArtifact("12/1"))

        assertEquals(Result.Error(DataError.Local.DUPLICATE), result)
        assertEquals(1, repository.getArtifactsForSite(SITE_ID).first().size)
        assertEquals(1, env.outboxRows().size)
    }

    @Test
    fun `the same number can be used on another site`() = runBlocking<Unit> {
        env.addSite(SITE2_ID, locality = "Kraków", localityNumber = "46", azpArea = "102-56", azpNumber = "46")
        assertIs<Result.Success<*>>(repository.createArtifact(newArtifact("12/1")))

        val result = repository.createArtifact(newArtifact("12/1", siteId = SITE2_ID))

        assertIs<Result.Success<*>>(result)
    }

    @Test
    fun `artifact keeping its own number can be edited`() = runBlocking<Unit> {
        repository.createArtifact(newArtifact("12/1"))
        val artifact = repository.getArtifactsForSite(SITE_ID).first().single()

        val result = repository.updateArtifact(artifact.copy(name = "Fragment pokrywki"), PhotoChanges())

        assertIs<Result.Success<*>>(result)
    }

    @Test
    fun `number cannot be changed to one used by another artifact on the site`() = runBlocking<Unit> {
        repository.createArtifact(newArtifact("12/1"))
        repository.createArtifact(newArtifact("12/2"))
        val second = repository.getArtifactsForSite(SITE_ID).first().single { it.artifactNumber == "12/2" }

        val result = repository.updateArtifact(second.copy(artifactNumber = "12/1"), PhotoChanges())

        assertEquals(Result.Error(DataError.Local.DUPLICATE), result)
        assertEquals(
            listOf("12/1", "12/2"),
            repository.getArtifactsForSite(SITE_ID).first().map { it.artifactNumber }.sorted(),
        )
    }

    @Test
    fun `number of a deleted artifact can be used again`() = runBlocking<Unit> {
        repository.createArtifact(newArtifact("12/1"))
        val deleted = repository.getArtifactsForSite(SITE_ID).first().single()
        repository.deleteArtifact(deleted.id.toString())

        val result = repository.createArtifact(newArtifact("12/1"))

        assertIs<Result.Success<*>>(result)
    }

    private fun newArtifact(number: String, siteId: String = SITE_ID) = NewArtifact(
        siteId = siteId,
        artifactNumber = number,
        name = "Fragment naczynia",
        material = null,
        dimensions = null,
        weight = null,
        depth = null,
        conditionState = null,
        context = null,
        location = null,
        recordedAt = T0,
    )
}