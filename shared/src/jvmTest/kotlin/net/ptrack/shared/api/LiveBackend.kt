package net.ptrack.shared.api

import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.runBlocking
import net.ptrack.shared.model.ContractJson
import org.junit.Assume

/**
 * JUnit4 category marker for the live-backend conformance suite: `:shared:jvmTest` excludes it
 * so the NFR-13 gate stays offline and deterministic, `:shared:liveTest` runs it alone.
 */
interface LiveBackend

/**
 * One live session: the real [HttpPtrackApi] over the JVM CIO engine at [baseUrl], plus the
 * reachability decision. [assumeUp] skips (JUnit `Assume` — never a failure) when nothing is
 * listening, so the suite is CI-safe twice over: excluded from the standard gate AND silent
 * against an unreachable backend.
 *
 * @param baseUrl the single config value the whole suite talks to (contract §1)
 */
internal class LiveBackendSession(
    private val baseUrl: String = liveBaseUrl(),
) {

    /** The client under test — same class the app wires, only the engine differs (STYLE §1). */
    val api: PtrackApi by lazy { HttpPtrackApi(http, baseUrl) }

    /** The shared engine/client, also used by [raw] for wire-body assertions. */
    private val http: HttpClient = HttpClient(CIO.create()) {
            install(ContentNegotiation) { json(ContractJson) }
            install(HttpTimeout) {
                connectTimeoutMillis = CONNECT_TIMEOUT_MS
                requestTimeoutMillis = REQUEST_TIMEOUT_MS
            }
        }

    /** `true` when §5.9 answers with a 2xx envelope; probed once per session. */
    val isUp: Boolean by lazy { runBlocking { api.meta() is ApiResult.Success } }

    /**
     * Raw `(status, body)` for [path]: the §3 rule "`details` present for 400s, absent otherwise"
     * is about the wire body, which the mapped [ApiResult] cannot show (it defaults to `[]`).
     */
    fun raw(path: String, query: QueryParams = QueryParams()): Pair<Int, String> = runBlocking {
        val response = http.get("$baseUrl/$path") { query.appendTo(url) }
        response.status.value to response.bodyAsText()
    }

    /** Skips the calling test with a clear message unless the live backend answers §5.9. */
    fun assumeUp() {
        if (isUp) return
        val reason = "SKIPPED: live backend not reachable at $baseUrl — start ptrack-backend " +
            "(README, Live conformance suite); skipping instead of failing the run."
        println(reason)
        Assume.assumeTrue(reason, false)
    }

    private companion object {
        const val CONNECT_TIMEOUT_MS = 3_000L
        const val REQUEST_TIMEOUT_MS = 20_000L
    }
}

/** The `data_as_of` pinned inside the mock fixtures — a live response must never echo it. */
internal const val MOCK_DATA_AS_OF: String = "2026-11-20T03:12:44Z"

/**
 * The base URL the live suite talks to: the single config value [ApiConfig.DEV_BASE_URL], or
 * `-PliveBaseUrl=<url>` (`:shared:liveTest -PliveBaseUrl=…`) so CI can point the suite at a
 * dead host and prove the skip path without touching the app build.
 */
internal fun liveBaseUrl(): String = System.getProperty("ptrack.live.baseUrl") ?: ApiConfig.DEV_BASE_URL
