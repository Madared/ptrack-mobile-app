package net.ptrack.app.core

import org.junit.Test
import kotlin.test.assertEquals


/**
 * The §2.1/§3.2 numeral transform: `number` is the published value, `id` is opaque and never
 * parsed (AD-6), so the app bar and the mandate badge both come from this table.
 */
class RomanNumeralsTest {

    @Test
    fun `legislature numbers render as the wireframes show them`() {
        assertEquals("XVII", RomanNumerals.of(17))
        assertEquals("XVI", RomanNumerals.of(16))
        assertEquals("I", RomanNumerals.of(1))
        assertEquals("XC", RomanNumerals.of(90))
        assertEquals("MMXXVI", RomanNumerals.of(2026))
    }

    @Test
    fun `an out-of-range number is displayed rather than hidden`() {
        assertEquals("0", RomanNumerals.of(0))
        assertEquals("4000", RomanNumerals.of(4000))
    }
}
