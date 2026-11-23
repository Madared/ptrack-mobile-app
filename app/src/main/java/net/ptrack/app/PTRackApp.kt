package net.ptrack.app

import android.app.Application
import net.ptrack.app.core.AppGraph
import net.ptrack.app.core.appGraph

/**
 * The Android entry point of FR-21 and the owner of the one [AppGraph] this process runs with:
 * the API facade (mock or live, decided by a single build-config flag), the string registry, the
 * attribution store and the reference catalogues.
 *
 * No screen, ViewModel or composable builds a transport of its own — they are handed the graph
 * (STYLE §1: plain constructors, a hand-written composition root, no DI framework).
 */
class PTrackApp : Application() {
    /** The process graph, created once before any activity reads it. */
    lateinit var graph: AppGraph
        private set

    override fun onCreate() {
        super.onCreate()
        graph = appGraph(this)
    }
}
