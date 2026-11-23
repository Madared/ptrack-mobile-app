package net.ptrack.app.core.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import net.ptrack.app.core.ui.theme.LocalPtrackTokens
import net.ptrack.app.core.ui.theme.PtrackType

/**
 * The two text entry points of the system, named by PROVENANCE so the serif/sans split cannot
 * drift: [RecordValue] renders text that came from the AR (PT Serif, verbatim, untranslated —
 * NFR-11) and [ChromeText] renders text that is ours (IBM Plex Sans, localized — FR-35).
 *
 * A screen choosing the wrong one is a design §8.2 / §11 A2 fail, which is why features call
 * these instead of a raw `Text` with a hand-picked style.
 */

/** Which record slot a value sits in (design §1.3). */
enum class RecordKind {
    /** Detail-page name or iniciativa title. */
    Title,

    /** List-row primary name/title. */
    Item,

    /** Event description, author list, record prose. */
    Body,

    /** Small record span: constituency, party name, dataset name. */
    Meta,

    /** Record span in a label slot: `tipo`, `estado`, acronym. */
    Label,

    /** Quoted `raw_vote`: the only italic in the system (§1.3). */
    Raw,
}

/** Which chrome slot a label sits in (design §1.3). */
enum class ChromeKind {
    /** Localized screen title. */
    ScreenTitle,

    /** Panel title (empty/error). */
    PanelTitle,

    /** About paragraph, error body. */
    Body,

    /** Counter, date, helper, field label. */
    Meta,

    /** Numeric column: counters and dates, tabular. */
    MetaTabular,

    /** Definition-list and attribution label. */
    Legend,

    /** Chip and button text. */
    Label,
}

/**
 * A record value: PT Serif, `Tinta` (or `TintaMedia` under a heading, §1.1 alias), never
 * re-cased, never translated (§8.1).
 *
 * @param clamp 2-line ellipsis for a list row; a detail page always passes `0` for no clamp
 */
@Composable
fun RecordValue(
    text: String,
    kind: RecordKind,
    modifier: Modifier = Modifier,
    clamp: Int = 0,
) {
    val style = recordStyle(kind)
    Text(
        text = text,
        style = style,
        color = if (kind == RecordKind.Body) LocalPtrackTokens.current.tintaMedia else LocalPtrackTokens.current.tinta,
        maxLines = if (clamp > 0) clamp else Int.MAX_VALUE,
        overflow = if (clamp > 0) TextOverflow.Ellipsis else TextOverflow.Clip,
        modifier = modifier,
    )
}

/** Localized chrome text in Plex Sans (§8.2): titles, labels, counters, error copy. */
@Composable
fun ChromeText(text: String, kind: ChromeKind, modifier: Modifier = Modifier, emphasis: Boolean = false) {
    val tokens = LocalPtrackTokens.current
    Text(
        text = text,
        style = chromeStyle(kind),
        color = chromeColor(kind, tokens.tinta, tokens.tintaSuave, tokens.selo, emphasis),
        modifier = modifier,
    )
}

private fun recordStyle(kind: RecordKind): TextStyle = when (kind) {
    RecordKind.Title -> PtrackType.TituloRegisto
    RecordKind.Item -> PtrackType.ItemLista
    RecordKind.Body -> PtrackType.CorpoRegisto
    RecordKind.Meta -> PtrackType.MetaRegisto
    RecordKind.Label -> PtrackType.EtiquetaRegisto
    RecordKind.Raw -> PtrackType.RawVoteRegisto
}

private fun chromeStyle(kind: ChromeKind): TextStyle = when (kind) {
    ChromeKind.ScreenTitle -> PtrackType.TituloEcran
    ChromeKind.PanelTitle -> PtrackType.TituloEstado
    ChromeKind.Body -> PtrackType.CorpoUI
    ChromeKind.Meta -> PtrackType.Meta
    ChromeKind.MetaTabular -> PtrackType.MetaTnum
    ChromeKind.Legend -> PtrackType.Legenda
    ChromeKind.Label -> PtrackType.Etiqueta
}

private fun chromeColor(kind: ChromeKind, tinta: androidx.compose.ui.graphics.Color, suave: androidx.compose.ui.graphics.Color, selo: androidx.compose.ui.graphics.Color, emphasis: Boolean) =
    when {
        emphasis -> selo
        kind == ChromeKind.Body || kind == ChromeKind.ScreenTitle || kind == ChromeKind.PanelTitle -> tinta
        else -> suave
    }
