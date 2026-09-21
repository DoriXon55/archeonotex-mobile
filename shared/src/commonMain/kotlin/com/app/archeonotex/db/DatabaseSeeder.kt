package com.app.archeonotex.db

import kotlinx.datetime.LocalDate
import kotlin.time.Clock
import kotlin.uuid.Uuid

fun seedDatabaseIfNeeded(database: ArcheoNoteX) {
    val userQueries = database.usersQueries
    val projectQueries = database.projectQueries
    val reminderQueries = database.remindersQueries

     val hasUsers = userQueries.GetCount().executeAsList().isNotEmpty()

    if (!hasUsers) {
        val fakeUserId = Uuid.random().toString()
        val fakeProjectId = Uuid.random().toString()
        val now = Clock.System.now()
        val fakeDate = LocalDate(2026, 9, 21)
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

        projectQueries.insertProject(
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
            is_archived = false,
            sync_status = "PENDING",
            deleted_at = null,
            created_at = now,
            updated_at = now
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
            is_dismissed = false,
            sync_status = "PENDING",
            deleted_at = null,
            created_at = now,
            updated_at = now
        )
    }
}