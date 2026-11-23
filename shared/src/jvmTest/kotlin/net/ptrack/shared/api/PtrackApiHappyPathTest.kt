package net.ptrack.shared.api

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlinx.coroutines.runBlocking
import net.ptrack.shared.model.Attribution
import net.ptrack.shared.model.Legislatura
import net.ptrack.shared.model.Pagination

/**
 * Happy path per contract endpoint (§5.1–§5.9) through [ptrackMockApi] — asserts the mapped
 * domain payload AND the §2 envelope meta (attribution everywhere, pagination on lists).
 */
class PtrackApiHappyPathTest {

    private val api = ptrackMockApi()

    private val attribution = Attribution(
        sourceName = "Assembleia da República",
        sourceUrl = "https://www.parlamento.pt/Cidadania/Paginas/DadosAbertos.aspx",
        dataAsOf = "2026-11-20T03:12:44Z",
    )

    private fun <T> assertAttribution(result: ApiResult<T>): ApiResult.Success<T> {
        val success = assertIs<ApiResult.Success<T>>(result)
        assertEquals(attribution, success.meta.attribution)
        return success
    }

    @Test
    fun `legislaturas - reference list without pagination (§5-1)`() = runBlocking {
        val success = assertAttribution(api.legislaturas())
        assertEquals(
            listOf(
                Legislatura("17", 17, "2025-06-05", null),
                Legislatura("16", 16, "2022-01-10", "2025-06-04"), // §8 unknown field ignored
            ),
            success.data,
        )
        assertNull(success.meta.pagination) // §5.1: no pagination
    }

    @Test
    fun `partidos - reference list ordered by acronym (§5-2)`() = runBlocking {
        val success = assertAttribution(api.partidos())
        assertEquals(listOf("PS", "PSD"), success.data.map { it.acronym })
        assertEquals("Partido Social Democrata", success.data[1].name)
    }

    @Test
    fun `deputados - list with pagination meta (§5-3)`() = runBlocking {
        val success = assertAttribution(api.deputados())
        assertEquals(Pagination(1, 25, 230, 10), success.meta.pagination)
        assertEquals(listOf("1024", "1024", "2048"), success.data.map { it.id })
        assertNull(success.data.last().sourceUrl) // list payloads carry no source_url
    }

    @Test
    fun `deputado - detail with source_url (§5-4)`() = runBlocking {
        val success = assertAttribution(api.deputado("1024"))
        assertEquals("Maria Silva", success.data.name)
        assertEquals("psd", success.data.party?.id)
        assertEquals(
            "https://www.parlamento.pt/DeputadoGP/Paginas/Biografia.aspx?BID=1024",
            success.data.sourceUrl,
        )
    }

    @Test
    fun `deputadoVotos - vote history covers the full vote vocabulary (§5-5, §4)`() = runBlocking {
        val success = assertAttribution(api.deputadoVotos("1024"))
        assertEquals(
            listOf("favorable", "against", "abstention", "absent", "other", "other"),
            success.data.map { it.vote.value.wireValue },
        )
        assertEquals("«Abstencão»", success.data[4].vote.rawVote)
        assertNull(success.data[0].vote.rawVote) // mapped values never keep raw_vote
    }

    @Test
    fun `iniciativas - list with pagination meta (§5-6)`() = runBlocking {
        val success = assertAttribution(api.iniciativas())
        assertEquals(Pagination(1, 25, 57, 3), success.meta.pagination)
        assertEquals("Projeto de Lei n.º 12/XVII Aprova…", success.data.single().title)
        assertEquals("Em votação", success.data.single().estado)
    }

    @Test
    fun `iniciativa - detail with events and votes_summary (§5-7)`() = runBlocking {
        val success = assertAttribution(api.iniciativa("3139"))
        assertEquals("Votação plenária", success.data.events.single().tipo)
        assertEquals(12, success.data.votesSummary?.favorable)
        assertEquals(3, success.data.votesSummary?.absent)
        assertEquals("17", success.data.iniciativa.legislaturaId)
    }

    @Test
    fun `iniciativaVotos - roll-call with optional party_acronym (§5-8)`() = runBlocking {
        val success = assertAttribution(api.iniciativaVotos("3139"))
        assertEquals("Maria Silva", success.data.first().deputadoName)
        assertEquals(null, success.data[1].partyAcronym) // §5.8: may be null
        assertEquals("Não expresso", success.data[1].vote.rawVote) // vote "other" keeps raw
    }

    @Test
    fun `meta - service metadata and filter catalogs (§5-9)`() = runBlocking {
        val success = assertAttribution(api.meta())
        assertEquals("ptrack-api", success.data.service)
        assertEquals("v1", success.data.apiVersion)
        assertEquals(listOf("iniciativas"), success.data.datasets.map { it.name })
        assertEquals(listOf("Projeto de Lei", "Proposta de Lei"), success.data.filters.iniciativas.tipo)
        assertEquals(listOf("name"), success.data.filters.deputadosSearchableFields)
    }
}
