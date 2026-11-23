package net.ptrack.app.core

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import net.ptrack.app.PTrackApp

/**
 * The one place a composable reaches the composition root.
 *
 * Provided by [PtrackAppContent] (mounted by `MainActivity`), so no feature slice constructs a
 * transport, a repository or a locale table of its own — it asks the graph (STYLE §1: plain
 * constructors and a hand-written root, no DI framework).
 */
val LocalAppGraph = staticCompositionLocalOf<AppGraph> { error("AppGraph not provided") }

/** The graph of the running process. */
@Composable
fun rememberAppGraph(): AppGraph = (LocalContext.current.applicationContext as PTrackApp).graph

/**
 * Provides the graph plus the string registry to the tree, so `string(key)` and
 * `LocalAppGraph` resolve everywhere (STYLE §5: the pinned helper, no literals in composables).
 */
@Composable
fun AppGraphProvider(content: @Composable () -> Unit) {
    val graph = rememberAppGraph()
    androidx.compose.runtime.CompositionLocalProvider(LocalAppGraph provides graph, LocalStrings provides graph.locale.repository) {
        content()
    }
}
