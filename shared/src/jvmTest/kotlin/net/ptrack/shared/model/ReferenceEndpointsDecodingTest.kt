package net.ptrack.shared.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.serialization.decodeFromString

/** `API_CONTRACT.md` §5.1 legislaturas, §5.2 partidos, §5.9 meta. */
class ReferenceEndpointsDecodingTest {

    private val attribution =
        """"attribution":{"source_name":"Assembleia da República","source_url":"https://parlamento.pt","data_as_of":"2026-11-20T03:12:44Z"}"""

    @Test
    fun `decodes the legislaturas example`() {
        val json = """{"data":[{"id":"17","number":17,"start_date":"2025-06-05","end_date":null}],
                       "meta":{$attribution}}"""

        val list = ContractJson.decodeFromString<Envelope<List<LegislaturaDto>>>(json).data

        assertEquals(Legislatura("17", 17, "2025-06-05", null), list.single().toDomain())
    }

    @Test
    fun `decodes an ended legislatura`() {
        val json = """{"data":[{"id":"16","number":16,"start_date":"2022-01-28","end_date":"2025-06-04"}],
                       "meta":{$attribution}}"""

        val list = ContractJson.decodeFromString<Envelope<List<LegislaturaDto>>>(json).data

        assertEquals(Legislatura("16", 16, "2022-01-28", "2025-06-04"), list.single().toDomain())
    }

    @Test
    fun `decodes the partidos example`() {
        val json = """{"data":[{"id":"psd","acronym":"PSD","name":"Partido Social Democrata"}],
                       "meta":{$attribution}}"""

        val list = ContractJson.decodeFromString<Envelope<List<PartidoDto>>>(json).data

        assertEquals(Partido("psd", "PSD", "Partido Social Democrata"), list.single().toDomain())
    }

    @Test
    fun `decodes the meta example with datasets and filter catalog`() {
        val json = """
            {"data":{"service":"ptrack-api","api_version":"v1",
              "attribution":{"source_name":"Assembleia da República",
                             "source_url":"https://www.parlamento.pt/Cidadania/Paginas/DadosAbertos.aspx",
                             "data_as_of":"2026-11-20T03:12:44Z"},
              "datasets":[{"name":"iniciativas","last_updated":"2026-11-20T03:12:44Z",
                           "source_url":"https://www.parlamento.pt/Cidadania/Paginas/DadosAbertos.aspx"}],
              "filters":{"iniciativas":{"tipo":["Projeto de Lei","Proposta de Lei"],
                                        "estado":["Em votação","Aprovado"]},
                         "iniciativas_searchable_fields":["title","number"],
                         "deputados_searchable_fields":["name"]}},
             "meta":{$attribution}}
        """.trimIndent()

        val data = ContractJson.decodeFromString<Envelope<ServiceMetaDto>>(json).data.toDomain()

        assertEquals("ptrack-api", data.service)
        assertEquals("v1", data.apiVersion)
        assertEquals("2026-11-20T03:12:44Z", data.attribution.dataAsOf)
        assertEquals(Dataset("iniciativas", "2026-11-20T03:12:44Z",
            "https://www.parlamento.pt/Cidadania/Paginas/DadosAbertos.aspx"), data.datasets.single())
        assertEquals(listOf("Projeto de Lei", "Proposta de Lei"), data.filters.iniciativas.tipo)
        assertEquals(listOf("Em votação", "Aprovado"), data.filters.iniciativas.estado)
        assertEquals(listOf("title", "number"), data.filters.iniciativasSearchableFields)
        assertEquals(listOf("name"), data.filters.deputadosSearchableFields)
    }

    @Test
    fun `meta tolerates an absent filters catalog`() {
        val json = """{"data":{"service":"ptrack-api","api_version":"v1",
                        "attribution":{"source_name":"AR","source_url":"u","data_as_of":"t"}},
                      "meta":{$attribution}}"""

        val data = ContractJson.decodeFromString<Envelope<ServiceMetaDto>>(json).data.toDomain()

        assertEquals(emptyList(), data.datasets)
        assertEquals(emptyList(), data.filters.iniciativas.tipo)
    }

    @Test
    fun `absent optional party leaves no affiliation`() {
        val json = """{"id":"1","name":"Ana","legislatura_id":"17"}"""

        val dto = ContractJson.decodeFromString<DeputadoDto>(json)

        assertNull(dto.party)
        assertNull(dto.constituency)
        assertNull(dto.toDomain().party)
    }

    @Test
    fun `end_date null and absent decode identically`() {
        val ongoing = ContractJson.decodeFromString<LegislaturaDto>(
            """{"id":"17","number":17,"start_date":"2025-06-05","end_date":null}"""
        )
        val absent = ContractJson.decodeFromString<LegislaturaDto>(
            """{"id":"17","number":17,"start_date":"2025-06-05"}"""
        )

        assertEquals(absent.toDomain(), ongoing.toDomain())
        assertNull(absent.toDomain().endDate)
    }
}
