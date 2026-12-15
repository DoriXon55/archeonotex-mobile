@file:OptIn(ExperimentalTime::class)

package com.app.archeonotex.data.report

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Build
import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import app.cash.sqldelight.ColumnAdapter
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.app.archeonotex.data.AppPreferences
import com.app.archeonotex.db.ArcheoNoteX
import com.app.archeonotex.db.ArtifactPhotosEntity
import com.app.archeonotex.db.ArtifactsEntity
import com.app.archeonotex.db.NotePhotosEntity
import com.app.archeonotex.db.NotesEntity
import com.app.archeonotex.db.ProjectEntity
import com.app.archeonotex.db.RemindersEntity
import com.app.archeonotex.db.ReportsEntity
import com.app.archeonotex.db.SiteEntity
import com.app.archeonotex.db.Sync_conflicts
import com.app.archeonotex.db.Sync_outbox
import com.app.archeonotex.db.UserEntity
import com.app.archeonotex.domain.error.Result
import com.app.archeonotex.domain.model.dtos.artifact.NewArtifact
import com.app.archeonotex.domain.model.dtos.note.NewNote
import com.app.archeonotex.domain.photo.StoredPhoto
import com.app.archeonotex.domain.repository.artifact.ArtifactRepositoryImpl
import com.app.archeonotex.domain.repository.note.NoteRepositoryImpl
import com.app.archeonotex.domain.repository.report.ReportRepositoryImpl
import com.russhwolf.settings.MapSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.ByteArrayOutputStream
import java.io.File
import kotlin.random.Random
import kotlin.time.Duration.Companion.minutes
import kotlin.time.ExperimentalTime
import kotlin.time.Instant
import kotlin.uuid.Uuid

@RunWith(AndroidJUnit4::class)
class ReportGenerationPerformanceTest {

    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private val photoDir = File(context.cacheDir, "report-performance")
    private val renderer = AndroidReportRenderer(context)
    private val preferences = AppPreferences(MapSettings())

    private lateinit var driver: AndroidSqliteDriver
    private lateinit var db: ArcheoNoteX

    private class Run(val timeMs: Long, val docxBytes: Long)

    @Before
    fun setUp() {
        photoDir.deleteRecursively()
        photoDir.mkdirs()
        driver = AndroidSqliteDriver(ArcheoNoteX.Schema, context, null)
        db = createDatabase(driver)
        preferences.activeUserId = USER_ID
        runBlocking { seedProject() }
    }

    @After
    fun tearDown() {
        driver.close()
        photoDir.deleteRecursively()
    }

    @Test
    fun reportForReferenceProjectIsGeneratedWithinLimit() = runBlocking<Unit> {
        val repository = ReportRepositoryImpl(
            db = db,
            preferences = preferences,
            renderer = renderer,
            ioDispatcher = Dispatchers.IO,
        )

        generateOnce(repository)
        val runs = (1..MEASURED_RUNS).map { generateOnce(repository) }

        val timesMs = runs.map { it.timeMs }
        val medianMs = timesMs.sorted()[timesMs.size / 2]
        val docxSizeKb = runs.last().docxBytes / 1024

        val summary = buildString {
            appendLine("Urządzenie: ${Build.MANUFACTURER} ${Build.MODEL}, Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
            appendLine("Dane: $SITES stanowisk, $NOTES notatek, $ARTIFACTS zabytków, ${NOTES + ARTIFACTS} zdjęć ${PHOTO_WIDTH}x$PHOTO_HEIGHT px")
            appendLine("Czasy [ms]: ${timesMs.joinToString()}")
            appendLine("Mediana [ms]: $medianMs")
            append("Rozmiar pliku DOCX [KB]: $docxSizeKb")
        }
        Log.i(TAG, summary)
        println(summary)

        assertTrue("Mediana $medianMs ms przekracza limit $LIMIT_MS ms", medianMs <= LIMIT_MS)
    }

    private suspend fun generateOnce(repository: ReportRepositoryImpl): Run {
        val start = System.nanoTime()
        val result = repository.generateReport(PROJECT_ID)
        val elapsedMs = (System.nanoTime() - start) / 1_000_000
        val report = when (result) {
            is Result.Success -> result.data
            is Result.Error -> throw AssertionError("Generowanie sprawozdania nie powiodło się: ${result.error}")
        }
        val path = checkNotNull(report.localPath) { "Sprawozdanie nie ma pliku" }
        val size = File(path).length()
        renderer.deleteFile(path)
        return Run(timeMs = elapsedMs, docxBytes = size)
    }

    private suspend fun seedProject() {
        db.usersQueries.insertUser(
            id = USER_ID,
            email = "anna@example.com",
            fullName = "Anna Nowak",
            provider = "GOOGLE",
            providerId = "google-sub-1",
            subscription = "FREE",
            createdAt = T0,
            updatedAt = T0,
        )
        db.projectQueries.insertProject(
            id = PROJECT_ID,
            userId = USER_ID,
            name = "Projekt referencyjny",
            description = "Zbiór danych do pomiaru czasu generowania sprawozdania",
            permitNumber = "WKZ.5161.123.2026",
            permitIssuedAt = LocalDate(2026, 5, 4),
            permitExpiresAt = LocalDate(2026, 12, 31),
            reportDeadlineAt = LocalDate(2027, 1, 31),
            latitude = 50.0647,
            longitude = 19.9450,
            locationName = "Kraków",
            now = T0,
        )
        val siteIds = (1..SITES).map { number ->
            Uuid.random().toString().also { id ->
                db.sitesQueries.insertSite(
                    id = id,
                    projectId = PROJECT_ID,
                    userId = USER_ID,
                    locality = "Kraków",
                    name = "Stanowisko $number",
                    localityNumber = number.toString(),
                    azpArea = "102-56",
                    azpNumber = number.toString(),
                    description = null,
                    latitude = null,
                    longitude = null,
                    now = T0,
                )
            }
        }

        val photoBytes = samplePhoto()
        val notes = NoteRepositoryImpl(db = db, preferences = preferences, ioDispatcher = Dispatchers.IO)
        val artifacts = ArtifactRepositoryImpl(db = db, preferences = preferences, ioDispatcher = Dispatchers.IO)

        repeat(NOTES) { i ->
            val result = notes.createNote(
                NewNote(
                    siteId = siteIds[i % SITES],
                    title = "Notatka ${i + 1}",
                    content = NOTE_CONTENT,
                    location = null,
                    recordedAt = T0 + i.minutes,
                ),
                photos = listOf(storePhoto(photoBytes)),
            )
            check(result is Result.Success) { "Nie udało się zapisać notatki: $result" }
        }

        repeat(ARTIFACTS) { i ->
            val siteIndex = i % SITES
            val result = artifacts.createArtifact(
                NewArtifact(
                    siteId = siteIds[siteIndex],
                    artifactNumber = "${siteIndex + 1}/${i / SITES + 1}",
                    name = "Fragment naczynia",
                    material = MATERIALS[i % MATERIALS.size],
                    dimensions = "6 × 5 cm",
                    weight = 42.0,
                    depth = 0.45,
                    conditionState = "dobry",
                    context = "warstwa II",
                    location = null,
                    recordedAt = T0 + i.minutes,
                ),
                photos = listOf(storePhoto(photoBytes)),
            )
            check(result is Result.Success) { "Nie udało się zapisać zabytku: $result" }
        }
    }

    private fun storePhoto(bytes: ByteArray): StoredPhoto {
        val id = Uuid.random().toString()
        val file = File(photoDir, "$id.jpg")
        file.writeBytes(bytes)
        return StoredPhoto(
            id = id,
            localPath = file.absolutePath,
            fileName = "ArcheoNoteX_$id.jpg",
            fileSize = file.length(),
            mimeType = "image/jpeg",
        )
    }

    private fun samplePhoto(): ByteArray {
        val bitmap = Bitmap.createBitmap(PHOTO_WIDTH, PHOTO_HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint()
        val random = Random(SEED)
        for (y in 0 until PHOTO_HEIGHT step BLOCK) {
            for (x in 0 until PHOTO_WIDTH step BLOCK) {
                paint.color = Color.rgb(random.nextInt(90, 200), random.nextInt(70, 170), random.nextInt(40, 130))
                canvas.drawRect(x.toFloat(), y.toFloat(), (x + BLOCK).toFloat(), (y + BLOCK).toFloat(), paint)
            }
        }
        val out = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)
        bitmap.recycle()
        return out.toByteArray()
    }

    private fun createDatabase(driver: AndroidSqliteDriver): ArcheoNoteX = ArcheoNoteX(
        driver,
        sync_conflictsAdapter = Sync_conflicts.Adapter(
            created_atAdapter = instantAdapter,
            resolved_atAdapter = instantAdapter,
        ),
        sync_outboxAdapter = Sync_outbox.Adapter(
            created_atAdapter = instantAdapter,
            updated_atAdapter = instantAdapter,
        ),
        ProjectEntityAdapter = ProjectEntity.Adapter(
            permit_issued_atAdapter = localDateAdapter,
            permit_expires_atAdapter = localDateAdapter,
            report_deadline_atAdapter = localDateAdapter,
            deleted_atAdapter = instantAdapter,
            created_atAdapter = instantAdapter,
            updated_atAdapter = instantAdapter,
        ),
        UserEntityAdapter = UserEntity.Adapter(
            created_atAdapter = instantAdapter,
            updated_atAdapter = instantAdapter,
        ),
        RemindersEntityAdapter = RemindersEntity.Adapter(
            remind_atAdapter = localDateAdapter,
            deleted_atAdapter = instantAdapter,
            created_atAdapter = instantAdapter,
            updated_atAdapter = instantAdapter,
        ),
        ArtifactPhotosEntityAdapter = ArtifactPhotosEntity.Adapter(
            deleted_atAdapter = instantAdapter,
            drive_trashed_atAdapter = instantAdapter,
            created_atAdapter = instantAdapter,
            updated_atAdapter = instantAdapter,
        ),
        ArtifactsEntityAdapter = ArtifactsEntity.Adapter(
            recorded_atAdapter = instantAdapter,
            created_atAdapter = instantAdapter,
            updated_atAdapter = instantAdapter,
            deleted_atAdapter = instantAdapter,
        ),
        NotePhotosEntityAdapter = NotePhotosEntity.Adapter(
            deleted_atAdapter = instantAdapter,
            drive_trashed_atAdapter = instantAdapter,
            created_atAdapter = instantAdapter,
            updated_atAdapter = instantAdapter,
        ),
        SiteEntityAdapter = SiteEntity.Adapter(
            deleted_atAdapter = instantAdapter,
            created_atAdapter = instantAdapter,
            updated_atAdapter = instantAdapter,
        ),
        NotesEntityAdapter = NotesEntity.Adapter(
            recorded_atAdapter = instantAdapter,
            deleted_atAdapter = instantAdapter,
            created_atAdapter = instantAdapter,
            updated_atAdapter = instantAdapter,
        ),
        ReportsEntityAdapter = ReportsEntity.Adapter(
            generated_atAdapter = instantAdapter,
            created_atAdapter = instantAdapter,
            updated_atAdapter = instantAdapter,
        ),
    )

    private companion object {
        const val TAG = "ReportPerformance"

        const val SITES = 5
        const val NOTES = 50
        const val ARTIFACTS = 50
        const val PHOTO_WIDTH = 2048
        const val PHOTO_HEIGHT = 1536
        const val MEASURED_RUNS = 5
        const val LIMIT_MS = 10_000L

        const val BLOCK = 16
        const val JPEG_QUALITY = 82
        const val SEED = 42

        const val USER_ID = "0b7e3c1a-5d2f-4c6e-9a8b-1f2e3d4c5b6a"
        const val PROJECT_ID = "11111111-1111-4111-8111-111111111111"
        val T0: Instant = Instant.parse("2026-11-01T10:00:00Z")

        val MATERIALS = listOf("ceramika", "krzemień", "kość", "metal", "szkło")
        const val NOTE_CONTENT = "Warstwa brunatna, piaszczysta, z drobnymi węglikami drzewnymi. " +
                "W stropie ułamki naczyń i przepalone kości. Granica z warstwą niższą wyraźna, przebiega poziomo."

        val instantAdapter = object : ColumnAdapter<Instant, Long> {
            override fun decode(databaseValue: Long): Instant = Instant.fromEpochMilliseconds(databaseValue)
            override fun encode(value: Instant): Long = value.toEpochMilliseconds()
        }

        val localDateAdapter = object : ColumnAdapter<LocalDate, String> {
            override fun decode(databaseValue: String): LocalDate = LocalDate.parse(databaseValue)
            override fun encode(value: LocalDate): String = value.toString()
        }
    }
}
