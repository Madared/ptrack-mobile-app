package net.ptrack.shared.api

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking
import net.ptrack.shared.model.Deputado
import net.ptrack.shared.model.Legislatura
import org.junit.experimental.categories.Category

/**
 * Contract §2 pagination rules and the §3 error model against LIVE data: `page_size` above the
 * documented cap is a `400 invalid_parameter` carrying `details[]`, an out-of-range page is an
 * empty 200, the cap itself is accepted, and an unknown id is a `404 not_found` whose
 * `error.message` is displayable (FR-3, FR-25). Runs only under `:shared:liveTest`.
 */
@Category(LiveBackend::class)
class LivePaginationAndErrorsTest {

    private val live = LiveBackendSession()

    private fun failure(label: String, result: ApiResult<List<*>>): ApiError =
        assertIs<ApiResult.Failure>(result, "$label: expected a failure, got $result").error

    @Test
    fun `page_size above the cap is a 400 invalid_parameter with details (§2, §3)`() {
        live.assumeUp()
        val error = failure("§2 page_size=101", runBlocking {
            live.api.deputados(QueryParams(pageSize = QueryParams.MAX_PAGE_SIZE + 1))
        })
        assertIs<ApiError.InvalidParameter>(error, "§3: code invalid_parameter")
        assertEquals(ApiErrorCode.INVALID_PARAMETER, error.code, "§3 code")
        assertTrue(error.message.isNotBlank(), "§3: message always present (FR-25)")
        assertTrue(error.details.isNotEmpty(), "§3: details present on 400s")
        assertEquals("page_size", error.details.first().field, "§3: offending field named")
    }

    @Test
    fun `the page_size cap is accepted and echoes the §2 pagination block (§2)`() {
        live.assumeUp()
        val atCap = runBlocking { live.api.deputados(QueryParams(pageSize = QueryParams.MAX_PAGE_SIZE)) }
        val success = assertIs<ApiResult.Success<List<Deputado>>>(atCap, "§2 page_size=100: $atCap")
        assertEquals(QueryParams.MAX_PAGE_SIZE, success.meta.pagination?.pageSize, "§2 echo page_size")
        assertEquals(QueryParams.DEFAULT_PAGE, success.meta.pagination?.page, "§2 echo page")
        assertEquals(QueryParams.MAX_PAGE_SIZE, success.data.size, "§2: a full page of live rows")
    }

    @Test
    fun `an out-of-range page is 200 with empty data (§2)`() {
        live.assumeUp()
        val first = assertIs<ApiResult.Success<List<Deputado>>>(
            runBlocking { live.api.deputados(QueryParams(pageSize = 1)) }, "§2 page 1",
        )
        val beyond = assertIs<ApiResult.Success<List<Deputado>>>(
            runBlocking { live.api.deputados(QueryParams(page = 99_999, pageSize = 1)) }, "§2 page 99999",
        )
        assertEquals(emptyList(), beyond.data, "§2: out-of-range page is empty, never an error")
        assertEquals(first.meta.pagination?.totalItems, beyond.meta.pagination?.totalItems, "§2 totals stable")
        assertTrue(beyond.meta.pagination!!.page > beyond.meta.pagination!!.totalPages, "§2 echo the page asked")
    }

    @Test
    fun `an unknown id is a 404 not_found with a displayable message (§3)`() {
        live.assumeUp()
        assertNotFound("§5.4", runBlocking { live.api.deputado(UNKNOWN_ID) })
        assertNotFound("§5.7", runBlocking { live.api.iniciativa(UNKNOWN_ID) })
    }

    /** §3: 404 → `not_found`, message displayable, `details` absent on non-400s. */
    private fun assertNotFound(label: String, result: ApiResult<*>) {
        val error = assertIs<ApiResult.Failure>(result, "$label: unknown id must 404, got $result").error
        assertIs<ApiError.NotFound>(error, "$label: §3 not_found")
        assertEquals(ApiErrorCode.NOT_FOUND, error.code, "$label: §3 code")
        assertTrue(error.message.isNotBlank(), "$label: §3 message displayable (FR-25)")
        assertTrue(error.details.isEmpty(), "$label: §3 details absent on non-400s")
    }

    @Test
    fun `omitting legislatura_id spans every ingested legislature (§5, FR-31)`() {
        live.assumeUp()
        val legislaturas = runBlocking { live.api.legislaturas() }
            .let { assertIs<ApiResult.Success<List<Legislatura>>>(it, "§5.1: $it").data }
        assertTrue(legislaturas.isNotEmpty(), "§5.1: live server must publish its ingested set")

        val unfiltered = totalItems(runBlocking { live.api.deputados(QueryParams(pageSize = 1)) })
        val perLegislature = legislaturas.map {
            it.id to totalItems(runBlocking { live.api.deputados(QueryParams(pageSize = 1, legislaturaId = it.id)) })
        }
        val sum = perLegislature.sumOf { it.second }
        assertTrue(unfiltered > 0, "§5: live mandate rows exist")
        assertTrue(sum >= unfiltered, "§5: unfiltered spans the ingested set ($perLegislature vs $unfiltered)")
        if (legislaturas.size > 1) {
            // §5 Rev 2: with backfill present, the unfiltered union must exceed any single filter.
            assertTrue(unfiltered > perLegislature.maxOf { it.second }, "§5: multi-legislatura union")
        }
    }

    @Test
    fun `error bodies are contract JSON, never HTML, and details follow the §3 rule`() {
        live.assumeUp()
        val overCap = live.raw("deputados", QueryParams(pageSize = QueryParams.MAX_PAGE_SIZE + 1))
        assertEquals(400, overCap.first, "§3: 400 on the cap breach")
        assertTrue("\"details\"" in overCap.second, "§3: details present on 400s")

        val missing = live.raw("deputados/$UNKNOWN_ID")
        assertEquals(404, missing.first, "§3: 404 on an unknown id")
        assertTrue("\"not_found\"" in missing.second, "§3: code not_found on the wire")
        assertTrue("\"details\"" !in missing.second, "§3: details absent on non-400s")
        assertTrue(!missing.second.trimStart().startsWith("<"), "§3: no HTML error pages, ever")
    }

    private fun totalItems(result: ApiResult<List<*>>): Int =
        assertIs<ApiResult.Success<List<*>>>(result, "§2 pagination").meta.pagination!!.totalItems

    private companion object {
        /** An id outside the ingested set — the §5.4/§5.7 404 probe. */
        const val UNKNOWN_ID: String = "999999999"
    }
}
