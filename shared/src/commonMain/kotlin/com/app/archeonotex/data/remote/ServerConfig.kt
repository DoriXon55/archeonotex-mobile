package com.app.archeonotex.data.remote

import com.app.archeonotex.config.AppConfig

class ServerConfig(
    val baseUrl: String = DEFAULT_BASE_UTL
) {
    companion object {
        const val DEFAULT_BASE_UTL = AppConfig.API_URL
    }
}