package com.app.archeonotex.data.google

object GoogleSignInConfig {
    const val WEB_CLIENT_ID = "WKLEJ-TUTAJ-WEB-CLIENT-ID.apps.googleusercontent.com"
    val isConfigured: Boolean get() = isGoogleWebClientId(WEB_CLIENT_ID)
}

private val CLIENT_ID_PATTERN = Regex("""\d+-[A-Za-z0-9_]+\.apps\.googleusercontent\.com""")
internal fun isGoogleWebClientId(value: String): Boolean = CLIENT_ID_PATTERN.matches(value)