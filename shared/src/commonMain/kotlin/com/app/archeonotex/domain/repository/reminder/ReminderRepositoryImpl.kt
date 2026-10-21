package com.app.archeonotex.domain.repository.reminder

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.app.archeonotex.data.AppPreferences
import com.app.archeonotex.data.sync.OutboxRecorder
import com.app.archeonotex.data.sync.SyncEntityType
import com.app.archeonotex.data.sync.SyncOperation
import com.app.archeonotex.data.util.newEntityId
import com.app.archeonotex.data.util.notFound
import com.app.archeonotex.data.util.withUserFlow
import com.app.archeonotex.data.util.withUserFlowList
import com.app.archeonotex.data.util.writeAsUser
import com.app.archeonotex.db.ArcheoNoteX
import com.app.archeonotex.domain.error.DataError
import com.app.archeonotex.domain.error.EmptyResult
import com.app.archeonotex.domain.model.dtos.reminder.NewReminder
import com.app.archeonotex.domain.model.Reminder
import com.app.archeonotex.domain.model.toDomain
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import kotlin.time.Clock

class ReminderRepositoryImpl(
    private val db: ArcheoNoteX,
    private val preferences: AppPreferences,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val outbox: OutboxRecorder = OutboxRecorder(db.sync_outboxQueries),
    private val clock: Clock = Clock.System
) : ReminderRepository{
    private val queries = db.remindersQueries

    override fun getActiveReminders(): Flow<List<Reminder>> =
        preferences.withUserFlowList { userId ->
            queries
                .getActiveReminders(
                    userId = userId,
                    today = clock.todayIn(TimeZone.currentSystemDefault()),
                )
                .asFlow()
                .mapToList(ioDispatcher)
                .map { entities -> entities.map { it.toDomain() } }
        }

    override fun getRemindersForProject(projectId: String): Flow<List<Reminder>> =
        preferences.withUserFlowList { userId ->
            queries
                .getRemindersForProject(projectId = projectId, userId = userId)
                .asFlow()
                .mapToList(ioDispatcher)
                .map { entities -> entities.map { it.toDomain() } }
        }

    override fun getActiveRemindersForProject(projectId: String): Flow<List<Reminder>> =
        preferences.withUserFlowList { userId ->
            queries
                .getActiveRemindersForProject(projectId = projectId, userId = userId)
                .asFlow()
                .mapToList(ioDispatcher)
                .map { entities -> entities.map { it.toDomain() } }
        }

    override fun getReminderById(id: String): Flow<Reminder?> =
        preferences.withUserFlow { userId ->
            queries
                .getReminderById(id = id, userId = userId)
                .asFlow()
                .mapToOneOrNull(ioDispatcher)
                .map { entity -> entity?.toDomain() }
        }


    override suspend fun createReminder(newReminder: NewReminder): EmptyResult<DataError.Local> =
        db.writeAsUser(preferences, ioDispatcher) { userId ->
            val id = newEntityId()
            queries.insertReminder(
                id = id,
                projectId = newReminder.projectId,
                userId = userId,
                title = newReminder.title,
                description = newReminder.description,
                type = newReminder.type.name,
                remindAt = newReminder.remindAt,
                daysBefore = newReminder.daysBefore?.toLong(),
                now = clock.now(),
            )
            outbox.record(SyncEntityType.REMINDER, id, SyncOperation.CREATE)
        }

    override suspend fun updateReminder(reminder: Reminder): EmptyResult<DataError.Local> =
        db.writeAsUser(preferences, ioDispatcher) { userId ->
            val id = reminder.id.toString()
            queries.getReminderById(id = id, userId = userId).executeAsOneOrNull() ?: notFound()
            queries.updateReminder(
                id = id,
                userId = userId,
                title = reminder.title,
                description = reminder.description,
                type = reminder.type.name,
                remindAt = reminder.remindAt,
                daysBefore = reminder.daysBefore?.toLong(),
                updatedAt = clock.now(),
            )
            outbox.record(SyncEntityType.REMINDER, id, SyncOperation.UPDATE)
        }

    override suspend fun dismissReminder(id: String): EmptyResult<DataError.Local> =
        db.writeAsUser(preferences, ioDispatcher) { userId ->
            queries.getReminderById(id = id, userId = userId).executeAsOneOrNull() ?: notFound()
            queries.updateReminderStatus(
                id = id,
                userId = userId,
                isDismissed = true,
                updatedAt = clock.now(),
            )
            outbox.record(SyncEntityType.REMINDER, id, SyncOperation.UPDATE)
        }

    override suspend fun deleteReminder(id: String): EmptyResult<DataError.Local> =
        db.writeAsUser(preferences, ioDispatcher) { userId ->
            queries.getReminderById(id = id, userId = userId).executeAsOneOrNull() ?: notFound()
            val now = clock.now()
            queries.softDeleteReminder(deletedAt = now, updatedAt = now, id = id, userId = userId)
            outbox.record(SyncEntityType.REMINDER, id, SyncOperation.DELETE)
        }



}