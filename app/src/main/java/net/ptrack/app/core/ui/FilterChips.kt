package net.ptrack.app.core.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.foundation.clickable
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import net.ptrack.app.core.string
import net.ptrack.app.core.ui.theme.LocalPtrackTokens
import net.ptrack.app.core.ui.theme.PtrackMotion
import net.ptrack.app.core.ui.theme.PtrackShape
import net.ptrack.app.core.ui.theme.PtrackSizes
import net.ptrack.app.core.ui.theme.PtrackSpacing
import net.ptrack.app.core.ui.theme.PtrackType

/**
 * One facet of a filter row (§3.4): the chip is a single-select control whose label is the
 * localized facet name plus the selected value, and whose option list always comes from the
 * service — never from a hard-coded array (§8.7, §11 D6).
 *
 * @param facetKey registry key of the facet label (`filter.partido`, `filter.tipo`, …)
 * @param selected the value on the wire, or `null` for "Todos" (the facet is absent from the
 *   request, contract §2)
 * @param enabled false while the catalogue has not loaded: 40% alpha and non-interactive (§3.4)
 */
@Composable
fun FilterChip(
    facetKey: String,
    selected: String?,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val tokens = LocalPtrackTokens.current
    // A selected facet value is record content (serif); the `Todos` reset is our chrome word (§8.2).
    val isRecord = selected != null
    val value = selected ?: string("filter.todos")
    val statement = string(facetKey) + ", " + value
    Box(
        modifier = modifier
            .height(PtrackSizes.ChipVisual)
            .defaultMinSize(minWidth = PtrackSizes.AlvoToque)
            .border(
                width = if (selected == null) PtrackSizes.Filete else PtrackSizes.ControloSelecionado,
                color = if (selected == null) tokens.reguaForte else tokens.selo,
                shape = PtrackShape.RaioChip,
            )
            .then(
                if (!enabled) Modifier.semantics { contentDescription = statement } else Modifier
                    .clickable(role = Role.DropdownList, enabled = enabled, onClick = onOpen)
                    .semantics(mergeDescendants = true) { contentDescription = statement },
            )
            .padding(horizontal = PtrackSpacing.Esp3),
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(
            // §3.4 disabled state: catalogues not loaded yet means 40% alpha as well as no click.
            modifier = Modifier.alpha(if (enabled) 1f else PtrackMotion.Dimmed),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(PtrackSpacing.Esp1),
        ) {
            if (selected != null) GlyphMark(Glyph.Check, tokens.selo, PtrackSizes.GlyphCampo)
            Text(text = string(facetKey), style = PtrackType.Etiqueta, color = if (selected == null) tokens.tintaSuave else tokens.tinta)
            Text(
                text = value,
                style = if (isRecord) PtrackType.EtiquetaRegisto else PtrackType.Etiqueta,
                color = if (isRecord) tokens.tinta else tokens.tintaSuave,
            )
            GlyphMark(Glyph.Selector, tokens.tintaSuave, PtrackSizes.GlyphCampo)
        }
    }
}

/**
 * The §3.4 filter row: horizontally scrolling chips plus the `Limpar` chip, which appears only
 * when at least one facet is active and never clears the search text (§11 D7).
 *
 * @param active true when any facet is set — the only condition that shows `Limpar`
 */
@Composable
fun FilterChipRow(
    facets: List<@Composable () -> Unit>,
    active: Boolean,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (facets.isEmpty()) return
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(PtrackSizes.LinhaFiltros)
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = PtrackSpacing.Esp4),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(PtrackSpacing.Esp2),
    ) {
        facets.forEach { it() }
        if (active) TextAction(label = string("filter.clear"), onClick = onClear)
    }
}

/**
 * design.md §3.4 filter sheet: a `ModalBottomSheet` capped at 75% of the window, a
 * `RaioSheet` top-only radius, a 1dp `ReguaForte` top rule instead of a shadow, a title in
 * `TituloEstado` scale and a single-select radio list at 56dp rows.
 *
 * Filter values are record content, so they render in PT Serif (§8.2) with the localized facet
 * label above; parties also show `name` in `Meta` under the `acronym`.
 *
 * @param titleKey registry key of the sheet title
 * @param options the catalogue from the service, in the order the service published it
 * @param onPick the chosen value, or `null` for "Todos"
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterSheet(
    titleKey: String,
    options: List<FilterOption>,
    onPick: (String?) -> Unit,
    onDismiss: () -> Unit,
    selected: String? = null,
    sheetState: SheetState = rememberModalBottomSheetState(),
) {
    val tokens = LocalPtrackTokens.current
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, shape = PtrackShape.RaioSheet, containerColor = tokens.superficie) {
        Column(modifier = Modifier.padding(bottom = PtrackSpacing.Esp4)) {
            Text(
                text = string(titleKey),
                style = PtrackType.TituloEstado,
                color = tokens.tinta,
                modifier = Modifier.padding(horizontal = PtrackSpacing.Esp4, vertical = PtrackSpacing.Esp3),
            )
            ControlRule()
            SheetRow(value = null, label = string("filter.todos"), detail = null, selected = selected == null, onPick = onPick)
            options.forEach { option ->
                SheetRow(value = option.value, label = option.label, detail = option.detail, selected = option.value == selected, onPick = onPick)
            }
        }
    }
}

/** One sheet row: 56dp, chrome label + serif value (§3.4). */
@Composable
private fun SheetRow(
    value: String?,
    label: String,
    detail: String?,
    selected: Boolean,
    onPick: (String?) -> Unit,
) {
    val tokens = LocalPtrackTokens.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = PtrackSizes.LinhaSheet)
            .clickable(role = Role.RadioButton) { onPick(value) }
            .padding(horizontal = PtrackSpacing.Esp4, vertical = PtrackSpacing.Esp2),
        verticalArrangement = Arrangement.spacedBy(PtrackSpacing.Esp1),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(PtrackSpacing.Esp2)) {
            if (selected) GlyphMark(Glyph.Check, tokens.selo, PtrackSizes.GlyphCampo)
            // the `Todos` reset row (no value) is chrome; option values are record spans (§8.2)
            Text(
                text = label,
                style = if (value == null) PtrackType.Etiqueta else PtrackType.EtiquetaRegisto,
                color = if (value == null) tokens.tintaSuave else tokens.tinta,
            )
        }
        // a party's full `name` is a record span (§7.7), so it keeps the serif at Meta size (§1.3)
        detail?.let { Text(text = it, style = PtrackType.MetaRegisto, color = tokens.tintaSuave) }
        HairlineRule()
    }
}

/**
 * A sheet option: the wire value plus its record label, and an optional chrome detail.
 *
 * @param value the opaque filter value sent back verbatim (contract §2, AD-6)
 * @param label the record string displayed (never translated, NFR-11)
 * @param detail secondary line — a party's full `name`, a legislature's Roman numeral
 */
data class FilterOption(val value: String, val label: String, val detail: String? = null)
