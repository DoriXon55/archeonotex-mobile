package com.app.archeonotex.data.remote

class ServerConfig(
    val baseUrl: String = DEFAULT_BASE_UTL
) {
    companion object{
        const val DEFAULT_BASE_UTL = "http://10.0.2.2:8080"
    }
}