package net.ptrack.shared.api

import kotlin.test.Test
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking
import net.ptrack.shared.model.Deputado
import net.ptrack.shared.model.IniciativaDetail
import net.ptrack.shared.model.VoteValue
import net.ptrack.shared.model.VotoDeputado
import net.ptrack.shared.model.VotoIniciativa
import org.junit.experimental.categories.Category

/**
 * FR-13/FR-6 vote payloads against LIVE data. The v0 dev ingestion publishes roll-call ballots
 * only for the named-divergence dataset (FR-13), so §5.8 is sparse: the suite locates real rows
 * through `GET /api/v1/deputados/{id}/votos` (§5.5 spans every mandate) and then asserts the same
 * ballots from the §5.8 side. Every row must decode through the tolerant `Vote.of` — one of the
 * five §4 values, an out-of-vocabulary AR string arriving as `other` with `rawVote` preserved, and
 * a mapped value never carrying one. §5.7 detail events and `votes_summary` decode too. Runs only
 * under `:shared:liveTest`; skipped when the backend is unreachable.
 */
@Category(LiveBackend::class)
class LiveVoteRecordsTest {

    private val live = LiveBackendSession()

    /** A live deputado with §5.5 history plus its first §5.5 page (shared across the class). */
    private val histories: List<Pair<String, List<VotoDeputado>>> get() = cachedHistories(live)

    private val history: Pair<String, List<VotoDeputado>> get() = histories.first()

    /** The §5.8 side of the §5.5 head record — the same ballots seen per iniciativa. */
    private fun rollCall(): List<VotoIniciativa> {
        val initiativeId = history.second.first().iniciativaId
        return runBlocking { live.api.iniciativaVotos(initiativeId, QueryParams(pageSize = 100)) }
            .let { assertIs<ApiResult.Success<List<VotoIniciativa>>>(it, "§5.8 $initiativeId").data }
    }

    @Test
    fun `live roll-calls decode onto the §4 vocabulary only (§5-8, FR-6)`() {
        live.assumeUp()
        val votes = rollCall()
        assertTrue(votes.isNotEmpty(), "§5.8: the live dataset publishes roll-call votes")
        val values = votes.map { it.vote.value }.toSet()
        assertTrue(VoteValue.entries.containsAll(values), "§4: decoded values stay inside the vocabulary")
        assertTrue(votes.all { it.deputadoId.isNotBlank() && it.voteDate.isNotBlank() }, "§5.8 required fields")
    }

    /**
     * What the v0 dev ingestion can prove: across several §5.5 histories the live ballots carry
     * more than one §4 value, every unmapped AR string arrives as `other` with its raw text, and
     * nothing ever falls outside the vocabulary. `favorable`/`absent` are not stored in this
     * dataset (the 142 FR-13 rows hold `other`, `against`, `abstention`), so the full five-value
     * switch stays covered by the fixtures and `VoteDecodingTest`.
     */
    @Test
    fun `live histories span several §4 values and unmapped ones reach other (§4, FR-13)`() {
        live.assumeUp()
        val observed = histories.flatMap { it.second.map { row -> row.vote.value } }.toSet()
        assertTrue(observed.size >= 2, "§4: the live histories carry $observed")
        assertTrue(VoteValue.OTHER in observed, "§4: unmapped AR strings land on `other`")
        assertTrue(VoteValue.entries.containsAll(observed), "§4: nothing outside the vocabulary")
    }

    @Test
    fun `unmapped AR strings arrive as other with rawVote preserved (§4, §8)`() {
        live.assumeUp()
        val unmapped = rollCall().filter { it.vote.value == VoteValue.OTHER }
        assertTrue(unmapped.isNotEmpty(), "FR-13: the live ballots carry raw AR values (e.g. \"A Favor\")")
        assertTrue(unmapped.all { it.vote.rawVote != null }, "§4: `other` never loses the original string")
        val wire = VoteValue.entries.map { it.wireValue }.toSet()
        assertTrue(
            unmapped.any { it.vote.rawVote !in wire },
            "§4: the tolerant mapping fired on an out-of-vocabulary AR string, not the wire value",
        )
        assertTrue(
            rollCall().filter { it.vote.value != VoteValue.OTHER }.all { it.vote.rawVote == null },
            "§4: a mapped value carries no raw_vote",
        )
    }

    @Test
    fun `deputadoVotos decodes live history with the same tolerance (§5-5, FR-13)`() {
        live.assumeUp()
        val (deputadoId, rows) = history
        assertTrue(rows.isNotEmpty(), "§5.5: live vote history for $deputadoId")
        assertTrue(rows.all { it.iniciativaId.isNotBlank() && it.iniciativaTitle.isNotBlank() }, "§5.5 fields")
        assertTrue(VoteValue.entries.containsAll(rows.map { it.vote.value }.toSet()), "§4: vocabulary only")
        assertTrue(rows.any { it.vote.value == VoteValue.OTHER }, "§4: the divergence is visible per deputado")
        assertTrue(
            rows.filter { it.vote.value == VoteValue.OTHER }.all { it.vote.rawVote != null },
            "§4: §5.5 keeps raw_vote on `other` too",
        )
    }

    @Test
    fun `iniciativa detail decodes live events and the vote summary (§5-7)`() {
        live.assumeUp()
        val initiativeId = history.second.first().iniciativaId
        val detail = runBlocking { live.api.iniciativa(initiativeId) }
            .let { assertIs<ApiResult.Success<IniciativaDetail>>(it, "§5.7 $initiativeId: $it").data }
        assertTrue(detail.events.isNotEmpty(), "§5.7: live event timeline")
        assertTrue(detail.events.all { it.date.isNotBlank() && it.tipo.isNotBlank() }, "§5.7 event fields")
        assertTrue(detail.iniciativa.sourceUrl.startsWith("https://"), "§5.7 source_url")
        assertTrue(detail.iniciativa.id == initiativeId, "AD-6: the opaque id round-trips untouched")
        detail.votesSummary?.let { summary ->
            val counted = listOf(
                summary.favorable, summary.against, summary.abstention, summary.absent, summary.other,
            )
            assertTrue(counted.all { it >= 0 }, "§5.7: summary counts decode non-negative")
            assertTrue(summary.countOf(VoteValue.OTHER) > 0, "§5.7: the divergence shows in the summary")
        }
    }

    @Test
    fun `a live deputado detail decodes with its mandate fields (§5-4)`() {
        live.assumeUp()
        val first = runBlocking { live.api.deputados() }
            .let { assertIs<ApiResult.Success<List<Deputado>>>(it, "§5.3").data }.first()
        val detail = runBlocking { live.api.deputado(first.id) }
            .let { assertIs<ApiResult.Success<Deputado>>(it, "§5.4 ${first.id}: $it").data }
        assertTrue(detail.name.isNotBlank() && detail.legislaturaId.isNotBlank(), "§5.4 required fields")
        assertTrue(detail.id == first.id, "AD-6: the opaque id round-trips untouched")
    }

    private companion object {
        /** §5.3 pages scanned for deputies with live ballots. */
        const val SCAN_PAGES: Int = 3

        /** §5.5 histories collected for the vocabulary spread — bounded, so the run stays quick. */
        const val SAMPLES: Int = 4
        private var cache: List<Pair<String, List<VotoDeputado>>>? = null

        /** One §5.3 walk for the whole class, keeping the first [SAMPLES] deputies with ballots. */
        fun cachedHistories(session: LiveBackendSession): List<Pair<String, List<VotoDeputado>>> {
            cache?.let { return it }
            val found = mutableListOf<Pair<String, List<VotoDeputado>>>()
            for (page in 1..SCAN_PAGES) {
                val deputies = runBlocking { session.api.deputados(QueryParams(page = page, pageSize = 100)) }
                    .let { assertIs<ApiResult.Success<List<Deputado>>>(it, "§5.3 page $page").data }
                for (deputy in deputies) {
                    val rows = runBlocking { session.api.deputadoVotos(deputy.id, QueryParams(pageSize = 100)) }
                        .let { assertIs<ApiResult.Success<List<VotoDeputado>>>(it, "§5.5 ${deputy.id}") }
                    if (rows.data.isNotEmpty()) found += deputy.id to rows.data
                    if (found.size >= SAMPLES) return found.also { cache = it }
                }
            }
            return found.also { cache = it }.ifEmpty {
                error("live dataset has no §5.5 ballots in the first $SCAN_PAGES §5.3 pages")
            }
        }
    }
}
