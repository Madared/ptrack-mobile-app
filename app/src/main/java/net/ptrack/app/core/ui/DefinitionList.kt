package net.ptrack.app.core.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import net.ptrack.app.core.ui.theme.LocalPtrackTokens
import net.ptrack.app.core.ui.theme.PtrackSizes
import net.ptrack.app.core.ui.theme.PtrackSpacing

/**
 * design.md §3.13 `DefinitionList` — the only place this system puts a label beside content it
 * does not otherwise explain (§8.15). In v0 it serves exactly one block: Sobre
 * `Fonte dos dados`.
 *
 * Label column fixed at 96dp; 40dp rows; `Filete` between rows; **no vertical rules** — the
 * column gutter is the only separation. Each cell declares which side of the provenance split it
 * is on (§1.3): chrome labels are `Legenda` in `TintaSuave`, record labels (`datasets[].name`)
 * are `EtiquetaRegisto`, and values follow the same rule.
 *
 * A row whose value is absent stays an omitted **row**, never an empty cell (§8.19).
 */
@Composable
fun DefinitionList(rows: List<Definition>, modifier: Modifier = Modifier) {
    val visible = rows.filter { it.value.isNotBlank() }
    if (visible.isEmpty()) return
    Column(modifier = modifier.fillMaxWidth()) {
        visible.forEachIndexed { index, row ->
            if (index > 0) HairlineRule()
            DefinitionRow(row)
        }
    }
}

@Composable
private fun DefinitionRow(row: Definition) {
    val tokens = LocalPtrackTokens.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = PtrackSizes.LinhaDefinicao)
            .padding(vertical = PtrackSpacing.Esp2),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(PtrackSpacing.Esp4),
    ) {
        if (row.labelIsRecord) {
            RecordValue(text = row.label, kind = RecordKind.Label, clamp = 1, modifier = Modifier.width(PtrackSizes.ColunaRotulo))
        } else {
            ChromeText(
                text = row.label,
                kind = ChromeKind.Legend,
                modifier = Modifier.width(PtrackSizes.ColunaRotulo).padding(top = PtrackSpacing.Esp1),
            )
        }
        if (row.valueIsRecord) {
            RecordValue(text = row.value, kind = RecordKind.Meta)
        } else {
            ChromeText(text = row.value, kind = ChromeKind.MetaTabular, modifier = Modifier)
        }
    }
}

/**
 * One definition row.
 *
 * @param label chrome text (already resolved by the caller) or a published record span
 * @param value the cell value; blank values omit the row (§8.19)
 * @param labelIsRecord true when [label] came from the record, e.g. a `datasets[].name`
 * @param valueIsRecord true when [value] is a record value rendered verbatim
 */
data class Definition(
    val label: String,
    val value: String,
    val labelIsRecord: Boolean = false,
    val valueIsRecord: Boolean = false,
)
