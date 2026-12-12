package com.app.archeonotex.data.google

import com.app.archeonotex.config.AppConfig

object GoogleSignInConfig {
    const val WEB_CLIENT_ID = AppConfig.GOOGLE_WEB_CLIENT_ID
    val isConfigured: Boolean get() = isGoogleWebClientId(WEB_CLIENT_ID)
}

private val CLIENT_ID_PATTERN = Regex("""\d+-[A-Za-z0-9_]+\.apps\.googleusercontent\.com""")
internal fun isGoogleWebClientId(value: String): Boolean = CLIENT_ID_PATTERN.matches(value)