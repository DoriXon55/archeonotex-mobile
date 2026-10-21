package com.app.archeonotex.domain.repository.reminder

import com.app.archeonotex.domain.error.DataError
import com.app.archeonotex.domain.error.EmptyResult
import com.app.archeonotex.domain.model.dtos.reminder.NewReminder
import com.app.archeonotex.domain.model.Reminder
import kotlinx.coroutines.flow.Flow

interface ReminderRepository {
    fun getActiveReminders() : Flow<List<Reminder>>
    fun getRemindersForProject(projectId: String) : Flow<List<Reminder>>

    fun getActiveRemindersForProject(projectId: String) : Flow<List<Reminder>>

    fun getReminderById(id: String) : Flow<Reminder?>

    suspend fun createReminder(newReminder: NewReminder) : EmptyResult<DataError.Local>

    suspend fun updateReminder(reminder: Reminder) : EmptyResult<DataError.Local>

    suspend fun dismissReminder(id: String) : EmptyResult<DataError.Local>

    suspend fun deleteReminder(id: String) : EmptyResult<DataError.Local>
}