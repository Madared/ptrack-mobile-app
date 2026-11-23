package net.ptrack.app.core.ui.theme

import androidx.compose.ui.graphics.Color

/*
 * design.md §1.1, §1.2 and §1.5. The ONLY place a hex value may appear in :app (audit A1,
 * §8.24) — every component reads these tokens through PtrackPalette / VoteStyle, never
 * through a local Color(...) constructor.
 */

// §1.1 neutrals and brand (light reference set).
internal val Papel = Color(0xFFF3F4F2)
internal val Superficie = Color(0xFFFFFFFF)
internal val Tinta = Color(0xFF1A1D21)
internal val TintaSuave = Color(0xFF5C615C)
internal val TintaMedia = Color(0xFF3D4245)
internal val Regua = Color(0xFFDFE1DD)
internal val Selecao = Color(0xFFE2EBE7)
internal val VerdeSelo = Color(0xFF1F5D50)
internal val VerdeSeloSuave = Color(0xFF2F7D6B)
internal val ReguaForte = Color(0xFF7D827D)
internal val Esqueleto = Color(0xFFE7E9E6)

/** White text/fill on `VerdeSelo` (§1.1 ratios are computed against this value). */
internal val BrancoSobreSelo = Superficie

// §1.5 dark theme.
internal val PapelEscuro = Color(0xFF121417)
internal val SuperficieEscura = Color(0xFF1A1D21)
internal val TintaEscuro = Color(0xFFEDEFEA)
internal val TintaSuaveEscuro = Color(0xFFA6ABA6)
internal val TintaMediaEscuro = Color(0xFFC7CBC5)
internal val ReguaEscura = Color(0xFF2A2E33)
internal val ReguaForteEscuro = Color(0xFF666D73)
internal val SelecaoEscura = Color(0xFF22322E)
internal val EsqueletoEscuro = Color(0xFF23272B)
internal val VerdeSeloEscuro = Color(0xFF8FD3BE)

// §1.2 vote marks and tints — the only semantic colour in the app.
internal val VotoFavoravel = Color(0xFF1E6B43)
internal val VotoFavoravelTinta = Color(0xFFE4F0E9)
internal val VotoContra = Color(0xFFA6192E)
internal val VotoContraTinta = Color(0xFFF8E6E9)
internal val VotoAbstencao = Color(0xFF7A5600)
internal val VotoAbstencaoTinta = Color(0xFFF6EBD8)
internal val VotoAusente = Color(0xFF5A6069)
internal val VotoAusenteTinta = Color(0xFFECEDEF)
internal val VotoOutro = Color(0xFF6D4A8C)
internal val VotoOutroTinta = Color(0xFFF1E9F5)

internal val VotoFavoravelEscuro = Color(0xFF7FD3A6)
internal val VotoFavoravelTintaEscura = Color(0xFF16301F)
internal val VotoContraEscuro = Color(0xFFF2A0A9)
internal val VotoContraTintaEscura = Color(0xFF3A1519)
internal val VotoAbstencaoEscuro = Color(0xFFE0B65C)
internal val VotoAbstencaoTintaEscura = Color(0xFF33260A)
internal val VotoAusenteEscuro = Color(0xFFA9B0B8)
internal val VotoAusenteTintaEscura = Color(0xFF24272B)
internal val VotoOutroEscuro = Color(0xFFC6A8E0)
internal val VotoOutroTintaEscura = Color(0xFF2A2138)
