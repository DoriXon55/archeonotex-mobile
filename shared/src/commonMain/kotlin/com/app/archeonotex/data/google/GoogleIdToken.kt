package com.app.archeonotex.data.google

import com.app.archeonotex.domain.model.GoogleIdentity
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlin.io.encoding.Base64

internal data class GoogleIdTokenClaims(
    val subject: String,
    val email: String?,
    val emailVerified: Boolean?,
    val name: String?
)


private val base64 = Base64.UrlSafe.withPadding(Base64.PaddingOption.ABSENT_OPTIONAL)
private fun JsonObject.text(key: String): String? =
    (this[key] as? JsonPrimitive)?.takeIf { it.isString }?.content

internal fun parseGoogleIdTokenClaims(idToken: String) : GoogleIdTokenClaims? {
    val parts = idToken.split('.')
    if (parts.size != 3) return null

    return try {
        val payload = base64.decode(parts[1]).decodeToString()
        val json = Json.parseToJsonElement(payload) as? JsonObject ?: return null
        val subject = json.text("sub")?.takeIf { it.isNotBlank() } ?: return null

        GoogleIdTokenClaims(
            subject = subject,
            email = json.text("email"),
            emailVerified = (json["email_verified"] as? JsonPrimitive)?.booleanOrNull,
            name = json.text("name")
        )



    } catch (_ : IllegalArgumentException)
    {
        null
    }
}

internal fun googleIdentityFromToken(
    idToken: String,
    fallbackEmail: String? = null,
    fallbackName: String? = null,
) : GoogleIdentity? {
    val claims = parseGoogleIdTokenClaims(idToken) ?: return null

    val email = if (claims.emailVerified == false) null else claims.email ?: fallbackEmail
    return GoogleIdentity(
        subject = claims.subject,
        email = email?.trim()?.takeIf { it.isNotEmpty() },
        displayName = (claims.name ?: fallbackName)?.trim()?.takeIf { it.isNotEmpty() },
        idToken = idToken
    )
}