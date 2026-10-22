package com.app.archeonotex.presentation.util

import androidx.compose.runtime.Composable
import com.app.archeonotex.domain.error.AccountError


@Composable
actual fun rememberGoogleSignIn(onResult: (GoogleSignInResult) -> Unit): () -> Unit =
    { onResult(GoogleSignInResult.Failed(AccountError.UNAVAILABLE)) }