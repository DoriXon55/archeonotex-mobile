package com.app.archeonotex.db

import app.cash.sqldelight.ColumnAdapter
import com.app.archeonotex.data.AppPreferences
import kotlinx.datetime.LocalDate
import kotlin.time.Instant

val booleanAdapter = object : ColumnAdapter<Boolean, Long> {
    override fun decode(databaseValue: Long): Boolean = databaseValue == 1L
    override fun encode(value: Boolean): Long = if (value) 1L else 0L
}

val instantAdapter = object : ColumnAdapter<Instant, Long> {
    override fun decode(databaseValue: Long): Instant = Instant.fromEpochMilliseconds(databaseValue)
    override fun encode(value: Instant): Long = value.toEpochMilliseconds()
}

val localDateAdapter = object : ColumnAdapter<LocalDate, String> {
    override fun decode(databaseValue: String): LocalDate = LocalDate.parse(databaseValue)
    override fun encode(value: LocalDate): String = value.toString()
}


internal class Database(databaseDriverFactory: DatabaseDriverFactory,
                        preferences: AppPreferences) {
    val database = ArcheoNoteX(
        databaseDriverFactory.createDriver(),
        sync_conflictsAdapter = Sync_conflicts.Adapter(
            created_atAdapter = instantAdapter,
            resolved_atAdapter = instantAdapter
        ),
        sync_outboxAdapter = Sync_outbox.Adapter(
            next_retry_atAdapter = instantAdapter,
            created_atAdapter = instantAdapter,
            updated_atAdapter = instantAdapter
        ),
        ProjectEntityAdapter = ProjectEntity.Adapter(
            permit_issued_atAdapter = localDateAdapter,
            permit_expires_atAdapter = localDateAdapter,
            report_deadline_atAdapter = localDateAdapter,
            deleted_atAdapter = instantAdapter,
            created_atAdapter = instantAdapter,
            updated_atAdapter = instantAdapter
        ),
        UserEntityAdapter = UserEntity.Adapter(
            created_atAdapter = instantAdapter,
            updated_atAdapter = instantAdapter
        ),
        RemindersEntityAdapter = RemindersEntity.Adapter(
            remind_atAdapter = localDateAdapter,
            deleted_atAdapter = instantAdapter,
            created_atAdapter = instantAdapter,
            updated_atAdapter = instantAdapter
        ),
        ArtifactPhotosEntityAdapter = ArtifactPhotosEntity.Adapter(
            deleted_atAdapter = instantAdapter,
            created_atAdapter = instantAdapter,
            updated_atAdapter = instantAdapter,
            drive_trashed_atAdapter = instantAdapter
        ),
        ArtifactsEntityAdapter = ArtifactsEntity.Adapter(
            recorded_atAdapter = instantAdapter,
            created_atAdapter = instantAdapter,
            updated_atAdapter = instantAdapter,
            deleted_atAdapter = instantAdapter
        ),
        NotePhotosEntityAdapter = NotePhotosEntity.Adapter(
            deleted_atAdapter = instantAdapter,
            created_atAdapter = instantAdapter,
            updated_atAdapter = instantAdapter,
            drive_trashed_atAdapter = instantAdapter
        ),
        SiteEntityAdapter = SiteEntity.Adapter(
            deleted_atAdapter = instantAdapter,
            created_atAdapter = instantAdapter,
            updated_atAdapter = instantAdapter
        ),
        NotesEntityAdapter = NotesEntity.Adapter(
            recorded_atAdapter = instantAdapter,
            deleted_atAdapter = instantAdapter,
            created_atAdapter = instantAdapter,
            updated_atAdapter = instantAdapter
        ),
        ReportsEntityAdapter = ReportsEntity.Adapter(
            generated_atAdapter = instantAdapter,
            created_atAdapter = instantAdapter,
            updated_atAdapter = instantAdapter
        )
    )
    init {
        seedDatabaseIfNeeded(database, preferences)
    }

}