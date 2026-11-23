package net.ptrack.shared.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Raw `{"error":{...}}` body of every non-2xx response (`API_CONTRACT.md` §3, FR-3).
 * Pinned Dto-free by STYLE.md §3 and declared in `model/` (same boundary-type placement
 * as [Envelope]); the api layer decodes into it and maps it to its `api/ApiError` result
 * type (§4 arrows), so no `*Dto` ever appears here.
 *
 * [code] is kept as the raw contract string (§3 tolerant backing field) and normalised by
 * `api/ApiError.from`; an unrecognised future code never fails decoding.
 */
@Serializable
data class ApiErrorPayload(
    @SerialName("error") val error: ErrorBody,
)

/** The `error` object (§3): `code` + always-displayable `message` + 400-only `details`. */
@Serializable
data class ErrorBody(
    @SerialName("code") val code: String,
    @SerialName("message") val message: String,
    /** Present for 400s, absent otherwise; tolerant default `[]` (§3). */
    @SerialName("details") val details: List<ErrorDetail> = emptyList(),
)

/** One `details[]` entry (§3): the offending field and a human-readable reason. */
@Serializable
data class ErrorDetail(
    @SerialName("field") val field: String,
    @SerialName("message") val message: String,
)
