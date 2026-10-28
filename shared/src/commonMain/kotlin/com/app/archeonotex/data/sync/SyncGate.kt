package com.app.archeonotex.data.sync

import com.app.archeonotex.data.AppPreferences
import com.app.archeonotex.data.remote.AuthSession
import com.app.archeonotex.db.ArcheoNoteX
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext

fun interface SyncGate {
    suspend fun canSync(): Boolean
}


class ActiveUserSyncGate(
    private val db: ArcheoNoteX,
    private val preferences: AppPreferences,
    private val authSession: AuthSession,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : SyncGate {
    override suspend fun canSync(): Boolean = withContext(ioDispatcher) {
        if (!authSession.isActive.value) return@withContext false
        val userId = preferences.activeUserId ?: return@withContext false
        db.usersQueries.getUserById(userId).executeAsOneOrNull()?.provider == PROVIDER_GOOGLE
    }

    private companion object {
        const val PROVIDER_GOOGLE = "GOOGLE"
    }
}