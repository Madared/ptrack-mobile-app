package net.ptrack.app.core

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import net.ptrack.shared.api.ApiResult
import net.ptrack.shared.api.QueryParams

/**
 * What the paginated lists of the app share (design §3.10, contract §2): the page engine, the
 * search field with its 300ms debounce, and the fact that the query survives process death
 * through the ViewModel's [SavedStateHandle] (§2.2, §11 C1/E8).
 *
 * Subclasses declare their own facets and hand the finished [QueryParams] to [reload]. Nothing
 * here knows what a party or an `estado` is, and nothing here filters a loaded page — every
 * result change is a network call (§8.10, AD-11, §11 D3).
 *
 * @param graph the process composition root
 * @param saved this screen's saved-state bag
 */
abstract class ListViewModel<T>(protected val graph: AppGraph, protected val saved: SavedStateHandle) : ViewModel() {

    /** Search text as typed; `null` means the `q` parameter is absent from the request. */
    protected val queryText: MutableStateFlow<String?> = facet(KEY_QUERY)

    /** The search field driver: the UI binds text and the IME submit to it (§3.3). */
    val search = QueryField(viewModelScope) { text ->
        queryText.value = text.takeIf { it.isNotBlank() }
        reload()
    }

    /** Text the search field displays. */
    val searchText get() = search.text

    /** The `q` actually in force — what an empty panel must echo back (§11 E4). */
    val searchQuery: String? get() = currentQuery.q

    /** The list branch rendered by the ledger. */
    val state get() = pager.state

    /** The full query in force, for the empty panel's echo and the saveable mirror. */
    val currentQuery: QueryParams get() = pager.currentQuery

    /** The page context of the current state, if any. */
    val page: Page? get() = (pager.state.value as? UiState.Success)?.page

    private val pager = ListPager(
        fetch = { params -> load(params) },
        onAttribution = { graph.attribution.capture(it) },
        scope = viewModelScope,
    )

    init {
        search.restore(queryText.value.orEmpty())
    }

    /** Issues one page request for this list. */
    protected abstract suspend fun load(params: QueryParams): ApiResult<List<T>>

    /** This list's facets, without `q` or `page`; combined with the query by [reload]. */
    protected abstract fun facets(): QueryParams

    /** True when at least one facet is on — the only condition that shows the `Limpar` chip (§3.4). */
    abstract fun hasActiveFacet(): Boolean

    /** Rebuilds from page 1; any search, facet or legislature change lands here (§8.11, §11 D5). */
    protected fun reload() = pager.reload(facets().copy(q = queryText.value))

    /** Clears every facet, never the search text (§3.4, §11 D7). */
    fun clearFacets() {
        dropFacets()
        reload()
    }

    /** Subclass hook: blank the facet state itself, not just the request. */
    protected abstract fun dropFacets()

    /** Re-issues the failed request in place (FR-25, §11 E8). */
    fun retry() = pager.retry()

    /** Auto-load trigger from the ledger (§3.10). */
    fun loadNext() = pager.loadNext()

    /**
     * Identity of the applied query for the §5 content fade-up: search text plus facets, never
     * the page — auto-loading the next page must not replay the animation (§5 "once").
     */
    val appliedQueryKey: Any get() = currentQuery.copy(page = 1)

    /** Pull-to-refresh: page 1 again; the attribution date advances if `data_as_of` did (§5, F6). */
    fun refresh() = reload()

    /**
     * A facet bound to the handle: reads restore after process death, writes persist, and the
     * change is what re-runs the query from page 1.
     */
    protected fun facet(key: String): MutableStateFlow<String?> {
        val flow = MutableStateFlow(saved.get<String?>(key))
        viewModelScope.launch { flow.collect { saved[key] = it } }
        return flow
    }

    private companion object {
        const val KEY_QUERY = "query.q"
    }
}
