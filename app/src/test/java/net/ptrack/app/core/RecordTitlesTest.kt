package net.ptrack.app.core

import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull


/**
 * §2.1 detail app bars: the record's own short identity, taken as a substring of the published
 * value — never re-cased, never translated (NFR-11, §8.1).
 */
class RecordTitlesTest {

    @Test
    fun `initiative title yields its official number`() {
        assertEquals("12/XVII", RecordTitles.initiativeNumber("Projeto de Lei n.º 12/XVII Aprova…"))
        assertEquals("31/XVII", RecordTitles.initiativeNumber("Proposta de Lei n.º 31/XVII"))
    }

    @Test
    fun `a title without an official number is shown in full`() {
        assertEquals("Veto Presidencial", RecordTitles.initiativeNumber("Veto Presidencial"))
    }

    @Test
    fun `deputy name yields the family name`() {
        assertEquals("Silva", RecordTitles.surname("Maria Silva"))
        assertEquals("Costa", RecordTitles.surname("José da Costa"))
        assertEquals("Greta", RecordTitles.surname("Greta"))
    }
}
