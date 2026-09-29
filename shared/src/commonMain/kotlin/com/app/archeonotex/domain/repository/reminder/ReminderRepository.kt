package com.app.archeonotex.domain.repository.reminder

import com.app.archeonotex.domain.error.DataError
import com.app.archeonotex.domain.error.EmptyResult
import com.app.archeonotex.domain.model.Reminder
import kotlinx.coroutines.flow.Flow
import kotlin.uuid.Uuid

interface ReminderRepository {
    fun getActiveReminders() : Flow<List<Reminder>>
    suspend fun dismissReminder(id: Uuid) : EmptyResult<DataError.Local>
}