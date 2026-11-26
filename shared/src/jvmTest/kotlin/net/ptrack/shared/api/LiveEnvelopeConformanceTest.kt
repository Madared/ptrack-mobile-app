package net.ptrack.shared.api

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking
import net.ptrack.shared.model.Attribution
import net.ptrack.shared.model.Pagination
import org.junit.experimental.categories.Category

/**
 * Contract §2/§7 envelope conformance against the LIVE backend: every §5.1–§5.9 endpoint answers
 * 2xx with a real attribution block (never the mock's pinned timestamp), and pagination follows
 * the §2 rule — present on the list endpoints, absent on §5.1/§5.2/§5.4/§5.7/§5.9.
 *
 * Runs only under `:shared:liveTest`; skipped when the backend is unreachable.
 */
@Category(LiveBackend::class)
class LiveEnvelopeConformanceTest {

    private val live = LiveBackendSession()

    private fun <T> assertOk(label: String, result: ApiResult<T>): ApiResult.Success<T> {
        val success = assertIs<ApiResult.Success<T>>(result, "$label: live $result")
        assertAttribution(label, success.meta.attribution)
        return success
    }

    private fun assertAttribution(label: String, attribution: Attribution) {
        assertEquals("Assembleia da República", attribution.sourceName, "$label: §7 source_name")
        assertTrue(attribution.sourceUrl.startsWith("https://"), "$label: §7 source_url")
        assertTrue(LIVE_TIMESTAMP.matches(attribution.dataAsOf), "$label: §1 timestamp $attribution.dataAsOf")
        assertNotEquals(MOCK_DATA_AS_OF, attribution.dataAsOf, "$label: echoes the mock fixture")
    }

    private fun assertPaginated(label: String, success: ApiResult.Success<List<*>>) {
        val pagination = assertIs<Pagination>(success.meta.pagination, "$label: §2 lists paginate")
        assertTrue(pagination.totalItems > 0, "$label: live dataset is empty")
        assertTrue(pagination.page >= 1 && pagination.pageSize >= 1, "$label: §2 page fields")
        val expectedPages = (pagination.totalItems + pagination.pageSize - 1) / pagination.pageSize
        assertEquals(expectedPages, pagination.totalPages, "$label: §2 total_pages")
    }

    @Test
    fun `reference endpoints - attribution and no pagination (§5-1 §5-2)`() {
        live.assumeUp()
        runBlocking {
            val legislaturas = assertOk("§5.1", live.api.legislaturas())
            assertTrue(legislaturas.data.isNotEmpty(), "§5.1: live list")
            assertEquals(null, legislaturas.meta.pagination, "§5.1: no pagination")
            val partidos = assertOk("§5.2", live.api.partidos())
            assertEquals(null, partidos.meta.pagination, "§5.2: no pagination")
            assertTrue(partidos.data.size >= 10, "§5.2: live parties")
        }
    }

    @Test
    fun `list endpoints paginate (§5-3 §5-6)`() {
        live.assumeUp()
        runBlocking {
            assertPaginated("§5.3", assertOk("§5.3", live.api.deputados()))
            assertPaginated("§5.6", assertOk("§5.6", live.api.iniciativas()))
        }
    }

    @Test
    fun `vote endpoints paginate and echo the requested window (§5-5 §5-8)`() {
        live.assumeUp()
        runBlocking {
            val deputadoId = assertOk("§5.3", live.api.deputados()).data.first().id
            val iniciativaId = assertOk("§5.6", live.api.iniciativas()).data.first().id
            val history = assertOk("§5.5", live.api.deputadoVotos(deputadoId, QueryParams(pageSize = 5)))
            val rollCall = assertOk("§5.8", live.api.iniciativaVotos(iniciativaId, QueryParams(pageSize = 5)))
            listOf(history to "§5.5", rollCall to "§5.8").forEach { (result, label) ->
                val pagination = assertIs<Pagination>(result.meta.pagination, "$label: §2 lists paginate")
                assertEquals(QueryParams.DEFAULT_PAGE, pagination.page, "$label: §2 page echo")
                assertEquals(5, pagination.pageSize, "$label: §2 page_size echo")
                assertTrue(pagination.totalItems >= 0 && pagination.totalPages >= 0, "$label: §2 totals")
            }
        }
    }

    @Test
    fun `detail and meta carry attribution without pagination (§5-4 §5-7 §5-9)`() {
        live.assumeUp()
        runBlocking {
            val deputadoId = assertOk("§5.3", live.api.deputados()).data.first().id
            assertEquals(null, assertOk("§5.4", live.api.deputado(deputadoId)).meta.pagination, "§5.4")
            val iniciativaId = assertOk("§5.6", live.api.iniciativas()).data.first().id
            assertEquals(null, assertOk("§5.7", live.api.iniciativa(iniciativaId)).meta.pagination, "§5.7")
            assertEquals(null, assertOk("§5.9", live.api.meta()).meta.pagination, "§5.9")
        }
    }

    @Test
    fun `pagination keys follow the §2 rule on the wire, not just after decoding`() {
        live.assumeUp()
        // The decoded `Meta.pagination` cannot distinguish absent from null, so check the body.
        for (path in listOf("legislaturas", "partidos", "meta")) {
            val (status, body) = live.raw(path)
            assertEquals(200, status, "§5.9/$path")
            assertTrue("\"pagination\"" !in body, "§2: $path must not paginate")
            assertTrue("\"attribution\"" in body, "§7: $path must carry attribution")
        }
        for (path in listOf("deputados", "iniciativas")) {
            val body = live.raw(path, QueryParams(pageSize = 1)).second
            assertTrue("\"pagination\"" in body, "§2: $path must paginate")
        }
    }

    @Test
    fun `live meta publishes the datasets and the filter catalogs (§5-9)`() {
        live.assumeUp()
        runBlocking {
            val meta = assertOk("§5.9", live.api.meta()).data
            assertEquals("ptrack-api", meta.service)
            assertEquals("v1", meta.apiVersion)
            assertEquals(
                listOf("deputados", "iniciativas", "legislaturas", "partidos"),
                meta.datasets.map { it.name }.sorted(), "§5.9 datasets",
            )
            assertTrue(meta.datasets.all { it.lastUpdated != MOCK_DATA_AS_OF }, "§5.9 stale fixture")
            assertTrue(meta.filters.iniciativas.tipo.isNotEmpty(), "§5.9 tipo catalog")
            assertTrue(meta.filters.iniciativas.estado.isNotEmpty(), "§5.9 estado catalog")
            assertEquals(listOf("name"), meta.filters.deputadosSearchableFields, "§5.9 search catalog")
            assertEquals(listOf("title", "number"), meta.filters.iniciativasSearchableFields, "§5.9 search catalog")
        }
    }

    private companion object {
        /** Contract §1: timestamps are ISO 8601 UTC. */
        val LIVE_TIMESTAMP: Regex = Regex("""\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}Z""")
    }
}
