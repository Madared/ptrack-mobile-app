package net.ptrack.app.navigation

import androidx.compose.runtime.Composable
import net.ptrack.app.core.string
import net.ptrack.app.core.ui.theme.PtrackType
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.graphics.Color

/**
 * The app-bar title of a screen, chosen by PROVENANCE (design §2.1, §8.2):
 *
 * | kind | text | face |
 * |---|---|---|
 * | root tab | the unlocalized wordmark `PTrack` | PT Serif 700 |
 * | other root | the localized screen title | Plex Sans 600 |
 * | detail | the record's own short identity | PT Serif (`TituloRegisto`) |
 *
 * @param chromeKey registry key for a chrome title; `null` for the other two kinds
 * @param recordValue a record string (surname, `12/XVII`) or the wordmark, when [wordmark]
 * @param wordmark true on the root tab, the only place the product names itself
 * @param selector true on the two list screens, false on details and on Sobre (§2.1, C2/C3)
 */
data class TopBarTitle(
    val chromeKey: String? = null,
    val recordValue: String? = null,
    val wordmark: Boolean = false,
    val selector: Boolean = false,
) {
    /** Resolves the displayed text: chrome through the registry, record values verbatim. */
    @Composable
    fun render(): String = when {
        wordmark -> string("app.name")
        recordValue != null -> recordValue
        else -> string(chromeKey.orEmpty())
    }

    /** Serif for the wordmark and for record values; sans for localized chrome (§8.2). */
    fun style(ink: Color): TextStyle = when {
        recordValue != null -> PtrackType.TituloRegisto.merge(color = ink)
        wordmark -> PtrackType.MarcaWordmark
        else -> PtrackType.TituloEcran
    }

    private fun TextStyle.merge(color: Color) = copy(color = color)

    companion object {
        /** The root tab: `PTrack` in serif, with the legislature selector (§2.1). */
        fun wordmark() = TopBarTitle(wordmark = true, selector = true)

        /** A non-root tab: localized chrome title, selector on the list tabs only. */
        fun chrome(key: String, selector: Boolean = false) = TopBarTitle(chromeKey = key, selector = selector)

        /** A detail page: the record's own short identity, never our label (§2.1). */
        fun record(value: String?) = TopBarTitle(recordValue = value)
    }
}
