package com.app.archeonotex.domain.report

import com.app.archeonotex.domain.model.Artifact
import com.app.archeonotex.domain.model.ArtifactPhoto
import com.app.archeonotex.domain.model.Note
import com.app.archeonotex.domain.model.NotePhoto
import com.app.archeonotex.domain.model.Project
import com.app.archeonotex.domain.model.Site
import com.app.archeonotex.domain.model.User
import kotlinx.datetime.LocalDate
import kotlin.time.Instant

enum class ReportPhotoKind { NOTE, ARTIFACT }

data class ReportProject(
    val name: String,
    val description: String?,
    val permitNumber: String?,
    val permitIssuedAt: LocalDate?,
    val permitExpiresAt: LocalDate?,
    val reportDeadlineAt: LocalDate?,
    val locationName: String?,
    val latitude: Double?,
    val longitude: Double?,
)


data class ReportPhoto(
    val no: Int,
    val kind: ReportPhotoKind,
    val subject: String,
    val fileName: String,
    val localPath: String?,
    val takenAt: Instant,
)

data class ReportNote(
    val no: Int,
    val siteLabel: String,
    val title: String,
    val content: String?,
    val recordedAt: Instant,
    val latitude: Double?,
    val longitude: Double?,
    val altitude: Double?,
    val photoNos: List<Int>,
)

data class ReportArtifact(
    val no: Int,
    val siteLabel: String,
    val number: String,
    val name: String,
    val material: String?,
    val dimensions: String?,
    val weightGrams: Double?,
    val condition: String?,
    val context: String?,
    val depthCm: Double?,
    val latitude: Double?,
    val longitude: Double?,
    val recordedAt: Instant,
    val photoNos: List<Int>,
)

data class MaterialCount(val name: String, val count: Int)

data class ReportSite(
    val no: Int,
    val label: String,
    val fullLabel: String,
    val locality: String,
    val name: String?,
    val localityNumber: String?,
    val azpArea: String?,
    val azpNumber: String?,
    val description: String?,
    val latitude: Double?,
    val longitude: Double?,
    val noteCount: Int,
    val artifacts: List<ReportArtifact>,
    val photos: List<ReportPhoto>,
    val materials: List<MaterialCount>,
)

data class ReportModel(
    val title: String,
    val generatedAt: Instant,
    val authorName: String?,
    val project: ReportProject,
    val fieldworkFrom: Instant?,
    val fieldworkTo: Instant?,
    val sites: List<ReportSite>,
    val notes: List<ReportNote>,
    val artifacts: List<ReportArtifact>,
    val photos: List<ReportPhoto>,
    val materials: List<MaterialCount>,
)


object ReportModelBuilder {

    const val UNKNOWN_MATERIAL = "nie określono"

    fun build(
        title: String,
        generatedAt: Instant,
        project: Project,
        author: User?,
        sites: List<Site>,
        notes: List<Note>,
        notePhotos: List<NotePhoto>,
        artifacts: List<Artifact>,
        artifactPhotos: List<ArtifactPhoto>,
    ): ReportModel {
        val liveSites = sites
            .filter { it.deletedAt == null && it.projectId == project.id }
            .sortedWith(compareBy<Site>({ it.createdAt }, { it.label }))
        val siteIds = liveSites.map { it.id }.toSet()
        val labelOf = liveSites.associate { it.id to it.label }

        val liveNotes = notes
            .filter { it.deletedAt == null && it.siteId in siteIds }
            .sortedWith(compareBy<Note>({ it.recordedAt }, { it.createdAt }))
        val liveArtifacts = artifacts
            .filter { it.deletedAt == null && it.siteId in siteIds }
            .sortedWith(compareBy<Artifact>({ it.recordedAt }, { it.artifactNumber }))

        val photosByNote = notePhotos
            .filter { it.deletedAt == null }
            .groupBy { it.noteId }
            .mapValues { (_, list) -> list.sortedWith(compareBy<NotePhoto>({ it.sortOrder }, { it.createdAt })) }
        val photosByArtifact = artifactPhotos
            .filter { it.deletedAt == null }
            .groupBy { it.artifactId }
            .mapValues { (_, list) -> list.sortedWith(compareBy<ArtifactPhoto>({ it.sortOrder }, { it.createdAt })) }

        val photosBySite = mutableMapOf<kotlin.uuid.Uuid, MutableList<ReportPhoto>>()
        val noteNos = mutableMapOf<kotlin.uuid.Uuid, List<Int>>()
        val artifactNos = mutableMapOf<kotlin.uuid.Uuid, List<Int>>()
        var nextPhotoNo = 1
        for (site in liveSites) {
            val sitePhotos = photosBySite.getOrPut(site.id) { mutableListOf() }
            for (note in liveNotes.filter { it.siteId == site.id }) {
                noteNos[note.id] = photosByNote[note.id].orEmpty().map { p ->
                    val no = nextPhotoNo++
                    sitePhotos += ReportPhoto(
                        no = no,
                        kind = ReportPhotoKind.NOTE,
                        subject = "Notatka: ${note.title}",
                        fileName = p.fileName,
                        localPath = p.localPath,
                        takenAt = p.createdAt,
                    )
                    no
                }
            }
            for (artifact in liveArtifacts.filter { it.siteId == site.id }) {
                artifactNos[artifact.id] = photosByArtifact[artifact.id].orEmpty().map { p ->
                    val no = nextPhotoNo++
                    sitePhotos += ReportPhoto(
                        no = no,
                        kind = ReportPhotoKind.ARTIFACT,
                        subject = "Artefakt ${artifact.artifactNumber}: ${artifact.name}",
                        fileName = p.fileName,
                        localPath = p.localPath,
                        takenAt = p.createdAt,
                    )
                    no
                }
            }
        }

        val reportNotes = liveNotes.mapIndexed { index, note ->
            ReportNote(
                no = index + 1,
                siteLabel = labelOf.getValue(note.siteId),
                title = note.title,
                content = note.content,
                recordedAt = note.recordedAt,
                latitude = note.latitude,
                longitude = note.longitude,
                altitude = note.altitude,
                photoNos = noteNos[note.id].orEmpty(),
            )
        }

        val reportSites = liveSites.mapIndexed { index, site ->
            val siteArtifacts = liveArtifacts.filter { it.siteId == site.id }
            ReportSite(
                no = index + 1,
                label = site.label,
                fullLabel = site.fullLabel,
                locality = site.locality,
                name = site.name,
                localityNumber = site.localityNumber,
                azpArea = site.azpArea,
                azpNumber = site.azpNumber,
                description = site.description,
                latitude = site.latitude,
                longitude = site.longitude,
                noteCount = liveNotes.count { it.siteId == site.id },
                artifacts = siteArtifacts.mapIndexed { i, artifact ->
                    ReportArtifact(
                        no = i + 1,
                        siteLabel = site.label,
                        number = artifact.artifactNumber,
                        name = artifact.name,
                        material = artifact.material,
                        dimensions = artifact.dimensions,
                        weightGrams = artifact.weight,
                        condition = artifact.conditionState,
                        context = artifact.context,
                        depthCm = artifact.depth,
                        latitude = artifact.latitude,
                        longitude = artifact.longitude,
                        recordedAt = artifact.recordedAt,
                        photoNos = artifactNos[artifact.id].orEmpty(),
                    )
                },
                photos = photosBySite[site.id].orEmpty(),
                materials = materialCounts(siteArtifacts),
            )
        }

        val recorded = liveNotes.map { it.recordedAt } + liveArtifacts.map { it.recordedAt }

        return ReportModel(
            title = title,
            generatedAt = generatedAt,
            authorName = author?.fullName?.takeIf { it.isNotBlank() } ?: author?.email,
            project = ReportProject(
                name = project.name,
                description = project.description,
                permitNumber = project.permitNumber,
                permitIssuedAt = project.permitIssuedAt,
                permitExpiresAt = project.permitExpiresAt,
                reportDeadlineAt = project.reportDeadlineAt,
                locationName = project.locationName,
                latitude = project.latitude,
                longitude = project.longitude,
            ),
            fieldworkFrom = recorded.minOrNull(),
            fieldworkTo = recorded.maxOrNull(),
            sites = reportSites,
            notes = reportNotes,
            artifacts = reportSites.flatMap { it.artifacts },
            photos = reportSites.flatMap { it.photos },
            materials = materialCounts(liveArtifacts),
        )
    }

    private fun materialCounts(artifacts: List<Artifact>): List<MaterialCount> = artifacts
        .groupBy { it.material?.trim()?.lowercase().orEmpty() }
        .map { (key, items) ->
            MaterialCount(
                name = if (key.isEmpty()) UNKNOWN_MATERIAL else items.first().material!!.trim(),
                count = items.size,
            )
        }
        .sortedWith(compareByDescending<MaterialCount> { it.count }.thenBy { it.name == UNKNOWN_MATERIAL })
}