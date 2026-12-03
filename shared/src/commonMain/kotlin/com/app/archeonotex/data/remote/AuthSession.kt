package com.app.archeonotex.data.remote

import com.app.archeonotex.domain.error.EmptyResult
import com.app.archeonotex.domain.error.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock


class AuthSession(
    private val api: AuthApi,
    private val store: AuthTokenStore,
) {
    private val mutex = Mutex()

    private val _isActive = MutableStateFlow(store.load() != null)

    val isActive: StateFlow<Boolean> = _isActive.asStateFlow()

    fun accessToken(): String? = store.load()?.accessToken

    suspend fun signIn(googleIdToken: String): EmptyResult<RemoteError> = mutex.withLock {
        when (val result = api.loginWithGoogle(googleIdToken)) {
            is Result.Error -> result
            is Result.Success -> {
                store.save(result.data)
                _isActive.value = true
                Result.Success(Unit)
            }
        }
    }

    suspend fun refresh(rejectedAccessToken: String): Result<String, RemoteError> = mutex.withLock {
        val current = store.load() ?: return@withLock Result.Error(RemoteError.UNAUTHORIZED)
        if (current.accessToken != rejectedAccessToken) return@withLock Result.Success(current.accessToken)

        when (val result = api.refresh(current.refreshToken)) {
            is Result.Success -> {
                store.save(result.data)
                Result.Success(result.data.accessToken)
            }
            is Result.Error -> {
                if (result.error == RemoteError.UNAUTHORIZED) endLocally()
                result
            }
        }
    }


    suspend fun signOut() {
        val tokens = mutex.withLock {
            store.load().also { endLocally() }
        } ?: return
        api.logout(tokens.refreshToken)
    }


    suspend fun endAfterAccountDeleted() = mutex.withLock { endLocally() }

    private fun endLocally() {
        store.clear()
        _isActive.value = false
    }
}