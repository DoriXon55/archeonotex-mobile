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
import kotlin.time.Clock
import kotlin.uuid.Uuid

class ReminderRepositoryImpl(
    db: ArcheoNoteX,
    private val preferences: AppPreferences,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ReminderRepository{
    private val queries = db.remindersQueries

    override fun getActiveReminders(): Flow<List<Reminder>> = preferences.withUserFlowList {
        userId ->
        queries.getActiveReminders(userId)
            .asFlow()
            .mapToList(ioDispatcher)
            .map { entities -> entities.map { it.toDomain() } }
    }

    override fun getRemindersForProject(
        projectId: String,
        userId: String
    ): Flow<List<Reminder>> = preferences.withUserFlowList {
        userId ->
        queries.getRemindersForProject(projectId, userId)
            .asFlow()
            .mapToList(ioDispatcher)
            .map { entities -> entities.map { it.toDomain() } }
    }

    override fun getReminderById(
        id: String,
        userId: String
    ): Flow<Reminder?> = preferences.withUserFlow {
        userId ->
        queries.getReminderById(id, userId)
            .asFlow()
            .mapToOneOrNull(ioDispatcher)
            .map { entity -> entity?.toDomain() }

    }

    override suspend fun updateReminder(reminder: Reminder): EmptyResult<DataError.Local> =
        preferences.withUser {
            try {
                queries.updateReminder(
                    title = reminder.title,
                    description = reminder.description,
                    type = reminder.type,
                    remind_at = reminder.remindAt,
                    days_before = reminder.daysBefore as Long?,
                    updated_at = reminder.updatedAt,
                    id = reminder.id.toString(),
                    user_id = reminder.userId.toString()
                )
                Result.Success(Unit)
            } catch (_: Exception)
            {
                Result.Error(DataError.Local.UNKNOWN)
            }
        }

    override suspend fun insertReminder(reminder: Reminder): EmptyResult<DataError.Local> {
        TODO("Not yet implemented")
    }

    override suspend fun dismissReminder(id: String, userId: String): EmptyResult<DataError.Local> = withContext(ioDispatcher) {
        try {
            queries.updateReminderStatus(
                is_dismissed = true,
                updated_at = Clock.System.now(),
                id = id,
                userId = userId
            )
            Result.Success(Unit)
        } catch (e: Exception){
            Result.Error(DataError.Local.UNKNOWN)
        }
    }


}