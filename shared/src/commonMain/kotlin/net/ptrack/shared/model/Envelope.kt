package net.ptrack.shared.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Successful-response envelope, `API_CONTRACT.md` §2: `data` plus `meta` on every 2xx.
 * Pinned Dto-free by STYLE.md §3, so [Envelope], [Meta], [Attribution] and [Pagination]
 * are the shared boundary types `:shared` hands to `ApiResult`/UI (attribution values are
 * official-record data, rendered verbatim and never translated — NFR-11/NFR-2).
 *
 * Declared in `shared.model` (the api layer, item T2, decodes *into* these and depends on
 * this package — STYLE.md §2 arrows), with `data` typed generically as a `*Dto` for raw
 * decoding or as a domain type after mapping.
 *
 * @param T the payload type (a `*Dto` for the raw decode; the api layer maps it to domain)
 */
@Serializable
data class Envelope<T>(
    @SerialName("data") val data: T,
    @SerialName("meta") val meta: Meta,
)

/** `meta` block (§2): attribution is mandatory, pagination only on list endpoints (§4/FR-4). */
@Serializable
data class Meta(
    @SerialName("attribution") val attribution: Attribution,
    @SerialName("pagination") val pagination: Pagination? = null,
)

/**
 * `meta.attribution` — mandatory on every 2xx response (§2, §7, FR-2). `dataAsOf` is the
 * ingestion timestamp of the underlying dataset, not the request time; consumers must render
 * it and must never hard-code it (NFR-1, NFR-2).
 */
@Serializable
data class Attribution(
    @SerialName("source_name") val sourceName: String,
    @SerialName("source_url") val sourceUrl: String,
    @SerialName("data_as_of") val dataAsOf: String,
)

/** `meta.pagination` (§2, FR-4): 1-based page over [totalItems] in [totalPages] pages. */
@Serializable
data class Pagination(
    @SerialName("page") val page: Int,
    @SerialName("page_size") val pageSize: Int,
    @SerialName("total_items") val totalItems: Int,
    @SerialName("total_pages") val totalPages: Int,
)
