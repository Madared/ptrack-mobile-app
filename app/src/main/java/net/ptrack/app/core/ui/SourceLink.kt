package net.ptrack.app.core.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.border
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import net.ptrack.app.core.string
import net.ptrack.app.core.ui.theme.LocalPtrackTokens
import net.ptrack.app.core.ui.theme.PtrackShape
import net.ptrack.app.core.ui.theme.PtrackSizes
import net.ptrack.app.core.ui.theme.PtrackSpacing
import net.ptrack.app.core.ui.theme.PtrackType

/**
 * design.md §3.12 `SourceLink` — the only way out of the app.
 *
 * `Superficie` tile, `RaioCampo`, 1dp `Regua` outline, 52dp tall, `CorpoUI` Plex Sans label in
 * `VerdeSelo` with a trailing `↗` (external-link, never `→` — §8.13). It hands the URL to the
 * system browser in a new task; there is **no in-app web view in v0**, so no second surface can
 * carry tracking (NFR-5).
 *
 * A null or blank URL omits the row instead of rendering a dead tile (§8.19).
 *
 * Known gap: §3.12 also wants the node to end with "abre no navegador". That phrase is not a
 * key in the §7 vocabulary, and `:shared`'s registry is out of scope for this item, so the node
 * carries the localized label only — flagged for a follow-up registry key rather than written as
 * a literal in a composable (§8.22).
 *
 * @param url the record's `source_url` or `meta.attribution.source_url`, taken from data
 * @param labelKey registry key of the chrome label (`fonte.ligacao`, `sobre.privacidade.ligacao`)
 */
@Composable
fun SourceLink(url: String?, labelKey: String, modifier: Modifier = Modifier) {
    val target = url?.takeIf { it.isNotBlank() } ?: return
    val tokens = LocalPtrackTokens.current
    val context = LocalContext.current
    val label = string(labelKey)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(PtrackSizes.BarraBusca)
            .border(PtrackSizes.Filete, tokens.regua, PtrackShape.RaioCampo)
            .clickable(role = Role.Button, onClick = { openExternally(context, target) })
            .semantics(mergeDescendants = true) { contentDescription = label }
            .padding(horizontal = PtrackSpacing.Esp4),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(PtrackSpacing.Esp2),
    ) {
        Text(text = label, style = PtrackType.CorpoUI, color = tokens.selo, modifier = Modifier.weight(1f))
        GlyphMark(Glyph.External, tokens.selo, PtrackSizes.GlyphCampo)
    }
}

/**
 * Opens [url] in the browser with `FLAG_ACTIVITY_NEW_TASK` (design §3.12).
 *
 * A device without a browser, or a record value the platform rejects, is swallowed: the app
 * never crashes over data it does not own (§8.8).
 */
private fun openExternally(context: Context, url: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    try {
        context.startActivity(intent)
    } catch (ignored: ActivityNotFoundException) {
        // No browser on the device: the link is inert, the record is not.
    }
}
