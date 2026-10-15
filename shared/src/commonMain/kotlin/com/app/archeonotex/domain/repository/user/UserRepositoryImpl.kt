package com.app.archeonotex.domain.repository.user

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.app.archeonotex.data.AppPreferences
import com.app.archeonotex.db.ArcheoNoteX
import com.app.archeonotex.domain.model.User
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlin.uuid.Uuid

class UserRepositoryImpl(
    db: ArcheoNoteX,
    private val preferences: AppPreferences,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : UserRepository {

    private val queries = db.usersQueries

    override fun getActiveUser(): Flow<User> {
        val userId = preferences.activeUserId ?: return emptyFlow()
        return queries
            .getUserById(id = userId)
            .asFlow()
            .mapToOneOrNull(ioDispatcher)
            .filterNotNull()
            .map { entity ->
                User(
                    id = Uuid.parse(entity.id),
                    fullName = entity.full_name ?: "Archeolog",
                    email = entity.email,
                    provider = entity.provider,
                    providerId = entity.provider_id,
                    subscription = entity.subscription,
                    createdAt = entity.created_at,
                    updatedAt = entity.updated_at
                )
            }
    }
}