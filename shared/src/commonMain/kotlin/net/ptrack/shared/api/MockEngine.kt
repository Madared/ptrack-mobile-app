package net.ptrack.shared.api

import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.Parameters
import io.ktor.http.headersOf

/**
 * Mock-only failure injection: [ptrackMockApi] serving this makes EVERY endpoint respond
 * with the canned §3 body — the dev/demo hook for error states (FR-25 UI work) without a
 * failing backend. Call sites are unchanged; the enum mirrors the contract's four codes plus
 * the non-contract HTML error page case.
 */
enum class MockFailure(val status: HttpStatusCode, val body: String, val htmlPage: Boolean = false) {
    INVALID_PARAMETER(HttpStatusCode.BadRequest, MockFixtures.INVALID_PARAMETER_BODY),
    NOT_FOUND(HttpStatusCode.NotFound, MockFixtures.NOT_FOUND_BODY),
    INTERNAL_ERROR(HttpStatusCode.InternalServerError, MockFixtures.INTERNAL_ERROR_BODY),
    SERVICE_UNAVAILABLE(HttpStatusCode.ServiceUnavailable, MockFixtures.SERVICE_UNAVAILABLE_BODY),
    /** §3 "no HTML error pages, ever" violation → must decode to `internal_error`. */
    HTML_ERROR_PAGE(HttpStatusCode.InternalServerError, MockFixtures.HTML_ERROR_PAGE, htmlPage = true),
}

private val JSON_HEADERS = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
private val HTML_HEADERS = headersOf(HttpHeaders.ContentType, ContentType.Text.Html.toString())

/**
 * Multiplatform Ktor `MockEngine` routing [MockFixtures] under the same
 * [ApiConfig.DEV_BASE_URL] paths as the real API (§5), implementing the §2 server rules the
 * fixtures must honour: `page_size` > 100 → 400, absent/empty `q` ignored, no-match `q` →
 * 200 + `data: []` + valid pagination, out-of-range `page` → 200 + `data: []`.
 */
internal fun ptrackMockEngine(failWith: MockFailure? = null): MockEngine = MockEngine { request ->
    if (failWith != null) {
        val headers = if (failWith.htmlPage) HTML_HEADERS else JSON_HEADERS
        return@MockEngine respond(failWith.body, failWith.status, headers)
    }
    route(request)
}

/** Route a mock request by its `/api/v1` path segments. */
private fun MockRequestHandleScope.route(request: HttpRequestData): HttpResponseData {
    val segments = request.url.encodedPath.removePrefix("/api/v1").split('/').filter { it.isNotBlank() }
    return when (segments) {
        listOf("legislaturas") -> ok(MockFixtures.envelope(MockFixtures.LEGISLATURAS))
        listOf("partidos") -> ok(MockFixtures.envelope(MockFixtures.PARTIDOS))
        listOf("meta") -> ok(MockFixtures.envelope(MockFixtures.META))
        listOf("deputados") -> list(request, MockFixtures.DEPUTADOS, MockFixtures.DEPUTADOS_TOTAL_ITEMS, "Maria Silva José Costa")
        listOf("iniciativas") -> list(request, MockFixtures.INICIATIVAS, MockFixtures.INICIATIVAS_TOTAL_ITEMS, "Projeto de Lei n.º 12/XVII Aprova…")
        else -> resource(request, segments)
    }
}

/** Detail and sub-list resources: known ids serve fixtures, anything else is 404 (§3). */
private fun MockRequestHandleScope.resource(request: HttpRequestData, segments: List<String>): HttpResponseData = when {
    segments == listOf("deputados", "1024") -> ok(MockFixtures.envelope(MockFixtures.DEPUTADO_DETAIL))
    segments == listOf("deputados", "1024", "votos") -> list(
        request, MockFixtures.VOTOS_DEPUTADO, MockFixtures.VOTOS_DEPUTADO_TOTAL_ITEMS, searchable = null)
    segments == listOf("iniciativas", "3139") -> ok(MockFixtures.envelope(MockFixtures.INICIATIVA_DETAIL))
    segments == listOf("iniciativas", "3139", "votos") -> list(
        request, MockFixtures.VOTOS_INICIATIVA, MockFixtures.VOTOS_INICIATIVA_TOTAL_ITEMS, searchable = null)
    else -> notFound()
}

/**
 * List endpoint semantics (§2): pagination caps and echo, `q` ignored when absent/empty and
 * matched case-insensitively as a substring of [searchable] when present (simplified §2
 * search: a matching `q` serves the whole fixture set, a non-matching one `data: []` — row
 * filtering is the real server's job); `searchable = null` marks endpoints without `q`.
 */
private fun MockRequestHandleScope.list(
    request: HttpRequestData,
    rows: String,
    totalItems: Int,
    searchable: String?,
): HttpResponseData {
    val parameters = request.url.parameters
    val page = parameters.intValue("page", QueryParams.DEFAULT_PAGE)
    val pageSize = parameters.intValue("page_size", QueryParams.DEFAULT_PAGE_SIZE)
    if (pageSize > QueryParams.MAX_PAGE_SIZE) return invalidParameter()
    val query = parameters["q"]?.takeIf { it.isNotBlank() }
    val haystack = searchable?.lowercase()
    if (query != null && haystack != null && !haystack.contains(query.lowercase())) {
        return ok(MockFixtures.envelope("[]", MockFixtures.pagination(page, pageSize, 0, 0)))
    }
    val totalPages = (totalItems + pageSize - 1) / pageSize
    val data = if (page > totalPages) "[]" else rows
    return ok(MockFixtures.envelope(data, MockFixtures.pagination(page, pageSize, totalItems, totalPages)))
}

private fun MockRequestHandleScope.ok(body: String): HttpResponseData = respond(body, HttpStatusCode.OK, JSON_HEADERS)

private fun MockRequestHandleScope.notFound(): HttpResponseData =
    respond(MockFixtures.NOT_FOUND_BODY, HttpStatusCode.NotFound, JSON_HEADERS)

private fun MockRequestHandleScope.invalidParameter(): HttpResponseData =
    respond(MockFixtures.INVALID_PARAMETER_BODY, HttpStatusCode.BadRequest, JSON_HEADERS)

private fun Parameters.intValue(key: String, default: Int): Int = this[key]?.toIntOrNull() ?: default
