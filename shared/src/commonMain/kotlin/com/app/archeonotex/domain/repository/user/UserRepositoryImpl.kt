package com.app.archeonotex.domain.repository.user

import com.app.archeonotex.data.AppPreferences
import com.app.archeonotex.db.ArcheoNoteX
import com.app.archeonotex.domain.model.User
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.uuid.Uuid

class UserRepositoryImpl(
    db: ArcheoNoteX,
    private val preferences: AppPreferences,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : UserRepository {

    private val queries = db.usersQueries

    // TODO make real user
    override fun getActiveUser(): Flow<User> {
        return flowOf(
            User(
                id = Uuid.random(),
                fullName = "Archeologu",
                email = null,
                provider = "GHOST",
                providerId = null,
                subscription = "FREE",
                createdAt = Clock.System.now(),
                updatedAt = Clock.System.now()
            )
        )
    }
}