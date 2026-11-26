package net.ptrack.shared.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.serialization.decodeFromString

/** `API_CONTRACT.md` §5.3/§5.4/§5.5 deputado endpoints, incl. §5 multi-legislatura semantics. */
class DeputadoEndpointsDecodingTest {

    private val listJson = """
        {"data":[{"id":"1024","name":"Maria Silva","party":{"id":"psd","acronym":"PSD"},
                  "constituency":"Lisboa","legislatura_id":"17"}],
         "meta":{"attribution":{"source_name":"AR","source_url":"https://parlamento.pt","data_as_of":"2026-11-20T03:12:44Z"},
                 "pagination":{"page":1,"page_size":25,"total_items":230,"total_pages":10}}}
    """.trimIndent()

    @Test
    fun `decodes the deputados list example`() {
        val envelope = ContractJson.decodeFromString<Envelope<List<DeputadoDto>>>(listJson)

        assertEquals(
            Deputado("1024", "Maria Silva", PartidoRef("psd", "PSD"), "Lisboa", "17"),
            envelope.data.single().toDomain(),
        )
        assertEquals(Pagination(1, 25, 230, 10), envelope.meta.pagination)
    }

    @Test
    fun `decodes the deputados detail example with source_url`() {
        val json = """
            {"data":{"id":"1024","name":"Maria Silva","party":{"id":"ps","acronym":"PS"},
                     "constituency":"Lisboa","legislatura_id":"17",
                     "source_url":"https://www.parlamento.pt/DeputadoGP/Paginas/Biografia.aspx?BID=1024"},
             "meta":{"attribution":{"source_name":"AR","source_url":"https://parlamento.pt","data_as_of":"t"}}}
        """.trimIndent()

        val deputado = ContractJson.decodeFromString<Envelope<DeputadoDetailDto>>(json).data.toDomain()

        assertEquals("https://www.parlamento.pt/DeputadoGP/Paginas/Biografia.aspx?BID=1024", deputado.sourceUrl)
        assertEquals("PS", deputado.party?.acronym)
    }

    @Test
    fun `decodes a detail whose source_url is null — the live record has no AR page (§5-4, §8)`() {
        // §5.4 declares `source_url` non-null; the live producer publishes null for deputies with
        // no biography page, so the field decodes tolerantly instead of failing the envelope.
        val json = """
            {"data":{"id":"7489","name":"Adriana Rodrigues","party":{"id":"psd","acronym":"PSD"},
                     "constituency":"Aveiro","legislatura_id":"XVII","source_url":null},
             "meta":{"attribution":{"source_name":"AR","source_url":"https://parlamento.pt","data_as_of":"t"}}}
        """.trimIndent()

        val deputado = ContractJson.decodeFromString<Envelope<DeputadoDetailDto>>(json).data.toDomain()

        assertEquals("7489", deputado.id)
        assertNull(deputado.sourceUrl)
    }

    @Test
    fun `decodes the vote history example`() {
        val json = """
            {"data":[{"iniciativa_id":"3139","iniciativa_title":"Projeto de Lei n.º 12/XVII",
                      "vote":"favorable","raw_vote":null,"vote_date":"2026-03-10"}],
             "meta":{"attribution":{"source_name":"AR","source_url":"u","data_as_of":"t"},
                     "pagination":{"page":1,"page_size":25,"total_items":1,"total_pages":1}}}
        """.trimIndent()

        val votes = ContractJson.decodeFromString<Envelope<List<VotoDeputadoDto>>>(json).data

        assertEquals(
            VotoDeputado("3139", "Projeto de Lei n.º 12/XVII", Vote(VoteValue.FAVORABLE, null), "2026-03-10"),
            votes.single().toDomain(),
        )
    }

    @Test
    fun `same person appears once per mandate with the same id and different legislatura_id`() {
        val json = """
            {"data":[
              {"id":"1024","name":"Maria Silva","party":{"id":"psd","acronym":"PSD"},
               "constituency":"Lisboa","legislatura_id":"17"},
              {"id":"1024","name":"Maria Silva","party":{"id":"psd","acronym":"PSD"},
               "constituency":"Lisboa","legislatura_id":"16"}],
             "meta":{"attribution":{"source_name":"AR","source_url":"u","data_as_of":"t"}}}
        """.trimIndent()

        val mandates = ContractJson.decodeFromString<Envelope<List<DeputadoDto>>>(json).data.map { it.toDomain() }

        assertEquals(2, mandates.size)
        assertEquals(mandates.first().id, mandates.last().id)
        assertEquals(listOf("17", "16"), mandates.map { it.legislaturaId })
    }

    @Test
    fun `null and absent optional fields decode identically`() {
        val nulled = ContractJson.decodeFromString<DeputadoDto>(
            """{"id":"1","name":"Ana","party":null,"constituency":null,"legislatura_id":"17"}"""
        )
        val absent = ContractJson.decodeFromString<DeputadoDto>(
            """{"id":"1","name":"Ana","legislatura_id":"17"}"""
        )

        assertEquals(nulled.toDomain(), absent.toDomain())
        assertNull(absent.toDomain().constituency)
    }
}
