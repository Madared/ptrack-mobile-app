package net.ptrack.app.core.ui

import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import net.ptrack.app.core.string
import net.ptrack.app.core.ui.theme.LocalPtrackTokens
import net.ptrack.app.core.ui.theme.PtrackMotion
import net.ptrack.app.core.ui.theme.PtrackSizes
import net.ptrack.app.core.ui.theme.PtrackSpacing

/**
 * design.md §3.8 `LoadingState`: six flat `Esqueleto` rows, line 1 at 62% of the width and
 * line 2 at 34%, with one 1.2s alpha breath 100→62→100% — no shimmer gradient, no card, no
 * shadow (§11 E2).
 *
 * The block is decoration, so it is hidden from TalkBack behind a single loading announcement
 * (§6.7). Reduced motion renders it static (§5, §11 H5).
 */
@Composable
fun LoadingState(rowCount: Int = 6, modifier: Modifier = Modifier) {
    val tokens = LocalPtrackTokens.current
    val breath = breathAlpha(reduced = rememberReducedMotion())
    val announcement = string("a11y.loading")
    Column(
        modifier = modifier
            .padding(PtrackSpacing.Esp4)
            .clearAndSetSemantics { contentDescription = announcement },
        verticalArrangement = Arrangement.spacedBy(PtrackSpacing.Esp3),
    ) {
        repeat(rowCount) { SkeletonRow(breath, tokens.esqueleto) }
    }
}

/** One 1.2s reverse breath between full and [PtrackMotion.BreathLow] alpha; flat when reduced. */
@Composable
private fun breathAlpha(reduced: Boolean): Float {
    if (reduced) return 1f
    val transition = rememberInfiniteTransition(label = SkeletonLabel)
    val value by transition.animateFloat(
        initialValue = 1f,
        targetValue = PtrackMotion.BreathLow,
        animationSpec = infiniteRepeatable(
            animation = tween(PtrackMotion.BreathPeriodMs / 2, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse,
        ),
        label = SkeletonLabel,
    )
    return value
}

@Composable
private fun SkeletonRow(alpha: Float, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(PtrackSpacing.Esp2)) {
        SkeletonBlock(alpha, PtrackSizes.EsqueletoPrimaria, PtrackSizes.EsqueletoLinha1, color)
        SkeletonBlock(alpha, PtrackSizes.EsqueletoSecundaria, PtrackSizes.EsqueletoLinha2, color)
    }
}

@Composable
private fun SkeletonBlock(alpha: Float, thickness: androidx.compose.ui.unit.Dp, width: Float, color: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth(width)
            .height(thickness)
            .background(color.copy(alpha = alpha)),
    )
}

private const val SkeletonLabel = "skeleton-breath"
