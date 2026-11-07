package com.app.archeonotex.db

import com.app.archeonotex.data.AppPreferences
import com.app.archeonotex.data.sync.OutboxRecorder
import com.app.archeonotex.data.sync.SyncEntityType
import com.app.archeonotex.data.sync.SyncOperation
import kotlinx.datetime.LocalDate
import kotlin.time.Clock
import kotlin.uuid.Uuid


private const val SEED_DEMO_DATA = true


fun seedDatabaseIfNeeded(database: ArcheoNoteX, preferences: AppPreferences) {
    val users = database.usersQueries

    val active = preferences.activeUserId?.let { users.getUserById(id = it).executeAsOneOrNull() }
    if (active != null) return

    val anyUser = users.getFirstUser().executeAsOneOrNull()
    if (anyUser != null) {
        preferences.activeUserId = anyUser.id
        return
    }

    val userId = Uuid.random().toString()
    val now = Clock.System.now()
    database.transaction {
        users.insertUser(
            id = userId,
            email = null,
            fullName = null,
            provider = "GHOST",
            providerId = null,
            subscription = "FREE",
            createdAt = now,
            updatedAt = now,
        )
        if (SEED_DEMO_DATA) seedDemoData(database, userId, now)
    }
    preferences.activeUserId = userId
}

private fun seedDemoData(database: ArcheoNoteX, userId: String, now: kotlin.time.Instant) {
    val outbox = OutboxRecorder(database.sync_outboxQueries)
    val projectId = Uuid.random().toString()
    val reminderId = Uuid.random().toString()
    val siteId = Uuid.random().toString()

    database.projectQueries.insertProject(
        id = projectId,
        userId = userId,
        name = "Wykopaliska Biskupin - Sektor 3",
        description = "Zmockowany projekt do testów interfejsu",
        permitNumber = "PERMIT-456",
        permitIssuedAt = null,
        permitExpiresAt = null,
        reportDeadlineAt = null,
        latitude = 52.787,
        longitude = 17.738,
        locationName = "Biskupin",
        now = now,
    )
    outbox.record(SyncEntityType.PROJECT, projectId, SyncOperation.CREATE)

    database.sitesQueries.insertSite(
        id = siteId,
        projectId = projectId,
        userId = userId,
        locality = "Biskupin",
        name = null,
        localityNumber = "4",
        azpArea = "45-35",
        azpNumber = "12",
        description = "Osada obronna kultury łużyckiej",
        latitude = 52.787,
        longitude = 17.738,
        now = now,
    )
    outbox.record(SyncEntityType.SITE, siteId, SyncOperation.CREATE)

    database.remindersQueries.insertReminder(
        id = reminderId,
        projectId = projectId,
        userId = userId,
        title = "Zrób synchronizację offline",
        description = "Wymagane wysłanie zdjęć z wczoraj",
        type = "CUSTOM",
        remindAt = LocalDate(2026, 9, 30),
        daysBefore = 1,
        now = now,
    )
    outbox.record(SyncEntityType.REMINDER, reminderId, SyncOperation.CREATE)
}