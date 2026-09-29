package com.app.archeonotex.domain.repository.reminder

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.app.archeonotex.data.AppPreferences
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

    override suspend fun dismissReminder(id: Uuid): EmptyResult<DataError.Local> = withContext(ioDispatcher) {
        try {
            queries.updateReminderStatus(
                is_dismissed = true,
                updated_at = Clock.System.now(),
                id = id.toString()
            )
            Result.Success(Unit)
        } catch (e: Exception){
            Result.Error(DataError.Local.UNKNOWN)
        }
    }


}