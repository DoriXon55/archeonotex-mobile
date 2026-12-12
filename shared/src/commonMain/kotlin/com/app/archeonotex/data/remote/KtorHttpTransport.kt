package com.app.archeonotex.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.delete
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.utils.io.CancellationException


fun createHttpClient() : HttpClient = HttpClient {
    expectSuccess = false
    install(HttpTimeout){
        connectTimeoutMillis = 15_000
        socketTimeoutMillis = 90_000
        requestTimeoutMillis = 120_000
    }
}


class KtorHttpTransport (
    private val client: HttpClient,
    private val config: ServerConfig
) : HttpTransport {
    override suspend fun post(path: String, jsonBody: String, bearerToken: String?): HttpOutcome = send {
        client.post(url(path)) {
            contentType(ContentType.Application.Json)
            if (bearerToken != null) header(HttpHeaders.Authorization, "Bearer $bearerToken")
            setBody(jsonBody)
        }
    }

    override suspend fun delete(path: String, bearerToken: String?): HttpOutcome = send {
        client.delete(url(path)) {
            if (bearerToken != null) header(HttpHeaders.Authorization, "Bearer $bearerToken")
        }
    }

    private fun url(path: String): String = config.baseUrl.trimEnd('/') + path

    private suspend fun send(request: suspend () -> HttpResponse): HttpOutcome =
        try {
            val response = request()
            HttpOutcome.Response(status = response.status.value, body = response.bodyAsText())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            HttpOutcome.Unreachable(timeout = e.isTimeout())
        }
}


private fun Throwable.isTimeout(): Boolean = generateSequence(this) { it.cause }
    .take(8)
    .any{ it is HttpRequestTimeoutException || it::class.simpleName?.contains("Timeout") == true }