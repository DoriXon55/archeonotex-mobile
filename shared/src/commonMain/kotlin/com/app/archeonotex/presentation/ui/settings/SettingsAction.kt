package com.app.archeonotex.presentation.ui.settings

import com.app.archeonotex.presentation.util.GoogleSignInResult

sealed interface SettingsAction{
    data object OnSyncNowClick : SettingsAction

    data object OnSignInClick : SettingsAction


    data class OnGoogleSignInResult(val result: GoogleSignInResult) : SettingsAction

    data object OnSignOutClick : SettingsAction
    data object OnSignOutConfirm : SettingsAction
    data object OnSignOutDismiss : SettingsAction

}