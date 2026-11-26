package net.ptrack.shared.api

import io.ktor.http.ParametersBuilder
import io.ktor.http.URLBuilder
import io.ktor.http.encodeURLParameter

/**
 * Query parameters for the list endpoints (`API_CONTRACT.md` §2). Defaults follow the
 * contract: `page` 1-based default 1, `page_size` default 25; filters are opaque strings
 * (AD-6) sent verbatim, never reformatted.
 *
 * **`page_size` above [MAX_PAGE_SIZE] is passed through, not clamped** — the deliberate
 * choice: the server's `400 invalid_parameter` (FR-3, §2) is the contract-canonical answer,
 * and a client-side clamp would silently hide caller bugs. Verified by
 * `QueryParamsTest` and `MockContractRulesTest`.
 */
data class QueryParams(
    val page: Int = DEFAULT_PAGE,
    val pageSize: Int = DEFAULT_PAGE_SIZE,
    val legislaturaId: String? = null,
    val partidoId: String? = null,
    val tipo: String? = null,
    val estado: String? = null,
    /** Free-text search (§2, FR-29/FR-30); absent or blank is ignored. */
    val q: String? = null,
) {

    /**
     * Appends the request query to [url]: `page`/`page_size` always (contract defaults are
     * explicit), each filter only when non-blank, `q` only when non-blank (§2: an absent or
     * empty `q` is ignored, so the client never sends one).
     *
     * Values are percent-encoded by hand into [URLBuilder.encodedParameters]: writing them
     * through [URLBuilder.parameters] makes Ktor emit `+` for a space, which the server
     * percent-decodes literally, so every multi-word `q`/`tipo`/`estado` would silently match
     * nothing (verified against the live backend — contract §2 substring match).
     */
    fun appendTo(url: URLBuilder) = with(url.encodedParameters) {
        append("page", page.toString())
        append("page_size", pageSize.toString())
        appendEncoded("legislatura_id", legislaturaId)
        appendEncoded("partido_id", partidoId)
        appendEncoded("tipo", tipo)
        appendEncoded("estado", estado)
        appendEncoded("q", q)
    }

    private fun ParametersBuilder.appendEncoded(key: String, value: String?) {
        if (!value.isNullOrBlank()) append(key, value.encodeURLParameter())
    }

    companion object {
        /** §2: 1-based page index default. */
        const val DEFAULT_PAGE: Int = 1

        /** §2: default page size. */
        const val DEFAULT_PAGE_SIZE: Int = 25

        /** §2: documented server maximum; exceeded values pass through and are rejected by the API. */
        const val MAX_PAGE_SIZE: Int = 100
    }
}
