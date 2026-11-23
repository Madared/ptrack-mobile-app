package net.ptrack.app.core

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import net.ptrack.shared.api.ApiResult
import net.ptrack.shared.api.PtrackApi
import net.ptrack.shared.model.Attribution
import net.ptrack.shared.model.IniciativaFilterValues
import net.ptrack.shared.model.Legislatura
import net.ptrack.shared.model.Partido
import net.ptrack.shared.model.ServiceMeta

/**
 * The reference catalogues every screen reads: `/legislaturas`, `/partidos` and `/meta`
 * (contract §5.1, §5.2, §5.9).
 *
 * This exists because the design bars hard-coded option lists outright (§8.7, §11 D6): filter
 * chips, the app-bar legislature selector and the mandate badges are all populated from here,
 * and a catalogue that is empty simply renders no control. Loading failures leave the previous
 * values untouched rather than clearing a control the user is looking at.
 *
 * @param api the `:shared` facade
 * @param scope a process-scoped coroutine scope owned by the composition root
 * @param onAttribution records `meta.attribution` off each successful response (FR-23)
 */
class CatalogueStore(
    private val api: PtrackApi,
    private val scope: CoroutineScope,
    private val onAttribution: (Attribution) -> Unit,
) {
    private val _legislatures = MutableStateFlow<List<Legislatura>>(emptyList())
    private val _parties = MutableStateFlow<List<Partido>>(emptyList())
    private val _filters = MutableStateFlow<IniciativaFilterValues?>(null)
    private val _meta = MutableStateFlow<ServiceMeta?>(null)
    private val _selected = MutableStateFlow<String?>(null)
    private var selectedByUser = false

    /** All ingested legislatures, `number` descending as the service returns them (§5.1). */
    val legislatures: StateFlow<List<Legislatura>> = _legislatures.asStateFlow()

    /** Parties and groups appearing in any ingested legislature (§5.2). */
    val parties: StateFlow<List<Partido>> = _parties.asStateFlow()

    /** Published `tipo`/`estado` values for the iniciativas filters (§5.9); null until loaded. */
    val filterValues: StateFlow<IniciativaFilterValues?> = _filters.asStateFlow()

    /** The full §5.9 payload: service, datasets and searchable-field lists. */
    val meta: StateFlow<ServiceMeta?> = _meta.asStateFlow()

    /**
     * The app-bar legislature selection: a `legislatura_id`, or `null` for
     * `Todas as legislaturas` — the only state in which the param is omitted (§2.1, contract §2).
     */
    val selected: StateFlow<String?> = _selected.asStateFlow()

    /** Loads the three catalogues; safe to call again on a refresh gesture (§5, F6). */
    fun refresh() {
        scope.launch { legislaturas() }
        scope.launch { partidos() }
        scope.launch { meta() }
    }

    /** Applies the user's choice; `null` means "no `legislatura_id` in the request". */
    fun select(id: String?) {
        selectedByUser = true
        _selected.value = id
    }

    /**
     * The published `number` behind an opaque `legislatura_id` (AD-6: the id is never parsed),
     * so a mandate badge and a detail title can show a Roman numeral.
     *
     * @return the number, or `null` when the catalogue does not know the id — the caller then
     *   omits the badge instead of inventing one (§8.19)
     */
    fun number(id: String?): Int? = id?.let { wanted -> _legislatures.value.find { it.id == wanted }?.number }

    private suspend fun legislaturas() {
        val result = api.legislaturas()
        if (result is ApiResult.Success) {
            onAttribution(result.meta.attribution)
            _legislatures.value = result.data
            if (!selectedByUser) _selected.value = ongoing(result.data)?.id ?: result.data.maxByOrNull { it.number }?.id
        }
    }

    private suspend fun partidos() {
        val result = api.partidos()
        if (result is ApiResult.Success) {
            onAttribution(result.meta.attribution)
            _parties.value = result.data
        }
    }

    private suspend fun meta() {
        val result = api.meta()
        if (result is ApiResult.Success) {
            onAttribution(result.meta.attribution)
            _meta.value = result.data
            _filters.value = result.data.filters.iniciativas
        }
    }

    /** The ongoing legislature: the entry whose `end_date` is null (§2.1). */
    private fun ongoing(all: List<Legislatura>): Legislatura? = all.firstOrNull { it.endDate == null }
}
