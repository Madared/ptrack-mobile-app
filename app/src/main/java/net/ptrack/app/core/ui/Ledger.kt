package net.ptrack.app.core.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import net.ptrack.app.core.Footer
import net.ptrack.app.core.Page
import net.ptrack.app.core.UiState
import net.ptrack.app.core.string
import net.ptrack.app.core.ui.theme.LocalPtrackTokens
import net.ptrack.app.core.ui.theme.PtrackSizes
import net.ptrack.app.core.ui.theme.PtrackSpacing
import net.ptrack.app.core.ui.theme.PtrackType

/**
 * The ledger container shared by all four lists (§3.1, §3.10): one flat ruled `LazyColumn`,
 * the auto-load trigger, and the page footer. Server order is preserved — nothing here sorts
 * or filters loaded pages (§8.10, §8.11, AD-11).
 *
 * @param state the list branch of a screen's [UiState]
 * @param rows rows loaded so far; the §3.8 panel renders instead while there are none
 * @param onLoadMore request the next page — fires [PtrackSizes.PrefetchRows] rows before the end
 * @param onRetry re-issues the failed page, keeping filters, search and scroll (§11 E8)
 * @param row renders one record
 * @param footer the §3.10 footer for the current page context
 * @param panel the §3.8 panel for the Loading / Empty / Error branches
 */
@Composable
fun <T : Any> Ledger(
    state: UiState<List<T>>,
    rows: List<T>,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit,
    row: @Composable LazyItemScope.(T) -> Unit,
    footer: @Composable (Page?) -> Unit,
    panel: @Composable (UiState<List<T>>) -> Unit,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
) {
    val nearEnd = remember {
        derivedStateOf {
            val last = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
            rows.isNotEmpty() && last >= rows.size - PtrackSizes.PrefetchRows
        }
    }
    LaunchedEffect(nearEnd.value, rows.size, state) {
        if (nearEnd.value && state is UiState.Success) onLoadMore()
    }
    if (state is UiState.Success) {
        LazyColumn(modifier = modifier, state = listState) {
            itemsIndexed(rows) { _, value -> row(value) }
            item {
                footer(state.page)
                PageFooter(state.page, onRetry)
            }
        }
    } else {
        Box(modifier = modifier) { panel(state) }
    }
}

/**
 * §3.10 footers: the inline 24dp spinner while the next page is in flight, the verbatim
 * contract message plus retry when a page failed with content already on screen (§11 E11 — no
 * full-page wipe), and nothing else; "Fim da lista" and the counter are [footer]'s job.
 */
@Composable
private fun PageFooter(page: Page?, onRetry: () -> Unit) {
    val tokens = LocalPtrackTokens.current
    when (val footer = page?.footer) {
        Footer.Loading -> Box(modifier = Modifier.padding(PtrackSpacing.Esp4)) {
            CircularProgressIndicator(
                modifier = Modifier.size(PtrackSizes.Spinner),
                color = tokens.selo,
                strokeWidth = PtrackSizes.FileteGrosso,
            )
        }

        is Footer.Failed -> Column(modifier = Modifier.padding(horizontal = PtrackSpacing.Esp4)) {
            // FR-25: the contract message reaches the user verbatim, even in the footer.
            Text(text = footer.error.message, style = PtrackType.Meta, color = tokens.tintaSuave)
            TextAction(label = string("erro.tentar"), onClick = onRetry)
        }

        else -> Unit
    }
}
