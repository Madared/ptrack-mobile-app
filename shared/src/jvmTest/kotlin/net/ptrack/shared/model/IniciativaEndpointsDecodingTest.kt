package net.ptrack.shared.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.serialization.decodeFromString

/** `API_CONTRACT.md` §5.6/§5.7/§5.8 iniciativa endpoints. */
class IniciativaEndpointsDecodingTest {

    private val attribution =
        """"attribution":{"source_name":"AR","source_url":"https://parlamento.pt","data_as_of":"2026-11-20T03:12:44Z"}"""

    @Test
    fun `decodes the iniciativas list example`() {
        val json = """
            {"data":[{"id":"3139","title":"Projeto de Lei n.º 12/XVII Aprova…","tipo":"Projeto de Lei",
                      "estado":"Em votação","legislatura_id":"17",
                      "authors":[{"name":"Maria Silva","party_acronym":"PSD"}],
                      "last_event_date":"2026-03-10","source_url":"https://www.parlamento.pt/"}],
             "meta":{$attribution,"pagination":{"page":1,"page_size":25,"total_items":230,"total_pages":10}}}
        """.trimIndent()

        val iniciativa = ContractJson.decodeFromString<Envelope<List<IniciativaDto>>>(json).data
            .single().toDomain()

        assertEquals("3139", iniciativa.id)
        assertEquals("Projeto de Lei", iniciativa.tipo)
        assertEquals("Em votação", iniciativa.estado)
        assertEquals("17", iniciativa.legislaturaId)
        assertEquals(IniciativaAuthor("Maria Silva", "PSD"), iniciativa.authors.single())
        assertEquals("2026-03-10", iniciativa.lastEventDate)
        assertEquals("https://www.parlamento.pt/", iniciativa.sourceUrl)
    }

    @Test
    fun `decodes the iniciativa detail example with events and votes summary`() {
        val json = """
            {"data":{"id":"3139","title":"Projeto de Lei n.º 12/XVII","tipo":"Projeto de Lei",
                     "estado":"Em votação","legislatura_id":"17",
                     "authors":[{"name":"Maria Silva","party_acronym":"PSD"}],
                     "last_event_date":"2026-03-10","source_url":"https://www.parlamento.pt/",
                     "events":[{"date":"2026-03-10","tipo":"Votação plenária",
                                "descricao":"Aprovado por unanimidade."}],
                     "votes_summary":{"favorable":12,"against":0,"abstention":0,"absent":3,"other":0}},
             "meta":{$attribution}}
        """.trimIndent()

        val detail = ContractJson.decodeFromString<Envelope<IniciativaDetailDto>>(json).data.toDomain()

        assertEquals("Projeto de Lei n.º 12/XVII", detail.iniciativa.title)
        assertEquals(
            IniciativaEvent("2026-03-10", "Votação plenária", "Aprovado por unanimidade."),
            detail.events.single(),
        )
        assertEquals(VotesSummary(12, 0, 0, 3, 0), detail.votesSummary)
        assertEquals(3, detail.votesSummary?.countOf(VoteValue.ABSENT))
    }

    @Test
    fun `detail without roll-call votes has an absent or null votes_summary`() {
        val base = """"id":"1","title":"t","tipo":"Projeto de Lei","legislatura_id":"17",
                      "authors":[],"source_url":"https://www.parlamento.pt/","events":[]"""
        val absent = ContractJson.decodeFromString<IniciativaDetailDto>("{$base}").toDomain()
        val nulled = ContractJson.decodeFromString<IniciativaDetailDto>("{$base,\"votes_summary\":null}").toDomain()

        assertNull(absent.votesSummary)
        assertNull(nulled.votesSummary)
        assertEquals(emptyList(), absent.events)
        assertEquals(nulled, absent)
    }

    @Test
    fun `decodes the roll-call example`() {
        val json = """
            {"data":[{"deputado_id":"1024","deputado_name":"Maria Silva","party_acronym":"PSD",
                      "vote":"abstention","raw_vote":null,"vote_date":"2026-03-10"}],
             "meta":{$attribution,"pagination":{"page":1,"page_size":25,"total_items":1,"total_pages":1}}}
        """.trimIndent()

        val votes = ContractJson.decodeFromString<Envelope<List<VotoIniciativaDto>>>(json).data

        assertEquals(
            VotoIniciativa("1024", "Maria Silva", "PSD", Vote(VoteValue.ABSTENTION, null), "2026-03-10"),
            votes.single().toDomain(),
        )
    }

    @Test
    fun `detail tolerates a null event descricao — live records omit the prose (§5-7, §8)`() {
        // The live producer publishes `"descricao": null` for procedural events (Entrada, Anúncio…)
        // even though §5.7 declares the field non-null: it must decode to `null` and the timeline
        // omits the line, never a Decoding failure. Producer deviation reported to team-lead.
        val json = """
            {"data":{"id":"356468","title":"t","tipo":"Projeto de Lei","estado":"Entrada",
                      "legislatura_id":"XVII","authors":[],"last_event_date":"2026-10-09",
                      "source_url":"https://www.parlamento.pt/",
                      "events":[{"date":"2026-10-09","tipo":"Entrada","descricao":null},
                                {"date":"2026-10-12","tipo":"Votação na generalidade",
                                 "descricao":"Aprovado."}],
                      "votes_summary":null},
             "meta":{$attribution}}
        """.trimIndent()

        val detail = ContractJson.decodeFromString<Envelope<IniciativaDetailDto>>(json).data.toDomain()

        assertNull(detail.events[0].descricao)
        assertEquals("Aprovado.", detail.events[1].descricao)
        assertNull(detail.votesSummary)
    }

    @Test
    fun `list item tolerates null or absent optional fields`() {
        val nulled = ContractJson.decodeFromString<IniciativaDto>(
            """{"id":"1","title":"t","tipo":"Projeto de Lei","estado":null,"legislatura_id":"17",
               "authors":[],"last_event_date":null,"source_url":"u"}"""
        )
        val absent = ContractJson.decodeFromString<IniciativaDto>(
            """{"id":"1","title":"t","tipo":"Projeto de Lei","legislatura_id":"17",
               "authors":[],"source_url":"u"}"""
        )

        assertEquals(absent.toDomain(), nulled.toDomain())
        assertNull(absent.toDomain().estado)
    }
}
