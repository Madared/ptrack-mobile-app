package net.ptrack.app.iniciativas

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import net.ptrack.app.core.AppGraph
import net.ptrack.app.core.ListViewModel
import net.ptrack.shared.api.QueryParams
import net.ptrack.shared.model.Iniciativa

/**
 * The Iniciativas ledger — the home destination (FR-21, FR-25, FR-33): `GET /iniciativas`, most
 * recent activity first, with title/number search via `?q=`, the `tipo` and `estado` facets
 * published by `meta.filters` (§5.9) and the app-bar `legislatura_id`.
 *
 * The facet values are never hard-coded: `Limpar` and the chips appear only for what the
 * service actually published, so a catalogue that grows during historical backfill needs no app
 * change (§8.7, contract §5.9, §11 D6).
 *
 * @param graph the composition root
 * @param saved this screen's saved-state bag
 */
class IniciativasViewModel(graph: AppGraph, saved: SavedStateHandle) : ListViewModel<Iniciativa>(graph, saved) {

    private val tipo = facet(KEY_TIPO)
    private val estado = facet(KEY_ESTADO)

    /** Active `tipo` facet, for the chip label. */
    val selectedTipo: String? get() = tipo.value

    /** Active `estado` facet, for the chip label. */
    val selectedEstado: String? get() = estado.value

    init {
        graph.catalogues.refresh()
        viewModelScope.launch { graph.catalogues.selected.collect { reload() } }
        reload()
    }

    /** Chooses or clears (`Todos`) the `tipo` facet. */
    fun selectTipo(value: String?) {
        tipo.value = value
        reload()
    }

    /** Chooses or clears (`Todos`) the `estado` facet. */
    fun selectEstado(value: String?) {
        estado.value = value
        reload()
    }

    override suspend fun load(params: QueryParams) = graph.api.iniciativas(params)

    override fun facets(): QueryParams = QueryParams(
        legislaturaId = graph.catalogues.selected.value,
        tipo = tipo.value,
        estado = estado.value,
    )

    override fun hasActiveFacet(): Boolean = tipo.value != null || estado.value != null

    override fun dropFacets() {
        tipo.value = null
        estado.value = null
    }

    private companion object {
        const val KEY_TIPO = "iniciativas.tipo"
        const val KEY_ESTADO = "iniciativas.estado"
    }
}
