package net.ptrack.app.core

/**
 * Short identities for detail-page app bars (design §2.1).
 *
 * Both are SUBSTRINGS of a published record value, never reformatted, re-cased or translated:
 * taking the family name and the official number out of the text the AR published keeps the
 * NFR-11 rule while giving the bar something short enough to read. When the record does not
 * contain such a span, the full value is used — showing more is honest, guessing is not (§8.19).
 */
object RecordTitles {

    /** The AR writes official numbers as `<n>/<roman>`; that span is the short identity. */
    private val number = Regex("""\d+(/[IVXLC]+)?""")

    /**
     * An iniciativa's number for the app bar, e.g. `12/XVII` from
     * "Projeto de Lei n.º 12/XVII Aprova…".
     */
    fun initiativeNumber(title: String): String {
        val afterMarker = title.substringAfter("n.º", title)
        return number.find(afterMarker)?.value ?: title
    }

    /** A deputado's family name for the app bar, e.g. `Silva` from "Maria Silva". */
    fun surname(name: String): String {
        val parts = name.trim().split(' ').filter { it.isNotBlank() }
        return parts.lastOrNull() ?: name
    }
}
