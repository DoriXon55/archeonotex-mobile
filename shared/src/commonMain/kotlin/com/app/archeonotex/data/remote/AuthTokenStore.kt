package com.app.archeonotex.data.remote

import com.russhwolf.settings.Settings

interface AuthTokenStore {
    fun load(): AuthTokens?
    fun save(tokens: AuthTokens)
    fun clear()
}


class SettingsAuthTokenStore(
    private val settings: Settings = Settings(),
) : AuthTokenStore {

    override fun load(): AuthTokens? {
        val raw = settings.getStringOrNull(KEY) ?: return null
        val body = try {
            RemoteJson.decodeFromString(TokensBody.serializer(), raw)
        } catch (_: IllegalArgumentException) {
            settings.remove(KEY)
            return null
        }
        return AuthTokens(body.accessToken, body.refreshToken)
    }

    override fun save(tokens: AuthTokens) {
        settings.putString(KEY, RemoteJson.encodeToString(TokensBody.serializer(), TokensBody(tokens.accessToken, tokens.refreshToken)))
    }

    override fun clear() {
        settings.remove(KEY)
    }

    private companion object {
        const val KEY = "auth_tokens"
    }
}