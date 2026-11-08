
package com.app.archeonotex.testutil

import app.cash.sqldelight.ColumnAdapter
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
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
import com.app.archeonotex.domain.photo.StoredPhoto
import com.russhwolf.settings.MapSettings
import kotlinx.datetime.LocalDate
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.util.Properties
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.Instant



const val USER_ID = "0b7e3c1a-5d2f-4c6e-9a8b-1f2e3d4c5b6a"
const val PROJECT_ID = "11111111-1111-4111-8111-111111111111"
const val SITE_ID = "55555555-5555-4555-8555-555555555555"
const val SITE2_ID = "66666666-6666-4666-8666-666666666666"
val T0: Instant = Instant.parse("2026-11-01T10:00:00Z")

private val instantAdapter = object : ColumnAdapter<Instant, Long> {
    override fun decode(databaseValue: Long): Instant = Instant.fromEpochMilliseconds(databaseValue)
    override fun encode(value: Instant): Long = value.toEpochMilliseconds()
}

private val localDateAdapter = object : ColumnAdapter<LocalDate, String> {
    override fun decode(databaseValue: String): LocalDate = LocalDate.parse(databaseValue)
    override fun encode(value: LocalDate): String = value.toString()
}

class FixedClock(var now: Instant = T0) : Clock {
    override fun now(): Instant = now
}

class TestEnv {
    val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY, Properties().apply { put("foreign_keys", "true") })
    val clock = FixedClock()
    val preferences = AppPreferences(MapSettings())
    val db: ArcheoNoteX

    init {
        ArcheoNoteX.Schema.create(driver)
        db = ArcheoNoteX(
            driver,
            sync_conflictsAdapter = Sync_conflicts.Adapter(
                created_atAdapter = instantAdapter,
                resolved_atAdapter = instantAdapter,
            ),
            sync_outboxAdapter = Sync_outbox.Adapter(
                next_retry_atAdapter = instantAdapter,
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
        preferences.activeUserId = USER_ID

        db.projectQueries.insertProject(
            id = PROJECT_ID,
            userId = USER_ID,
            name = "Kraków, ul. Długa 5",
            description = "Badania ratownicze przy budowie kanalizacji",
            permitNumber = "WKZ.5161.123.2026",
            permitIssuedAt = LocalDate(2026, 5, 4),
            permitExpiresAt = LocalDate(2026, 12, 31),
            reportDeadlineAt = LocalDate(2027, 1, 31),
            latitude = 50.0647,
            longitude = 19.9450,
            locationName = "Kraków",
            now = T0,
        )
        addSite(SITE_ID, locality = "Kraków", localityNumber = "45", azpArea = "102-56", azpNumber = "45")
    }

    fun addSite(id: String, locality: String, localityNumber: String?, azpArea: String?, azpNumber: String?, name: String? = null) {
        db.sitesQueries.insertSite(
            id = id,
            projectId = PROJECT_ID,
            userId = USER_ID,
            locality = locality,
            name = name,
            localityNumber = localityNumber,
            azpArea = azpArea,
            azpNumber = azpNumber,
            description = null,
            latitude = null,
            longitude = null,
            now = T0,
        )
    }

    fun outboxRows(): List<Sync_outbox> = db.sync_outboxQueries.selectAll().executeAsList()

    fun note(id: String): NotesEntity = db.notesQueries.getNoteForSync(id = id, userId = USER_ID).executeAsOne()

    fun close() = driver.close()
}

fun storedPhoto(id: String) = StoredPhoto(
    id = id,
    localPath = "/data/photos/$USER_ID/$id.jpg",
    fileName = "ArcheoNoteX_$id.jpg",
    fileSize = 1024,
    mimeType = "image/jpeg",
)

fun notePayload(title: String, deletedAt: Instant? = null): JsonObject = buildJsonObject {
    put("siteId", SITE_ID)
    put("title", title)
    put("content", "Treść z serwera")
    put("latitude", 50.06)
    put("longitude", 19.94)
    put("altitude", 220.0)
    put("recordedAt", T0.toString())
    put("deletedAt", deletedAt?.toString())
    put("createdAt", T0.toString())
    put("updatedAt", T0.toString())
}