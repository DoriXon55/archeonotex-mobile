package com.app.archeonotex.data.drive

import com.russhwolf.settings.Settings
class DrivePreferences(private val settings: Settings = Settings()) {

    fun isEnabled(userId: String): Boolean = settings.getBoolean(key("enabled", userId), false)

    fun accountEmail(userId: String): String? = settings.getStringOrNull(key("account", userId))

    fun folderId(userId: String): String? = settings.getStringOrNull(key("folder", userId))

    fun enable(userId: String, accountEmail: String?, folderId: String) {
        settings.putBoolean(key("enabled", userId), true)
        if (accountEmail != null) settings.putString(key("account", userId), accountEmail)
        else settings.remove(key("account", userId))
        settings.putString(key("folder", userId), folderId)
    }

    fun setFolderId(userId: String, folderId: String?) {
        if (folderId != null) settings.putString(key("folder", userId), folderId)
        else settings.remove(key("folder", userId))
    }

    fun disable(userId: String) {
        settings.remove(key("enabled", userId))
        settings.remove(key("account", userId))
        settings.remove(key("folder", userId))
    }

    private fun key(name: String, userId: String) = "drive_${name}:$userId"
}