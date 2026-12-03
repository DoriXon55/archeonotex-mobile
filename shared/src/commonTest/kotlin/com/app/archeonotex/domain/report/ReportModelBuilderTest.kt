@file:OptIn(ExperimentalTime::class)

package com.app.archeonotex.domain.report

import com.app.archeonotex.domain.model.Artifact
import com.app.archeonotex.domain.model.ArtifactPhoto
import com.app.archeonotex.domain.model.Note
import com.app.archeonotex.domain.model.NotePhoto
import com.app.archeonotex.domain.model.Project
import com.app.archeonotex.domain.model.Site
import com.app.archeonotex.domain.model.SyncStatus
import com.app.archeonotex.domain.model.UploadStatus
import com.app.archeonotex.domain.model.User
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.ExperimentalTime
import kotlin.time.Instant
import kotlin.uuid.Uuid


class ReportModelBuilderTest {

    private val t0: Instant = Instant.parse("2026-11-01T10:00:00Z")
    private val userId = Uuid.parse("0b7e3c1a-5d2f-4c6e-9a8b-1f2e3d4c5b6a")
    private val project = Project(
        id = Uuid.parse("11111111-1111-4111-8111-111111111111"), userId = userId, name = "Kraków, ul. Długa 5",
        description = null, permitNumber = "WKZ.5161.123.2026", permitIssuedAt = null, permitExpiresAt = null,
        reportDeadlineAt = null, latitude = null, longitude = null, locationName = "Kraków", isArchived = false,
        version = 1, syncStatus = SyncStatus.SYNCED, deletedAt = null, createdAt = t0, updatedAt = t0,
    )
    private val author = User(
        id = userId, email = "anna@example.com", fullName = "Anna Nowak", provider = "GOOGLE",
        providerId = "google-sub-1", subscription = "FREE", createdAt = t0, updatedAt = t0,
    )

    private fun site(id: Int, locality: String, number: String, createdAt: Instant = t0, deleted: Boolean = false) = Site(
        id = uuid(id), projectId = project.id, userId = userId, locality = locality, name = null,
        localityNumber = number, azpArea = "102-56", azpNumber = number, description = null, latitude = null,
        longitude = null, version = 1, syncStatus = SyncStatus.SYNCED, deletedAt = if (deleted) t0 else null,
        createdAt = createdAt, updatedAt = createdAt,
    )

    private fun note(id: Int, site: Site, title: String, recordedAt: Instant, deleted: Boolean = false) = Note(
        id = uuid(id), siteId = site.id, userId = userId, title = title, content = null, latitude = null,
        longitude = null, altitude = null, recordedAt = recordedAt, syncStatus = SyncStatus.SYNCED, version = 1,
        deletedAt = if (deleted) t0 else null, createdAt = recordedAt, updatedAt = recordedAt,
    )

    private fun artifact(
        id: Int, site: Site, number: String, recordedAt: Instant, material: String? = null, deleted: Boolean = false,
    ) = Artifact(
        id = uuid(id), siteId = site.id, userId = userId, artifactNumber = number, name = "Fragment naczynia",
        material = material, dimensions = null, weight = null, conditionState = null, context = null, depth = null,
        latitude = null, longitude = null, version = 1, recordedAt = recordedAt, createdAt = recordedAt,
        updatedAt = recordedAt, syncStatus = SyncStatus.SYNCED, deletedAt = if (deleted) t0 else null,
    )

    private fun notePhoto(id: Int, note: Note, sortOrder: Int) = NotePhoto(
        id = uuid(id), noteId = note.id, userId = userId, localPath = null, driveFileId = null,
        fileName = "IMG_$id.jpg", fileSize = 1024, mimeType = "image/jpeg", sortOrder = sortOrder,
        uploadStatus = UploadStatus.QUEUED, syncStatus = SyncStatus.PENDING, version = 0, deletedAt = null,
        driveTrashedAt = null, createdAt = t0, updatedAt = t0,
    )

    private fun artifactPhoto(id: Int, artifact: Artifact) = ArtifactPhoto(
        id = uuid(id), artifactId = artifact.id, userId = userId, localPath = null, driveFileId = null,
        fileName = "IMG_$id.jpg", fileSize = 1024, mimeType = "image/jpeg", sortOrder = 0,
        uploadStatus = UploadStatus.QUEUED, syncStatus = SyncStatus.PENDING, version = 0, deletedAt = null,
        driveTrashedAt = null, createdAt = t0, updatedAt = t0,
    )

    private fun build(
        sites: List<Site>,
        notes: List<Note> = emptyList(),
        artifacts: List<Artifact> = emptyList(),
        notePhotos: List<NotePhoto> = emptyList(),
        artifactPhotos: List<ArtifactPhoto> = emptyList(),
    ) = ReportModelBuilder.build(
        title = "Sprawozdanie – ${project.name}", generatedAt = t0, project = project, author = author,
        sites = sites, notes = notes, notePhotos = notePhotos, artifacts = artifacts, artifactPhotos = artifactPhotos,
    )

    @Test
    fun r1PhotosAreNumberedAcrossTheReportSiteBySiteNotePhotosFirst() {
        val s1 = site(1, "Kraków", "45", createdAt = t0)
        val s2 = site(2, "Wieliczka", "12", createdAt = t0 + 1.hours)
        val n1 = note(10, s1, "Wykop 1", recordedAt = t0 + 2.hours)
        val n2 = note(11, s2, "Odwiert", recordedAt = t0 + 30.minutes)
        val a1 = artifact(20, s1, "A-1", recordedAt = t0 + 1.hours)

        val model = build(
            sites = listOf(s2, s1),
            notes = listOf(n1, n2),
            artifacts = listOf(a1),
            notePhotos = listOf(notePhoto(31, n1, sortOrder = 1), notePhoto(30, n1, sortOrder = 0), notePhoto(32, n2, sortOrder = 0)),
            artifactPhotos = listOf(artifactPhoto(40, a1)),
        )

        assertEquals(listOf("Kraków 45", "Wieliczka 12"), model.sites.map { it.label })
        assertEquals(listOf(1, 2, 3), model.sites[0].photos.map { it.no })
        assertEquals(listOf("IMG_30.jpg", "IMG_31.jpg", "IMG_40.jpg"), model.sites[0].photos.map { it.fileName })
        assertEquals(listOf(4), model.sites[1].photos.map { it.no })
        assertEquals("Artefakt A-1: Fragment naczynia", model.sites[0].photos[2].subject)

        assertEquals(listOf(1, 2), model.notes.single { it.title == "Wykop 1" }.photoNos)
        assertEquals(listOf(4), model.notes.single { it.title == "Odwiert" }.photoNos)
        assertEquals(listOf(3), model.artifacts.single().photoNos)
    }

    @Test
    fun r2FieldLogListsNotesFromAllSitesInTimeOrder() {
        val s1 = site(1, "Kraków", "45", createdAt = t0)
        val s2 = site(2, "Wieliczka", "12", createdAt = t0 + 1.hours)
        val late = note(10, s1, "Profil wschodni", recordedAt = t0 + 3.days)
        val early = note(11, s2, "Wytyczenie wykopu", recordedAt = t0 + 1.days)
        val deleted = note(12, s1, "Usunięta", recordedAt = t0 + 2.days, deleted = true)

        val model = build(sites = listOf(s1, s2), notes = listOf(late, deleted, early))

        assertEquals(listOf("Wytyczenie wykopu", "Profil wschodni"), model.notes.map { it.title })
        assertEquals(listOf(1, 2), model.notes.map { it.no })
        assertEquals(listOf("Wieliczka 12", "Kraków 45"), model.notes.map { it.siteLabel })
        assertEquals(t0 + 1.days, model.fieldworkFrom)
        assertEquals(t0 + 3.days, model.fieldworkTo)
    }

    @Test
    fun r3InventoryStartsFromOneOnEverySiteAndSkipsDeletedRecords() {
        val s1 = site(1, "Kraków", "45", createdAt = t0)
        val s2 = site(2, "Wieliczka", "12", createdAt = t0 + 1.hours)
        val gone = site(3, "Niepołomice", "7", createdAt = t0 + 2.hours, deleted = true)

        val model = build(
            sites = listOf(s1, s2, gone),
            artifacts = listOf(
                artifact(20, s1, "A-7", recordedAt = t0 + 2.hours),
                artifact(21, s1, "A-3", recordedAt = t0 + 1.hours),
                artifact(22, s1, "A-9", recordedAt = t0 + 3.hours, deleted = true),
                artifact(23, s2, "B-1", recordedAt = t0),
                artifact(24, gone, "C-1", recordedAt = t0),
            ),
        )

        assertEquals(2, model.sites.size)
        assertEquals(listOf(1 to "A-3", 2 to "A-7"), model.sites[0].artifacts.map { it.no to it.number })
        assertEquals(listOf(1 to "B-1"), model.sites[1].artifacts.map { it.no to it.number })
        assertEquals(3, model.artifacts.size)
    }

    @Test
    fun r4MaterialsAreCountedRegardlessOfCaseAndEmptyIsUnknown() {
        val s1 = site(1, "Kraków", "45")
        val model = build(
            sites = listOf(s1),
            artifacts = listOf(
                artifact(20, s1, "A-1", recordedAt = t0, material = "Ceramika"),
                artifact(21, s1, "A-2", recordedAt = t0 + 1.minutes, material = "ceramika "),
                artifact(22, s1, "A-3", recordedAt = t0 + 2.minutes, material = null),
                artifact(23, s1, "A-4", recordedAt = t0 + 3.minutes, material = "Krzemień"),
                artifact(24, s1, "A-5", recordedAt = t0 + 4.minutes, material = " "),
            ),
        )

        val expected = listOf("Ceramika" to 2, ReportModelBuilder.UNKNOWN_MATERIAL to 2, "Krzemień" to 1)
        assertEquals(expected, model.materials.map { it.name to it.count })
        assertEquals(expected, model.sites.single().materials.map { it.name to it.count })

        val shares = model.toTemplateData(TimeZone.UTC).lists.getValue("materials").map { it.values.getValue("material.share") }
        assertEquals(listOf("40%", "40%", "20%"), shares)
    }

    private fun uuid(n: Int): Uuid = Uuid.parse("00000000-0000-4000-8000-" + n.toString().padStart(12, '0'))
}