package net.ptrack.app.iniciativas.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import net.ptrack.app.core.AppGraph
import net.ptrack.app.core.LocalAppGraph
import net.ptrack.app.core.RecordDate
import net.ptrack.app.core.RecordTitles
import net.ptrack.app.core.UiState
import net.ptrack.app.core.recordOrNull
import net.ptrack.app.core.appViewModel
import net.ptrack.app.core.rememberLocale
import net.ptrack.app.core.string
import net.ptrack.app.core.ui.ChromeKind
import net.ptrack.app.core.ui.ChromeText
import net.ptrack.app.core.ui.DetailSection
import net.ptrack.app.core.ui.DetailTitle
import net.ptrack.app.core.ui.Disclosure
import net.ptrack.app.core.ui.ErrorPanel
import net.ptrack.app.core.ui.EventTimeline
import net.ptrack.app.core.ui.LegislatureBadge
import net.ptrack.app.core.ui.LoadingState
import net.ptrack.app.core.ui.MoreAuthorsDisclosure
import net.ptrack.app.core.ui.RecordBadge
import net.ptrack.app.core.ui.RecordKind
import net.ptrack.app.core.ui.RecordValue
import net.ptrack.app.core.ui.SourceLink
import net.ptrack.app.core.ui.VoteBoard
import net.ptrack.app.core.ui.theme.PtrackSpacing
import net.ptrack.app.iniciativas.IniciativaDetailViewModel
import net.ptrack.app.navigation.PtrackTopBar
import net.ptrack.app.navigation.TopBarTitle
import net.ptrack.shared.model.Iniciativa
import net.ptrack.shared.model.IniciativaDetail
import net.ptrack.shared.model.VotesSummary

/**
 * design.md §2.3(4) — the iniciativa record (FR-21): full unclamped title, `tipo`/`estado` and
 * mandate badges, authors, the event timeline, the plenary board, the roll-call and the source
 * link. The app bar shows the record's own number in serif and no selector (§2.1, §11 C3).
 *
 * The board is this screen's one bold move and its one orchestrated motion (§4, §5). The
 * roll-call arrives as the [rollCall] slot from the `votos` slice, so no feature imports another
 * (STYLE §2 arrows). Sections the record does not publish are omitted, never zero-filled —
 * no events means no timeline (§3.7), no `votes_summary` means no board (§3.6, §11 B7/B8).
 *
 * @param id opaque iniciativa id, never parsed (AD-6)
 * @param onBack returns to the ledger with its filters, search and scroll intact (§11 E8)
 * @param rollCall the paginated nominal list, whose rows open a deputado (§11 C7)
 */
@Composable
fun IniciativaDetailScreen(id: String, onBack: () -> Unit, rollCall: @Composable (String) -> Unit) {
    val graph = LocalAppGraph.current
    val vm = appViewModel("iniciativa-$id", graph) { g, saved -> IniciativaDetailViewModel(g, saved) }
    val state by vm.state.collectAsState()
    LaunchedEffect(id) { vm.load(id) }

    Scaffold(topBar = {
        PtrackTopBar(TopBarTitle.record(state.recordOrNull()?.let { RecordTitles.initiativeNumber(it.iniciativa.title) }), onBack = onBack)
    }) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            when (state) {
                is UiState.Loading -> LoadingState(rowCount = 4)

                is UiState.Error -> ErrorPanel(
                    state = state as UiState.Error,
                    onRetry = vm::retry,
                    secondary = string("nav.back") to onBack,
                )

                is UiState.Empty -> ChromeText(string("erro.corpo_404"), ChromeKind.Body, Modifier.padding(PtrackSpacing.Esp4))

                is UiState.Success -> state.recordOrNull()?.let { Body(it, graph, id, rollCall) }
            }
        }
    }
}

@Composable
private fun Body(detail: IniciativaDetail, graph: AppGraph, id: String, rollCall: @Composable (String) -> Unit) {
    val record = detail.iniciativa
    DetailTitle(title = record.title, badges = { Badges(record, graph) })

    if (detail.events.isNotEmpty()) {
        DetailSection(labelKey = "screen.iniciativa.eventos") { EventTimeline(detail.events) }
    }
    AuthorsBlock(record)
    detail.votesSummary?.let { summary -> RollCallBlock(summary, id, rollCall) }
    SourceLink(url = record.sourceUrl, labelKey = "fonte.ligacao", modifier = Modifier.padding(PtrackSpacing.Esp4))
}

/** §2.3(4) badges: `tipo`/`estado` stay ink (§8.3); the numeral is read from `/legislaturas` (AD-6). */
@Composable
private fun Badges(record: Iniciativa, graph: AppGraph) {
    RecordBadge(record.tipo)
    RecordBadge(record.estado)
    LegislatureBadge(graph.catalogues.number(record.legislaturaId), inline = true)
    record.lastEventDate?.let { ChromeText(RecordDate.format(it, "data.formato", rememberLocale()), ChromeKind.MetaTabular) }
}

/**
 * §2.3(4) Votação nominal: the board, then `Lista nominal (n) ›` which expands the paginated
 * roll-call **in place** (§3.6 item 4). `n` is the sum of the five published counts — the
 * votantes figure — never an invented chamber size (§3.6, §11 B9, §12.1).
 */
@Composable
private fun RollCallBlock(summary: VotesSummary, id: String, rollCall: @Composable (String) -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    DetailSection(labelKey = "screen.iniciativa.votacao") {
        VoteBoard(summary = summary)
        Disclosure(
            label = string("votacao.lista_disclosure", summary.votantes),
            onToggle = { expanded = !expanded },
            modifier = Modifier.padding(start = PtrackSpacing.Esp4),
        )
    }
    if (expanded) rollCall(id)
}

/**
 * §2.3(4) Autores: record names in `CorpoRegisto`, two visible, the rest behind a disclosure that
 * expands in place (§7.2 `authors.mais`). An empty author list omits the whole block (§8.19).
 */
@Composable
private fun AuthorsBlock(record: Iniciativa) {
    if (record.authors.isEmpty()) return
    var expanded by rememberSaveable { mutableStateOf(false) }
    val shown = if (expanded) record.authors else record.authors.take(2)
    DetailSection(labelKey = "screen.iniciativa.autores") {
        shown.forEach { author -> RecordValue(text = "${author.name} (${author.partyAcronym})", kind = RecordKind.Body) }
        val hidden = record.authors.size - shown.size
        if (hidden > 0) MoreAuthorsDisclosure(hidden = hidden, onToggle = { expanded = true })
    }
}

/** Denominator of the disclosure label: the five §4 counts summed, i.e. the recorded votantes. */
private val VotesSummary.votantes: Int get() = favorable + against + abstention + absent + other
