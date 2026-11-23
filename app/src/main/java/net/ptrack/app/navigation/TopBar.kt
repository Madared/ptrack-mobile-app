package net.ptrack.app.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import net.ptrack.app.core.LocalAppGraph
import net.ptrack.app.core.RomanNumerals
import net.ptrack.app.core.string
import net.ptrack.app.core.ui.Glyph
import net.ptrack.app.core.ui.GlyphMark
import net.ptrack.app.core.ui.theme.LocalPtrackTokens
import net.ptrack.app.core.ui.theme.PtrackMotion
import net.ptrack.app.core.ui.theme.PtrackShape
import net.ptrack.app.core.ui.theme.PtrackSizes
import net.ptrack.app.core.ui.theme.PtrackSpacing
import net.ptrack.app.core.ui.theme.PtrackType

/**
 * design.md §2.1 — the 64dp app bar: `VerdeSelo` fill, white text, title left, legislature
 * selector right. Detail pages get a back arrow and **no selector** (§2.1, §11 C3); Sobre gets
 * neither (§2.2).
 *
 * The title is chosen by provenance, never by taste: the root tab shows the unlocalized
 * wordmark in PT Serif, other root tabs show their localized screen title in Plex Sans, and a
 * detail page shows the record's own short identity in serif — because that text is the
 * Republic's (§1.3, §8.2).
 */
@Composable
fun PtrackTopBar(
    title: TopBarTitle,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
) {
    val tokens = LocalPtrackTokens.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(PtrackSizes.TopBar)
            .background(tokens.seloFill)
            .padding(horizontal = PtrackSpacing.Esp4),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = string("nav.back"), tint = tokens.sobreSeloFill)
                }
            }
            Text(text = title.render(), style = title.style(tokens.sobreSeloFill), color = tokens.sobreSeloFill)
        }
        if (title.selector) LegislatureSelector(tokens.sobreSeloFill)
    }
}

/**
 * The §2.1 selector pill: `Etiqueta` Roman numerals, 3dp radius, 1dp white-at-38% outline, `▾`.
 *
 * Options are `Todas as legislaturas` followed by each numeral as `/legislaturas` returned them
 * (`number` desc), the ongoing one — the entry whose `end_date` is null — tagged `em curso` and
 * carrying the 4dp dot. The default is the ongoing legislature, else the highest number;
 * omitting the parameter entirely is reachable only through `Todas` (§2.1, contract §2).
 */
@Composable
private fun LegislatureSelector(ink: androidx.compose.ui.graphics.Color) {
    val graph = LocalAppGraph.current
    val legislatures by graph.catalogues.legislatures.collectAsState()
    val selectedId by graph.catalogues.selected.collectAsState()
    val ongoing = legislatures.firstOrNull { it.endDate == null }
    val label = selectedId?.let { id -> legislatures.find { it.id == id }?.let { RomanNumerals.of(it.number) } }
        ?: string("legislatura.opcao.todas")
    var open by remember { mutableStateOf(false) }
    val openLabel = string("a11y.legislatura.open")

    Box {
        Row(
            modifier = Modifier
                .defaultMinSize(minHeight = PtrackSizes.AlvoToque)
                .border(PtrackSizes.Filete, ink.copy(alpha = PtrackMotion.SelectorOutlineAlpha), PtrackShape.RaioChip)
                .clickable(role = Role.DropdownList) { open = true }
                .padding(horizontal = PtrackSpacing.Esp3)
                .semantics(mergeDescendants = true) { contentDescription = openLabel },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(PtrackSpacing.Esp1),
        ) {
            if (ongoing != null && ongoing.id == selectedId) {
                Box(modifier = Modifier.size(4.dp).background(ink, PtrackShape.RaioChip))
            }
            Text(text = label, style = PtrackType.Etiqueta, color = ink)
            GlyphMark(Glyph.Selector, ink, PtrackSizes.GlyphCampo)
        }
        Menu(legislatures, ongoing, open) { id -> graph.catalogues.select(id) }
    }
}

/**
 * The option list. An empty catalogue leaves only `Todas as legislaturas`, so the control can
 * never offer a value the service did not publish (§8.7, §11 D6).
 */
@Composable
private fun Menu(
    legislatures: List<net.ptrack.shared.model.Legislatura>,
    ongoing: net.ptrack.shared.model.Legislatura?,
    expanded: Boolean,
    onSelect: (String?) -> Unit,
) {
    val tokens = LocalPtrackTokens.current
    DropdownMenu(expanded = expanded, onDismissRequest = { }, containerColor = tokens.superficie) {
        Option(text = string("legislatura.opcao.todas")) { onSelect(null) }
        legislatures.forEach { legislature ->
            val tag = if (legislature.id == ongoing?.id) " ${string("legislatura.opcao.emcurso")}" else ""
            Option(text = RomanNumerals.of(legislature.number) + tag) { onSelect(legislature.id) }
        }
    }
}

@Composable
private fun Option(text: String, onClick: () -> Unit) {
    DropdownMenuItem(
        text = { Text(text = text, style = PtrackType.Etiqueta, color = LocalPtrackTokens.current.tinta) },
        onClick = onClick,
    )
}
