package net.ptrack.shared.api

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import net.ptrack.shared.model.ErrorDetail

/** `API_CONTRACT.md` §3 error model: codes, verbatim messages, 400 `details`, tolerance. */
class ApiErrorTest {

    @Test
    fun `maps each contract code to its variant with displayable message`() {
        assertIs<ApiError.InvalidParameter>(ApiError.from("invalid_parameter", "Parâmetro inválido."))
        assertIs<ApiError.NotFound>(ApiError.from("not_found", "Não encontrado."))
        assertIs<ApiError.InternalError>(ApiError.from("internal_error", "Falha."))
        assertIs<ApiError.ServiceUnavailable>(ApiError.from("service_unavailable", "Indisponível."))
        assertEquals(ApiErrorCode.NOT_FOUND, ApiError.from("not_found", "x").code)
        assertEquals("Não encontrado.", ApiError.from("not_found", "Não encontrado.").message)
    }

    @Test
    fun `details are carried for 400s and empty for the other codes`() {
        val details = listOf(ErrorDetail("page_size", "must be <= 100"))
        val bad = ApiError.from("invalid_parameter", "Parâmetro inválido.", details)
        assertEquals(details, (bad as ApiError.InvalidParameter).details)
        assertEquals(emptyList(), ApiError.from("not_found", "x").details)
        assertEquals(emptyList(), ApiError.from("internal_error", "x").details)
        assertEquals(emptyList(), ApiError.from("service_unavailable", "x").details)
    }

    @Test
    fun `forward-compatible unknown code falls back to the UNKNOWN variant (§8)`() {
        val error = ApiError.from("rate_limited", "Too many requests.")
        assertIs<ApiError.Unknown>(error)
        assertEquals(ApiErrorCode.UNKNOWN, error.code)
        assertEquals("rate_limited", error.wireCode)
    }

    @Test
    fun `non-contract payloads map to the status table with a safe message, never crash`() {
        val html = ApiError.fromResponse(500, "<html><body><h1>502 Bad Gateway</h1></body></html>")
        assertIs<ApiError.InternalError>(html)
        assertEquals(ApiError.FALLBACK_MESSAGE, html.message)
        assertEquals(ApiErrorCode.NOT_FOUND, ApiError.fromResponse(404, "garbage").code)
        assertEquals(ApiErrorCode.SERVICE_UNAVAILABLE, ApiError.fromResponse(503, "×").code)
        assertEquals(ApiErrorCode.INVALID_PARAMETER, ApiError.fromResponse(400, "<p>nope</p>").code)
        assertEquals(ApiErrorCode.INTERNAL_ERROR, ApiError.fromResponse(418, "").code)
    }

    @Test
    fun `parsed error bodies keep the contract message verbatim (FR-25)`() {
        val body = """{"error": {"code": "invalid_parameter", "message": "Parâmetro inválido.",
            "details": [{"field": "page_size", "message": "must be <= 100"}]}}"""
        val error = ApiError.fromResponse(400, body)
        assertIs<ApiError.InvalidParameter>(error)
        assertEquals("Parâmetro inválido.", error.message)
        assertEquals(listOf(ErrorDetail("page_size", "must be <= 100")), error.details)
    }

    @Test
    fun `client-local variants are safe, never exception text`() {
        val network = ApiError.Network("SocketTimeoutException")
        assertEquals(ApiErrorCode.SERVICE_UNAVAILABLE, network.code)
        assertEquals(ApiError.FALLBACK_MESSAGE, network.message)
        assertEquals(ApiErrorCode.UNKNOWN, ApiError.Decoding("path").code)
        assertEquals(ApiError.FALLBACK_MESSAGE, ApiError.Decoding("path").message)
    }
}
