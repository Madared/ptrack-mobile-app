package net.ptrack.app.core

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import net.ptrack.shared.i18n.Strings

/**
 * Display formatting for the contract's ISO 8601 date strings (STYLE §3: dates stay ISO
 * strings in `:shared`; formatting is a UI concern, so nothing here is a model type).
 *
 * The pattern itself is registry data (`data.formato`, `data.formato_longo`, `data.utc` —
 * design §7.4), never a literal in a composable (§8.22). Dates are chrome, so they localize:
 * the active registry locale decides both the pattern and the month names, which come from
 * the platform, not from a hard-coded table. No date value is ever fabricated (§11 F3).
 */
object RecordDate {

    private val utc = TimeZone.getTimeZone("UTC")

    private val parsers = listOf(
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd'T'HH:mm:ss",
        "yyyy-MM-dd",
    )

    /**
     * Formats an ISO date/timestamp with the registry pattern under [key].
     *
     * @param iso the contract value, e.g. `2026-11-20T03:12:44Z`
     * @param key registry key holding the pattern (`data.formato` for `dd/MM/yyyy`)
     * @param locale active display locale (`pt-PT`, `en`)
     * @return the formatted date, or [iso] unchanged when it cannot be parsed — an
     *   unrecognised record value is shown verbatim rather than guessed or dropped (NFR-11)
     */
    fun format(iso: String, key: String, locale: String): String {
        val date = parse(iso) ?: return iso
        val pattern = Strings.get(key, locale)
        return runCatching { SimpleDateFormat(pattern, javaLocale(locale)).apply { timeZone = utc }.format(date) }
            .getOrDefault(iso)
    }

    /**
     * Formats `data_as_of` as the §2.3(5) pair `date, time UTC` through `data.utc`.
     *
     * @return the full-precision stamp for the Sobre `Fonte dos dados` block (§11 F5)
     */
    fun formatFull(iso: String, locale: String): String =
        Strings.format(
            "data.utc",
            locale,
            format(iso, "data.formato", locale),
            time(iso) ?: iso,
        )

    /** `HH:mm` of an ISO timestamp, or `null` when the value carries no time part. */
    fun time(iso: String): String? {
        val date = parse(iso) ?: return null
        if (!iso.contains('T')) return null
        return SimpleDateFormat("HH:mm", Locale.ROOT).apply { timeZone = utc }.format(date)
    }

    /** Maps a registry locale code (`pt-PT`, `en`) onto a platform locale. */
    internal fun javaLocale(code: String): Locale = Locale.forLanguageTag(code)

    private fun parse(iso: String): Date? {
        for (pattern in parsers) {
            val parsed = runCatching {
                SimpleDateFormat(pattern, Locale.ROOT).apply {
                    timeZone = utc
                    isLenient = false
                }.parse(iso)
            }.getOrNull()
            if (parsed != null) return parsed
        }
        return null
    }
}
