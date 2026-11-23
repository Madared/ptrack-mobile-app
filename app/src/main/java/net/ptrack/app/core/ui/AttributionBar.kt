package net.ptrack.app.core.ui

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import net.ptrack.app.core.RecordDate
import net.ptrack.app.core.rememberLocale
import net.ptrack.app.core.ui.theme.LocalPtrackTokens
import net.ptrack.app.core.ui.theme.PtrackSizes
import net.ptrack.app.core.ui.theme.PtrackSpacing
import net.ptrack.app.core.ui.theme.PtrackType
import net.ptrack.shared.i18n.Strings
import net.ptrack.shared.model.Attribution

/**
 * design.md §3.9 `AttributionBar` — FR-23, NFR-1, NFR-2.
 *
 * 40dp, `Superficie`, 1dp `ReguaForte` top rule, full width above the nav bar, present on all
 * five screens (§2.2). Left run: `source_name` **verbatim in PT Serif** plus the 14dp `↗` that
 * means "leaves the app"; right run: the localized `Atualizado` label over `data_as_of` in
 * `dd/MM/yyyy`, tabular.
 *
 * Both values come from `meta.attribution` of the most recent successful response — never a
 * hard-coded literal, never a build-time constant, never the device clock (§11 F2, F3). The
 * name is never abbreviated to "AR" (§11 F2). This is the only element that survives an error
 * or offline state, so the user still sees how stale the on-screen record is (§3.9, §11 F4).
 *
 * The whole bar is the tap target and opens Sobre anchored on `Fonte dos dados` (§3.9, §11 F5).
 * An attribution that has not arrived yet renders no values at all (§8.19).
 */
@Composable
fun AttributionBar(
    attribution: Attribution?,
    onOpenSource: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalPtrackTokens.current
    val locale = rememberLocale()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(PtrackSizes.BarraAtribuicao)
            .clickable(role = Role.Button, onClick = onOpenSource)
            .semantics(mergeDescendants = true) {
                contentDescription = spoken(attribution, locale)
            }
            .padding(horizontal = PtrackSpacing.Esp4),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        if (attribution == null) return@Row
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(PtrackSpacing.Esp1)) {
            // Record value: PT Serif, verbatim, untranslated in both locales (NFR-11).
            Text(text = attribution.sourceName, style = PtrackType.Meta, color = tokens.tinta)
            GlyphMark(Glyph.External, tokens.selo, PtrackSizes.GlyphAtribuicao)
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(PtrackSpacing.Esp2)) {
            Text(text = Strings.get("atribuicao.rotulo", locale), style = PtrackType.Legenda, color = tokens.tintaSuave)
            // §5: freshness visibly refreshes — the value cross-fades when data_as_of advanced.
            Crossfade(targetState = RecordDate.format(attribution.dataAsOf, "data.formato", locale), label = FreshnessLabel) { shown ->
                Text(text = shown, style = PtrackType.MetaTnum, color = tokens.tinta)
            }
        }
    }
}

/**
 * §3.9 semantics — `Fonte: Assembleia da República, dados de …`, assembled from
 * `atribuicao.fonte_prefix` + `atribuicao.rotulo` over the live values, never from a literal.
 */
private const val FreshnessLabel = "attribution-freshness"

private fun spoken(attribution: Attribution?, locale: String): String {
    if (attribution == null) return Strings.get("atribuicao.rotulo", locale)
    val source = Strings.format("atribuicao.fonte_prefix", locale, attribution.sourceName)
    val stamp = RecordDate.format(attribution.dataAsOf, "data.formato_longo", locale)
    return "$source, ${Strings.get("atribuicao.rotulo", locale)} $stamp"
}
