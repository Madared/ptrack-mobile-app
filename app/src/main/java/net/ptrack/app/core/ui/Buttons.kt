package net.ptrack.app.core.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import net.ptrack.app.core.ui.theme.LocalPtrackTokens
import net.ptrack.app.core.ui.theme.PtrackShape
import net.ptrack.app.core.ui.theme.PtrackSizes
import net.ptrack.app.core.ui.theme.PtrackSpacing
import net.ptrack.app.core.ui.theme.PtrackType

/**
 * design.md §3.8 buttons. Two kinds are used by panels — [PrimaryButton] (the single filled
 * `VerdeSelo` action of a state) and [TextAction] (secondary and empty-state actions) — and
 * §8.12 bars a second filled button on the same screen.
 *
 * Heights are the §1.4 48dp touch target, never the smaller visual ink height.
 */

/** §3.8 primary button: `VerdeSelo` fill, white `Etiqueta` label, `RaioCampo`, 48dp. */
@Composable
fun PrimaryButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalPtrackTokens.current
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = PtrackSizes.AlvoToque),
        shape = PtrackShape.RaioCampo,
        colors = ButtonDefaults.buttonColors(
            containerColor = tokens.seloFill,
            contentColor = tokens.sobreSeloFill,
        ),
        contentPadding = PaddingValues(
            horizontal = PtrackSpacing.Esp5,
            vertical = PtrackSpacing.Esp3,
        ),
    ) {
        Text(text = label, style = PtrackType.Etiqueta)
    }
}

/** §3.8 text button: `VerdeSelo` label, no fill, no shadow. */
@Composable
fun TextAction(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalPtrackTokens.current
    TextButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = PtrackSizes.AlvoToque),
        colors = ButtonDefaults.textButtonColors(contentColor = tokens.selo),
    ) {
        Text(text = label, style = PtrackType.CorpoUI)
    }
}

/**
 * design.md §3.8 secondary button: outlined 1.5dp `VerdeSelo`, `Tinta` label, 48dp touch.
 * Reserved for the one contextual action beside a panel 1s primary retry; empty-panel actions are
 * text buttons (§3.8), and §8.12 bars a second filled button on the same state.
 */
@Composable
fun SecondaryButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalPtrackTokens.current
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = PtrackSizes.AlvoToque),
        shape = PtrackShape.RaioCampo,
        border = BorderStroke(PtrackSizes.ControloSelecionado, tokens.selo),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = tokens.tinta),
        contentPadding = PaddingValues(horizontal = PtrackSpacing.Esp5, vertical = PtrackSpacing.Esp3),
    ) {
        Text(text = label, style = PtrackType.Etiqueta)
    }
}
