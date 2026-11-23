package net.ptrack.app.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import net.ptrack.app.core.string
import net.ptrack.app.core.ui.theme.LocalPtrackTokens
import net.ptrack.app.core.ui.theme.PtrackMotion
import net.ptrack.app.core.ui.theme.PtrackShape
import net.ptrack.app.core.ui.theme.PtrackSizes
import net.ptrack.app.core.ui.theme.PtrackSpacing
import net.ptrack.app.core.ui.theme.PtrackType
import net.ptrack.app.core.ui.theme.VoteGlyph
import net.ptrack.app.core.ui.theme.VotePalette
import net.ptrack.app.core.ui.theme.VoteStyle
import net.ptrack.shared.model.Vote

/**
 * design.md §3.5 `VoteChip` — the app's core atomic object.
 *
 * The anatomy is a fixed order: **mark → label → optional verbatim**. The label is localized
 * chrome (Plex Sans) and a trailing `raw_vote` is record content (PT Serif italic), so the two
 * faces sit on one line and that seam is the identity (§1.3). Colour, shape and text always
 * co-signify a vote — never a bare colour dot (§1.2, §8.4, §11 B5).
 *
 * Inside a list row the chip is **inert**: only the row navigates (§3.5); a standalone chip on
 * the board carries no press state at all.
 *
 * @param vote the normalised record vote; the style is chosen only from `vote.value`, never
 *   from `raw_vote` (§8.8). An unmapped value arrives here already as `other` (`Vote.of` in
 *   `:shared`), with the original string preserved for verbatim display (§11 B3/B4)
 * @param compact mark + count only — permitted solely inside the plenary board (§3.5)
 * @param count board count shown by the [compact] variant
 * @param enabled false for a zero-count board slot: the mark dims to 40% and the slot stays
 *   visible, because the absence of a category is itself information (§3.6, §11 B6)
 */
@Composable
fun VoteChip(
    vote: Vote,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    count: Int? = null,
    enabled: Boolean = true,
) {
    val tokens = LocalPtrackTokens.current
    val style = VotePalette.styleOf(vote.value)
    val pair = style.pair(tokens.dark)
    val alpha = if (enabled) 1f else PtrackMotion.Dimmed
    Row(
        modifier = modifier
            .defaultMinSize(minHeight = PtrackSizes.VoteChipVisual)
            .background(pair.tint.copy(alpha = alpha), PtrackShape.RaioChip)
            .padding(horizontal = PtrackSpacing.Esp2, vertical = PtrackSpacing.Esp1),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(PtrackSpacing.Esp1),
    ) {
        VoteMark(style, pair.mark, alpha, PtrackSizes.VoteMark)
        if (compact) {
            Text(text = count?.toString().orEmpty(), style = PtrackType.Etiqueta, color = pair.mark)
        } else {
            Text(text = string(style.labelKey), style = PtrackType.Etiqueta, color = pair.mark)
            RawVoteSpan(vote, pair.mark)
        }
    }
}

/**
 * The §1.2 mark: solid disc for a stance, hollow disc for absence (never a filled choice —
 * §11 B2), diamond for an unmapped value (never readable as a stance). Decoration only: the
 * label beside it carries the meaning a screen reader reads (§3.5, §6.9, §11 H3).
 */
@Composable
fun VoteMark(style: VoteStyle, color: Color, alpha: Float = 1f, size: androidx.compose.ui.unit.Dp = PtrackSizes.VoteMark) {
    Canvas(modifier = Modifier.size(size).clearAndSetSemantics { }) {
        val radius = size.toPx() / 2f
        val ink = color.copy(alpha = alpha)
        when (style.glyph) {
            VoteGlyph.Disc -> drawCircle(ink, radius = radius, center = this.center)
            VoteGlyph.Hollow -> drawCircle(ink, radius = radius, center = this.center, style = Stroke(width = PtrackSizes.FileteStrokePx))
            VoteGlyph.Diamond -> drawPath(diamondPath(radius), ink)
        }
    }
}

/** Quoted `raw_vote`: verbatim Portuguese in every locale, serif italic, never re-cased (§7.7, §11 B3). */
@Composable
private fun RawVoteSpan(vote: Vote, color: Color) {
    val raw = vote.rawVote?.takeIf { it.isNotBlank() } ?: return
    val truncated = raw.length > PtrackSizes.RawVoteMaxChars
    Text(
        text = if (truncated) raw.take(PtrackSizes.RawVoteMaxChars) + "…" else raw,
        style = PtrackType.RawVoteRegisto,
        color = color,
        // §3.5: the elided string is preserved on the ROW's merged node, not announced twice.
        modifier = Modifier.clearAndSetSemantics { },
    )
}

private fun diamondPath(radius: Float): Path {
    val cx = radius
    val cy = radius
    return Path().apply {
        moveTo(cx, 0f)
        lineTo(2 * radius, cy)
        lineTo(cx, 2 * radius)
        lineTo(0f, cy)
        close()
    }
}
