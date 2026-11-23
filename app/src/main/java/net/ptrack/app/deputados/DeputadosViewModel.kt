package net.ptrack.app.deputados

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import net.ptrack.app.core.AppGraph
import net.ptrack.app.core.ListViewModel
import net.ptrack.shared.api.QueryParams
import net.ptrack.shared.model.Deputado

/**
 * The Deputados ledger (FR-21, FR-25, FR-33): `GET /deputados` across legislatures, with the
 * `partido_id` facet, the app-bar `legislatura_id` and `?q=` name search combined into one
 * request (§11 D4), auto-loaded pages (§3.10) and the §3.8 state family.
 *
 * Search is server-side only: `meta.filters.deputados_searchable_fields` publishes `name`
 * (§5.9) and no loaded page is ever filtered locally (AD-11, §11 D3).
 *
 * @param graph the composition root
 * @param saved this screen's saved-state bag, which restores query and facet
 */
class DeputadosViewModel(graph: AppGraph, saved: SavedStateHandle) : ListViewModel<Deputado>(graph, saved) {

    private val partidoId = facet(KEY_PARTIDO)

    /** The active `partido_id`, for the chip label. */
    val selectedPartido: String? get() = partidoId.value

    init {
        graph.catalogues.refresh()
        // The app-bar selector owns the legislature facet: one source of truth for both lists.
        viewModelScope.launch { graph.catalogues.selected.collect { reload() } }
        reload()
    }

    /** Chooses or clears (`Todos`) the party facet; `page` resets through [reload] (§11 D5). */
    fun selectPartido(id: String?) {
        partidoId.value = id
        reload()
    }

    override suspend fun load(params: QueryParams) = graph.api.deputados(params)

    override fun facets(): QueryParams = QueryParams(legislaturaId = graph.catalogues.selected.value, partidoId = partidoId.value)

    override fun hasActiveFacet(): Boolean = partidoId.value != null

    override fun dropFacets() {
        partidoId.value = null
    }

    private companion object {
        const val KEY_PARTIDO = "deputados.partido_id"
    }
}
