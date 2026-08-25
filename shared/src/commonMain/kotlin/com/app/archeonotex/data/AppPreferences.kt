package com.app.archeonotex.data

import com.russhwolf.settings.Settings
import com.russhwolf.settings.get

class AppPreferences {
    private val settings: Settings = Settings()


    var isOnboardingCompleted: Boolean
        get() = settings.getBoolean("is_onboarding_completed", false)
        set(value) = settings.putBoolean("is_onboarding_completed", value)


    var isAddProjectHintShown: Boolean
        get() = settings.getBoolean("is_add_project_hint_shown", false)
        set(value) = settings.putBoolean("is_add_project_hint_shown", value)


}