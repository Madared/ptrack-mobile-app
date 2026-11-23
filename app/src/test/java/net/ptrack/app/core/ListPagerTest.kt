package net.ptrack.app.core

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import net.ptrack.shared.api.ApiError
import net.ptrack.shared.api.ApiResult
import net.ptrack.shared.api.QueryParams
import net.ptrack.shared.model.Attribution
import net.ptrack.shared.model.Meta
import net.ptrack.shared.model.Pagination
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The §3.10 pagination and FR-25 failure rules, tested on the engine itself rather than on a
 * screen: page reset, terminal page, `200 + data: []` as empty-not-error, the outage that keeps
 * already-loaded rows and the attribution bar's last-known date, and the `page_size` ceiling
 * the contract enforces with a 400 (§2, design §8.11).
 */
class ListPagerTest {

    private val attribution = Attribution("Assembleia da República", "https://parlamento.pt", "2026-11-20T03:12:44Z")

    private fun meta(page: Int, total: Int, pages: Int) = Meta(attribution, Pagination(page, 25, total, pages))

    @Test
    fun `page 1 of an empty query is Empty, not an error`() = runTest {
        val pager = pager(this) { ok(emptyList(), meta(1, 0, 0)) }
        pager.reload(QueryParams())
        advanceUntilIdle()
        assertEquals(UiState.Empty, pager.state.value)
    }

    @Test
    fun `reload resets to page 1 and drops the accumulated rows`() = runTest {
        var requested = 0
        val pager = pager(this) { params -> requested = params.page; ok(listOf(params.page.toString()), meta(params.page, 50, 2)) }
        pager.reload(QueryParams())
        advanceUntilIdle()
        pager.loadNext()
        advanceUntilIdle()
        assertEquals(2, requested)
        assertEquals(listOf("1", "2"), (pager.state.value as UiState.Success).data)
        pager.reload(QueryParams(page = 7))
        advanceUntilIdle()
        assertEquals(1, requested, "any query change restarts at page 1 (§8.11)")
        assertEquals(listOf("1"), (pager.state.value as UiState.Success).data)
    }

    @Test
    fun `an out-of-range page is the terminal page and stops auto-load`() = runTest {
        val pager = pager(this) { params -> if (params.page == 1) ok(listOf("a"), meta(1, 26, 2)) else ok(emptyList(), meta(params.page, 26, 2)) }
        pager.reload(QueryParams())
        advanceUntilIdle()
        pager.loadNext()
        advanceUntilIdle()
        val success = pager.state.value as UiState.Success
        assertEquals(listOf("a"), success.data)
        assertEquals(Footer.End, success.page?.footer)
        assertEquals(false, success.page?.hasMore)
    }

    @Test
    fun `a failed later page keeps the rows and flags the footer`() = runTest {
        val pager = pager(this) { params ->
            if (params.page == 1) ok(listOf("a"), meta(1, 50, 2)) else fail(ApiError.ServiceUnavailable("Dados indisponíveis de momento."))
        }
        pager.reload(QueryParams())
        advanceUntilIdle()
        pager.loadNext()
        advanceUntilIdle()
        val success = pager.state.value as UiState.Success
        assertEquals(listOf("a"), success.data, "§11 E11: no full-page wipe")
        assertTrue(success.page?.footer is Footer.Failed)
    }

    @Test
    fun `a first-page failure renders the error with the contract message verbatim`() = runTest {
        val pager = pager(this) { fail(ApiError.InvalidParameter("Tamanho de página inválido", listOf(net.ptrack.shared.model.ErrorDetail("page_size", "must be <= 100")))) }
        pager.reload(QueryParams())
        advanceUntilIdle()
        val error = pager.state.value as UiState.Error
        assertEquals("Tamanho de página inválido", error.message)
        assertEquals("invalid_parameter", error.code)
        assertEquals(1, error.details.size)
        assertTrue(error.retryable)
    }

    @Test
    fun `a transport failure is flagged offline so the code line localises`() = runTest {
        val pager = pager(this) { fail(ApiError.Network("ConnectException")) }
        pager.reload(QueryParams())
        advanceUntilIdle()
        val error = pager.state.value as UiState.Error
        assertTrue(error.offline)
        assertEquals("", error.code)
    }

    @Test
    fun `attribution is captured off every successful response`() = runTest {
        val seen = MutableStateFlow<Attribution?>(null)
        val pager = ListPager(fetch = { ok(listOf("a"), meta(1, 25, 1)) }, onAttribution = { seen.value = it }, scope = this)
        pager.reload(QueryParams())
        advanceUntilIdle()
        assertEquals(attribution, seen.value)
    }

    @Test
    fun `page size never exceeds the contract cap`() = runTest {
        var size = 0
        val pager = pager(this) { params -> size = params.pageSize; ok(listOf("a"), meta(1, 25, 1)) }
        pager.reload(QueryParams(pageSize = 500))
        advanceUntilIdle()
        assertEquals(QueryParams.DEFAULT_PAGE_SIZE, size, "the ledger asks \u00a72 default 25 and clamps anything larger (§8.11)")
    }

    @Test
    fun `retry without any content restarts page 1`() = runTest {
        var calls = 0
        val pager = pager(this) { params -> calls++; if (calls == 1) fail(ApiError.InternalError("x")) else ok(listOf("a"), meta(params.page, 25, 1)) }
        pager.reload(QueryParams())
        advanceUntilIdle()
        pager.retry()
        advanceUntilIdle()
        assertEquals(2, calls)
        assertEquals(listOf("a"), (pager.state.value as UiState.Success).data)
    }

    private fun pager(scope: TestScope, fetch: suspend (QueryParams) -> ApiResult<List<String>>) =
        ListPager(fetch = fetch, onAttribution = {}, scope = scope)

    private fun ok(data: List<String>, meta: Meta) = ApiResult.Success(data, meta)

    private fun fail(error: ApiError): ApiResult<List<String>> = ApiResult.Failure(error)
}
