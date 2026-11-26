package net.ptrack.shared.api

import io.ktor.http.URLBuilder
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** `API_CONTRACT.md` §2 query conventions on [QueryParams]. */
class QueryParamsTest {

    private fun queryOf(params: QueryParams): Map<String, String> =
        URLBuilder("http://localhost:8080/api/v1/deputados").apply { params.appendTo(this) }
            .parameters.entries().associate { it.key to it.value.single() }

    @Test
    fun `defaults are page 1 and page_size 25`() {
        assertEquals(1, QueryParams().page)
        assertEquals(25, QueryParams().pageSize)
        assertEquals(mapOf("page" to "1", "page_size" to "25"), queryOf(QueryParams()))
    }

    @Test
    fun `page_size beyond the max of 100 passes through — server 400 is canonical`() {
        // Documented choice (STYLE/spec §3): no client-side clamp; the 400 invalid_parameter
        // is asserted end-to-end in MockContractRulesTest.
        assertEquals("101", queryOf(QueryParams(pageSize = 101))["page_size"])
        assertEquals("1000", queryOf(QueryParams(pageSize = 1000))["page_size"])
        assertEquals(100, QueryParams.MAX_PAGE_SIZE)
    }

    @Test
    fun `absent or empty q is never sent (contract §2)`() {
        assertEquals(mapOf("page" to "1", "page_size" to "25"), queryOf(QueryParams(q = null)))
        assertEquals(mapOf("page" to "1", "page_size" to "25"), queryOf(QueryParams(q = "")))
        assertEquals(mapOf("page" to "1", "page_size" to "25"), queryOf(QueryParams(q = "   ")))
        assertEquals("silva", queryOf(QueryParams(q = "silva"))["q"])
    }

    @Test
    fun `multi-word values are percent-encoded, never plus-encoded (§2)`() {
        // Live-backend defect (T8): Ktor's decoded-parameter path emits `+` for a space, which the
        // server percent-decodes literally, so every multi-word `q`/`tipo`/`estado` matched nothing.
        // Values must go out as RFC 3986 `%20`, with `%`, `&`, `=` and `+` escaped.
        val url = URLBuilder("http://localhost:8080/api/v1/iniciativas")
            .apply { QueryParams(q = "tribunal de contas", estado = "Envio para promulgação").appendTo(this) }
            .buildString()

        assertTrue(url.contains("q=tribunal%20de%20contas"), url)
        assertTrue(url.contains("estado=Envio%20para%20promulga%C3%A7%C3%A3o"), url)

        val symbols = URLBuilder("http://localhost/x")
            .apply { QueryParams(q = "50% & a+b").appendTo(this) }
            .buildString()

        assertTrue(symbols.contains("q=50%25%20%26%20a%2Bb"), symbols)
    }

    @Test
    fun `filters are sent verbatim (opaque strings, AD-6) and only when present`() {
        val query = queryOf(
            QueryParams(legislaturaId = "16", partidoId = "psd", tipo = "Projeto de Lei", estado = null),
        )
        assertEquals("16", query["legislatura_id"])
        assertEquals("psd", query["partido_id"])
        assertEquals("Projeto de Lei", query["tipo"])
        assertEquals(null, query["estado"])
    }
}
