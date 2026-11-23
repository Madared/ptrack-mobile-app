package net.ptrack.shared.api

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlinx.coroutines.runBlocking
import net.ptrack.shared.model.Deputado
import net.ptrack.shared.model.Pagination
import net.ptrack.shared.model.VotoDeputado
import net.ptrack.shared.model.VoteValue

/** Contract §2 list rules and Rev-2 multi-legislatura semantics as served by the fixtures. */
class MockContractRulesTest {

    private val api = ptrackMockApi()

    @Test
    fun `the same person appears once per mandate - same id, different legislatura_id (§5)`() = runBlocking {
        val success = assertIs<ApiResult.Success<List<Deputado>>>(api.deputados())
        val silvaMandates = success.data.filter { it.id == "1024" }
        assertEquals(2, silvaMandates.size)
        assertEquals(listOf("17", "16"), silvaMandates.map { it.legislaturaId })
        assertEquals(1, silvaMandates.map { it.name }.distinct().size) // names are NOT unique
    }

    @Test
    fun `search with no match returns 200, empty data and valid pagination (§2)`() = runBlocking {
        val success = assertIs<ApiResult.Success<List<Deputado>>>(
            api.deputados(QueryParams(q = "ninguém")),
        )
        assertEquals(emptyList(), success.data)
        assertEquals(Pagination(1, 25, 0, 0), success.meta.pagination)
        assertEquals("Assembleia da República", success.meta.attribution.sourceName)
    }

    @Test
    fun `search is case-insensitive - the mock serves the full fixture set on a match (§2)`() = runBlocking {
        // Documented mock simplification: row-level filtering is the real server's job; the
        // client-visible contract that matters here is match -> 200 rows, no match -> 200 [].
        val success = assertIs<ApiResult.Success<List<Deputado>>>(api.deputados(QueryParams(q = "SILVA")))
        assertEquals(3, success.data.size)
        assertEquals(230, success.meta.pagination?.totalItems)
    }

    @Test
    fun `page_size above 100 is rejected with 400 invalid_parameter and details (§2 + FR-3)`() = runBlocking {
        val failure = assertIs<ApiResult.Failure>(api.deputados(QueryParams(pageSize = 101)))
        val error = assertIs<ApiError.InvalidParameter>(failure.error)
        assertEquals(ApiErrorCode.INVALID_PARAMETER, error.code)
        assertEquals(listOf("page_size"), error.details.map { it.field })
        val iniciativasFailure = assertIs<ApiResult.Failure>(api.iniciativas(QueryParams(pageSize = 999)))
        assertEquals(ApiErrorCode.INVALID_PARAMETER, iniciativasFailure.error.code)
    }

    @Test
    fun `out-of-range page returns 200 with empty data, not an error (§2)`() = runBlocking {
        val success = assertIs<ApiResult.Success<List<Deputado>>>(api.deputados(QueryParams(page = 11)))
        assertEquals(emptyList(), success.data)
        assertEquals(Pagination(11, 25, 230, 10), success.meta.pagination)
    }

    @Test
    fun `page_size 100 is accepted at the cap (§2 max)`() = runBlocking {
        val success = assertIs<ApiResult.Success<List<Deputado>>>(api.deputados(QueryParams(pageSize = 100)))
        assertEquals(Pagination(1, 100, 230, 3), success.meta.pagination)
    }

    @Test
    fun `unknown vote values decode tolerantly to OTHER with the original preserved (§4 + §8)`() = runBlocking {
        val success = assertIs<ApiResult.Success<List<VotoDeputado>>>(api.deputadoVotos("1024"))
        val future = success.data.last() // hypothetical v1-added value in the fixture
        assertEquals(VoteValue.OTHER, future.vote.value) // never a crash, never switched on raw
        assertEquals("unanimous-subcommittee", future.vote.rawVote)
    }
}
