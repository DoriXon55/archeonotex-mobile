package com.app.archeonotex.domain.repository.report

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import archeonotex.shared.generated.resources.Res
import com.app.archeonotex.data.AppPreferences
import com.app.archeonotex.data.util.newEntityId
import com.app.archeonotex.data.util.withUserFlow
import com.app.archeonotex.data.util.withUserFlowList
import com.app.archeonotex.db.ArcheoNoteX
import com.app.archeonotex.domain.error.DataError
import com.app.archeonotex.domain.error.EmptyResult
import com.app.archeonotex.domain.error.Result
import com.app.archeonotex.domain.model.Artifact
import com.app.archeonotex.domain.model.ArtifactPhoto
import com.app.archeonotex.domain.model.Note
import com.app.archeonotex.domain.model.NotePhoto
import com.app.archeonotex.domain.model.Project
import com.app.archeonotex.domain.model.Report
import com.app.archeonotex.domain.model.ReportStatus
import com.app.archeonotex.domain.model.Site
import com.app.archeonotex.domain.model.User
import com.app.archeonotex.domain.model.toDomain
import com.app.archeonotex.domain.report.ReportModelBuilder
import com.app.archeonotex.domain.report.ReportRenderer
import com.app.archeonotex.domain.report.toTemplateData
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.datetime.TimeZone
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Clock

const val REPORT_TEMPLATE_PATH = "files/szablon-sprawozdania.docx"

class ReportRepositoryImpl(
    private val db: ArcheoNoteX,
    private val preferences: AppPreferences,
    private val renderer: ReportRenderer,
    private val loadTemplate: suspend () -> ByteArray = { Res.readBytes(REPORT_TEMPLATE_PATH) },
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val clock: Clock = Clock.System,
    private val timeZone: () -> TimeZone = { TimeZone.currentSystemDefault() },
    private val newId: () -> String = { newEntityId() },
    private val prepareProjectPhotos: suspend (projectId: String) -> Unit = {},
) : ReportRepository {

    private val queries = db.reportsQueries

    override fun getReportsForProject(projectId: String): Flow<List<Report>> =
        preferences.withUserFlowList { userId ->
            queries.getReportsForProject(projectId = projectId, userId = userId)
                .asFlow()
                .mapToList(ioDispatcher)
                .map { rows -> rows.map { it.toDomain() } }
        }

    override fun getReportById(id: String): Flow<Report?> =
        preferences.withUserFlow { userId ->
            queries.getReportById(id = id, userId = userId)
                .asFlow()
                .mapToOneOrNull(ioDispatcher)
                .map { it?.toDomain() }
        }


    override suspend fun generateReport(projectId: String): Result<Report, DataError.Local> =
        withContext(ioDispatcher + NonCancellable) {
            val userId = preferences.activeUserId ?: return@withContext Result.Error(DataError.Local.NOT_FOUND)

            try {
                prepareProjectPhotos(projectId)
            } catch (e: Exception) {
                e.printStackTrace()
            }

            val snapshot = try {
                readSnapshot(userId, projectId)
            } catch (e: Exception) {
                e.printStackTrace()
                return@withContext Result.Error(DataError.Local.UNKNOWN)
            } ?: return@withContext Result.Error(DataError.Local.NOT_FOUND)

            val id = newId()
            val title = "Sprawozdanie – ${snapshot.project.name.trim()}"
            val startedAt = clock.now()
            try {
                queries.insertReport(
                    id = id,
                    projectId = projectId,
                    userId = userId,
                    title = title,
                    localPath = null,
                    status = ReportStatus.DRAFT.name,
                    generatedAt = null,
                    createdAt = startedAt,
                    updatedAt = startedAt,
                )
            } catch (e: Exception) {
                e.printStackTrace()
                return@withContext Result.Error(DataError.Local.UNKNOWN)
            }

            try {
                val model = ReportModelBuilder.build(
                    title = title,
                    generatedAt = startedAt,
                    project = snapshot.project,
                    author = snapshot.author,
                    sites = snapshot.sites,
                    notes = snapshot.notes,
                    notePhotos = snapshot.notePhotos,
                    artifacts = snapshot.artifacts,
                    artifactPhotos = snapshot.artifactPhotos,
                )
                val path = renderer.render(
                    reportId = id,
                    fileTitle = title,
                    template = loadTemplate(),
                    data = model.toTemplateData(timeZone()),
                )
                val finishedAt = clock.now()
                queries.updateReport(
                    title = title,
                    localPath = path,
                    status = ReportStatus.GENERATED.name,
                    generatedAt = finishedAt,
                    siteCount = model.sites.size.toLong(),
                    noteCount = model.notes.size.toLong(),
                    artifactCount = model.artifacts.size.toLong(),
                    updatedAt = finishedAt,
                    id = id,
                    userId = userId,
                )
                Result.Success(queries.getReportById(id = id, userId = userId).executeAsOne().toDomain())
            } catch (e: Exception) {
                e.printStackTrace()
                runCatching {
                    queries.updateReport(
                        title = title,
                        localPath = null,
                        status = ReportStatus.FAILED.name,
                        generatedAt = null,
                        siteCount = null,
                        noteCount = null,
                        artifactCount = null,
                        updatedAt = clock.now(),
                        id = id,
                        userId = userId,
                    )
                }
                Result.Error(if (e.isDiskFull()) DataError.Local.DISK_FULL else DataError.Local.UNKNOWN)
            }
        }

    override suspend fun deleteReport(id: String): EmptyResult<DataError.Local> =
        withContext(ioDispatcher) {
            val userId = preferences.activeUserId ?: return@withContext Result.Error(DataError.Local.NOT_FOUND)
            try {
                val row = queries.getReportById(id = id, userId = userId).executeAsOneOrNull()
                    ?: return@withContext Result.Error(DataError.Local.NOT_FOUND)
                queries.deleteReport(id = id, userId = userId)
                row.local_path?.let { renderer.deleteFile(it) }
                Result.Success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                e.printStackTrace()
                Result.Error(DataError.Local.UNKNOWN)
            }
        }

    override suspend fun deleteReportsForProject(projectId: String): EmptyResult<DataError.Local> =
        withContext(ioDispatcher) {
            val userId = preferences.activeUserId ?: return@withContext Result.Error(DataError.Local.NOT_FOUND)
            try {
                val rows = queries.getReportsForProject(projectId = projectId, userId = userId).executeAsList()
                for (row in rows) {
                    queries.deleteReport(id = row.id, userId = userId)
                    row.local_path?.let { renderer.deleteFile(it) }
                }
                Result.Success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                e.printStackTrace()
                Result.Error(DataError.Local.UNKNOWN)
            }
        }

    private class Snapshot(
        val project: Project,
        val author: User?,
        val sites: List<Site>,
        val notes: List<Note>,
        val notePhotos: List<NotePhoto>,
        val artifacts: List<Artifact>,
        val artifactPhotos: List<ArtifactPhoto>,
    )

    private fun readSnapshot(userId: String, projectId: String): Snapshot? =
        db.transactionWithResult {
            val project = db.projectQueries.getProjectById(userId = userId, id = projectId).executeAsOneOrNull()?.toDomain()
            if (project == null) {
                null
            } else {
                val author = db.usersQueries.getUserById(id = userId).executeAsOneOrNull()?.toDomain()
                val sites = db.sitesQueries.getSitesForProject(projectId = projectId, userId = userId).executeAsList()
                val noteRows = db.notesQueries.getNotesForProject(projectId = projectId, userId = userId).executeAsList()
                val artifactRows = db.artifactsQueries.getArtifactsForProject(projectId = projectId, userId = userId).executeAsList()
                Snapshot(
                    project = project,
                    author = author,
                    sites = sites.map { it.toDomain() },
                    notes = noteRows.map { it.toDomain() },
                    notePhotos = noteRows.flatMap { note ->
                        db.note_photosQueries.getPhotosForNote(noteId = note.id, userId = userId).executeAsList().map { it.toDomain() }
                    },
                    artifacts = artifactRows.map { it.toDomain() },
                    artifactPhotos = artifactRows.flatMap { artifact ->
                        db.artifact_photosQueries.getPhotosForArtifact(artifactId = artifact.id, userId = userId).executeAsList().map { it.toDomain() }
                    },
                )
            }
        }
}

private fun Throwable.isDiskFull(): Boolean =
    generateSequence(this) { it.cause }.take(8).any { e ->
        val message = e.message.orEmpty()
        message.contains("ENOSPC") || message.contains("No space left", ignoreCase = true)
    }