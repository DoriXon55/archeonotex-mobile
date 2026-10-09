package com.app.archeonotex.db

import com.app.archeonotex.data.AppPreferences
import kotlinx.datetime.LocalDate
import kotlin.time.Clock
import kotlin.uuid.Uuid

fun seedDatabaseIfNeeded(database: ArcheoNoteX, preferences: AppPreferences) {
    val userQueries = database.usersQueries
    val projectQueries = database.projectQueries
    val reminderQueries = database.remindersQueries

     val hasUsers = userQueries.GetCount().executeAsOne()

    if (hasUsers == 0L) {
        val fakeUserId = Uuid.random().toString()
        val fakeProjectId = Uuid.random().toString()
        val now = Clock.System.now()
        val fakeDate = LocalDate(2026, 9, 30)

        preferences.activeUserId = fakeUserId


        userQueries.insertUser(
            id = fakeUserId,
            email = null,
            full_name = null,
            provider = "GHOST",
            provider_id = null,
            subscription = "FREE",
            created_at = now,
            updated_at = now
        )

        projectQueries.createProject(
            id = fakeProjectId,
            user_id = fakeUserId,
            name = "Wykopaliska Biskupin - Sektor 3",
            description = "Zmockowany projekt do testów interfejsu",
            azp_number = "AZP-123",
            permit_number = "PERMIT-456",
            permit_issued_at = null,
            permit_expires_at = null,
            report_deadline_at = null,
            latitude = 52.787,
            longitude = 17.738,
            created_at = now,
            location_name = "Biskipin",
            updated_at = now,
            version = 1
        )

        reminderQueries.insertReminder(
            id = Uuid.random().toString(),
            project_id = fakeProjectId,
            user_id = fakeUserId,
            title = "Zrób synchronizację offline",
            description = "Wymagane wysłanie zdjęć z wczoraj",
            type = "CUSTOM",
            remind_at = fakeDate,
            days_before = 1,
            created_at = now,
            updated_at = now,
            version = 1
        )
    } else if(preferences.activeUserId == null)
    {
        preferences.activeUserId = userQueries.getActiveUser().executeAsOneOrNull()?.id
    }
}