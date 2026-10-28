package com.app.archeonotex.domain.repository.user

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.app.archeonotex.data.AppPreferences
import com.app.archeonotex.data.remote.AuthSession
import com.app.archeonotex.data.remote.toAccountError
import com.app.archeonotex.db.ArcheoNoteX
import com.app.archeonotex.db.UserEntity
import com.app.archeonotex.domain.error.AccountError
import com.app.archeonotex.domain.error.EmptyResult
import com.app.archeonotex.domain.error.Result
import com.app.archeonotex.domain.model.GoogleIdentity
import com.app.archeonotex.domain.model.User
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Clock
import kotlin.uuid.Uuid


class UserRepositoryImpl(
    private val db: ArcheoNoteX,
    private val preferences: AppPreferences,
    private val authSession: AuthSession,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val clock: Clock = Clock.System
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

    override suspend fun signInWithGoogle(identity: GoogleIdentity): EmptyResult<AccountError> =
        withContext(ioDispatcher) {
            val userId = preferences.activeUserId
                ?: return@withContext Result.Error(AccountError.NO_ACTIVE_USER)
            if (identity.idToken.isBlank()) return@withContext Result.Error(AccountError.INVALID_TOKEN)

            var serverSignedIn = false
            try {
                val current = queries.getUserById(userId).executeAsOneOrNull()
                    ?: return@withContext Result.Error(AccountError.NO_ACTIVE_USER)
                linkProblem(current, identity)?.let { return@withContext Result.Error(it) }

                when (val server = authSession.signIn(identity.idToken)) {
                    is Result.Error -> return@withContext Result.Error(server.error.toAccountError())
                    is Result.Success -> serverSignedIn = true
                }

                var failure: AccountError? = null
                db.transaction { failure = linkGoogleAccount(userId, identity) }
                val error = failure
                if (error != null) {
                    authSession.signOut()
                    Result.Error(error)
                } else {
                    Result.Success(Unit)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                if (serverSignedIn) authSession.signOut()
                Result.Error(AccountError.UNKNOWN)
            }
        }


    override suspend fun signOutGoogle(): EmptyResult<AccountError> =
        withContext(ioDispatcher) {
            val userId = preferences.activeUserId
                ?: return@withContext Result.Error(AccountError.NO_ACTIVE_USER)
            try {
                if (queries.getUserById(id = userId).executeAsOneOrNull() == null) {
                    return@withContext Result.Error(AccountError.NO_ACTIVE_USER)
                }
                queries.downgradeUserToLocal(updatedAt = clock.now(), id = userId)
                authSession.signOut()
                Result.Success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                Result.Error(AccountError.UNKNOWN)
            }
        }

    private fun linkProblem(current: UserEntity, identity: GoogleIdentity): AccountError? {
        val subject = identity.subject.trim()
        if (subject.isEmpty()) return AccountError.INVALID_TOKEN

        val email = identity.email?.trim()?.takeIf { it.isNotEmpty() }

        if (current.provider_id != null && current.provider_id != subject) return AccountError.DIFFERENT_ACCOUNT

        val ownerOfSubject = queries.getUserByProviderId(subject).executeAsOneOrNull()
        if (ownerOfSubject != null && ownerOfSubject.id != current.id) return AccountError.ACCOUNT_IN_USE

        if (email != null) {
            val ownerOfEmail = queries.getUserByEmail(email).executeAsOneOrNull()
            if (ownerOfEmail != null && ownerOfEmail.id != current.id) return AccountError.ACCOUNT_IN_USE
        }
        return null
    }

    private fun linkGoogleAccount(userId: String, identity: GoogleIdentity): AccountError? {
        val current: UserEntity = queries.getUserById(userId).executeAsOneOrNull() ?: return AccountError.NO_ACTIVE_USER
        linkProblem(current, identity)?.let { return it }

        val email = identity.email?.trim()?.takeIf { it.isNotEmpty() }
        queries.upgradeUserToGoogle(
            email = email ?: current.email,
            fullName = current.full_name?.takeIf { it.isNotBlank() } ?: identity.displayName?.trim()?.takeIf { it.isNotEmpty() },
            providerId = identity.subject.trim(),
            updatedAt = clock.now(),
            id = current.id
        )
        return null
    }
}