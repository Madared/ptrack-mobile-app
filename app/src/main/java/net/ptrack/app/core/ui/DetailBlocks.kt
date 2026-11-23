package net.ptrack.app.core.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import net.ptrack.app.core.string
import net.ptrack.app.core.ui.theme.LocalPtrackTokens
import net.ptrack.app.core.ui.theme.PtrackSizes
import net.ptrack.app.core.ui.theme.PtrackSpacing
import net.ptrack.app.core.ui.theme.PtrackType

/**
 * design.md §2.3(2)/(4) — the two blocks every detail page is made of. Detail pages are not
 * cards: they are blocks on the same ruled page, separated by the 2dp section rule and the §1.4
 * spacing scale, and each screen keeps exactly one bold move (§4).
 */

/**
 * The record's own title block: `TituloRegisto` in PT Serif, never clamped — a detail page shows
 * the full text (§3.1) — then the badge rail, `Esp7` above the first rule.
 */
@Composable
fun DetailTitle(title: String, modifier: Modifier = Modifier, badges: @Composable RowScope.() -> Unit = {}) {
    val tokens = LocalPtrackTokens.current
    Column(modifier = modifier.fillMaxWidth().padding(horizontal = PtrackSpacing.Esp4, vertical = PtrackSpacing.Esp6)) {
        Text(text = title, style = PtrackType.TituloRegisto, color = tokens.tinta)
        Row(
            modifier = Modifier.padding(top = PtrackSpacing.Esp7),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(PtrackSpacing.Esp2),
        ) {
            badges()
        }
    }
}

/**
 * A section: its localized label, the rule that says "a new section begins" (§2), then content.
 * A section with no data is not rendered at all by its caller — the absence of recorded events
 * or of a roll-call is not an error state (§3.7, §8.19, §11 B7).
 */
@Composable
fun DetailSection(labelKey: String, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val tokens = LocalPtrackTokens.current
    Column(modifier = modifier.fillMaxWidth()) {
        SectionRule()
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = PtrackSpacing.Esp4, vertical = PtrackSpacing.Esp5),
            verticalArrangement = Arrangement.spacedBy(PtrackSpacing.Esp3),
        ) {
            Text(text = string(labelKey), style = PtrackType.Legenda, color = tokens.tintaSuave)
            content()
        }
    }
}

/**
 * An in-app disclosure: a chrome label plus the `›` that means "expands here" (§8.13), used by
 * the author list and the `Lista nominal` board row (§2.3(4)).
 *
 * @param onToggle expands or collapses the content in place
 * @param extra trailing statement for a11y (e.g. the count already in the label)
 */
@Composable
fun Disclosure(
    label: String,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    extra: String = label,
) {
    val tokens = LocalPtrackTokens.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = PtrackSizes.AlvoToque)
            .clickable(role = Role.Button, onClick = onToggle)
            .semantics(mergeDescendants = true) { contentDescription = extra }
            .padding(horizontal = PtrackSpacing.Esp4),
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(PtrackSpacing.Esp1)) {
            Text(text = label, style = PtrackType.CorpoUI, color = tokens.selo)
            GlyphMark(Glyph.Disclosure, tokens.selo, PtrackSizes.GlyphCampo)
        }
    }
}

/** Localized disclosure for the author list: "+N mais" (§2.3(4), §7.2). */
@Composable
fun MoreAuthorsDisclosure(hidden: Int, onToggle: () -> Unit, modifier: Modifier = Modifier) {
    val label = string("authors.mais", hidden)
    Disclosure(label = label, onToggle = onToggle, modifier = modifier, extra = label)
}
