package net.ptrack.app.core.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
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
 * design.md §3.4 chip.
 *
 * 3dp radius, `Etiqueta` size, 36dp visual / 48dp touch. Unselected: `Superficie` fill, 1dp
 * `ReguaForte`, `TintaSuave` text. Selected: `Selecao` fill, 1.5dp `VerdeSelo`, `Tinta` text,
 * leading `✓`. Disabled — catalogues not loaded yet — is 40% alpha AND non-interactive, the same
 * dim the board uses for a zero-count slot (§3.4, §1.2).
 *
 * The selected value is a RECORD span (PT Serif: `PSD`, `Em votação`, `XVII`); the `Todos` reset
 * is our chrome word, so it stays Plex Sans (§8.2). The whole chip is one merged node — the glyph
 * is decoration (§6.9) and the label carries the meaning.
 *
 * @param facetKey registry key of the facet label (`filter.partido`, `filter.tipo`, …)
 * @param selected the value on the wire, or `null` for "no facet" (parameter absent, contract §2)
 * @param onOpen opens the facet's sheet
 * @param enabled false while the catalogue is loading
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
    val isRecord = selected != null
    val value = selected ?: string("filter.todos")
    val statement = string(facetKey) + ", " + value
    Box(
        modifier = modifier
            .height(PtrackSizes.ChipVisual)
            .defaultMinSize(minWidth = PtrackSizes.AlvoToque)
            .border(
                width = if (isRecord) PtrackSizes.ControloSelecionado else PtrackSizes.Filete,
                color = if (isRecord) tokens.selo else tokens.reguaForte,
                shape = PtrackShape.RaioChip,
            )
            .then(
                if (enabled) Modifier
                    .clickable(role = Role.DropdownList, onClick = onOpen)
                    .semantics(mergeDescendants = true) { contentDescription = statement }
                else Modifier.semantics { contentDescription = statement },
            )
            .padding(horizontal = PtrackSpacing.Esp3),
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(
            modifier = Modifier.alpha(if (enabled) 1f else PtrackMotion.Dimmed),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(PtrackSpacing.Esp1),
        ) {
            if (isRecord) GlyphMark(Glyph.Check, tokens.selo, PtrackSizes.GlyphCampo)
            Text(text = string(facetKey), style = PtrackType.Etiqueta, color = if (isRecord) tokens.tinta else tokens.tintaSuave)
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
 * The §3.4 filter row: horizontally scrolling chips (the only row in the app allowed to scroll
 * sideways, §11 H1) plus the `Limpar` chip, which appears only when at least one facet is active
 * and never clears the search text (§11 D7).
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
