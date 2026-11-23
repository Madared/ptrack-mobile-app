package net.ptrack.app.sobre

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.StateFlow
import net.ptrack.app.core.AppGraph
import net.ptrack.shared.model.Attribution
import net.ptrack.shared.model.ServiceMeta

/**
 * Sobre screen state (FR-24, FR-26, FR-35): the service metadata behind `Fonte dos dados`, the
 * live attribution the bar and this screen share, and the locale the switcher drives.
 *
 * Every value is read through `:shared` — this screen owns no copy of any of it, and nothing
 * here paraphrases the disclaimer, which the §7.6 registry text declares final.
 *
 * @param graph the composition root
 */
class SobreViewModel(private val graph: AppGraph) : ViewModel() {

    /** §5.9 service metadata, or `null` until the catalogue has answered. */
    val meta: StateFlow<ServiceMeta?> get() = graph.catalogues.meta

    /** Last `meta.attribution` captured from any response (FR-23). */
    val attribution: StateFlow<Attribution?> get() = graph.attribution.current

    /** Active display locale (pt-PT default, FR-35). */
    val locale: StateFlow<String> get() = graph.locale.locale

    /** Switches language at runtime; the registry recomposes the tree in place (§11 G1). */
    fun switchLocale(code: String) = graph.locale.switchTo(code)

    /** Re-reads `/meta`, so a pull-to-refresh can advance `data_as_of` (§5, §11 F6). */
    fun refresh() = graph.catalogues.refresh()
}
