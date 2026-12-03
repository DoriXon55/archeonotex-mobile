package com.app.archeonotex.data.remote

import androidx.compose.ui.autofill.ContentType
import com.app.archeonotex.data.drive.RawHttp
import com.app.archeonotex.data.drive.RawOutcome
import com.app.archeonotex.data.drive.RawRequest
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.timeout
import io.ktor.client.request.header
import io.ktor.client.request.request
import io.ktor.client.request.setBody
import io.ktor.content.ByteArrayContent
import io.ktor.http.HttpMethod
import io.ktor.utils.io.CancellationException

class KtorRawHttp(
    private val client: HttpClient
) : RawHttp {
    override suspend fun send(request: RawRequest): RawOutcome =
        try {
            val response = client.request(request.url){
                method = HttpMethod.parse(request.method)
                request.headers.forEach { (name, value) -> header(name, value) }
                request.timeoutMillis?.let { millis -> timeout { requestTimeoutMillis = millis } }

                val body = request.body
                if (body != null)
                {
                    setBody(ByteArrayContent(body, io.ktor.http.ContentType.parse(request.contentType
                        ?: "application/octet-stream")))
                }
            }
            val headers = response.headers.names().associate { name -> name.lowercase() to (response.headers[name] ?: "") }

            RawOutcome.Response(status = response.status.value, headers = headers, body = response.body<ByteArray>())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            RawOutcome.Unreachable(timeout = e.looksLikeTimeout())
        }
}

private fun Throwable.looksLikeTimeout() : Boolean =
    generateSequence(this) {it.cause}
        .take(8)
        .any {it::class.simpleName?.contains("Timeout") == true}