package com.app.archeonotex.domain.repository.reminder

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.app.archeonotex.data.AppPreferences
import com.app.archeonotex.data.util.withUser
import com.app.archeonotex.data.util.withUserFlow
import com.app.archeonotex.data.util.withUserFlowList
import com.app.archeonotex.db.ArcheoNoteX
import com.app.archeonotex.domain.error.DataError
import com.app.archeonotex.domain.error.EmptyResult
import com.app.archeonotex.domain.error.Result
import com.app.archeonotex.domain.model.Reminder
import com.app.archeonotex.domain.model.toDomain
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import kotlin.time.Clock

class ReminderRepositoryImpl(
    db: ArcheoNoteX,
    private val preferences: AppPreferences,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ReminderRepository{
    private val queries = db.remindersQueries

    override fun getActiveReminders(): Flow<List<Reminder>> = preferences.withUserFlowList {
            userId ->
        queries.getActiveReminders(
            userId,
            today = Clock.System.todayIn(TimeZone.currentSystemDefault())
        )
            .asFlow()
            .mapToList(ioDispatcher)
            .map { entities -> entities.map { it.toDomain() } }
    }


    override fun getRemindersForProject(projectId: String): Flow<List<Reminder>> =
        preferences.withUserFlowList { userId ->
            queries.getRemindersForProject(projectId, userId)
                .asFlow()
                .mapToList(ioDispatcher)
                .map { entities -> entities.map { it.toDomain() } }
        }

    override fun getActiveRemindersForProject(projectId: String): Flow<List<Reminder>> =
        preferences.withUserFlowList { userId ->
            queries.getActiveRemindersForProject(projectId, userId)
                .asFlow()
                .mapToList(ioDispatcher)
                .map { entities -> entities.map { it.toDomain() } }
        }


    override fun getReminderById(id: String): Flow<Reminder?> =
        preferences.withUserFlow { userId ->
            queries.getReminderById(id, userId)
                .asFlow()
                .mapToOneOrNull(ioDispatcher)
                .map { entity -> entity?.toDomain() }
        }


    override suspend fun updateReminder(reminder: Reminder): EmptyResult<DataError.Local> =
        withContext(ioDispatcher) {
            preferences.withUser { userId ->
                try {
                    queries.updateReminder(
                        title = reminder.title,
                        description = reminder.description,
                        type = reminder.type.name,
                        remind_at = reminder.remindAt,
                        days_before = reminder.daysBefore?.toLong(),
                        updated_at = reminder.updatedAt,
                        id = reminder.id.toString(),
                        user_id = userId,
                        version = reminder.version
                    )
                    Result.Success(Unit)
                } catch (_: Exception) {
                    Result.Error(DataError.Local.UNKNOWN)
                }
            }
        }

// TODO: CHECK USER ID
    override suspend fun insertReminder(reminder: Reminder): EmptyResult<DataError.Local> =
        withContext(ioDispatcher) {
            preferences.withUser { userId ->
                try {
                    queries.insertReminder(
                        id = reminder.id.toString(),
                        project_id = reminder.projectId.toString(),
                        user_id = reminder.userId.toString(),
                        title = reminder.title,
                        description = reminder.description,
                        type = reminder.type.name,
                        remind_at = reminder.remindAt,
                        days_before = reminder.daysBefore?.toLong(),
                        created_at = reminder.createdAt,
                        updated_at = reminder.updatedAt,
                        version = reminder.version
                    )
                    Result.Success(Unit)
                } catch (_: Exception){
                    Result.Error(DataError.Local.UNKNOWN)
                }
            }
        }


    override suspend fun dismissReminder(id: String): EmptyResult<DataError.Local> =
        withContext(ioDispatcher) {
            preferences.withUser { userId ->
                try {
                    queries.updateReminderStatus(
                        is_dismissed = true,
                        updated_at = Clock.System.now(),
                        id = id,
                        userId = userId
                    )
                    Result.Success(Unit)
                } catch (_: Exception) {
                    Result.Error(DataError.Local.UNKNOWN)
                }
            }
        }



}