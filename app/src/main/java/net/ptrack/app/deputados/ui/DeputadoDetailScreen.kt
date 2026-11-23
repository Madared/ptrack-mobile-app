package net.ptrack.app.deputados.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import net.ptrack.app.core.LocalAppGraph
import net.ptrack.app.core.RecordTitles
import net.ptrack.app.core.UiState
import net.ptrack.app.core.recordOrNull
import net.ptrack.app.core.appViewModel
import net.ptrack.app.core.string
import net.ptrack.app.core.ui.ChromeText
import net.ptrack.app.core.ui.ChromeKind
import net.ptrack.app.core.ui.DetailTitle
import net.ptrack.app.core.ui.ErrorPanel
import net.ptrack.app.core.ui.LegislatureBadge
import net.ptrack.app.core.ui.LoadingState
import net.ptrack.app.core.ui.PartyBadge
import net.ptrack.app.core.ui.RecordValue
import net.ptrack.app.core.ui.RecordKind
import net.ptrack.app.core.ui.SourceLink
import net.ptrack.app.core.ui.theme.PtrackSpacing
import net.ptrack.app.deputados.DeputadoDetailViewModel
import net.ptrack.app.navigation.PtrackTopBar
import net.ptrack.app.navigation.TopBarTitle

/**
 * design.md §2.3(2) — the deputado record: identity, the AR biography link (`source_url`,
 * §5.4) and the paginated vote history below the section rule.
 *
 * The app bar shows the record's own surname in serif, not our label, and carries no
 * legislature selector — a record belongs to whichever legislature its fields say (§2.1,
 * §11 C3). An unknown id renders the 404 panel with a working back action (§11 C10).
 *
 * @param id opaque record id, never parsed (AD-6)
 * @param onBack returns to the ledger, keeping its filters and scroll context (§11 E8)
 * @param votesSection the `votos` slice injected by navigation, so no feature imports another
 */
@Composable
fun DeputadoDetailScreen(id: String, onBack: () -> Unit, votesSection: @Composable (String) -> Unit) {
    val graph = LocalAppGraph.current
    val vm = appViewModel("deputado-$id", graph) { g, saved -> DeputadoDetailViewModel(g, saved) }
    val state by vm.state.collectAsState()
    LaunchedEffect(id) { vm.load(id) }
    val record = state.recordOrNull()

    Scaffold(topBar = { PtrackTopBar(TopBarTitle.record(record?.let { RecordTitles.surname(it.name) }), onBack = onBack) }) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            when (state) {
                is UiState.Loading -> LoadingState(rowCount = 3)

                is UiState.Error -> ErrorPanel(
                    state = state as UiState.Error,
                    onRetry = vm::retry,
                    secondary = string("nav.back") to onBack,
                )

                is UiState.Empty -> ChromeText(string("erro.corpo_404"), ChromeKind.Body, Modifier.padding(PtrackSpacing.Esp4))

                is UiState.Success -> {
                    DetailTitle(title = record?.name.orEmpty(), badges = { Badges(record, graph) })
                    SourceLink(
                        url = record?.sourceUrl,
                        labelKey = "fonte.ligacao",
                        modifier = Modifier.padding(horizontal = PtrackSpacing.Esp4),
                    )
                    votesSection(id)
                }
            }
        }
    }
}

/** Identity rail: `PartyBadge` + `constituency` + the mandate badge from the record's own id. */
@Composable
private fun Badges(record: net.ptrack.shared.model.Deputado?, graph: net.ptrack.app.core.AppGraph) {
    PartyBadge(record?.party?.acronym)
    record?.constituency?.let { RecordValue(it, RecordKind.Meta) }
    LegislatureBadge(record?.let { graph.catalogues.number(it.legislaturaId) }, inline = true)
}
