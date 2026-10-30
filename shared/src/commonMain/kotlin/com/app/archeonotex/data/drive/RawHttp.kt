package com.app.archeonotex.data.drive

interface RawHttp {
    suspend fun send(request: RawRequest) : RawOutcome
}

class RawRequest(
    val method: String,
    val url: String,
    val headers: Map<String, String> = emptyMap(),
    val body: ByteArray? = null,
    val contentType: String? = null,
    val timeoutMillis: Long? = null
)

sealed interface RawOutcome {
    class Response(val status: Int, val headers: Map<String, String>, val body: ByteArray) : RawOutcome {
        fun header(name: String) : String? = headers[name.lowercase()]
        fun bodyText(): String = body.decodeToString()
    }
    data class Unreachable(val timeout: Boolean) : RawOutcome
}