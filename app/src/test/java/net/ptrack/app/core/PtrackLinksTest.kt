package net.ptrack.app.core

import org.junit.Test
import kotlin.test.assertNull

/**
 * Contract of [PtrackLinks] (design §3.12, §8.19, FR-26): the privacy-notice row exists only
 * when a published URL exists, and filling the ONE constant is the whole change — no code,
 * string or screen moves. The attribution/legal targets are read from live
 * `meta.attribution.source_url`, never invented (NFR-1, §11 F3).
 */
class PtrackLinksTest {

    @Test
    fun `v0 ships no privacy url so the row is omitted`() {
        // This assertion IS the publication contract: it fails the day someone hard-codes a
        // placeholder address instead of the published notice URL, or reads the empty constant
        // as a linkable value.
        assertNull(PtrackLinks.privacyNoticeUrl())
    }

    @Test
    fun `the constant and the resolver agree`() {
        val resolved = PtrackLinks.privacyNoticeUrl()
        if (PtrackLinks.PRIVACY_NOTICE_URL.isBlank()) {
            assertNull(resolved, "an unpublished notice must not render a link row (§8.19)")
        } else {
            check(resolved == PtrackLinks.PRIVACY_NOTICE_URL) { "the resolver must pass the one constant through" }
        }
    }

    @Test
    fun `source page url passes the live attribution url through`() {
        val live = "https://www.parlamento.pt/Cidadania/Paginas/DadosAbertos.aspx"
        check(PtrackLinks.sourcePageUrl(live) == live)
    }

    @Test
    fun `blank or missing attribution url omits the row instead of linking nowhere`() {
        assertNull(PtrackLinks.sourcePageUrl(null))
        assertNull(PtrackLinks.sourcePageUrl(""))
        assertNull(PtrackLinks.sourcePageUrl("   "))
    }
}
