package net.ptrack.app.core.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import net.ptrack.app.core.rememberLocale
import net.ptrack.app.core.string
import net.ptrack.app.core.ui.theme.LocalPtrackTokens
import net.ptrack.app.core.ui.theme.PtrackMotion
import net.ptrack.app.core.ui.theme.PtrackSizes
import net.ptrack.app.core.ui.theme.PtrackSpacing
import net.ptrack.app.core.ui.theme.PtrackType
import net.ptrack.app.core.ui.theme.VotePalette
import net.ptrack.app.core.ui.theme.VoteStyle
import net.ptrack.shared.i18n.Strings
import net.ptrack.shared.model.VotesSummary

/**
 * design.md §3.6 `VoteBoardSummary` — the plenary board: the one bold move on the iniciativa
 * detail page and the app's single orchestrated motion (§4, §5).
 *
 * Top to bottom: the stacked bar (40dp, radius 0, one segment per vote value, width =
 * count ÷ total known, in the fixed order favorable → against → abstention → absent → other,
 * separated by 1dp `Superficie` dividers so adjacent hues never bleed); the five-slot legend,
 * where a zero keeps its slot with a 40%-alpha mark and a "0" — the absence of a category is
 * itself information (§11 B6); the `%d votantes` footnote, the sum of the five counts only,
 * never an invented chamber denominator (§3.6, §11 B9); then the caller's disclosure.
 *
 * Motion plays once per entry on first data arrival — never on re-compose, never on a
 * rotation refetch (§5); reduced motion renders the final state (§11 H5).
 *
 * A missing `votes_summary` is not this component's concern: callers omit the section entirely
 * rather than show a zero-filled fake board (§3.6, §11 B7).
 *
 * @param summary the five published counts
 * @param disclosure the `Lista nominal (n) ›` control, rendered below the footnote
 * @param compact the v1.1 list variant: the bar alone at 8dp (§3.6)
 */
@Composable
fun VoteBoard(
    summary: VotesSummary,
    modifier: Modifier = Modifier,
    disclosure: @Composable (() -> Unit)? = null,
    compact: Boolean = false,
) {
    val tokens = LocalPtrackTokens.current
    val locale = rememberLocale()
    val slots = VotePalette.ordered.map { it to summary.countOf(it.value) }
    val total = slots.sumOf { it.second }
    val progress = rememberBoardProgress(signature(slots))
    if (compact) {
        BoardBar(slots, total, progress, PtrackSizes.PranchaCompacta, Modifier.fillMaxWidth())
        return
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { contentDescription = spoken(slots, total, locale) },
    ) {
        BoardBar(slots, total, progress, PtrackSizes.PranchaVotacao, Modifier.clearAndSetSemantics { })
        BoardLegend(slots, progress, tokens.dark)
        Text(
            text = string("voto.votantes", total),
            style = PtrackType.Meta,
            color = tokens.tintaSuave,
            modifier = Modifier.padding(top = PtrackSpacing.Esp2),
        )
        disclosure?.let { Box(modifier = Modifier.padding(top = PtrackSpacing.Esp2)) { it() } }
    }
}

/** One slot: palette style + published count. */
private typealias Slot = Pair<VoteStyle, Int>

@Composable
private fun BoardBar(slots: List<Slot>, total: Int, progress: List<Animatable<Float, *>>, height: Dp, modifier: Modifier) {
    val tokens = LocalPtrackTokens.current
    Box(modifier = modifier.fillMaxWidth().height(height)) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val known = total.coerceAtLeast(1)
            val unit = size.width / known
            var x = 0f
            slots.forEachIndexed { index, (style, count) ->
                val full = unit * count
                val wiped = full * progress[index].value
                drawRect(color = style.pair(tokens.dark).mark, topLeft = Offset(x, 0f), size = Size(wiped, size.height))
                x += full + DividerPx
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BoardLegend(slots: List<Slot>, progress: List<Animatable<Float, *>>, dark: Boolean) {
    val tokens = LocalPtrackTokens.current
    // §6.4: at 130% font scale the five slots wrap 5 → 3 → 2 per line instead of clipping,
    // which a single Row cannot do.
    FlowRow(
        modifier = Modifier.fillMaxWidth().padding(top = PtrackSpacing.Esp2),
        horizontalArrangement = Arrangement.spacedBy(PtrackSpacing.Esp3),
        verticalArrangement = Arrangement.spacedBy(PtrackSpacing.Esp2),
    ) {
        slots.forEachIndexed { index, (style, count) ->
            Column(verticalArrangement = Arrangement.spacedBy(PtrackSpacing.Esp1)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(PtrackSpacing.Esp1)) {
                    // Zero slots keep their mark, dimmed, and their "0" (§3.6, §11 B6).
                    VoteMark(style, style.pair(dark).mark, if (count == 0) PtrackMotion.Dimmed else 1f)
                    Text(text = (count * progress[index].value).toInt().toString(), style = PtrackType.NumeroVoto, color = style.pair(dark).mark)
                }
                Text(text = string(style.labelKey), style = PtrackType.Legenda, color = tokens.tintaSuave)
            }
        }
    }
}

/**
 * §5: segments wipe left→right on `medium` (260ms) with a 60ms stagger — 380ms in total — while
 * the legend counts roll 0→n. Keyed on [signature], so the same numbers never replay it.
 */
@Composable
private fun rememberBoardProgress(signature: String): List<Animatable<Float, *>> {
    val progress = remember(signature) { VotePalette.ordered.indices.map { Animatable(0f) } }
    val stagger = motionDuration(PtrackMotion.BoardStagger)
    val sweep = motionDuration(PtrackMotion.Medium)
    LaunchedEffect(signature, stagger, sweep) {
        progress.forEachIndexed { index, anim ->
            anim.animateTo(1f, tween(sweep, delayMillis = index * stagger))
        }
    }
    return progress
}

/** Identity of a board: the counts in fixed order. */
private fun signature(slots: List<Slot>): String = slots.joinToString("-") { (style, count) -> "${style.value.wireValue}:$count" }

/** §3.6 semantics: one merged node reading "Favorável 12, contra 0, …, 15 votantes". */
private fun spoken(slots: List<Slot>, total: Int, locale: String): String =
    slots.joinToString(", ") { (style, count) -> "${Strings.get(style.labelKey, locale)} $count" } +
        ", " + Strings.format("voto.votantes", locale, total)

/** The §3.6 divider, in px so the bar's segments never bleed into one another. */
private const val DividerPx = 1f
