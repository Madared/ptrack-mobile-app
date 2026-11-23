package net.ptrack.app.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * design.md §1 non-Material tokens (paper, rules, skeleton, record prose) exposed to every
 * component. Material3's `ColorScheme` cannot carry them, and §8.24 bars re-declaring the
 * hexes, so they are read from [LocalPtrackTokens] instead — the second (and only) place
 * colours are resolved.
 *
 * @property papel window background
 * @property superficie rows, sheets, fields, panels
 * @property tinta primary text and meaningful rules
 * @property tintaSuave secondary text: meta, helper, disabled labels
 * @property tintaMedia record prose under a heading (§1.1 alias, never an alpha fade)
 * @property regua hairline row separators
 * @property reguaForte control boundaries and sheet top rules
 * @property selecao selected/pressed fill
 * @property esqueleto loading-skeleton blocks
 * @property selo brand hue used for text, links and marks
 * @property seloFill brand hue used for filled buttons and the app bar
 * @property sobreSeloFill text on a [seloFill] surface
 * @property dark which reference set this is — §1.2 resolves a vote pair per theme, and the
 *   hue identity must hold across both (§1.5)
 * @property dynamicColorOff §1.6 — always true; a wallpaper palette would change vote meanings
 */
@Immutable
data class PtrackTokens(
    val papel: Color,
    val superficie: Color,
    val tinta: Color,
    val tintaSuave: Color,
    val tintaMedia: Color,
    val regua: Color,
    val reguaForte: Color,
    val selecao: Color,
    val esqueleto: Color,
    val selo: Color,
    val seloFill: Color,
    val sobreSeloFill: Color,
    val dark: Boolean,
    val dynamicColorOff: Boolean = true,
)

private val LightTokens = PtrackTokens(
    papel = Papel,
    superficie = Superficie,
    tinta = Tinta,
    tintaSuave = TintaSuave,
    tintaMedia = TintaMedia,
    regua = Regua,
    reguaForte = ReguaForte,
    selecao = Selecao,
    esqueleto = Esqueleto,
    selo = VerdeSelo,
    seloFill = VerdeSelo,
    sobreSeloFill = BrancoSobreSelo,
    dark = false,
)

private val DarkTokens = PtrackTokens(
    papel = PapelEscuro,
    superficie = SuperficieEscura,
    tinta = TintaEscuro,
    tintaSuave = TintaSuaveEscuro,
    tintaMedia = TintaMediaEscuro,
    regua = ReguaEscura,
    reguaForte = ReguaForteEscuro,
    selecao = SelecaoEscura,
    esqueleto = EsqueletoEscuro,
    selo = VerdeSeloEscuro,
    seloFill = VerdeSeloSuave,
    sobreSeloFill = BrancoSobreSelo,
    dark = true,
)

/** The theme entry point name is pinned by design §8.24. */
@Composable
fun PtrackTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    @Suppress("UNUSED_PARAMETER") dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) PtrackDarkScheme else PtrackLightScheme,
        typography = PtrackMaterialTypography,
        content = {
            CompositionLocalProvider(LocalPtrackTokens provides if (darkTheme) DarkTokens else LightTokens) {
                content()
            }
        },
    )
}

/**
 * design.md §1.6 — Material You / dynamic colour is OFF and not reachable: the vote palette's
 * computed contrast pairs (§1.2) are the app's only semantic channel, so a wallpaper-derived
 * palette must never be able to change the meaning of a recorded vote. The parameter exists
 * only to document the bar; no `dynamicDarkColorScheme`/`dynamicLightColorScheme` call
 * appears anywhere in :app (§11 A4).
 */
val LocalPtrackTokens = staticCompositionLocalOf { LightTokens }

private val PtrackLightScheme: ColorScheme = lightColorScheme(
    primary = VerdeSelo,
    onPrimary = BrancoSobreSelo,
    secondary = VerdeSelo,
    onSecondary = BrancoSobreSelo,
    surface = Superficie,
    onSurface = Tinta,
    background = Papel,
    onBackground = Tinta,
    outline = ReguaForte,
    outlineVariant = Regua,
    error = VotoContra,
    onError = BrancoSobreSelo,
    scrim = Tinta,
)

private val PtrackDarkScheme: ColorScheme = darkColorScheme(
    primary = VerdeSeloEscuro,
    onPrimary = PapelEscuro,
    secondary = VerdeSeloEscuro,
    onSecondary = PapelEscuro,
    surface = SuperficieEscura,
    onSurface = TintaEscuro,
    background = PapelEscuro,
    onBackground = TintaEscuro,
    outline = ReguaForteEscuro,
    outlineVariant = ReguaEscura,
    error = VotoContraEscuro,
    onError = PapelEscuro,
    scrim = TintaEscuro,
)

/**
 * Material3 `Typography` is populated from the §1.3 scale so any Material container a
 * component inherits from (sheet, dialog, field) renders Plex Sans chrome, never the
 * platform font (§4 "no system-font fallback in branded chrome").
 */
private val PtrackMaterialTypography = Typography(
    displaySmall = PtrackType.TituloRegisto,
    headlineSmall = PtrackType.TituloEstado,
    titleLarge = PtrackType.TituloEcran,
    titleMedium = PtrackType.ItemLista,
    bodyLarge = PtrackType.CorpoRegisto,
    bodyMedium = PtrackType.CorpoUI,
    bodySmall = PtrackType.Meta,
    labelLarge = PtrackType.Etiqueta,
    labelMedium = PtrackType.Legenda,
    labelSmall = PtrackType.Legenda,
)
