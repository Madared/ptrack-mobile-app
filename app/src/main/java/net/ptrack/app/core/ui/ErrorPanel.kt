package net.ptrack.app.core.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import net.ptrack.app.core.UiState
import net.ptrack.app.core.string
import net.ptrack.app.core.ui.theme.LocalPtrackTokens
import net.ptrack.app.core.ui.theme.PtrackSpacing
import net.ptrack.app.core.ui.theme.PtrackType

/**
 * design.md §3.8 `ErrorPanel` (FR-25): the §3 code as a code line, a localized title, our
 * localized explanation, the contract `error.message` **verbatim inside our quoting
 * sentence**, `details[]` as `field › message` lines, then one primary action — Tentar de
 * novo — and a secondary contextual action (§11 E5/E6/E7).
 *
 * Never a toast, never a stack trace, never our copy replacing theirs (§8.9). Focus moves to
 * the retry button when the panel appears and the panel announces in a live region (§3.8,
 * §11 H3).
 *
 * @param state the error branch of a screen's [UiState]
 * @param onRetry re-issues the failed request (FR-25, §11 E8)
 * @param secondary optional contextual action: "Limpar filtros" for `invalid_parameter`,
 *   "Voltar" for `not_found` (§7.6)
 */
@Composable
fun ErrorPanel(
    state: UiState.Error,
    onRetry: () -> Unit,
    secondary: Pair<String, () -> Unit>? = null,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalPtrackTokens.current
    val focus = remember { FocusRequester() }
    val copy = ErrorCopy.of(state)
    val announcement = string("a11y.error.ler") + ", " + state.message
    LaunchedEffect(state) { runCatching { focus.requestFocus() } }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(PtrackSpacing.Esp6)
            .semantics {
                this[SemanticsProperties.Error] = announcement
                liveRegion = LiveRegionMode.Polite
            },
        verticalArrangement = Arrangement.spacedBy(PtrackSpacing.Esp3),
    ) {
        Text(
            text = if (copy.offline) string("erro.codigo_offline") else copy.code,
            style = PtrackType.Legenda,
            color = tokens.tintaSuave,
        )
        Text(text = string(copy.titleKey), style = PtrackType.TituloEstado, color = tokens.tinta)
        copy.bodyKey?.let { Text(text = string(it), style = PtrackType.CorpoUI, color = tokens.tintaSuave) }
        if (state.message.isNotBlank()) {
            Text(
                text = string("erro.mensagem_servico", state.message),
                style = PtrackType.CorpoUI,
                color = tokens.tinta,
            )
        }
        ErrorDetails(state.details.map { "${it.field} › ${it.message}" })
        PrimaryButton(
            label = string("erro.tentar"),
            onClick = onRetry,
            modifier = Modifier.focusRequester(focus),
        )
        // §3.8: one primary (retry) + one outlined secondary, never a second filled button.
        secondary?.let { (label, action) -> SecondaryButton(label = label, onClick = action) }
    }
}

/** `error.details[]` (contract §3): `field › message` meta lines, rendered only when non-empty. */
@Composable
internal fun ErrorDetails(lines: List<String>) {
    if (lines.isEmpty()) return
    val tokens = LocalPtrackTokens.current
    Column(verticalArrangement = Arrangement.spacedBy(PtrackSpacing.Esp1)) {
        lines.forEach { line -> Text(text = line, style = PtrackType.Meta, color = tokens.tintaSuave) }
    }
}

/**
 * The §3 code → §7.6 copy table. A transport failure is the one case where the code itself
 * localises (`erro.codigo_offline` = `sem_ligacao` / `no_connection`), because no contract
 * code was ever received.
 *
 * `internal_error` and any future unmapped code have NO explanation line in §7.6 — the panel
 * then shows the title plus the verbatim server message only (§8.19: an absent value is an
 * omitted line, never invented copy).
 */
internal data class ErrorCopy(
    val titleKey: String,
    val bodyKey: String?,
    val code: String,
    val offline: Boolean,
) {
    companion object {
        /** Picks the panel copy for [state]. */
        fun of(state: UiState.Error): ErrorCopy = when {
            state.offline -> ErrorCopy("erro.titulo_offline", "erro.corpo_offline", state.code, true)
            state.code == "not_found" -> ErrorCopy("erro.titulo_404", "erro.corpo_404", state.code, false)
            state.code == "invalid_parameter" -> ErrorCopy("erro.titulo_400", "erro.corpo_400", state.code, false)
            state.code == "service_unavailable" -> ErrorCopy("erro.titulo_503", "erro.corpo_503", state.code, false)
            else -> ErrorCopy("erro.titulo", null, state.code, false)
        }
    }
}
