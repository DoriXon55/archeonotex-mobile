package com.app.archeonotex.data

import com.app.archeonotex.domain.repository.user.UserRepository
import com.russhwolf.settings.Settings

class AppPreferences(
    private val userRepository: UserRepository
) {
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


}