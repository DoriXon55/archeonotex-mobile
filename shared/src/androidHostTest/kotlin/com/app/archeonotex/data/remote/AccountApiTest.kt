package com.app.archeonotex.data.remote

import com.app.archeonotex.domain.error.Result
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class AccountApiTest {

    private val store = MemoryTokenStore(AuthTokens(accessToken = "access-1", refreshToken = "refresh-1"))
    private val transport = ScriptedTransport()
    private val session = AuthSession(api = AuthApi(transport), store = store)
    private val api = RestAccountApi(transport = transport, session = session)

    @Test
    fun `D1 the server confirms the deletion with 204 and the request carries the current token`() = runBlocking<Unit> {
        transport.answers += HttpOutcome.Response(status = 204, body = "")

        val result = api.deleteMyAccount()

        assertEquals(Result.Success(Unit), result)
        assertEquals(listOf("DELETE /users/me Bearer access-1"), transport.requests)
    }

    @Test
    fun `D2 an expired access token is refreshed once and the deletion is sent again with the new token`() = runBlocking<Unit> {
        transport.answers += HttpOutcome.Response(status = 401, body = "")
        transport.answers += HttpOutcome.Response(status = 200, body = """{"accessToken":"access-2","refreshToken":"refresh-2"}""")
        transport.answers += HttpOutcome.Response(status = 204, body = "")

        val result = api.deleteMyAccount()

        assertEquals(Result.Success(Unit), result)
        assertEquals(
            listOf("DELETE /users/me Bearer access-1", "POST /auth/refresh", "DELETE /users/me Bearer access-2"),
            transport.requests,
        )
        assertEquals("access-2", store.load()?.accessToken)
    }

    @Test
    fun `D3 when the refresh token is rejected too the session ends and the deletion is not retried`() = runBlocking<Unit> {
        transport.answers += HttpOutcome.Response(status = 401, body = "")
        transport.answers += HttpOutcome.Response(status = 401, body = "") // odpowiedź na /auth/refresh

        val result = api.deleteMyAccount()

        assertEquals(Result.Error(RemoteError.UNAUTHORIZED), result)
        assertEquals(listOf("DELETE /users/me Bearer access-1", "POST /auth/refresh"), transport.requests)
        assertNull(store.load())
        assertFalse(session.isActive.value)
    }
}

class MemoryTokenStore(private var tokens: AuthTokens?) : AuthTokenStore {
    override fun load(): AuthTokens? = tokens
    override fun save(tokens: AuthTokens) { this.tokens = tokens }
    override fun clear() { tokens = null }
}

class ScriptedTransport : HttpTransport {
    val answers = ArrayDeque<HttpOutcome>()
    val requests = mutableListOf<String>()

    override suspend fun post(path: String, jsonBody: String, bearerToken: String?): HttpOutcome {
        requests += listOfNotNull("POST $path", bearerToken?.let { "Bearer $it" }).joinToString(" ")
        return answers.removeFirstOrNull() ?: error("Brak przygotowanej odpowiedzi dla POST $path")
    }

    override suspend fun delete(path: String, bearerToken: String?): HttpOutcome {
        requests += listOfNotNull("DELETE $path", bearerToken?.let { "Bearer $it" }).joinToString(" ")
        return answers.removeFirstOrNull() ?: error("Brak przygotowanej odpowiedzi dla DELETE $path")
    }
}