package net.ptrack.app.core

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import net.ptrack.shared.api.ApiError
import net.ptrack.shared.api.ApiResult
import net.ptrack.shared.api.QueryParams
import net.ptrack.shared.model.Attribution

/**
 * The one pagination engine behind every ledger in the app (design §3.10, contract §2):
 * page-based loads at `page_size` 25, auto-load before the bottom, the contract's terminal
 * page rule, and the FR-25 retry that re-issues the same request.
 *
 * It is transport-agnostic — it only ever sees [ApiResult] from `:shared` — and it captures
 * `meta.attribution` off every success so the attribution bar can persist through errors
 * (FR-23, NFR-1/NFR-2, §11 F4).
 *
 * @param fetch the endpoint call for this list, bound to its `:shared` facade method
 * @param onAttribution called with `meta.attribution` of each successful response
 * @param scope the owning ViewModel's scope
 */
class ListPager<T>(
    private val fetch: suspend (QueryParams) -> ApiResult<List<T>>,
    private val onAttribution: (Attribution) -> Unit,
    private val scope: CoroutineScope,
) {
    private val _state = MutableStateFlow<UiState<List<T>>>(UiState.Loading)
    private val loaded = mutableListOf<T>()
    private var query: QueryParams = firstPageOf(QueryParams())
    private var page: Page? = null
    private var running = false

    /** Current list state; the UI renders the matching §3.8 panel for each branch. */
    val state: StateFlow<UiState<List<T>>> = _state.asStateFlow()

    /** The query in force, for the empty panel's echo and the debug/log surface. */
    val currentQuery: QueryParams get() = query

    /**
     * Starts a fresh load of [newQuery] from page 1, replacing the accumulated rows: any
     * search, filter or legislature change resets `page` (§8.11, §11 D5).
     */
    fun reload(newQuery: QueryParams = query) {
        query = firstPageOf(newQuery)
        loaded.clear()
        page = null
        _state.value = UiState.Loading
        load(query)
    }

    /** Requests the next page (called when the scroll nears the end, §3.10). */
    fun loadNext() {
        val current = page ?: return
        if (running || !current.hasMore) return
        _state.value = UiState.Success(loaded.toList(), current.withFooter(Footer.Loading))
        load(query.copy(page = current.number + 1))
    }

    /**
     * Re-issues the failed request without touching filters, search or scroll position
     * (FR-25, §11 E8): a footer failure retries that page, anything else restarts page 1.
     */
    fun retry() {
        val current = page
        if (current != null && loaded.isNotEmpty() && current.footer is Footer.Failed) {
            load(query.copy(page = current.number))
        } else {
            reload(query)
        }
    }

    private fun load(request: QueryParams) {
        running = true
        scope.launch {
            when (val result = fetch(request)) {
                is ApiResult.Success -> succeed(result, request)
                is ApiResult.Failure -> fail(result.error, request)
            }
            running = false
        }
    }

    private fun succeed(result: ApiResult.Success<List<T>>, request: QueryParams) {
        onAttribution(result.meta.attribution)
        val next = Page.of(result.meta.pagination) ?: Page(request.page, 1, result.data.size)
        loaded += result.data
        when {
            loaded.isEmpty() -> {
                page = next
                _state.value = UiState.Empty
            }

            result.data.isEmpty() -> {
                // 200 + `data: []` past page 1 is the terminal page, not an error (§3.10, E9).
                page = next.copy(footer = Footer.End)
                _state.value = UiState.Success(loaded.toList(), page)
            }

            else -> {
                page = next
                _state.value = UiState.Success(loaded.toList(), next)
            }
        }
    }

    private fun fail(error: ApiError, request: QueryParams) {
        val kept = page
        if (kept == null || loaded.isEmpty()) {
            page = Page(request.page, 0, 0, Footer.Failed(error.toUiError()))
            _state.value = error.toUiError()
            return
        }
        // §11 E11: the outage adds no content and wipes nothing — the rows stay, the
        // attribution bar keeps its last-known date, and the footer offers the retry.
        val failure = Footer.Failed(error.toUiError())
        page = kept.withFooter(failure)
        _state.value = UiState.Success(loaded.toList(), page)
    }

    private companion object {
        /** Page 1 at the §3.10 page size, never above the contract cap (§8.11). */
        fun firstPageOf(params: QueryParams) = params.copy(
            page = QueryParams.DEFAULT_PAGE,
            pageSize = QueryParams.DEFAULT_PAGE_SIZE.coerceAtMost(QueryParams.MAX_PAGE_SIZE),
        )

    }
}
