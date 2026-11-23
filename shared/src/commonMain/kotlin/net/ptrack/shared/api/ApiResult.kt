package net.ptrack.shared.api

import net.ptrack.shared.model.Meta

/**
 * The result boundary every [PtrackApi] call returns (STYLE.md §4): either a `Success`
 * carrying the mapped domain payload plus the response `meta` (attribution — and, on list
 * endpoints, pagination — displayed from data, never hard-coded; NFR-1/NFR-2, FR-4) or a
 * `Failure` carrying an [ApiError]. Callers branch on this; no exceptions cross it.
 */
sealed interface ApiResult<out T> {

    /** 2xx outcome: contract §2 envelope already decoded and mapped to domain types. */
    data class Success<T>(val data: T, val meta: Meta) : ApiResult<T>

    /** Non-2xx or client-local outcome; `error.message` is displayable verbatim (FR-25). */
    data class Failure(val error: ApiError) : ApiResult<Nothing>
}

/** Maps a [Success] payload through [transform], passing a [Failure] through untouched. */
inline fun <T, R> ApiResult<T>.map(transform: (T) -> R): ApiResult<R> = when (this) {
    is ApiResult.Success -> ApiResult.Success(transform(data), meta)
    is ApiResult.Failure -> this
}
