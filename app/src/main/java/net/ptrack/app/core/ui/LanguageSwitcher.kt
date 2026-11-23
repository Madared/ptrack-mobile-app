package net.ptrack.app.core.ui

import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import net.ptrack.app.core.string
import net.ptrack.app.core.supportedLocales
import net.ptrack.app.core.ui.theme.LocalPtrackTokens
import net.ptrack.app.core.ui.theme.PtrackSizes
import net.ptrack.app.core.ui.theme.PtrackType

/**
 * design.md §3.11 `LanguageSwitcher` — FR-35.
 *
 * One segment per **registered** locale, read from `LocaleRegistry.supported` through
 * [supportedLocales]: the control grows to three segments the day a third JSON resource is
 * added, with no code change (§11 G6, AD-10). Selected = `Selecao` fill + `VerdeSelo` boundary
 * + `✓`; height is the §1.4 48dp touch target.
 *
 * @param locale the active locale code
 * @param onSelect the code the user chose; the caller persists it and the registry recomposes
 *   the whole tree in place (§11 G1)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguageSwitcher(locale: String, onSelect: (String) -> Unit, modifier: Modifier = Modifier) {
    val codes = supportedLocales
    val tokens = LocalPtrackTokens.current
    SingleChoiceSegmentedButtonRow(modifier = modifier.fillMaxWidth().defaultMinSize(minHeight = PtrackSizes.AlvoToque)) {
        codes.forEachIndexed { index, code ->
            SegmentedButton(
                selected = code == locale,
                onClick = { onSelect(code) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = codes.size),
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = tokens.selecao,
                    activeContentColor = tokens.tinta,
                    inactiveContainerColor = tokens.superficie,
                    inactiveContentColor = tokens.tintaSuave,
                ),
                border = androidx.compose.foundation.BorderStroke(
                    width = if (code == locale) PtrackSizes.ControloSelecionado else PtrackSizes.Filete,
                    color = if (code == locale) tokens.selo else tokens.reguaForte,
                ),
                icon = { if (code == locale) GlyphMark(Glyph.Check, tokens.selo, PtrackSizes.GlyphCampo) },
            ) {
                Text(text = code.uppercase(), style = PtrackType.Etiqueta)
            }
        }
    }
}

/** The §3.11 helper that explains why record values do not move with the locale (§7.6). */
@Composable
fun LanguageHelper(modifier: Modifier = Modifier) {
    Text(text = string("sobre.idioma.nota"), style = PtrackType.Meta, color = LocalPtrackTokens.current.tintaSuave, modifier = modifier)
}
