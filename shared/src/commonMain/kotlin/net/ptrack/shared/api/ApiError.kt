package net.ptrack.shared.api

import kotlinx.serialization.SerializationException
import net.ptrack.shared.model.ContractJson
import net.ptrack.shared.model.ApiErrorPayload
import net.ptrack.shared.model.ErrorDetail

/**
 * The contract error codes (`API_CONTRACT.md` §3) as a closed enum with an [UNKNOWN]
 * fallback, so a future server code never crashes the client (contract §8 forward-compat).
 * Wire values are snake_case; mapping mirrors [net.ptrack.shared.model.VoteValue.fromWire].
 */
enum class ApiErrorCode(val wireValue: String) {
    INVALID_PARAMETER("invalid_parameter"),
    NOT_FOUND("not_found"),
    INTERNAL_ERROR("internal_error"),
    SERVICE_UNAVAILABLE("service_unavailable"),
    /** Any code outside the §3 table — forward-compatible fallback, never a crash. */
    UNKNOWN(""),
    ;

    companion object {
        /** Tolerant mapping: an unrecognised (or missing) wire code becomes [UNKNOWN]. */
        fun fromWire(wire: String?): ApiErrorCode =
            entries.firstOrNull { it.wireValue == wire } ?: UNKNOWN
    }
}

/**
 * The API error boundary (STYLE.md §4): every non-`Success` outcome of a [PtrackApi] call
 * is one of these — no exception ever crosses to the repository/UI layer.
 *
 * [message] is the contract's displayable text and MAY be shown verbatim (FR-25);
 * [details] is non-empty for `invalid_parameter` (400) per contract §3 and empty otherwise.
 * The client-local [Network] / [Decoding] variants carry a safe fallback [message]
 * (exception `toString()` leaking to the UI is a defect), never a raw exception.
 */
sealed interface ApiError {
    /** The mirrored contract code (§3); [ApiErrorCode.UNKNOWN] for forward-compat codes. */
    val code: ApiErrorCode

    /** Text suitable for direct display (FR-25); official-record values are never rewritten. */
    val message: String

    /** `error.details` (§3): present for 400s, `[]` otherwise. */
    val details: List<ErrorDetail>

    /** 400 `invalid_parameter`: a malformed or out-of-range query/path parameter. */
    data class InvalidParameter(
        override val message: String,
        override val details: List<ErrorDetail> = emptyList(),
    ) : ApiError {
        override val code: ApiErrorCode get() = ApiErrorCode.INVALID_PARAMETER
    }

    /** 404 `not_found`: no resource with the given id (§3). */
    data class NotFound(override val message: String) : ApiError {
        override val code: ApiErrorCode get() = ApiErrorCode.NOT_FOUND
        override val details: List<ErrorDetail> get() = emptyList()
    }

    /** 500 `internal_error`: unexpected server failure (§3). */
    data class InternalError(override val message: String) : ApiError {
        override val code: ApiErrorCode get() = ApiErrorCode.INTERNAL_ERROR
        override val details: List<ErrorDetail> get() = emptyList()
    }

    /** 503 `service_unavailable`: data layer unreachable (§3). */
    data class ServiceUnavailable(override val message: String) : ApiError {
        override val code: ApiErrorCode get() = ApiErrorCode.SERVICE_UNAVAILABLE
        override val details: List<ErrorDetail> get() = emptyList()
    }

    /** Wire code outside the §3 table (contract §8 forward-compat), raw code preserved. */
    data class Unknown(
        val wireCode: String,
        override val message: String,
        override val details: List<ErrorDetail> = emptyList(),
    ) : ApiError {
        override val code: ApiErrorCode get() = ApiErrorCode.UNKNOWN
    }

    /**
     * Client-local transport failure (connection refused, timeout): the UI-facing [message]
     * is the safe fallback and the failure behaves as a service outage — retryable, never
     * thrown. [detail] is diagnostics only (exception class name); it is not user-facing.
     */
    data class Network(val detail: String) : ApiError {
        override val code: ApiErrorCode get() = ApiErrorCode.SERVICE_UNAVAILABLE
        override val message: String get() = FALLBACK_MESSAGE
        override val details: List<ErrorDetail> get() = emptyList()
    }

    /** Client-local failure to parse a 2xx contract envelope (tolerant decoding limit). */
    data class Decoding(val detail: String = "payload") : ApiError {
        override val code: ApiErrorCode get() = ApiErrorCode.UNKNOWN
        override val message: String get() = FALLBACK_MESSAGE
        override val details: List<ErrorDetail> get() = emptyList()
    }

    companion object {
        /** Safe displayable fallback when the producer sent no contract `message`. */
        const val FALLBACK_MESSAGE: String = "The service returned an unexpected response."

        /** Maps a parsed `{"error":{...}}` body (§3) to the matching variant. */
        fun from(
            code: String?,
            message: String,
            details: List<ErrorDetail> = emptyList(),
        ): ApiError = when (ApiErrorCode.fromWire(code)) {
            ApiErrorCode.INVALID_PARAMETER -> InvalidParameter(message, details)
            ApiErrorCode.NOT_FOUND -> NotFound(message)
            ApiErrorCode.INTERNAL_ERROR -> InternalError(message)
            ApiErrorCode.SERVICE_UNAVAILABLE -> ServiceUnavailable(message)
            ApiErrorCode.UNKNOWN -> Unknown(code ?: "", message, details)
        }

        /**
         * Error boundary for a non-2xx response: parses the §3 body via [ContractJson] and
         * maps the wire code with [from]; a non-contract payload (HTML error page, garbage)
         * must never crash and falls back to the §3 HTTP-status table.
         */
        fun fromResponse(status: Int, bodyText: String): ApiError {
            val payload = try {
                ContractJson.decodeFromString<ApiErrorPayload>(bodyText)
            } catch (e: SerializationException) {
                null
            }
            if (payload != null) return from(payload.error.code, payload.error.message, payload.error.details)
            return when (status) {
                400 -> InvalidParameter(FALLBACK_MESSAGE)
                404 -> NotFound(FALLBACK_MESSAGE)
                503 -> ServiceUnavailable(FALLBACK_MESSAGE)
                else -> InternalError(FALLBACK_MESSAGE)
            }
        }
    }
}
