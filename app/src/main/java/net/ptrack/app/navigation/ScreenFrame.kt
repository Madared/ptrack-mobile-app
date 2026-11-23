package net.ptrack.app.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * The frame of one screen: its §2.1 app bar plus its content, inside the app-wide frame that
 * carries the attribution bar and the nav bar (§2.2).
 *
 * A nested frame is deliberate: the app bar belongs to the screen (its title is chosen by the
 * screen's own provenance rule), while the legal attribution and the destinations do not, and
 * this keeps the two concerns from being passed through every signature.
 */
@Composable
fun ScreenFrame(
    title: TopBarTitle,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        modifier = modifier.fillMaxWidth(),
        topBar = { PtrackTopBar(title, onBack = onBack) },
        content = content,
    )
}
