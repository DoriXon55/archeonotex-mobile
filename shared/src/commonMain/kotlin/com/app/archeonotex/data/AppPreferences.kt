package com.app.archeonotex.data

import com.russhwolf.settings.Settings
import kotlin.uuid.Uuid

class AppPreferences{
    private val settings: Settings = Settings()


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

    val deviceId: String
        get() = settings.getStringOrNull("device_id")
            ?: Uuid.random().toString().also { settings.putString("device_id", it) }


}