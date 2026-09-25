package com.app.archeonotex.domain.repository.reminder

import com.app.archeonotex.domain.error.DataError
import com.app.archeonotex.domain.error.EmptyResult
import com.app.archeonotex.domain.model.Reminder
import kotlinx.coroutines.flow.Flow
import kotlin.uuid.Uuid

class ReminderRepositoryImpl : ReminderRepository{
    override fun getActiveReminders(): Flow<List<Reminder>> {
        TODO("Not yet implemented")
    }

    override fun dismissReminder(id: Uuid): EmptyResult<DataError.Local> {
        TODO("Not yet implemented")
    }


}