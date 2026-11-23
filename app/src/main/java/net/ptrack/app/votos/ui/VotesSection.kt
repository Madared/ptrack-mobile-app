package net.ptrack.app.votos.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import net.ptrack.app.core.LocalAppGraph
import net.ptrack.app.core.Page
import net.ptrack.app.core.UiState
import net.ptrack.app.core.rowsOrEmpty
import net.ptrack.app.core.appViewModel
import net.ptrack.app.core.string
import net.ptrack.app.core.ui.ChromeKind
import net.ptrack.app.core.ui.ChromeText
import net.ptrack.app.core.ui.DetailSection
import net.ptrack.app.core.ui.EmptyPanel
import net.ptrack.app.core.ui.ErrorPanel
import net.ptrack.app.core.ui.Ledger
import net.ptrack.app.core.ui.LoadingState
import net.ptrack.app.core.ui.PageCounter
import net.ptrack.app.core.ui.VoteRow
import net.ptrack.app.core.ui.theme.PtrackSpacing
import net.ptrack.app.votos.VoteSource
import net.ptrack.app.votos.VotosViewModel
import net.ptrack.shared.model.VoteRecord
import net.ptrack.shared.model.VotoDeputado
import net.ptrack.shared.model.VotoIniciativa

/**
 * design.md §2.3(2) — the vote history inside a deputado record — and §2.3(4) — the roll-call
 * inside an iniciativa record. One component serves both: they are the same §3.1 vote-row
 * variant, and which endpoint feeds it is the only difference.
 *
 * Navigation hands this in as a slot, so the `deputados` and `iniciativas` slices never import
 * this feature and this one imports neither of them (STYLE §2 arrows). Rows navigate; the chip
 * inside a row is inert (§3.5, §11 C6/C7). Server order is never re-sorted or filtered — §5.8
 * publishes `deputado_name` asc and the client respects it (§3.6, §8.11, AD-11).
 *
 * @param id opaque id of the owner record (deputado or iniciativa), never parsed (AD-6)
 * @param source which §5 endpoint feeds the ledger
 * @param onOpenRecord opens the iniciativa that was voted on, or the deputado who voted
 * @param labelKey registry key of a section label of its own. The deputado record passes
 *   `screen.deputado.votos`; the iniciativa record passes none, because the roll-call belongs to
 *   the `Votação nominal` section the board already opened (§2.3(4))
 */
@Composable
fun VotesSection(
    id: String,
    source: VoteSource,
    onOpenRecord: (String) -> Unit,
    labelKey: String? = null,
) {
    val graph = LocalAppGraph.current
    val vm = appViewModel("votos-$source-$id", graph) { g, saved -> VotosViewModel(g, saved) }
    val state by vm.state.collectAsState()
    LaunchedEffect(id, source) { vm.load(id, source) }
    val rows = state.rowsOrEmpty()

    val ledger: @Composable () -> Unit = {
        Ledger(
            state = state,
            rows = rows,
            onLoadMore = vm::loadNext,
            onRetry = vm::retry,
            row = { record -> VoteRowOf(record, onOpenRecord) },
            footer = { page -> VotesHeader(page, state) },
            panel = { Panel(it, source, vm) },
        )
    }
    val key = labelKey
    if (key == null) ledger() else DetailSection(labelKey = key) { ledger() }
}

/** §2.3(2) header line: `N votos registados` on the left, the page counter in the right rail. */
@Composable
private fun VotesHeader(page: Page?, state: UiState<List<VoteRecord>>) {
    if (state !is UiState.Success) return
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = PtrackSpacing.Esp4, vertical = PtrackSpacing.Esp2),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ChromeText(text = string("voto.total", page?.items ?: 0), kind = ChromeKind.Meta)
        PageCounter(page)
    }
}

@Composable
private fun VoteRowOf(record: VoteRecord, onOpenRecord: (String) -> Unit) {
    when (record) {
        is VotoDeputado -> VoteRow(
            title = record.iniciativaTitle,
            partyAcronym = null,
            vote = record,
            onOpen = { onOpenRecord(record.iniciativaId) },
        )

        is VotoIniciativa -> VoteRow(
            title = record.deputadoName,
            partyAcronym = record.partyAcronym,
            vote = record,
            onOpen = { onOpenRecord(record.deputadoId) },
        )
    }
}

/**
 * Vote-ledger states (§3.8). An empty history is not an error: "Sem votos registados" for a
 * mandate, "Sem votação nominal" for an iniciativa that never had a roll-call (§7.5, §8.18).
 */
@Composable
private fun Panel(state: UiState<List<VoteRecord>>, source: VoteSource, vm: VotosViewModel) {
    when (state) {
        is UiState.Loading -> LoadingState()

        is UiState.Empty -> EmptyPanel(
            titleKey = if (source == VoteSource.Deputado) "vazio.deputados.votos" else "vazio.iniciativa.votos",
            body = string(if (source == VoteSource.Deputado) "vazio.deputados.votos.corpo" else "vazio.iniciativa.votos.corpo"),
        )

        is UiState.Error -> ErrorPanel(state = state, onRetry = vm::retry)

        is UiState.Success -> Unit
    }
}
