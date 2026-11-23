package net.ptrack.app.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import net.ptrack.app.core.ui.theme.LocalPtrackTokens
import net.ptrack.app.core.ui.theme.PtrackSizes

/**
 * design.md §2 alignment grammar — the vertical/horizontal rules that are the system's only
 * ornament, and each one means something. Components call these instead of drawing borders,
 * so a 1dp hairline can never quietly become a control boundary.
 */

/** 1dp `Regua` hairline: "these are separate records" (§2). */
@Composable
fun HairlineRule(modifier: Modifier = Modifier) {
    Rule(PtrackSizes.Filete, LocalPtrackTokens.current.regua, modifier)
}

/** 1dp `ReguaForte`: a control boundary — sheet top rule, field outline (§2). */
@Composable
fun ControlRule(modifier: Modifier = Modifier) {
    Rule(PtrackSizes.Filete, LocalPtrackTokens.current.reguaForte, modifier)
}

/** 2dp `FileteGrosso`: a new section begins (§2). */
@Composable
fun SectionRule(modifier: Modifier = Modifier) {
    Rule(PtrackSizes.FileteGrosso, LocalPtrackTokens.current.tinta, modifier)
}

@Composable
private fun Rule(thickness: Dp, color: androidx.compose.ui.graphics.Color, modifier: Modifier) {
    Box(modifier = modifier.fillMaxWidth().height(thickness).background(color))
}
