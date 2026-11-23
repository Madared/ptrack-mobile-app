package net.ptrack.app.core.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import net.ptrack.app.core.RomanNumerals
import net.ptrack.app.core.ui.theme.LocalPtrackTokens
import net.ptrack.app.core.ui.theme.PtrackShape
import net.ptrack.app.core.ui.theme.PtrackSizes
import net.ptrack.app.core.ui.theme.PtrackSpacing
import net.ptrack.app.core.ui.theme.PtrackType

/**
 * design.md §3.2 badges: near-square `RaioChip` stamps with a 1dp `ReguaForte` outline.
 *
 * Both carry a RECORD value rendered in PT Serif (`party.acronym`, the Roman numeral of a
 * legislature `number`) — the serif-in-a-label-slot is the identity seam of §1.3. There is no
 * party colour anywhere: the app is non-partisan by requirement (NFR-6, §8.3, §11 B8).
 *
 * An absent value omits the badge entirely; it is never replaced by "—" or "N/D" (§8.19).
 */

/** `party.acronym` badge. Not rendered when the record states no party (§3.2). */
@Composable
fun PartyBadge(acronym: String?, modifier: Modifier = Modifier) {
    if (acronym.isNullOrBlank()) return
    Stamp(value = acronym, inline = false, modifier = modifier)
}

/** Roman numeral of a legislature `number` (§3.2, AD-6: the opaque `id` is never parsed). */
@Composable
fun LegislatureBadge(number: Int?, inline: Boolean = false, modifier: Modifier = Modifier) {
    val numeral = number?.let { RomanNumerals.of(it) } ?: return
    Stamp(value = numeral, inline = inline, modifier = modifier)
}

/**
 * A neutral record stamp in a badge slot — `tipo`, `estado`, or any other published value.
 *
 * §8.3 bars colour here: the `estado` vocabulary differs across legislatures and grows during
 * backfill, so no colour mapping is safe. Only the five vote values ever carry a hue.
 */
@Composable
fun RecordBadge(value: String?, inline: Boolean = false, modifier: Modifier = Modifier) {
    if (value.isNullOrBlank()) return
    Stamp(value = value, inline = inline, modifier = modifier)
}

@Composable
private fun Stamp(value: String, inline: Boolean, modifier: Modifier) {
    val tokens = LocalPtrackTokens.current
    Box(
        modifier = modifier
            .border(PtrackSizes.Filete, tokens.reguaForte, PtrackShape.RaioChip)
            .padding(
                horizontal = if (inline) PtrackSpacing.Esp1 else PtrackSpacing.Esp2,
                vertical = PtrackSpacing.Esp1,
            ),
    ) {
        Text(
            text = value,
            style = if (inline) PtrackType.MetaRegisto else PtrackType.EtiquetaRegisto,
            color = tokens.tinta,
        )
    }
}
