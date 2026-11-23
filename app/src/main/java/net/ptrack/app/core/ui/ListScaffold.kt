package net.ptrack.app.core.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import net.ptrack.app.core.Page
import net.ptrack.app.core.UiState

/**
 * The frame every list screen is built from (design §2.3): the sticky work zone — search field
 * then filter chips — above the ruled ledger, and the §3.8 panel in the list area when there is
 * nothing to rule.
 *
 * Both list screens use it, so the search/filter chrome and the ledger states cannot drift
 * apart, and the features keep ownership of only what differs: which facets exist and what each
 * empty panel echoes.
 *
 * @param state the list branch of the screen's [UiState]
 * @param rows rows loaded so far (empty while a panel renders)
 * @param onLoadMore auto-load trigger (§3.10)
 * @param onRetry re-issues the failed request (FR-25)
 * @param searchText field content, hoisted by the ViewModel so it survives every state (§3.3)
 * @param onSearchChange typing
 * @param onSearchSubmit IME search — fires immediately, cancelling the pending debounce
 * @param placeholderKey registry key naming the searchable scope (§3.3)
 * @param labelKey registry key floated above the field while focused
 * @param chips the §3.4 chip row, rendered only when at least one catalogue exists
 * @param row one ledger row
 * @param footer the §3.10 page footer
 * @param panel the §3.8 panel for the Loading / Empty / Error branches
 */
@Composable
fun <T : Any> ListScaffold(
    state: UiState<List<T>>,
    rows: List<T>,
    searchText: String,
    onSearchChange: (String) -> Unit,
    onSearchSubmit: () -> Unit,
    placeholderKey: String,
    labelKey: String,
    chips: @Composable () -> Unit,
    row: @Composable (T) -> Unit,
    footer: @Composable (Page?) -> Unit,
    panel: @Composable (UiState<List<T>>) -> Unit,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        SearchField(
            value = androidx.compose.ui.text.input.TextFieldValue(searchText),
            onValueChange = { onSearchChange(it.text) },
            placeholderKey = placeholderKey,
            labelKey = labelKey,
            onSubmit = onSearchSubmit,
            busy = state is UiState.Loading,
        )
        chips()
        Ledger(
            state = state,
            rows = rows,
            onLoadMore = onLoadMore,
            onRetry = onRetry,
            row = { value -> row(value) },
            footer = footer,
            panel = { panel(it) },
        )
    }
}
