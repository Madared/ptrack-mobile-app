package net.ptrack.app.core.ui

import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import net.ptrack.app.core.ui.theme.PtrackSizes
import net.ptrack.app.core.ui.theme.PtrackMotion

/**
 * design.md §5 "Reduced motion": every duration collapses to 0 when the system animator scale
 * is off, the board renders final, skeletons stay static and tabs swap flat (§11 H5).
 *
 * Read as state rather than cached in a constant so a device setting change mid-session is
 * honoured on the next composition.
 */
@Composable
fun rememberReducedMotion(): Boolean {
    val resolver = LocalContext.current.contentResolver
    return produceState(initialValue = false, resolver) {
        value = Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }.value
}

/** A §5 duration that resolves to `instant` under reduced motion — the only duration branch. */
@Composable
fun motionDuration(millis: Int): Int = if (rememberReducedMotion()) PtrackMotion.Instant else millis

/**
 * design §5 "Filter/search applied": the content fades up 16dp over 140ms, **once** per applied
 * query — no stagger cascade across rows (§8.21) and nothing at all under reduced motion, where
 * [motionDuration] resolves to 0 and the content simply appears.
 */
@Composable
fun FadeUpOnApply(key: Any?, content: @Composable () -> Unit) {
    val progress = remember { Animatable(1f) }
    val rise = motionDuration(PtrackMotion.Short)
    val offsetPx = with(LocalDensity.current) { PtrackSizes.FadeUpOffset.toPx().roundToInt() }
    LaunchedEffect(key) {
        if (rise == 0) return@LaunchedEffect
        progress.snapTo(0f)
        progress.animateTo(1f, tween(rise))
    }
    Box(
        modifier = Modifier
            .offset { IntOffset(0, ((1f - progress.value) * offsetPx).roundToInt()) }
            .alpha(progress.value),
    ) {
        content()
    }
}
