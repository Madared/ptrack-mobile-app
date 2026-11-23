package net.ptrack.app.iniciativas.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import net.ptrack.app.core.AppGraph
import net.ptrack.app.core.LocalAppGraph
import net.ptrack.app.core.RomanNumerals
import net.ptrack.app.core.UiState
import net.ptrack.app.navigation.ScreenFrame
import net.ptrack.app.navigation.TopBarTitle
import net.ptrack.app.core.string
import net.ptrack.app.core.rowsOrEmpty
import net.ptrack.app.core.appViewModel
import net.ptrack.app.core.ui.ChromeKind
import net.ptrack.app.core.ui.ChromeText
import net.ptrack.app.core.ui.FacetControl
import net.ptrack.app.core.ui.FilterChipRow
import net.ptrack.app.core.ui.FilterOption
import net.ptrack.app.core.ui.IniciativaRow
import net.ptrack.app.core.ui.ListStates
import net.ptrack.app.core.ui.ListScaffold
import net.ptrack.app.core.ui.PageCounter
import net.ptrack.app.core.ui.theme.PtrackSpacing
import net.ptrack.app.iniciativas.IniciativasViewModel
import net.ptrack.shared.model.Iniciativa
import net.ptrack.shared.model.IniciativaFilterValues

/**
 * design.md §2.3(3) — the home ledger (FR-21, FR-33): title/number search into `?q=`, the
 * `tipo` and `estado` facets published by `meta.filters` (§5.9), the app-bar `legislatura_id`,
 * two-line record rows with the date in the right rail, and the §3.8 state family.
 *
 * The one bold move here is the two-line record row with its right-aligned date rail (§4);
 * `estado` carries no hue because its vocabulary differs across legislatures and grows during
 * backfill (§8.3, §11 B8).
 */
@Composable
fun IniciativasScreen(onOpenIniciativa: (String) -> Unit) {
    val graph = LocalAppGraph.current
    val vm = appViewModel(KEY, graph) { g, saved -> IniciativasViewModel(g, saved) }
    val state by vm.state.collectAsState()
    val text by vm.searchText.collectAsState()
    val catalogues by graph.catalogues.filterValues.collectAsState()
    val selectedLegislature by graph.catalogues.selected.collectAsState()
    val rows = state.rowsOrEmpty()

    ScreenFrame(TopBarTitle.wordmark()) { padding ->
    ListScaffold(
        modifier = Modifier.padding(padding),
        state = state,
        rows = rows,
        searchText = text,
        onSearchChange = vm.search::onChange,
        onSearchSubmit = vm.search::submit,
        placeholderKey = "search.iniciativas.placeholder",
        labelKey = "screen.iniciativas.title",
        chips = { FilterArea(vm, catalogues, graph, selectedLegislature) },
        row = { item -> IniciativaRow(item = item, onOpen = { onOpenIniciativa(item.id) }) },
        footer = { page -> PageCounter(page) },
        transitionKey = vm.appliedQueryKey,
        panel = { Panel(it, vm, graph) },
        onRefresh = vm::refresh,
        onLoadMore = vm::loadNext,
        onRetry = vm::retry,
    )
    }
}

/** §3.8 panel family for this ledger, echoing the typed title or number (§11 E4). */
@Composable
private fun Panel(state: UiState<List<Iniciativa>>, vm: IniciativasViewModel, graph: AppGraph) {
    ListStates(
        state = state,
        query = vm.searchQuery,
        emptyTitleKey = "vazio.iniciativas.titulo",
        emptyBodyKey = "vazio.iniciativas.corpo",
        hintKey = "vazio.iniciativas.dica",
        clearLabelKey = "filter.clear",
        onRetry = vm::retry,
        onClearFilters = vm::clearFacets,
    )
}

/**
 * The sticky filter zone. Chips exist only for what the service published (§8.7): an absent or
 * empty `meta.filters` catalogue means no chip and the §7.5 "filters unavailable" line instead,
 * with the list still usable (§11 D6, contract §5.9).
 */
@Composable
private fun FilterArea(
    vm: IniciativasViewModel,
    catalogues: IniciativaFilterValues?,
    graph: AppGraph,
    selectedLegislature: String?,
) {
    val chips = facetChips(vm, catalogues, graph, selectedLegislature)
    Column {
        if (chips.isNotEmpty()) {
            FilterChipRow(
                facets = chips,
                active = vm.hasActiveFacet() || selectedLegislature != null,
                onClear = {
                    vm.clearFacets()
                    graph.catalogues.select(null)
                },
            )
        } else {
            Column(modifier = Modifier.padding(PtrackSpacing.Esp4)) {
                ChromeText(text = string("vazio.meta.titulo"), kind = ChromeKind.PanelTitle)
                ChromeText(text = string("vazio.meta.corpo"), kind = ChromeKind.Meta)
            }
        }
    }
}

@Composable
private fun facetChips(
    vm: IniciativasViewModel,
    catalogues: IniciativaFilterValues?,
    graph: AppGraph,
    selectedLegislature: String?,
): List<@Composable () -> Unit> {
    val chips = mutableListOf<@Composable () -> Unit>()
    val legislatures by graph.catalogues.legislatures.collectAsState()
    if (!catalogues?.tipo.isNullOrEmpty()) {
        chips += {
            FacetControl(
                facetKey = "filter.tipo",
                titleKey = "filter.sheet.tipo.title",
                options = catalogues.orEmptyTipo().map { FilterOption(value = it, label = it) },
                selected = vm.selectedTipo,
                onPick = vm::selectTipo,
                labelOf = { it },
            )
        }
    }
    if (!catalogues?.estado.isNullOrEmpty()) {
        chips += {
            FacetControl(
                facetKey = "filter.estado",
                titleKey = "filter.sheet.estado.title",
                options = catalogues.orEmptyEstado().map { FilterOption(value = it, label = it) },
                selected = vm.selectedEstado,
                onPick = vm::selectEstado,
                labelOf = { it },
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
                labelOf = { id -> legislatures.find { legislature -> legislature.id == id }?.let { RomanNumerals.of(it.number) } },
            )
        }
    }
    return chips
}

/** §8 tolerance: a half-populated `filters` block reads as an empty catalogue, never a crash. */
private fun IniciativaFilterValues?.orEmptyTipo(): List<String> = this?.tipo.orEmpty()

private fun IniciativaFilterValues?.orEmptyEstado(): List<String> = this?.estado.orEmpty()

private const val KEY = "net.ptrack.app.iniciativas"
