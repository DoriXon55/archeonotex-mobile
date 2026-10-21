package com.app.archeonotex.data.google

interface GoogleAuthUiProvider {
    suspend fun signIn(): GoogleUser?
}