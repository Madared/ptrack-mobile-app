package net.ptrack.shared.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.serialization.decodeFromString

/** `API_CONTRACT.md` §2 envelope: attribution mandatory, pagination on lists, §8 unknown fields ignored. */
class EnvelopeDecodingTest {

    private val envelope = """
        {
          "data": [{
            "id": "1024", "name": "Maria Silva",
            "party": {"id": "psd", "acronym": "PSD"},
            "constituency": "Lisboa", "legislatura_id": "17"
          }],
          "meta": {
            "attribution": {
              "source_name": "Assembleia da República",
              "source_url": "https://www.parlamento.pt/Cidadania/Paginas/DadosAbertos.aspx",
              "data_as_of": "2026-11-20T03:12:44Z"
            },
            "pagination": {"page": 1, "page_size": 25, "total_items": 230, "total_pages": 10}
          }
        }
    """.trimIndent()

    @Test
    fun `decodes the contract envelope example with attribution and pagination`() {
        val decoded = ContractJson.decodeFromString<Envelope<List<DeputadoDto>>>(envelope)

        assertEquals(1, decoded.data.size)
        assertEquals("Maria Silva", decoded.data.single().name)
        assertEquals("Assembleia da República", decoded.meta.attribution.sourceName)
        assertEquals("https://www.parlamento.pt/Cidadania/Paginas/DadosAbertos.aspx",
            decoded.meta.attribution.sourceUrl)
        assertEquals("2026-11-20T03:12:44Z", decoded.meta.attribution.dataAsOf)
        assertEquals(Pagination(1, 25, 230, 10), decoded.meta.pagination)
    }

    @Test
    fun `pagination is absent on non-list endpoints`() {
        val json = """
            {"data": {"id": "17", "number": 17, "start_date": "2025-06-05", "end_date": null},
             "meta": {"attribution": {"source_name": "Assembleia da República",
                                      "source_url": "https://parlamento.pt", "data_as_of": "2026-11-20T03:12:44Z"}}}
        """.trimIndent()

        val decoded = ContractJson.decodeFromString<Envelope<LegislaturaDto>>(json)

        assertNull(decoded.meta.pagination)
        assertEquals(Legislatura("17", 17, "2025-06-05", null), decoded.data.toDomain())
    }

    @Test
    fun `unknown fields at every level are ignored`() {
        val json = """
            {"data": {"id": "1", "number": 1, "start_date": "2025-06-05", "future_flag": true,
                      "party": {"id": "psd", "acronym": "PSD", "extra": {"a": 1}}},
             "meta": {"attribution": {"source_name": "AR", "source_url": "u", "data_as_of": "t", "new": 1},
                      "cache": {"ttl": 60}}}
        """.trimIndent()

        val decoded = ContractJson.decodeFromString<Envelope<LegislaturaDto>>(json)

        assertEquals(1, decoded.data.number)
        assertEquals("AR", decoded.meta.attribution.sourceName)
    }
}
