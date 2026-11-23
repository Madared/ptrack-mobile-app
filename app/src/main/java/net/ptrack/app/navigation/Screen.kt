package net.ptrack.app.navigation

/**
 * The in-app nav graph of FR-21.
 *
 * Three tab roots in the normative order **Iniciativas · Deputados · Sobre** (design §2.2 —
 * home is Iniciativas because the API's default order for that endpoint is
 * most-recent-activity-first, contract §5.6), plus two detail routes. No external deep links
 * exist in v0 (design §12.3), so the back stack is a list the frame owns, encoded to strings
 * and held in `rememberSaveable`: the selected tab and the stack survive process death and
 * return-to-foreground (§2.2, §11 C1).
 */
sealed interface Screen {

    /** Home: the iniciativas ledger (§2.3(3)). */
    data object Iniciativas : Screen

    /** The deputados ledger (§2.3(1)). */
    data object Deputados : Screen

    /** About: language, data source, disclaimer, privacy (FR-24, FR-35). */
    data object Sobre : Screen

    /** One iniciativa, by its opaque id (§2.3(4), AD-6). */
    data class IniciativaDetail(val id: String) : Screen

    /** One deputado, by its opaque id (§2.3(2), AD-6). */
    data class DeputadoDetail(val id: String) : Screen

    /** The tab this screen belongs to — what the nav bar marks active. */
    val tab: Screen
        get() = when (this) {
            is IniciativaDetail -> Iniciativas
            is DeputadoDetail -> Deputados
            else -> this
        }

    /** True on the two list screens, where the legislature selector lives (§2.1, §11 C2/C3). */
    val showsSelector: Boolean get() = this == Iniciativas || this == Deputados

    companion object {
        /** Encodes for the saveable stack; ids stay opaque. */
        fun encode(screen: Screen): String = when (screen) {
            Iniciativas -> "iniciativas"
            Deputados -> "deputados"
            Sobre -> "sobre"
            is IniciativaDetail -> "iniciativa/" + screen.id
            is DeputadoDetail -> "deputado/" + screen.id
        }

        /** Decodes a stack entry; an unrecognised value is dropped, never crashed on (§8.8). */
        fun decode(raw: String): Screen? = when {
            raw == "iniciativas" -> Iniciativas
            raw == "deputados" -> Deputados
            raw == "sobre" -> Sobre
            raw.startsWith("iniciativa/") -> IniciativaDetail(raw.removePrefix("iniciativa/"))
            raw.startsWith("deputado/") -> DeputadoDetail(raw.removePrefix("deputado/"))
            else -> null
        }
    }
}
