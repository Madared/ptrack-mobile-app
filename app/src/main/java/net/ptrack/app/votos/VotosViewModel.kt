package net.ptrack.app.votos

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.StateFlow
import net.ptrack.app.core.AppGraph
import net.ptrack.app.core.ListPager
import net.ptrack.app.core.UiState
import net.ptrack.shared.api.ApiResult
import net.ptrack.shared.api.QueryParams
import net.ptrack.shared.model.VoteRecord

/** Which §5 endpoint a vote ledger reads. */
enum class VoteSource {
    /** §5.5 — one deputado's vote history across all mandates. */
    Deputado,

    /** §5.8 — the roll-call of one iniciativa, ordered by the server (`deputado_name` asc). */
    Iniciativa,
}

/**
 * The paginated vote ledger both detail screens show (§3.10, FR-25).
 *
 * It is one ViewModel because the two shapes are the same object in the UI — a `VoteRecord` row
 * with a chip and a date, auto-paged, with the §3.8 states — and it differs only in which
 * facade method it calls and which record id it passes (contract §5.5 / §5.8).
 *
 * Rows are never re-sorted or filtered locally: §5.8 publishes `deputado_name` asc and the
 * client must respect that (§3.6, §8.11).
 *
 * @param graph the composition root
 * @param saved this screen's saved-state bag
 */
class VotosViewModel(private val graph: AppGraph, private val saved: SavedStateHandle) : ViewModel() {

    private val pager = ListPager<VoteRecord>(
        fetch = { params -> fetch(params) },
        onAttribution = { graph.attribution.capture(it) },
        scope = viewModelScope,
    )

    /** The ledger branch: Loading / Success(rows, page) / Empty / Error (FR-25). */
    val state: StateFlow<UiState<List<VoteRecord>>> get() = pager.state

    /** Rows currently rendered. */
    val rows: List<VoteRecord> get() = (pager.state.value as? UiState.Success)?.data.orEmpty()

    private var target: String = saved.get<String>(KEY_TARGET).orEmpty()
    private var source: VoteSource = VoteSource.valueOf(saved.get<String>(KEY_SOURCE) ?: VoteSource.Deputado.name)

    /**
     * Points the ledger at record [id] read through [from] and loads page 1.
     *
     * Called when the screen opens and again on a retry, so a rotation or a process death
     * re-issues exactly the same request (§11 E8).
     */
    fun load(id: String, from: VoteSource) {
        target = id
        source = from
        saved[KEY_TARGET] = id
        saved[KEY_SOURCE] = from.name
        pager.reload(QueryParams())
    }

    /** Auto-load trigger from the ledger (§3.10). */
    fun loadNext() = pager.loadNext()

    /** Re-issues the failed request (FR-25, §11 E8). */
    fun retry() = pager.retry()

    private suspend fun fetch(params: QueryParams): ApiResult<List<VoteRecord>> = when (source) {
        VoteSource.Deputado -> widen(graph.api.deputadoVotos(target, params))
        VoteSource.Iniciativa -> widen(graph.api.iniciativaVotos(target, params))
    }

    /**
     * Widens either row shape onto [VoteRecord] (§5.5 / §5.8). Both domain types implement it,
     * and Kotlin lists are covariant, so this re-types the envelope without reshaping a field.
     */
    private fun <T : VoteRecord> widen(result: ApiResult<List<T>>): ApiResult<List<VoteRecord>> = when (result) {
        is ApiResult.Success -> ApiResult.Success(result.data.toList(), result.meta)
        is ApiResult.Failure -> result
    }

    private companion object {
        const val KEY_TARGET = "votos.target"
        const val KEY_SOURCE = "votos.source"
    }
}
