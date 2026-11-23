package net.ptrack.app.core.ui.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import net.ptrack.app.R

/**
 * design.md §1.3 — the two bundled families.
 *
 * The split is by PROVENANCE, not decoration: [PtrackFonts.Serif] renders only text that came
 * from the Assembleia da República (record values, displayed verbatim and never translated —
 * NFR-11) plus the unlocalized wordmark; [PtrackFonts.Sans] renders only PTrack's own chrome,
 * which is the layer the locale switch moves (FR-35). A record value in sans, or a localized
 * string in serif, is a §11 A2 fail.
 */
object PtrackFonts {
    /** PT Serif 400 / 700 / 400 italic — the record layer. */
    val Serif: FontFamily = FontFamily(
        Font(R.font.pt_serif_regular, FontWeight.Normal),
        Font(R.font.pt_serif_bold, FontWeight.Bold),
        Font(R.font.pt_serif_italic, FontWeight.Normal, FontStyle.Italic),
    )

    /** IBM Plex Sans 400 / 500 / 600 — the chrome layer. */
    val Sans: FontFamily = FontFamily(
        Font(R.font.plex_sans_regular, FontWeight.Normal),
        Font(R.font.plex_sans_medium, FontWeight.Medium),
        Font(R.font.plex_sans_semibold, FontWeight.SemiBold),
    )
}

/** Tabular figures, applied to every numeral column and counter (design §1.3, audit A6). */
internal const val TabularFigures = "tnum"

private fun record(size: Int, lh: Int, weight: FontWeight = FontWeight.Normal) = TextStyle(
    fontFamily = PtrackFonts.Serif,
    fontSize = size.sp,
    lineHeight = lh.sp,
    fontWeight = weight,
)

private fun chrome(
    size: Int,
    lh: Int,
    weight: FontWeight = FontWeight.Normal,
    tracking: Float = 0f,
    tabular: Boolean = false,
) = TextStyle(
    fontFamily = PtrackFonts.Sans,
    fontSize = size.sp,
    lineHeight = lh.sp,
    fontWeight = weight,
    letterSpacing = tracking.em,
    fontFeatureSettings = if (tabular) TabularFigures else null,
)

/**
 * design.md §1.3 type scale; every size is `sp` so 130% font scale reflows instead of
 * clipping (§6.4). A token ending in `Registo` is a record span (serif); the rest is chrome.
 */
object PtrackType {
    /** The unlocalized wordmark `PTrack` — root tab app bar only. */
    val MarcaWordmark = record(20, 26, FontWeight.Bold)

    /** App-bar page title (`Deputados`, `Sobre`) — localized chrome. */
    val TituloEcran = chrome(20, 26, FontWeight.SemiBold)

    /** Detail-page name / iniciativa title — record value. */
    val TituloRegisto = record(21, 28, FontWeight.Bold)

    /** Empty/error panel titles — localized chrome. */
    val TituloEstado = chrome(20, 26, FontWeight.SemiBold)

    /** Event descriptions, author lists, verbatim record prose. */
    val CorpoRegisto = record(16, 24)

    /** List-row primary name/title (2-line max). */
    val ItemLista = record(17, 22)

    /** Chrome labels only: chip text, badge text, segmented buttons. */
    val Etiqueta = chrome(13, 18, FontWeight.Medium)

    /** Small record spans in a label slot: party acronym, `estado`, `tipo`. */
    val EtiquetaRegisto = record(13, 18)

    /** Chrome meta: counters, helper text, field labels. */
    val Meta = chrome(12, 16)

    /** Chrome meta for dates and page counters — tabular. */
    val MetaTnum = chrome(12, 16, tabular = true)

    /** Small record spans: constituency, party `name`, dataset names. */
    val MetaRegisto = record(12, 16)

    /** Definition-list labels, attribution-strip label. */
    val Legenda = chrome(11, 14, FontWeight.Medium, tracking = 0.1f)

    /** Plenary-board counts — tabular. */
    val NumeroVoto = chrome(20, 24, FontWeight.SemiBold, tabular = true)

    /** About paragraphs, error body. */
    val CorpoUI = chrome(14, 20)

    /** Quoted `raw_vote` inside a chip: the only italic in the system (§1.3, §8.16). */
    val RawVoteRegisto = TextStyle(
        fontFamily = PtrackFonts.Serif,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        fontStyle = FontStyle.Italic,
    )
}
