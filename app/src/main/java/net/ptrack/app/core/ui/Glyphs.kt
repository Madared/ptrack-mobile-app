package net.ptrack.app.core.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import net.ptrack.app.core.ui.theme.PtrackFonts

/**
 * design.md §8.13 — the only permitted directional glyphs, each with a job:
 * `↗` leaves the app, `›` expands or navigates in-app, `▾` opens a selector or sheet.
 * Trailing `→` on a label is a fail, so this file is the only place the three are drawn.
 *
 * They are decoration: hidden from accessibility, and the control that owns one carries its
 * own label (§6.9).
 */
object Glyph {
    /** Opens something outside the app (source links, the attribution bar). */
    const val External = "↗"

    /** Expands or navigates inside the app (disclosures, row affordances). */
    const val Disclosure = "›"

    /** Opens a selector or a sheet (§2.1, §3.4). */
    const val Selector = "▾"

    /** Selected mark (§3.4 selected chip, §3.11 language switcher). */
    const val Check = "✓"
}

/** A decorative glyph in Plex Sans chrome; `size` is the box, the ink stays inside it. */
@Composable
fun GlyphMark(
    glyph: String,
    color: Color,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.size(size).clearAndSetSemantics { }, contentAlignment = Alignment.Center) {
        Text(
            text = glyph,
            color = color,
            fontFamily = PtrackFonts.Sans,
            fontSize = (size.value * 0.6f).sp,
            textAlign = TextAlign.Center,
        )
    }
}
