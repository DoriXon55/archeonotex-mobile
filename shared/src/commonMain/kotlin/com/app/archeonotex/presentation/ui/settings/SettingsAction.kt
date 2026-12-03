package com.app.archeonotex.presentation.ui.settings

import com.app.archeonotex.presentation.util.DriveConsentResult
import com.app.archeonotex.presentation.util.GoogleSignInResult

sealed interface SettingsAction{
    data object OnSyncNowClick : SettingsAction

    data object OnSignInClick : SettingsAction


    data class OnGoogleSignInResult(val result: GoogleSignInResult) : SettingsAction

    data object OnSignOutClick : SettingsAction
    data object OnSignOutConfirm : SettingsAction
    data object OnSignOutDismiss : SettingsAction

    data object OnConnectDriveClick : SettingsAction
    data class OnDriveConsentResult(val result: DriveConsentResult) : SettingsAction
    data object OnDisconnectDriveClick : SettingsAction

    data object OnOpenConflictsClick : SettingsAction

    data object OnDeleteAccountClick : SettingsAction
    data object OnDeleteAccountConfirm : SettingsAction
    data object OnDeleteAccountDismiss : SettingsAction

    data object OnDeleteLocalDataClick : SettingsAction
    data object OnDeleteLocalDataConfirm : SettingsAction
    data object OnDeleteLocalDataDismiss : SettingsAction

}