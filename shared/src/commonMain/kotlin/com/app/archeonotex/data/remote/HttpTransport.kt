package com.app.archeonotex.data.remote

interface HttpTransport {
    suspend fun post(
        path: String, jsonBody: String, bearerToken: String? = null
    ) : HttpOutcome

    suspend fun delete(
        path: String, bearerToken: String? = null
    ) : HttpOutcome
}

sealed interface HttpOutcome {
    data class Response(val status: Int, val body: String) : HttpOutcome
    data class Unreachable(val timeout: Boolean) : HttpOutcome
}