package com.app.archeonotex.domain.report

import com.app.archeonotex.domain.model.Artifact
import com.app.archeonotex.domain.model.ArtifactPhoto
import com.app.archeonotex.domain.model.Note
import com.app.archeonotex.domain.model.NotePhoto
import com.app.archeonotex.domain.model.Project
import com.app.archeonotex.domain.model.User
import kotlinx.datetime.LocalDate
import kotlin.time.Instant

// ReportModel = "migawka" danych projektu w chwili generowania raportu.
//
// Po co osobny model, skoro są już Project / Note / Artifact?
//  1. Raport ma być spójny: wszystko liczone z JEDNEGO zestawu danych (zrobionego raz), a nie z kilku zapytań,
//     między którymi synchronizacja mogłaby coś zmienić.
//  2. W modelu są już rzeczy, które raport potrzebuje, a których nie ma w encjach: numer zdjęcia w całym raporcie
//     ("fot. 7"), numer porządkowy (Lp.), zestawienie zabytków wg surowca, termin badań.
//  3. Generator DOCX nie zna bazy ani repozytoriów – dostaje tylko ten model (a po spłaszczeniu: ReportTemplateData).
//     Dzięki temu cały model da się przetestować zwykłym testem jednostkowym, bez Androida i bez pliku DOCX.
//
// Model jest tylko do odczytu i nie trafia do bazy ani na serwer (raporty są lokalne).

/** Skąd pochodzi zdjęcie – od tego zależy podpis pod nim ("Notatka: …" / "Artefakt …"). */
enum class ReportPhotoKind { NOTE, ARTIFACT }

/** Dane projektu potrzebne w raporcie (bez pól technicznych: version, syncStatus, deletedAt…). */
data class ReportProject(
    val name: String,
    val description: String?,
    val azpNumber: String?,
    val permitNumber: String?,
    val permitIssuedAt: LocalDate?,
    val permitExpiresAt: LocalDate?,
    val reportDeadlineAt: LocalDate?,
    val locationName: String?,
    val latitude: Double?,
    val longitude: Double?,
)

/**
 * Jedno zdjęcie w raporcie. [no] jest numerem w CAŁYM raporcie (zdjęcia notatek, potem zdjęcia artefaktów) –
 * to ten sam numer, który pojawia się w galerii, w inwentarzu zdjęć i w odnośnikach "fot. 3, 4" przy notatkach i artefaktach.
 *
 * [localPath] == null oznacza, że pliku nie ma na tym telefonie (np. dodano go na drugim urządzeniu i jeszcze nie pobrano).
 * Wpis zostaje w inwentarzu, a w galerii generator wstawia informację o braku pliku zamiast obrazka.
 */
data class ReportPhoto(
    val no: Int,
    val kind: ReportPhotoKind,
    /** Do czego należy zdjęcie, np. "Notatka: Wykop 1" albo "Artefakt A-012: Fragment naczynia". */
    val subject: String,
    val fileName: String,
    val localPath: String?,
    val takenAt: Instant,
)

data class ReportNote(
    /** Numer porządkowy w raporcie (1, 2, 3 …) wg kolejności wpisów w terenie. */
    val no: Int,
    val title: String,
    val content: String?,
    val recordedAt: Instant,
    val latitude: Double?,
    val longitude: Double?,
    val altitude: Double?,
    /** Numery zdjęć ([ReportPhoto.no]) należących do tej notatki. */
    val photoNos: List<Int>,
)

data class ReportArtifact(
    /** Lp. w inwentarzu – ciągła numeracja wymagana w Załączniku 9. To NIE jest numer artefaktu wpisany przez użytkownika. */
    val no: Int,
    /** Numer wpisany przez użytkownika (numer inwentarzowy polowy). */
    val number: String,
    val name: String,
    val material: String?,
    /** Wymiary jako wolny tekst – tak jak w aplikacji. */
    val dimensions: String?,
    /** Masa w gramach. */
    val weightGrams: Double?,
    val condition: String?,
    /** Kontekst (warstwa, obiekt) – w inwentarzu pełni rolę "pozycji stratygraficznej". */
    val context: String?,
    /** Głębokość w centymetrach. */
    val depthCm: Double?,
    val latitude: Double?,
    val longitude: Double?,
    val recordedAt: Instant,
    val photoNos: List<Int>,
)

/** Zestawienie: ile zabytków jest z danego surowca (Załącznik 10 pkt g: "liczebność w poszczególnych kategoriach"). */
data class MaterialCount(val name: String, val count: Int)

data class ReportModel(
    val title: String,
    val generatedAt: Instant,
    val authorName: String?,
    val project: ReportProject,
    val fieldworkFrom: Instant?,
    val fieldworkTo: Instant?,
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
        notes: List<Note>,
        notePhotos: List<NotePhoto>,
        artifacts: List<Artifact>,
        artifactPhotos: List<ArtifactPhoto>,
    ): ReportModel {
        val liveNotes = notes
            .filter { it.deletedAt == null && it.projectId == project.id }
            .sortedWith(compareBy<Note>({ it.recordedAt }, { it.createdAt }))
        val liveArtifacts = artifacts
            .filter { it.deletedAt == null && it.projectId == project.id }
            .sortedWith(compareBy<Artifact>({ it.recordedAt }, { it.artifactNumber }))

        val photosByNote = notePhotos
            .filter { it.deletedAt == null }
            .groupBy { it.noteId }
            .mapValues { (_, list) -> list.sortedWith(compareBy<NotePhoto>({ it.sortOrder }, { it.createdAt })) }
        val photosByArtifact = artifactPhotos
            .filter { it.deletedAt == null }
            .groupBy { it.artifactId }
            .mapValues { (_, list) -> list.sortedWith(compareBy<ArtifactPhoto>({ it.sortOrder }, { it.createdAt })) }

        val photos = mutableListOf<ReportPhoto>()
        var nextPhotoNo = 1

        val reportNotes = liveNotes.mapIndexed { index, note ->
            val nos = photosByNote[note.id].orEmpty().map { p ->
                val no = nextPhotoNo++
                photos += ReportPhoto(
                    no = no,
                    kind = ReportPhotoKind.NOTE,
                    subject = "Notatka: ${note.title}",
                    fileName = p.fileName,
                    localPath = p.localPath,
                    takenAt = p.createdAt,
                )
                no
            }
            ReportNote(
                no = index + 1,
                title = note.title,
                content = note.content,
                recordedAt = note.recordedAt,
                latitude = note.latitude,
                longitude = note.longitude,
                altitude = note.altitude,
                photoNos = nos,
            )
        }

        val reportArtifacts = liveArtifacts.mapIndexed { index, artifact ->
            val nos = photosByArtifact[artifact.id].orEmpty().map { p ->
                val no = nextPhotoNo++
                photos += ReportPhoto(
                    no = no,
                    kind = ReportPhotoKind.ARTIFACT,
                    subject = "Artefakt ${artifact.artifactNumber}: ${artifact.name}",
                    fileName = p.fileName,
                    localPath = p.localPath,
                    takenAt = p.createdAt,
                )
                no
            }
            ReportArtifact(
                no = index + 1,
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
                photoNos = nos,
            )
        }

        val materials = liveArtifacts
            .groupBy { it.material?.trim()?.lowercase().orEmpty() }
            .map { (key, items) ->
                MaterialCount(
                    name = if (key.isEmpty()) UNKNOWN_MATERIAL else items.first().material!!.trim(),
                    count = items.size,
                )
            }
            .sortedWith(compareByDescending<MaterialCount> { it.count }.thenBy { it.name == UNKNOWN_MATERIAL })

        val recorded = liveNotes.map { it.recordedAt } + liveArtifacts.map { it.recordedAt }

        return ReportModel(
            title = title,
            generatedAt = generatedAt,
            authorName = author?.fullName?.takeIf { it.isNotBlank() } ?: author?.email,
            project = ReportProject(
                name = project.name,
                description = project.description,
                azpNumber = project.azpNumber,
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
            notes = reportNotes,
            artifacts = reportArtifacts,
            photos = photos,
            materials = materials,
        )
    }
}