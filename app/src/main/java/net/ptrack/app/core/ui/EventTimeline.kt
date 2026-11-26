package net.ptrack.app.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.semantics
import net.ptrack.app.core.RecordDate
import net.ptrack.app.core.rememberLocale
import net.ptrack.app.core.ui.theme.LocalPtrackTokens
import net.ptrack.app.core.ui.theme.PtrackSizes
import net.ptrack.app.core.ui.theme.PtrackSpacing
import net.ptrack.app.core.ui.theme.PtrackType
import net.ptrack.shared.model.IniciativaEvent

/**
 * design.md §3.7 `EventTimeline`.
 *
 * A 2dp `ReguaForte` vertical rule at x = `Esp2`, rows indented `Esp6`, each event: `tipo` as
 * the heading in `ItemLista`-scale PT Serif, `descricao` in `CorpoRegisto` with the `TintaMedia`
 * alias (never a raw hex and never an alpha fade of `Tinta`), and the date in the right rail in
 * `Meta`, tabular, top-aligned with the first text line.
 *
 * The **latest** event carries a filled `VerdeSelo` marker; the others are hollow — chronology
 * must be readable without counting. Events stay in the order the service returned them
 * (§8.11); an empty list means the caller renders no section at all (§3.7, §8.19).
 */
@Composable
fun EventTimeline(events: List<IniciativaEvent>, modifier: Modifier = Modifier) {
    val locale = rememberLocale()
    Column(modifier = modifier.fillMaxWidth()) {
        events.forEachIndexed { index, event ->
            TimelineRow(
                event = event,
                latest = index == 0,
                date = RecordDate.format(event.date, "data.formato", locale),
            )
        }
    }
}

@Composable
private fun TimelineRow(event: IniciativaEvent, latest: Boolean, date: String) {
    val tokens = LocalPtrackTokens.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { contentDescription = eventSpeech(event) },
    ) {
        Marker(latest)
        Column(
            modifier = Modifier.weight(1f).padding(start = PtrackSpacing.Esp6, end = PtrackSpacing.Esp4, top = PtrackSpacing.Esp3, bottom = PtrackSpacing.Esp4),
            verticalArrangement = Arrangement.spacedBy(PtrackSpacing.Esp1),
        ) {
            Text(text = event.tipo, style = PtrackType.ItemLista, color = tokens.tinta)
            // §5.7/§8.19: live records publish procedural events with no prose — no empty row.
            event.descricao?.let { description ->
                Text(text = description, style = PtrackType.CorpoRegisto, color = tokens.tintaMedia)
            }
        }
        // The rule never disturbs the alignment grammar: dates stay in the right rail (§3.7).
        Text(
            text = date,
            style = PtrackType.MetaTnum,
            color = tokens.tintaSuave,
            modifier = Modifier.padding(top = PtrackSpacing.Esp3),
        )
    }
}

/**
 * The §3.7 merged-node speech for one event: `"<date>. <tipo>. <descricao>"`. A record that
 * publishes no prose (§5.7 `descricao: null`) speaks only what the official record states —
 * never a dangling separator (§8.19).
 */
private fun eventSpeech(event: IniciativaEvent): String =
    listOf(event.date, event.tipo, event.descricao).filterNotNull().joinToString(". ")

/** The vertical rule with its marker centred on it (§3.7). */
@Composable
private fun Marker(latest: Boolean) {
    val tokens = LocalPtrackTokens.current
    Box(
        modifier = Modifier
            .width(PtrackSizes.PrumoLinha * 3)
            .fillMaxHeight(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Box(
            modifier = Modifier
                .width(PtrackSizes.FileteGrosso)
                .fillMaxHeight()
                .background(tokens.reguaForte),
        )
        Box(modifier = Modifier.padding(top = PtrackSpacing.Esp3 + PtrackSpacing.Esp1)) {
            Canvas(modifier = Modifier.size(PtrackSizes.MarcoLinha)) {
                val ink = if (latest) tokens.selo else tokens.superficie
                if (latest) drawCircle(ink, radius = size.minDimension / 2f, center = center) else {
                    drawCircle(color = ink, radius = size.minDimension / 2f, center = center)
                    drawCircle(
                        color = tokens.reguaForte,
                        radius = size.minDimension / 2f,
                        center = center,
                        style = Stroke(width = PtrackSizes.FileteStrokePx),
                    )
                }
            }
        }
    }
}
