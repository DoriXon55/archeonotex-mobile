package com.app.archeonotex.data.remote

import com.app.archeonotex.domain.error.EmptyResult
import com.app.archeonotex.domain.error.Result
import kotlinx.serialization.Serializable

data class AuthTokens(
    val accessToken: String,
    val refreshToken: String
){
    override fun toString(): String = "AuthTokens(<b>)"
}


class AuthApi(private val transport: HttpTransport) {

    suspend fun loginWithGoogle(googleIdToken: String): Result<AuthTokens, RemoteError> =
        requestTokens("/auth/google", RemoteJson.encodeToString(GoogleLoginBody.serializer(), GoogleLoginBody(googleIdToken)))

    suspend fun refresh(refreshToken: String): Result<AuthTokens, RemoteError> =
        requestTokens("/auth/refresh", RemoteJson.encodeToString(RefreshTokenBody.serializer(), RefreshTokenBody(refreshToken)))

    suspend fun logout(refreshToken: String): EmptyResult<RemoteError> {
        val body = RemoteJson.encodeToString(RefreshTokenBody.serializer(), RefreshTokenBody(refreshToken))
        return when (val outcome = transport.post("/auth/logout", body)) {
            is HttpOutcome.Unreachable -> Result.Error(outcome.toRemoteError())
            is HttpOutcome.Response ->
                if (outcome.status in 200..299) Result.Success(Unit) else Result.Error(httpStatusToError(outcome.status))
        }
    }

    private suspend fun requestTokens(path: String, body: String): Result<AuthTokens, RemoteError> =
        when (val outcome = transport.post(path, body)) {
            is HttpOutcome.Unreachable -> Result.Error(outcome.toRemoteError())
            is HttpOutcome.Response -> {
                if (outcome.status !in 200..299) {
                    Result.Error(httpStatusToError(outcome.status))
                } else {
                    val tokens = try {
                        RemoteJson.decodeFromString(TokensBody.serializer(), outcome.body)
                    } catch (_: IllegalArgumentException) {
                        null
                    }
                    if (tokens == null || tokens.accessToken.isBlank() || tokens.refreshToken.isBlank()) {
                        Result.Error(RemoteError.BAD_RESPONSE)
                    } else {
                        Result.Success(AuthTokens(tokens.accessToken, tokens.refreshToken))
                    }
                }
            }
        }
}


@Serializable
internal data class GoogleLoginBody(val idToken: String)

@Serializable
internal data class RefreshTokenBody(val refreshToken: String)

@Serializable
internal data class TokensBody(val accessToken: String, val refreshToken: String)
