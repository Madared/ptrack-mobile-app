package net.ptrack.app.core.ui

import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalContext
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
