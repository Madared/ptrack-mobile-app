package net.ptrack.shared.i18n

/**
 * Configuration data for one supported display language (AD-10).
 *
 * @param code locale code used in the repository's locale state and by [Strings.get].
 * @param resourcePath classpath path of this locale's JSON translation resource.
 */
data class LocaleConfig(val code: String, val resourcePath: String)

/**
 * Data-driven registry of supported locales (FR-35, AD-10, NFR-11).
 *
 * Adding a language is exactly one new JSON translation resource plus one entry in
 * [locales] — no other code changes, because nothing here branches on locale codes.
 * pt-PT is the default and the source of truth for keys (STYLE §5).
 */
object LocaleRegistry {

    /** Default and fallback locale (pt-PT, FR-35). */
    val default: String = "pt-PT"

    /**
     * Supported locales as configuration data — the single place a language is declared.
     *
     * One entry per language, paired with its resource under `ptrack/i18n/`.
     */
    val locales: List<LocaleConfig> = listOf(
        LocaleConfig(default, "ptrack/i18n/pt-PT.json"),
        LocaleConfig("en", "ptrack/i18n/en.json"),
    )

    /** Supported locale codes, derived from [locales] (never a hard-coded list). */
    val supported: List<String> get() = locales.map { it.code }

    /**
     * Resource path of [code].
     *
     * @return the path, or `null` when [code] is not a registered locale.
     */
    fun resourcePath(code: String): String? = locales.find { it.code == code }?.resourcePath
}
