package com.app.archeonotex.data.google

object GoogleSignInConfig {
    const val WEB_CLIENT_ID = "373093713992-ajpvmtlnou4m3jkb68drpi966kof0u96.apps.googleusercontent.com"
    val isConfigured: Boolean get() = isGoogleWebClientId(WEB_CLIENT_ID)
}

private val CLIENT_ID_PATTERN = Regex("""\d+-[A-Za-z0-9_]+\.apps\.googleusercontent\.com""")
internal fun isGoogleWebClientId(value: String): Boolean = CLIENT_ID_PATTERN.matches(value)