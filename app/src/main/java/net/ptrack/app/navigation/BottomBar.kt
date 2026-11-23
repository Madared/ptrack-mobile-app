package net.ptrack.app.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import net.ptrack.app.core.string
import net.ptrack.app.core.ui.theme.LocalPtrackTokens
import net.ptrack.app.core.ui.theme.PtrackSizes
import net.ptrack.app.core.ui.theme.PtrackType

/**
 * design.md §2.2 nav bar: three destinations in the normative order, active = `VerdeSelo` icon+label with
 * a 2dp top indicator, inactive = `TintaSuave`. Tabs swap content without animation (§5) — the
 * indicator is the only motion here.
 */
@Composable
internal fun BottomBar(selected: Screen, onSelect: (Screen) -> Unit) {
    val destinations = listOf(Screen.Iniciativas to "nav.iniciativas", Screen.Deputados to "nav.deputados", Screen.Sobre to "nav.sobre")
    Row(modifier = Modifier.fillMaxWidth().height(PtrackSizes.NavBar)) {
        destinations.forEach { (screen, labelKey) ->
            Destination(labelKey = labelKey, screen = screen, isSelected = screen == selected, onSelect = onSelect, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun Destination(
    labelKey: String,
    screen: Screen,
    isSelected: Boolean,
    onSelect: (Screen) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalPtrackTokens.current
    val label = string(labelKey)
    val ink = if (isSelected) tokens.selo else tokens.tintaSuave
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onSelect(screen) }
            .semantics {
                role = Role.Tab
                selected = isSelected
                contentDescription = label
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        if (isSelected) {
            // §2.2: the active mark is a 2dp bar over the destination, not a pill fill.
            Box(modifier = Modifier.size(width = PtrackSizes.IndicatorWidth, height = PtrackSizes.FileteGrosso).background(tokens.selo))
        }
        Icon(imageVector = iconOf(screen), contentDescription = null, tint = ink, modifier = Modifier.size(PtrackSizes.GlyphCampo))
        Text(text = label, style = PtrackType.Etiqueta, color = ink)
    }
}

/** §7.1 labels are the announcement; the icons are Material Symbols, decoration only (§6.9). */
private fun iconOf(screen: Screen): ImageVector = when (screen) {
    Screen.Iniciativas, is Screen.IniciativaDetail -> Icons.Filled.List
    Screen.Deputados, is Screen.DeputadoDetail -> Icons.Filled.Person
    Screen.Sobre -> Icons.Filled.Info
}

