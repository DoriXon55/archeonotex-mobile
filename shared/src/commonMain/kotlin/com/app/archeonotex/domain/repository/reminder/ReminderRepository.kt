package com.app.archeonotex.domain.repository.reminder

import com.app.archeonotex.domain.error.DataError
import com.app.archeonotex.domain.error.EmptyResult
import com.app.archeonotex.domain.model.Reminder
import kotlinx.coroutines.flow.Flow
import kotlin.uuid.Uuid

interface ReminderRepository {
    fun getActiveReminders() : Flow<List<Reminder>>
    fun getRemindersForProject(projectId: String, userId: String) : Flow<List<Reminder>>

    fun getReminderById(id: String, userId: String) : Flow<Reminder?>

    suspend fun updateReminder(reminder: Reminder) : EmptyResult<DataError.Local>

    suspend fun insertReminder(reminder: Reminder) : EmptyResult<DataError.Local>

    suspend fun dismissReminder(id: String, userId: String) : EmptyResult<DataError.Local>
}