package net.ptrack.app.core

import net.ptrack.shared.api.ApiError
import net.ptrack.shared.model.ErrorDetail
import net.ptrack.shared.model.Pagination

/**
 * The single screen-state shape (STYLE §2): every ViewModel exposes one
 * `StateFlow<UiState<…>>`, and the Error branch carries the contract `error.message` plus a
 * retry affordance (FR-25). A `200` with `data: []` is [UiState.Empty], never an error
 * (design §8.18).
 */
sealed interface UiState<out T> {

    /** First load in flight — renders the §3.8 skeleton, nothing else. */
    data object Loading : UiState<Nothing>

    /** 2xx: [data] plus the [page] context (`null` on non-list payloads). */
    data class Success<T>(val data: T, val page: Page? = null) : UiState<T>

    /** 2xx with no rows: renders `EmptyPanel`, echoing the user's own query (§3.8, §11 E3/E4). */
    data object Empty : UiState<Nothing>

    /**
     * Non-2xx or transport failure; every field feeds the §3.8 `ErrorPanel` and nothing else.
     *
     * @param message contract `error.message`, displayed verbatim (FR-25, §11 E6)
     * @param retryable always true today — FR-25 requires a retry affordance on every error
     * @param code §3 wire code for the panel's code line; empty for a transport failure,
     *   where the panel shows the localised `erro.codigo_offline` instead (§3.8)
     * @param offline true only for [ApiError.Network] — the one case the code itself localises
     * @param details `error.details[]` (§3), rendered as `field › message` lines (§11 E7)
     */
    data class Error(
        val message: String,
        val retryable: Boolean = true,
        val code: String = "",
        val offline: Boolean = false,
        val details: List<ErrorDetail> = emptyList(),
    ) : UiState<Nothing>
}

/** The §3.10 footer of a paginated ledger. */
sealed interface Footer {
    /** Nothing pending; more pages may exist. */
    data object Idle : Footer

    /** Next page in flight — the one inline 24dp spinner, no skeleton cascade (§3.10). */
    data object Loading : Footer

    /** Terminal: `data: []` past the last page, or the current page is the last (§3.10). */
    data object End : Footer

    /**
     * A page load failed while earlier content stays on screen (design §11 E11). Carries the
     * contract error so the footer can show its message and a retry without a full-page wipe.
     */
    data class Failed(val error: UiState.Error) : Footer
}

/**
 * Page context of a [UiState.Success] list payload (contract §2 `meta.pagination`).
 *
 * @param number current 1-based page
 * @param total `total_pages`; 0 means the query matched nothing → `EmptyPanel`, not a counter
 * @param items `total_items`, for the results sentence
 * @param footer current footer state
 */
data class Page(
    val number: Int,
    val total: Int,
    val items: Int,
    val footer: Footer = Footer.Idle,
) {
    /** Auto-load trigger: more pages exist beyond [number] (§3.10). */
    val hasMore: Boolean get() = number < total

    /** The same context with a different [footer]. */
    fun withFooter(footer: Footer): Page = copy(footer = footer)

    companion object {
        /** Maps the envelope block onto page context, `null` for non-list payloads. */
        fun of(pagination: Pagination?): Page? = pagination?.let {
            Page(number = it.page, total = it.totalPages, items = it.totalItems)
        }
    }
}

/**
 * Maps an [ApiError] onto the [UiState.Error] branch (STYLE §4): contract code and details are
 * preserved for the §3.8 panel, a transport failure is flagged offline, and the safe fallback
 * message is what [ApiError.message] already carries.
 */
fun ApiError.toUiError(): UiState.Error = UiState.Error(
    message = message,
    code = if (this is ApiError.Network) "" else code.wireValue,
    offline = this is ApiError.Network,
    details = details,
)

/** The rows carried by a list state: the Success payload, empty for every other branch. */
fun <T> UiState<List<T>>.rowsOrEmpty(): List<T> = (this as? UiState.Success)?.data.orEmpty()

/** The single record carried by a detail state, or null while it is loading or failing. */
fun <T> UiState<T>.recordOrNull(): T? = (this as? UiState.Success)?.data

/** The error branch of any state, or null — a delegated state property cannot smart-cast. */
fun <T> UiState<T>.errorOrNull(): UiState.Error? = this as? UiState.Error
