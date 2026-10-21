package com.app.archeonotex.presentation.ui.settings

sealed interface SettingsAction{
    data object OnSyncNowClick : SettingsAction
}