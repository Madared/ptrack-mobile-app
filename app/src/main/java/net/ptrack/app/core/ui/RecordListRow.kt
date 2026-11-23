package net.ptrack.app.core.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import net.ptrack.app.core.string
import net.ptrack.app.core.ui.theme.LocalPtrackTokens
import net.ptrack.app.core.ui.theme.PtrackMotion
import net.ptrack.app.core.ui.theme.PtrackSizes
import net.ptrack.app.core.ui.theme.PtrackSpacing

/**
 * design.md §3.1 `RecordListRow` — the ledger row every one of the four lists is built from.
 *
 * Flat by design: no card, no radius, no shadow, no gap between rows — a continuous ruled
 * page, because the record is a sequence, not a set of objects (§3.1, §11 A5). The alignment
 * grammar of §2 holds: record text left-aligned, numbers in the right rail.
 *
 * One merged accessibility node with `role = Role.Button` and `onClickLabel` from
 * `a11y.registo.abrir` (§3.1 Rev 2, §11 H3): rows open a record and carry no in-row action,
 * so a chip inside a row is inert (§3.5). Compose ships no link role; the announced
 * double-tap action is the platform-legal substitute.
 *
 * @param statement the merged reading-order sentence a screen reader announces
 * @param onNavigate opens the record this row belongs to
 * @param tall the 88dp shape, used once the primary text clamps to two lines (§3.1)
 * @param lines the row's content, laid out as its lines top-down
 */
@Composable
fun RecordListRow(
    statement: String,
    onNavigate: () -> Unit,
    modifier: Modifier = Modifier,
    tall: Boolean = false,
    lines: @Composable ColumnScope.() -> Unit,
) {
    val tokens = LocalPtrackTokens.current
    val source = remember { MutableInteractionSource() }
    val pressed = source.collectIsPressedAsState().value
    Column(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = if (tall) PtrackSizes.LinhaRegistoLonga else PtrackSizes.LinhaRegisto)
            .background(PressedFill(tokens.selecao, pressed))
            .clickable(
                interactionSource = source,
                indication = null,
                onClickLabel = string("a11y.registo.abrir"),
                role = Role.Button,
                onClick = onNavigate,
            )
            .semantics(mergeDescendants = true) {
                contentDescription = statement
                role = Role.Button
            }
            .padding(horizontal = PtrackSpacing.Esp4),
        verticalArrangement = Arrangement.spacedBy(PtrackSpacing.Esp2),
    ) {
        lines()
        HairlineRule()
    }
}

/**
 * A row line: leading record content, then the right rail — a number, a date or a badge,
 * right-aligned and tabular (§2).
 */
@Composable
fun RowLine(leading: @Composable RowScope.() -> Unit, trailing: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(modifier = Modifier.weight(1f, fill = false), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(PtrackSpacing.Esp2)) {
            leading()
        }
        trailing()
    }
}

/** §3.1 pressed treatment: a `Selecao` fill, 90ms in / 140ms out; no scale, no extra ripple. */
@Composable
private fun PressedFill(selcao: Color, pressed: Boolean): Color =
    animateColorAsState(
        targetValue = if (pressed) selcao else Color.Transparent,
        animationSpec = tween(if (pressed) PtrackMotion.Micro else PtrackMotion.Short),
        label = "row-pressed",
    ).value
