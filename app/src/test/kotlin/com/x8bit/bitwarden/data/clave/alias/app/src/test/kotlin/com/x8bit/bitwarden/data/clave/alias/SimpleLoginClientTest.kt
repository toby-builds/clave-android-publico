package com.x8bit.bitwarden.data.clave.alias

import android.content.SharedPreferences
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class SimpleLoginClientTest {
    private val server = MockWebServer()
    private lateinit var client: SimpleLoginClient

    @BeforeEach
    fun setUp() {
        server.start()
        client = SimpleLoginClient(mockk<SharedPreferences>(relaxed = true))
        client.baseUrl = server.url("/").toString().trimEnd('/')
    }

    @AfterEach
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun `getAliases requests each page and returns every alias`() = runBlocking {
        server.enqueue(MockResponse().setBody(aliasesJson(startId = 0, count = 20)))
        server.enqueue(MockResponse().setBody(aliasesJson(startId = 20, count = 2)))

        val aliases = client.getAliases(apiCode = "test-key").getOrThrow()

        assertEquals(22, aliases.size)
        assertEquals("alias0@example.test", aliases.first().email)
        assertEquals("Service 21", aliases.last().name)

        val firstRequest = server.takeRequest()
        assertEquals("/api/v2/aliases?page_id=0", firstRequest.path)
        assertEquals("test-key", firstRequest.getHeader("Authentication"))
        val secondRequest = server.takeRequest()
        assertEquals("/api/v2/aliases?page_id=1", secondRequest.path)
    }

    @Test
    fun `getAliasQuota reports remaining free slots`() = runBlocking {
        server.enqueue(MockResponse().setBody("""{"nb_alias":8}"""))
        server.enqueue(
            MockResponse().setBody(
                """{"email":"person@example.test","is_premium":false,"max_alias_free_plan":10}""",
            ),
        )

        val quota = client.getAliasQuota(apiCode = "test-key").getOrThrow()

        assertEquals(8, quota.used)
        assertEquals(10, quota.limit)
        assertEquals(2, quota.available)
        assertEquals("8/10", quota.counterText)
    }

    @Test
    fun `getAliases returns the HTTP status for an invalid key`() = runBlocking {
        server.enqueue(
            MockResponse()
                .setResponseCode(401)
                .setBody("""{"error":"Unauthorized"}"""),
        )

        val result = client.getAliases(apiCode = "invalid-test-key")

        assertTrue(result.isFailure)
        val error = assertInstanceOf(SimpleLoginApiException::class.java, result.exceptionOrNull())
        assertEquals(401, error.statusCode)
    }

    private fun aliasesJson(startId: Int, count: Int): String {
        val aliases = (startId until startId + count).joinToString(separator = ",") { id ->
            """{"id":$id,"email":"alias$id@example.test","name":"Service $id","enabled":true}"""
        }
        return """{"aliases":[$aliases]}"""
    }
}
