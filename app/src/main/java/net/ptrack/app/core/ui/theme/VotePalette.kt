package net.ptrack.app.core.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import net.ptrack.shared.model.VoteValue

/**
 * The five §1.2 vote marks as drawable glyphs. Shape carries what colour alone cannot
 * (protanopia/deuteranopia cover for the green/red pair): absence is hollow, an unmapped
 * value is a diamond, and neither can be misread as a stance (§1.2, §11 B2).
 */
enum class VoteGlyph {
    /** Filled choice: `favorable`, `against`, `abstention`. */
    Disc,

    /** Hollow 1dp-outline mark: `absent` — never filled. */
    Hollow,

    /** Diamond: `other` (unclassified / unmapped). */
    Diamond,
}

/**
 * design.md §3.5 + §1.2 — the closed vote palette: mark, tint, glyph and the registry key of
 * the localized label for each of the five contract `vote` values.
 *
 * Mapping is ONLY ever on [VoteValue] (contract §4, design §8.8): `raw_vote` is never switched
 * on, never parsed and never used to choose colour or shape. A value outside the §4 vocabulary
 * is normalised to [VoteValue.OTHER] by `Vote.of` in `:shared`, so this lookup is total and an
 * unknown vote cannot crash the UI (§11 B4).
 *
 * @param value the contract vote value
 * @param labelKey string-registry key of the vote label (design §7.3) — chrome, so Plex Sans
 * @param glyph mark shape drawn beside the label
 * @param mark light mark colour
 * @param tint light tint background
 * @param markDark dark mark colour (§1.2 dark column)
 * @param tintDark dark tint background
 */
@Immutable
data class VoteStyle(
    val value: VoteValue,
    val labelKey: String,
    val glyph: VoteGlyph,
    val mark: Color,
    val tint: Color,
    val markDark: Color,
    val tintDark: Color,
) {
    /**
     * The computed contrast pair for the current theme (§1.2 table, §1.5 vote row):
     * tint background + mark foreground, so a `favorable` green stays recognizably the same
     * green in both themes while every pair clears AA for the 13sp `Etiqueta` it carries.
     */
    fun pair(dark: Boolean): VotePair = if (dark) VotePair(markDark, tintDark) else VotePair(mark, tint)
}

/** A mark/tint pair resolved by [VoteStyle.pair]. */
data class VotePair(val mark: Color, val tint: Color)

/**
 * design.md §3.5/§3.6 — the palette table and the fixed slot order
 * favorable → against → abstention → absent → other.
 */
object VotePalette {
    /** Board segment, legend and chip order; §3.6 item 1 bars any other order. */
    val ordered: List<VoteStyle> = listOf(
        VoteStyle(
            VoteValue.FAVORABLE, "voto.favoravel", VoteGlyph.Disc,
            VotoFavoravel, VotoFavoravelTinta, VotoFavoravelEscuro, VotoFavoravelTintaEscura,
        ),
        VoteStyle(
            VoteValue.AGAINST, "voto.contra", VoteGlyph.Disc,
            VotoContra, VotoContraTinta, VotoContraEscuro, VotoContraTintaEscura,
        ),
        VoteStyle(
            VoteValue.ABSTENTION, "voto.abstencao", VoteGlyph.Disc,
            VotoAbstencao, VotoAbstencaoTinta, VotoAbstencaoEscuro, VotoAbstencaoTintaEscura,
        ),
        VoteStyle(
            VoteValue.ABSENT, "voto.ausente", VoteGlyph.Hollow,
            VotoAusente, VotoAusenteTinta, VotoAusenteEscuro, VotoAusenteTintaEscura,
        ),
        VoteStyle(
            VoteValue.OTHER, "voto.outro", VoteGlyph.Diamond,
            VotoOutro, VotoOutroTinta, VotoOutroEscuro, VotoOutroTintaEscura,
        ),
    )

    /** Total lookup: every [VoteValue] has exactly one style (the enum is closed at five). */
    fun styleOf(value: VoteValue): VoteStyle = ordered.first { it.value == value }
}
