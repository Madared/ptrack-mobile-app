package net.ptrack.app.core

import org.junit.Test
import kotlin.test.assertEquals

/**
 * Record dates are ISO strings in the payload (STYLE §3) and are formatted for display only
 * here, from the registry's own patterns — never a literal in a composable (§8.22) and never a
 * fabricated value (§11 F3). Expected output is the §7.4 sample row: `10/03/2026` and
 * `20/11/2026, 03:12 UTC`.
 */
class RecordDateTest {

    @Test
    fun `date renders through the registry pattern`() {
        assertEquals("10/03/2026", RecordDate.format("2026-03-10", "data.formato", "pt-PT"))
        assertEquals("10/03/2026", RecordDate.format("2026-03-10", "data.formato", "en"))
    }

    @Test
    fun `timestamp renders full precision with the utc marker`() {
        val stamp = "2026-11-20T03:12:44Z"
        assertEquals("20/11/2026, 03:12 UTC", RecordDate.formatFull(stamp, "pt-PT"))
    }

    @Test
    fun `long format localizes the month name but never the value`() {
        val long = RecordDate.format("2026-11-20T03:12:44Z", "data.formato_longo", "pt-PT")
        assertEquals("20 de novembro de 2026", long)
    }

    @Test
    fun `an unparseable value is shown verbatim rather than guessed`() {
        assertEquals("2026-13-45", RecordDate.format("2026-13-45", "data.formato", "pt-PT"))
        assertEquals("terça", RecordDate.format("terça", "data.formato", "pt-PT"))
    }

    @Test
    fun `a date-only value has no time part to invent`() {
        kotlin.test.assertNull(RecordDate.time("2026-03-10"))
        assertEquals("03:12", RecordDate.time("2026-11-20T03:12:44Z"))
    }
}
