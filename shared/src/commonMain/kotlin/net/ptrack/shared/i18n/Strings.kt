package net.ptrack.shared.i18n

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

/**
 * Keyed UI-chrome strings resolved from one JSON translation resource per locale
 * (FR-35, AD-10). pt-PT is the source of truth for keys (STYLE §5); official-record
 * values (names, titles, states, raw AR strings) are never stored here (NFR-11).
 */
object Strings {
    private val json = Json

    /** All locales parsed once at first use; a locale whose resource is unavailable maps to empty. */
    private val byLocale: Map<String, Map<String, String>> =
        LocaleRegistry.locales.associate { config -> config.code to load(config) }

    /**
     * Resolves [key] in [locale].
     *
     * Falls back to [LocaleRegistry.default] when [locale] is unregistered, its resource is
     * unavailable on this platform, or it lacks the key; falls back to [key] itself last.
     * Never throws.
     */
    fun get(key: String, locale: String): String =
        resolve(key, translations(locale), translations(LocaleRegistry.default))

    /**
     * Resolves [key] in [locale] then substitutes positional `%s`/`%d` placeholders
     * with [args] in template order (design.md §7 — `String.format` is not commonMain).
     *
     * Consumed placeholders leave no trace for later args; surplus args or an exhausted
     * template leave the remaining text unchanged.
     */
    fun format(key: String, locale: String, vararg args: Any): String {
        var text = get(key, locale)
        for (arg in args) {
            val stringAt = text.indexOf("%s")
            val intAt = text.indexOf("%d")
            val at = when {
                stringAt >= 0 && (intAt < 0 || stringAt <= intAt) -> stringAt
                intAt >= 0 -> intAt
                else -> break
            }
            text = text.substring(0, at) + arg + text.substring(at + 2)
        }
        return text
    }

    /**
     * Parsed translations for [locale].
     *
     * @return the locale's key→string map; empty when the locale is unregistered or its
     *   resource is unavailable (callers then resolve against the default locale).
     */
    fun translations(locale: String): Map<String, String> = byLocale[locale] ?: emptyMap()

    /** Parses one locale resource; malformed or unavailable content degrades to an empty map. */
    private fun load(config: LocaleConfig): Map<String, String> {
        val raw = readTranslationResource(config.resourcePath) ?: return emptyMap()
        return try {
            json.decodeFromString<Map<String, String>>(raw)
        } catch (ignored: SerializationException) {
            emptyMap()
        }
    }
}

/**
 * Resolves [key] against [active] locale strings with a one-level fallback chain.
 *
 * @param active strings of the requested locale
 * @param fallback strings of [LocaleRegistry.default]
 */
internal fun resolve(key: String, active: Map<String, String>, fallback: Map<String, String>): String =
    active[key] ?: fallback[key] ?: key
