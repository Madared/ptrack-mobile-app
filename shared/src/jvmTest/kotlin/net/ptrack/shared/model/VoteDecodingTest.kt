package net.ptrack.shared.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.serialization.decodeFromString

/** `API_CONTRACT.md` §4 vote vocabulary and the §8 unknown-value fallback (FR-6). */
class VoteDecodingTest {

    private fun voteRow(vote: String, rawVote: String? = null): VotoDeputadoDto {
        val raw = rawVote?.let { """"raw_vote": "$it",""" } ?: ""
        return ContractJson.decodeFromString(
            """{"iniciativa_id":"3139","iniciativa_title":"PPL 12/XVII",$raw
               "vote":"$vote","vote_date":"2026-03-10"}""".trimIndent()
        )
    }

    @Test
    fun `decodes all five contract vote values`() {
        val expected = mapOf(
            "favorable" to VoteValue.FAVORABLE, "against" to VoteValue.AGAINST,
            "abstention" to VoteValue.ABSTENTION, "absent" to VoteValue.ABSENT,
            "other" to VoteValue.OTHER,
        )
        expected.forEach { (wire, value) ->
            assertEquals(value, voteRow(wire).toDomain().vote.value, "wire value $wire")
        }
    }

    @Test
    fun `other keeps the raw vote the producer sent`() {
        val domain = voteRow("other", "Voto unanimous por consenso").toDomain()

        assertEquals(VoteValue.OTHER, domain.vote.value)
        assertEquals("Voto unanimous por consenso", domain.vote.rawVote)
    }

    @Test
    fun `unknown vote value decodes to other and keeps the original string`() {
        val domain = voteRow("«Abstencão»").toDomain()

        assertEquals(VoteValue.OTHER, domain.vote.value)
        assertEquals("«Abstencão»", domain.vote.rawVote)
    }

    @Test
    fun `known vote values never look at raw_vote`() {
        val dto = voteRow("favorable", "should-be-ignored")

        assertEquals(Vote(VoteValue.FAVORABLE, null), dto.toDomain().vote)
    }

    @Test
    fun `a missing or null vote never crashes`() {
        val missing: VotoDeputadoDto = ContractJson.decodeFromString(
            """{"iniciativa_id":"1","iniciativa_title":"t","vote_date":"2026-03-10"}"""
        )
        val nulled: VotoDeputadoDto = ContractJson.decodeFromString(
            """{"iniciativa_id":"1","iniciativa_title":"t","vote":null,"vote_date":"2026-03-10"}"""
        )

        assertEquals(VoteValue.OTHER, missing.toDomain().vote.value)
        assertEquals(VoteValue.OTHER, nulled.toDomain().vote.value)
    }

    @Test
    fun `vote string maps onto the votes summary count`() {
        val summary = VotesSummaryDto(favorable = 12, absent = 3).toDomain()

        assertEquals(12, summary.countOf(voteRow("favorable").toDomain().vote.value))
        assertEquals(0, summary.countOf(VoteValue.AGAINST))
    }

    @Test
    fun `roll-call row keeps party_acronym optional`() {
        val withParty: VotoIniciativaDto = ContractJson.decodeFromString(
            """{"deputado_id":"1024","deputado_name":"Maria Silva","party_acronym":"PSD",
               "vote":"against","vote_date":"2026-03-10"}"""
        )
        val withoutParty: VotoIniciativaDto = ContractJson.decodeFromString(
            """{"deputado_id":"1024","deputado_name":"Maria Silva","party_acronym":null,
               "vote":"against","raw_vote":null,"vote_date":"2026-03-10"}"""
        )

        assertEquals("PSD", withParty.toDomain().partyAcronym)
        assertNull(withoutParty.toDomain().partyAcronym)
        assertEquals(VoteValue.AGAINST, withoutParty.toDomain().vote.value)
    }

    @Test
    fun `both vote shapes share the VoteRecord face consumers render from`() {
        val byDeputado: VotoDeputadoDto = ContractJson.decodeFromString(
            """{"iniciativa_id":"3139","iniciativa_title":"t","vote":"favorable","vote_date":"2026-03-10"}"""
        )
        val records: List<VoteRecord> = listOf(
            byDeputado.toDomain(),
            ContractJson.decodeFromString<VotoIniciativaDto>(
                """{"deputado_id":"1","deputado_name":"Ana","vote":"absent","vote_date":"2026-03-11"}"""
            ).toDomain(),
        )

        assertEquals(listOf(VoteValue.FAVORABLE, VoteValue.ABSENT), records.map { it.vote.value })
        assertEquals(listOf("2026-03-10", "2026-03-11"), records.map { it.voteDate })
    }
}
