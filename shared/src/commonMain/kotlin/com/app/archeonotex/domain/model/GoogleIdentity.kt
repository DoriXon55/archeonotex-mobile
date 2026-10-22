package com.app.archeonotex.domain.model

data class GoogleIdentity (
    val subject: String,
    val email: String?,
    val displayName: String?,
    val idToken: String
) {
    override fun toString(): String {
        return "GoogleIdentity(subject='$subject', email=$email, displayName=$displayName, idToken=<s>)"
    }

}