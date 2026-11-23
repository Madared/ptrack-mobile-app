package net.ptrack.app.core.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import net.ptrack.app.core.string
import net.ptrack.app.core.ui.theme.LocalPtrackTokens
import net.ptrack.app.core.ui.theme.PtrackSpacing
import net.ptrack.app.core.ui.theme.PtrackType

/**
 * design.md §3.8 `EmptyPanel` — no illustration and no icon (§4, §11 E2): a `TituloEstado`
 * title, a `CorpoUI` body that echoes the user's own query and filters (§11 E4), then the
 * actions. It occupies the list area below the filters — never a dialog, never a
 * full-screen takeover.
 *
 * A `200` with `data: []` is an empty state, not an error (§8.18).
 *
 * @param titleKey registry key of the panel title
 * @param bodyKey §7.5 body template that takes the user's own query — the echoed span stays
 *   record-side (PT Serif inside the chrome sentence, §1.3 seam, §11 G3/G5)
 * @param echo the query as typed; null renders [body] as a plain chrome line instead
 * @param body a resolved body line for surfaces with no query to echo
 * @param hint optional §7.5 hint line, rendered under the body in `Meta`
 * @param actions labeled text actions; an empty list renders no action row
 */
@Composable
fun EmptyPanel(
    titleKey: String,
    bodyKey: String = titleKey,
    echo: String? = null,
    body: String? = null,
    hint: String? = null,
    actions: List<Pair<String, () -> Unit>> = emptyList(),
    modifier: Modifier = Modifier,
) {
    val tokens = LocalPtrackTokens.current
    Column(
        modifier = modifier.fillMaxWidth().padding(PtrackSpacing.Esp6),
        verticalArrangement = Arrangement.spacedBy(PtrackSpacing.Esp3),
        horizontalAlignment = Alignment.Start,
    ) {
        Text(text = string(titleKey), style = PtrackType.TituloEstado, color = tokens.tinta)
        when {
            echo != null -> RecordInSentence(key = bodyKey, record = echo, style = PtrackType.CorpoUI)
            body != null -> Text(text = body, style = PtrackType.CorpoUI, color = tokens.tintaSuave)
        }
        hint?.let { Text(text = it, style = PtrackType.Meta, color = tokens.tintaSuave) }
        PanelActions(actions)
    }
}

/**
 * Panel actions (design §3.8): secondary/text actions only — the single primary action of a
 * state is owned by the panel that needs it (§8.12 one primary per screen state).
 *
 * @param actions `label to callback` pairs, rendered top-down in reading order
 */
@Composable
fun PanelActions(actions: List<Pair<String, () -> Unit>>, modifier: Modifier = Modifier) {
    if (actions.isEmpty()) return
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(PtrackSpacing.Esp1)) {
        actions.forEach { (label, action) -> TextAction(label = label, onClick = action) }
    }
}
