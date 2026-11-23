package net.ptrack.app.core.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import net.ptrack.app.core.Footer
import net.ptrack.app.core.Page
import net.ptrack.app.core.string
import net.ptrack.app.core.ui.theme.LocalPtrackTokens
import net.ptrack.app.core.ui.theme.PtrackSpacing
import net.ptrack.app.core.ui.theme.PtrackType

/**
 * design.md §3.10 `PageCounter` — the ledger footer: the results sentence on the left,
 * `Página n de total_pages` on the right, both in `Meta` with tabular figures (§11 E10).
 *
 * `total_pages: 0` never reaches this component — that query renders `EmptyPanel` instead of a
 * counter (§3.10). A terminal page replaces the right rail with "Fim da lista" and auto-load
 * has already stopped (§3.10, §11 E9).
 */
@Composable
fun PageCounter(page: Page?, modifier: Modifier = Modifier) {
    val context = page ?: return
    val tokens = LocalPtrackTokens.current
    val results = if (context.items == 1) string("lista.resultados.unico") else string("lista.resultados", context.items)
    // §3.10: "Fim da lista" is the terminal answer to an out-of-range page (the contract
    // returns 200 + `data: []`); an ordinary last page still shows its counter.
    val rail = if (page.footer == Footer.End) string("lista.fim") else string("lista.pagina", page.number, page.total)
    Row(
        modifier = modifier.fillMaxWidth().padding(PtrackSpacing.Esp4),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = results, style = PtrackType.MetaTnum, color = tokens.tintaSuave)
        Text(text = rail, style = PtrackType.MetaTnum, color = tokens.tintaSuave)
    }
}
