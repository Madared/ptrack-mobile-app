package net.ptrack.app.deputados.ui

import androidx.compose.runtime.getValue
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.runtime.collectAsState
import net.ptrack.app.core.AppGraph
import net.ptrack.app.core.LocalAppGraph
import net.ptrack.app.core.RomanNumerals
import net.ptrack.app.core.UiState
import net.ptrack.app.core.rowsOrEmpty
import net.ptrack.app.core.appViewModel
import net.ptrack.app.core.string
import net.ptrack.app.navigation.ScreenFrame
import net.ptrack.app.navigation.TopBarTitle
import net.ptrack.app.core.ui.DeputadoRow
import net.ptrack.app.core.ui.FacetControl
import net.ptrack.app.core.ui.FilterChipRow
import net.ptrack.app.core.ui.FilterOption
import net.ptrack.app.core.ui.ListStates
import net.ptrack.app.core.ui.ListScaffold
import net.ptrack.app.core.ui.PageCounter
import net.ptrack.app.deputados.DeputadosViewModel
import net.ptrack.shared.model.Deputado
import net.ptrack.shared.model.Legislatura
import net.ptrack.shared.model.Partido

/**
 * design.md §2.3(1) — the Deputados ledger: name search into `?q=` (FR-33), a `partido_id` and
 * a `legislatura_id` facet, ruled rows in server order, the page footer and the §3.8 state
 * family. Home is Iniciativas; this is the second, lookup-shaped destination (§2.2).
 *
 * A row's mandate badge comes from the row's own `legislatura_id`, never from the active filter
 * (§3.1, §11 C4), and the numeral is looked up from `/legislaturas` because AD-6 bars parsing
 * the opaque id.
 */
@Composable
fun DeputadosScreen(onOpenDeputado: (String) -> Unit) {
    val graph = LocalAppGraph.current
    val vm = appViewModel(KEY, graph) { g, saved -> DeputadosViewModel(g, saved) }
    val state by vm.state.collectAsState()
    val text by vm.searchText.collectAsState()
    val rows = state.rowsOrEmpty()

    ScreenFrame(TopBarTitle.chrome("screen.deputados.title", selector = true)) { padding ->
        ListScaffold(
            modifier = Modifier.padding(padding),
            state = state,
            rows = rows,
            searchText = text,
            onSearchChange = vm.search::onChange,
            onSearchSubmit = vm.search::submit,
            placeholderKey = "search.deputados.placeholder",
            labelKey = "screen.deputados.title",
            chips = { Chips(vm, graph) },
            row = { item -> Row(item, graph, onOpenDeputado) },
            footer = { page -> PageCounter(page) },
            transitionKey = vm.appliedQueryKey,
            panel = { Panel(it, vm, graph) },
            onRefresh = vm::refresh,
            onLoadMore = vm::loadNext,
            onRetry = vm::retry,
        )
    }
}

/**
 * One mandate row. The badge numeral is resolved from the row's own `legislatura_id` through the
 * `/legislaturas` catalogue — never from the active filter (§3.1, §11 C4) — and an id the
 * catalogue does not know omits the badge instead of inventing one (§8.19).
 */
@Composable
private fun Row(item: Deputado, graph: AppGraph, onOpenDeputado: (String) -> Unit) {
    DeputadoRow(
        item = item,
        legislatureNumber = graph.catalogues.number(item.legislaturaId),
        onOpen = { onOpenDeputado(item.id) },
    )
}

/** §3.8 panel family for this ledger, with the §7.5 copy that echoes the typed name. */
@Composable
private fun Panel(state: UiState<List<Deputado>>, vm: DeputadosViewModel, graph: AppGraph) {
    ListStates(
        state = state,
        query = vm.searchQuery,
        emptyTitleKey = "vazio.deputados.titulo",
        emptyBodyKey = "vazio.deputados.corpo",
        clearLabelKey = "vazio.deputados.acao_limpar",
        onRetry = vm::retry,
        onClearFilters = vm::clearFacets,
        extraActions = listOf(string("vazio.deputados.acao_todas") to { graph.catalogues.select(null) }),
    )
}

/** The §3.4 chip row: `Limpar` only with an active facet, and it never clears the text (D7). */
@Composable
private fun Chips(vm: DeputadosViewModel, graph: AppGraph) {
    // The catalogues are only needed by the chips, so they are collected here, not hoisted to
    // the screen (keeps the screen function inside the 30-line limit and out of the wiring).
    val parties by graph.catalogues.parties.collectAsState()
    val legislatures by graph.catalogues.legislatures.collectAsState()
    val selectedLegislature by graph.catalogues.selected.collectAsState()
    FilterChipRow(
        facets = facetControls(graph, vm, parties, legislatures, selectedLegislature),
        active = vm.hasActiveFacet() || selectedLegislature != null,
        onClear = {
            vm.clearFacets()
            graph.catalogues.select(null)
        },
    )
}

/**
 * The two v0 facets, both data-driven: party from `/partidos`, legislature from
 * `/legislaturas` (§8.7). The third chip the wireframe sketches — a constituency — appears only
 * if `/meta` ever publishes one (§12.2), which is why nothing here is hard-coded.
 */
@Composable
private fun facetControls(
    graph: AppGraph,
    vm: DeputadosViewModel,
    parties: List<Partido>,
    legislatures: List<Legislatura>,
    selectedLegislature: String?,
): List<@Composable () -> Unit> {
    val chips = mutableListOf<@Composable () -> Unit>()
    if (parties.isNotEmpty() || vm.hasActiveFacet()) {
        chips += {
            FacetControl(
                facetKey = "filter.partido",
                titleKey = "filter.sheet.partido.title",
                options = parties.map { FilterOption(value = it.id, label = it.acronym, detail = it.name) },
                selected = vm.selectedPartido,
                onPick = vm::selectPartido,
                labelOf = { id -> parties.find { it.id == id }?.acronym },
                enabled = parties.isNotEmpty(),
            )
        }
    }
    if (legislatures.isNotEmpty()) {
        chips += {
            FacetControl(
                facetKey = "filter.legislatura",
                titleKey = "legislatura.opcao.todas",
                options = legislatures.map { FilterOption(value = it.id, label = RomanNumerals.of(it.number)) },
                selected = selectedLegislature,
                onPick = { graph.catalogues.select(it) },
                labelOf = { id -> legislatures.find { it.id == id }?.let { RomanNumerals.of(it.number) } },
            )
        }
    }
    return chips
}

private const val KEY = "net.ptrack.app.deputados"
