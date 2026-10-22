package com.app.archeonotex.presentation.util

import androidx.compose.runtime.Composable
import com.app.archeonotex.domain.error.AccountError
import com.app.archeonotex.domain.model.GoogleIdentity

sealed interface GoogleSignInResult{
    data class Success(val identity: GoogleIdentity) : GoogleSignInResult
    data class Failed(val error: AccountError) : GoogleSignInResult
    data object Cancelled : GoogleSignInResult
}


@Composable
expect fun rememberGoogleSignIn(onResult: (GoogleSignInResult) -> Unit): () -> Unit