package net.ptrack.app.core.ui

import androidx.compose.runtime.Composable
import net.ptrack.app.core.UiState
import net.ptrack.app.core.string

/**
 * The §3.8 panel family for a list — Loading, Empty and Error — in the one place, so both
 * ledgers get identical states and neither can invent a screen of its own (FR-21, FR-25).
 *
 * A `200` with `data: []` renders [EmptyPanel] and never an error (§8.18, §11 E3); the empty
 * body echoes what the user actually typed (§11 E4), and the error body is the contract message
 * verbatim (§8.9, §11 E6).
 *
 * @param state the list state; the Success branch renders nothing here (the ledger does)
 * @param query the user's own search text, echoed verbatim in the empty body
 * @param emptyTitleKey §7.5 title key for this list
 * @param emptyBodyKey §7.5 body key, whose template takes the query
 * @param clearLabelKey §7 key of the clear-filters action (chrome differs per surface)
 * @param extraActions list-specific secondary actions (e.g. "Procurar em todas as legislaturas")
 */
@Composable
fun <T : Any> ListStates(
    state: UiState<List<T>>,
    query: String?,
    emptyTitleKey: String,
    emptyBodyKey: String,
    onRetry: () -> Unit,
    onClearFilters: () -> Unit,
    clearLabelKey: String = "filter.clear",
    hintKey: String? = null,
    extraActions: List<Pair<String, () -> Unit>> = emptyList(),
) {
    when (state) {
        is UiState.Loading -> LoadingState()

        is UiState.Empty -> EmptyPanel(
            titleKey = emptyTitleKey,
            bodyKey = emptyBodyKey,
            echo = query?.takeIf { it.isNotBlank() },
            body = string(emptyBodyKey, query.orEmpty()),
            hint = hintKey?.let { string(it) },
            actions = listOf(string(clearLabelKey) to onClearFilters) + extraActions,
        )

        is UiState.Error -> ErrorPanel(
            state = state,
            onRetry = onRetry,
            secondary = when (state.code) {
                "invalid_parameter" -> string("erro.acao_400") to onClearFilters
                else -> null
            },
        )

        is UiState.Success -> Unit
    }
}
