package net.ptrack.app.core.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/**
 * design.md §1.4 spacing and density tokens. Screens and components use these names, never
 * raw values, so the ledger's flatness (Esp0 rows, full-bleed hairlines) stays auditable.
 */
object PtrackSpacing {
    /** List rows and ledger blocks — flat by design (§3.1). */
    val Esp0 = 0.dp

    /** Mark-to-label gap, chip internal icon gap. */
    val Esp1 = 4.dp

    /** Between paired elements, chip row gutters, bar-to-legend. */
    val Esp2 = 8.dp

    /** Chip horizontal padding, grid row gap, card inner vertical gap. */
    val Esp3 = 12.dp

    /** Screen gutter at every width; section bottom padding; card inner horizontal padding. */
    val Esp4 = 16.dp

    /** Section top padding after a rule; primary button horizontal padding. */
    val Esp5 = 20.dp

    /** Major section separation (detail-page blocks, About card). */
    val Esp6 = 24.dp

    /** Hero spacing: detail title to first rule. */
    val Esp7 = 32.dp

    /** Font-scale 130% ceiling the layout is verified at (§6.4). */
    val MaxFontScaleSp = 130
}

/** design.md §1.4 corner radii: near-square rubber stamps, never pills. */
object PtrackShape {
    /** Chips, badges, small buttons — 3dp. */
    val RaioChip = RoundedCornerShape(3.dp)

    /** Search field, outlined inputs, primary buttons — 6dp. */
    val RaioCampo = RoundedCornerShape(6.dp)

    /** Modal bottom sheets, top corners only — 10dp. */
    val RaioSheet = RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp)

    /** The stacked bar and skeleton blocks: square, no radius (§3.6). */
    val RaioZero = RoundedCornerShape(0.dp)
}

/** design.md §1.4 rules and key dimensions. */
object PtrackSizes {
    /** Hairline rule `Regua`. */
    val Filete = 1.dp

    /** Section rule, active nav indicator, control boundary `ReguaForte`. */
    val FileteGrosso = 2.dp

    /** Control boundary on chips/sheets (1.5dp in §3.4/§3.5). */
    val FileteControlo = 1.5.dp

    /** Minimum tap target for every interactive element. */
    val AlvoToque = 48.dp

    /** App bar height. */
    val TopBar = 64.dp

    /** Search field height. */
    val BarraBusca = 52.dp

    /** Filter chip row height. */
    val LinhaFiltros = 40.dp

    /** Chip visual height (§3.4). */
    val ChipVisual = 36.dp

    /** Vote-chip mark diameter (§3.5). */
    val VoteMark = 10.dp

    /** Hollow-mark stroke, in px at draw time (§1.2). */
    val FileteStrokePx = 3f

    /** Vote chip visual height (§3.5). */
    val VoteChipVisual = 28.dp

    /** List row, 2 lines. */
    val LinhaRegisto = 68.dp

    /** List row once the title clamps to 2 lines. */
    val LinhaRegistoLonga = 88.dp

    /** Attribution bar height. */
    val BarraAtribuicao = 40.dp

    /** Navigation bar height, including the top safe area. */
    val NavBar = 80.dp

    /** Plenary board bar height. */
    val PranchaVotacao = 40.dp

    /** Compact plenary board height, the v1.1 list variant (§3.6). */
    val PranchaCompacta = 8.dp

    /** Sheet radio row height (§3.4). */
    val LinhaSheet = 56.dp

    /** Definition-list row height (§3.13). */
    val LinhaDefinicao = 40.dp

    /** Definition-list label column (§3.13). */
    val ColunaRotulo = 96.dp

    /** Timeline rule x offset (§3.7). */
    val PrumoLinha = 8.dp

    /** Timeline row indent (§3.7). */
    val RecuoLinha = 24.dp

    /** Timeline marker diameter (§3.7). */
    val MarcoLinha = 7.dp

    /** Timeline marker outline, in dp (§3.7). */
    val MarcoStroke = 1.5.dp

    /** Inline auto-load spinner at the list foot (§3.10). */
    val Spinner = 24.dp

    /** §5 shared-axis entry offset: 24dp, no parallax zoom. */
    val TransitionOffset = 24.dp

    /** §5 content fade-up offset after a filter or search is applied. */
    val FadeUpOffset = 16.dp

    /** §2.2 width of the active nav indicator bar over its destination. */
    val IndicatorWidth = 48.dp

    /** The `↗` box beside the attribution source name (§3.9). */
    val GlyphAtribuicao = 14.dp

    /** Search field leading/trailing glyph box (§3.3). */
    val GlyphCampo = 24.dp

    /** Inline progress inside the search field while a query is in flight (§3.3). */
    val GlyphSpin = 16.dp

    /** Control boundary width for a selected chip or switch (§3.4, §3.11). */
    val ControloSelecionado = 1.5.dp

    /** Sheet maximum height as a fraction of the window (§3.4). */
    val SheetMaxHeight = 0.75f

    /** Skeleton row widths of the 6-row loading block (§3.8). */
    val EsqueletoLinha1 = 0.62f
    val EsqueletoLinha2 = 0.34f

    /** Skeleton line heights: the `ItemLista` line and the `Meta` line it sits above (§3.8). */
    val EsqueletoPrimaria = 17.dp
    val EsqueletoSecundaria = 12.dp

    /** Rows still below the viewport when the next page is requested (§3.10). */
    val PrefetchRows = 5

    /** `raw_vote` longer than this is truncated in the chip (§3.5). */
    val RawVoteMaxChars = 18
}
