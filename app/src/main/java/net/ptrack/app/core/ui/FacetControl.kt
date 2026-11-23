package net.ptrack.app.core.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import net.ptrack.app.core.rememberLocale
import androidx.compose.material3.ExperimentalMaterial3Api
import net.ptrack.shared.i18n.Strings

/**
 * One facet of a filter row: the chip and the sheet it opens, as a single control (§3.4).
 *
 * The option list always comes from the service — `GET /partidos`, `GET /legislaturas` or
 * `meta.filters` — and an empty catalogue renders no chip at all, so no hard-coded array
 * exists anywhere in the app (§8.7, contract §5.9, §11 D6). The sheet is single-select with a
 * `Todos` reset that clears the parameter from the request (contract §2).
 *
 * @param facetKey registry key of the chip label (`filter.partido`, `filter.tipo`, …)
 * @param titleKey registry key of the sheet title (`filter.sheet.partido.title`, …)
 * @param options catalogue from the service, in the order the service published it
 * @param selected the value on the wire, or `null` for "no facet"
 * @param labelOf resolves a wire value to its displayed record span (acronym for a party,
 *   the verbatim string for a `tipo`/`estado` value)
 * @param enabled false while the catalogue is still loading: 40% alpha, non-interactive (§3.4)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FacetControl(
    facetKey: String,
    titleKey: String,
    options: List<FilterOption>,
    selected: String?,
    onPick: (String?) -> Unit,
    labelOf: (String) -> String?,
    enabled: Boolean = true,
) {
    var open by remember { mutableStateOf(false) }
    val locale = rememberLocale()
    FilterChip(
        facetKey = facetKey,
        selected = selected?.let { labelOf(it) ?: Strings.get("filter.todos", locale) },
        enabled = enabled,
        onOpen = { if (enabled) open = true },
    )
    if (open) {
        FilterSheet(
            titleKey = titleKey,
            options = options,
            selected = selected,
            onPick = { value -> onPick(value); open = false },
            onDismiss = { open = false },
        )
    }
}
