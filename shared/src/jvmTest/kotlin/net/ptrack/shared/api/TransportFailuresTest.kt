package net.ptrack.shared.api

import io.ktor.client.engine.cio.CIO
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlinx.coroutines.runBlocking

/**
 * The §4 error boundary beyond HTTP semantics: transport failures, non-contract 2xx
 * payloads, and the single base-URL config value (contract §1).
 */
class TransportFailuresTest {

    @Test
    fun `connection failures map to a retryable service_unavailable-style ApiError`() = runBlocking {
        // JVM engine (STYLE §1: tests use a JVM engine) against an unreachable host.
        val api = ptrackApi(CIO.create(), "http://127.0.0.1:9/api/v1")
        val error = assertIs<ApiResult.Failure>(api.deputados()).error
        assertIs<ApiError.Network>(error)
        assertEquals(ApiErrorCode.SERVICE_UNAVAILABLE, error.code)
        assertEquals(ApiError.FALLBACK_MESSAGE, error.message) // no exception text leaks
    }

    @Test
    fun `a 2xx that is not a contract envelope becomes Decoding, never a crash`() = runBlocking {
        val engine = MockEngine {
            respond("""{"data": []}""", HttpStatusCode.OK,
                headersOf(HttpHeaders.ContentType, "application/json")) // §7: no attribution
        }
        val error = assertIs<ApiResult.Failure>(ptrackApi(engine).legislaturas()).error
        assertIs<ApiError.Decoding>(error)
        assertEquals(ApiErrorCode.UNKNOWN, error.code) // non-conformant 2xx never crashes
    }

    @Test
    fun `base URL is the single config value every call is built from (contract §1)`() = runBlocking {
        assertEquals("http://localhost:8080/api/v1", ApiConfig.DEV_BASE_URL)
        val requested = mutableListOf<String>()
        val engine = MockEngine {
            requested += it.url.toString()
            respond(MockFixtures.envelope("[]"), HttpStatusCode.OK,
                headersOf(HttpHeaders.ContentType, "application/json"))
        }
        val api = ptrackApi(engine) // default baseUrl = ApiConfig.DEV_BASE_URL
        api.legislaturas()
        api.deputado("1024")
        api.deputados(QueryParams(q = "silva", page = 2))
        assertEquals(
            listOf(
                "http://localhost:8080/api/v1/legislaturas",
                "http://localhost:8080/api/v1/deputados/1024",
                "http://localhost:8080/api/v1/deputados?page=2&page_size=25&q=silva",
            ),
            requested.map { it.replace("%C2%BA", "º") },
        )
    }
}
