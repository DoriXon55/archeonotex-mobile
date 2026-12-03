package com.app.archeonotex.data.remote

class ServerConfig(
    val baseUrl: String = DEFAULT_BASE_UTL
) {
    companion object{
        const val DEFAULT_BASE_UTL = "http://localhost:8080"
    }
}