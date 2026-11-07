package com.app.archeonotex.data

import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.uuid.Uuid

class AppPreferences(private val settings: Settings = Settings()) {


    var isOnboardingCompleted: Boolean
        get() = settings.getBoolean("is_onboarding_completed", false)
        set(value) = settings.putBoolean("is_onboarding_completed", value)


    var isAddProjectHintShown: Boolean
        get() = settings.getBoolean("is_add_project_hint_shown", false)
        set(value) = settings.putBoolean("is_add_project_hint_shown", value)


    var activeUserId: String?
        get() = settings.getStringOrNull("active_user_id")
        set(value) {
            if (value != null) settings.putString("active_user_id", value)
            else settings.remove("active_user_id")
        }

    private val lastSite = MutableStateFlow(settings.getStringOrNull(LAST_SITE_ID))

    var lastSiteId: String?
        get() = lastSite.value
        set(value) {
            if (value != null) settings.putString(LAST_SITE_ID, value) else settings.remove(LAST_SITE_ID)
            lastSite.value = value
        }

    val lastSiteIdFlow: StateFlow<String?> = lastSite.asStateFlow()

    val deviceId: String
        get() = settings.getStringOrNull("device_id")
            ?: Uuid.random().toString().also { settings.putString("device_id", it) }

    private companion object {
        const val LAST_SITE_ID = "last_site_id"
    }
}