package net.ptrack.shared.api

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlinx.coroutines.runBlocking

/**
 * Error path per endpoint via the mock: every §5 endpoint surfaces every §3 failure code as
 * an `ApiResult.Failure` (never an exception), with the HTTP→code mapping of the §3 table.
 */
class ApiErrorPathsMockTest {

    private val endpoints: List<Pair<String, suspend (PtrackApi) -> ApiResult<*>>> = listOf(
        "legislaturas" to { it.legislaturas() },
        "partidos" to { it.partidos() },
        "deputados" to { it.deputados() },
        "deputado" to { it.deputado("1024") },
        "deputadoVotos" to { it.deputadoVotos("1024") },
        "iniciativas" to { it.iniciativas() },
        "iniciativa" to { it.iniciativa("3139") },
        "iniciativaVotos" to { it.iniciativaVotos("3139") },
        "meta" to { it.meta() },
    )

    private val expectedCode = mapOf(
        MockFailure.INVALID_PARAMETER to ApiErrorCode.INVALID_PARAMETER,
        MockFailure.NOT_FOUND to ApiErrorCode.NOT_FOUND,
        MockFailure.INTERNAL_ERROR to ApiErrorCode.INTERNAL_ERROR,
        MockFailure.SERVICE_UNAVAILABLE to ApiErrorCode.SERVICE_UNAVAILABLE,
        MockFailure.HTML_ERROR_PAGE to ApiErrorCode.INTERNAL_ERROR, // non-contract payload
    )

    @Test
    fun `every endpoint reports every failure code as a Failure`() = runBlocking {
        for (failure in MockFailure.entries) {
            for ((name, call) in endpoints) {
                val error = assertIs<ApiResult.Failure>(
                    call(ptrackMockApi(failWith = failure)),
                    "$name with $failure",
                ).error
                assertEquals(expectedCode[failure], error.code, "$name with $failure")
            }
        }
    }

    @Test
    fun `failure messages are displayable verbatim (FR-25)`() = runBlocking {
        val api = ptrackMockApi(failWith = MockFailure.NOT_FOUND)
        assertEquals("Recurso não encontrado.", assertIs<ApiResult.Failure>(api.meta()).error.message)
        val unavailable = assertIs<ApiResult.Failure>(
            ptrackMockApi(failWith = MockFailure.SERVICE_UNAVAILABLE).partidos(),
        ).error
        assertEquals("Dados indisponíveis de momento.", unavailable.message)
        assertEquals(ApiError.FALLBACK_MESSAGE,
            assertIs<ApiResult.Failure>(ptrackMockApi(failWith = MockFailure.HTML_ERROR_PAGE).meta()).error.message)
    }

    @Test
    fun `unknown ids serve the contract 404 through normal routing`() = runBlocking {
        val api = ptrackMockApi()
        for (call in listOf(api.deputado("9999"), api.deputadoVotos("9999"),
                             api.iniciativa("1"), api.iniciativaVotos("1"))) {
            assertEquals(ApiErrorCode.NOT_FOUND, assertIs<ApiResult.Failure>(call).error.code)
        }
    }
}
