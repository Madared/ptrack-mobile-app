package net.ptrack.app.core

/**
 * Client-side transform of the §5.1 `number` field into the Roman numeral the legislature
 * selector and mandate badges show (design §2.1, §3.2).
 *
 * `id` is opaque and never parsed (AD-6); the numeral is derived from the published number
 * only. The transform is part of the chrome layer, so it is locale-independent — `XVII` reads
 * the same in pt-PT and en because it is a record value rendered by us, not translated (NFR-11).
 */
object RomanNumerals {

    private val pairs = arrayOf(
        1000 to "M", 900 to "CM", 500 to "D", 400 to "CD",
        100 to "C", 90 to "XC", 50 to "L", 40 to "XL",
        10 to "X", 9 to "IX", 5 to "V", 4 to "IV", 1 to "I",
    )

    /**
     * Converts a legislature number to its Roman numeral.
     *
     * @return the numeral for `1..3999`; the plain decimal string for `0` or an
     *   out-of-range number, so an impossible contract value is displayed, not hidden.
     */
    fun of(number: Int): String {
        if (number !in 1..3999) return number.toString()
        var rest = number
        val out = StringBuilder()
        for ((value, symbol) in pairs) {
            while (rest >= value) {
                out.append(symbol)
                rest -= value
            }
        }
        return out.toString()
    }
}
