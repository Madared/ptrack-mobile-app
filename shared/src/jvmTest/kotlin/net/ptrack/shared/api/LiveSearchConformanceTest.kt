package net.ptrack.shared.api

import java.text.Normalizer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking
import net.ptrack.shared.model.Deputado
import net.ptrack.shared.model.Iniciativa
import org.junit.experimental.categories.Category

/**
 * D8 — the §2 free-text `?q=` convention against LIVE data: case- and diacritic-insensitive
 * substring match on `deputados.name` (§5.3) and on iniciativa title/official number (§5.6),
 * `data: []` + valid pagination on a no-match query, and AND-combination with the endpoint's
 * other filters. Runs only under `:shared:liveTest`; skipped when the backend is unreachable.
 */
@Category(LiveBackend::class)
class LiveSearchConformanceTest {

    private val live = LiveBackendSession()

    /** §2: the match is diacritic-stripped and case-folded, so the oracle folds the same way. */
    private fun fold(text: String): String =
        Normalizer.normalize(text.lowercase(), Normalizer.Form.NFD).replace(Regex("\\p{M}+"), "")

    private fun <T> rows(label: String, result: ApiResult<List<T>>): List<T> =
        assertIs<ApiResult.Success<List<T>>>(result, "$label: $result").data

    @Test
    fun `deputados name search is case- and diacritic-insensitive (§5-3, D8)`() {
        live.assumeUp()
        val plain = rows("§5.3 q=simoes", runBlocking { live.api.deputados(QueryParams(q = "simoes")) })
        assertTrue(plain.isNotEmpty(), "§5.3: live match set")
        assertTrue(plain.all { fold(it.name).contains("simoes") }, "§2: no off-topic row")
        assertTrue(plain.any { it.name.contains("Simões") }, "§2: accented name matched by plain q")

        val accented = runBlocking { live.api.deputados(QueryParams(q = "Simões")) }
        assertEquals(plain.map(Deputado::id), rows("§5.3", accented).map(Deputado::id), "§2: diacritics folded")
        val upper = runBlocking { live.api.deputados(QueryParams(q = "SIMOE")) }
        assertEquals(plain.map(Deputado::id), rows("§5.3", upper).map(Deputado::id), "§2: case folded")
    }

    @Test
    fun `iniciativas search covers title and official number (§5-6, D8)`() {
        live.assumeUp()
        val title = runBlocking { live.api.iniciativas(QueryParams(q = "tribunal de contas")) }
            .let { rows("§5.6 q=title", it) }
        assertTrue(title.isNotEmpty(), "§5.6: title search must hit")
        assertTrue(title.all { fold(it.title).contains("tribunal de contas") }, "§5.6: title rows only")

        // "12/XVII" is an official number, not a title fragment (§5.9 publishes `number` as
        // searchable), so a hit whose title does not carry "12" is the number field matching.
        val number = runBlocking { live.api.iniciativas(QueryParams(q = "12/XVII")) }.let { rows("§5.6", it) }
        assertTrue(number.any { !it.title.contains("12") }, "§5.6: official-number search")
    }

    @Test
    fun `a no-match query is 200 with empty data and valid pagination (§2)`() {
        live.assumeUp()
        val noMatch = runBlocking { live.api.deputados(QueryParams(q = "zzqqxwvjk")) }
        val success = assertIs<ApiResult.Success<List<Deputado>>>(noMatch, "§2 no-match: $noMatch")
        assertEquals(0, success.data.size, "§2: no-match is empty data, never an error")
        val pagination = success.meta.pagination
        assertEquals(0, pagination?.totalItems, "§2: no-match total_items")
        assertEquals(0, pagination?.totalPages, "§2: no-match total_pages")
        assertEquals(1, pagination?.page, "§2: no-match still paginates")
    }

    @Test
    fun `q combines with legislatura_id and partido_id by AND (§2, §5-3)`() {
        live.assumeUp()
        val legislaturaId = rows("§5.1", runBlocking { live.api.legislaturas() }).first().id
        val query = QueryParams(q = "silva", partidoId = "ps", legislaturaId = legislaturaId)
        val combined = rows("§5.3 q+partido+leg", runBlocking { live.api.deputados(query) })
        assertTrue(combined.isNotEmpty(), "§2: AND combination must hit the live set")
        assertTrue(combined.all { fold(it.name).contains("silva") }, "§2: q applied")
        assertTrue(combined.all { it.party?.id == "ps" }, "§2: AND — partido_id not ignored")
        assertTrue(combined.all { it.legislaturaId == legislaturaId }, "§2: AND — legislatura_id not ignored")
    }

    @Test
    fun `q combines with tipo and estado by AND (§2, §5-6)`() {
        live.assumeUp()
        val byTipo = runBlocking {
            live.api.iniciativas(QueryParams(q = "regime", tipo = "Projeto de Resolução"))
        }.let { rows("§5.6 q+tipo", it) }
        assertTrue(byTipo.isNotEmpty(), "§5.6: q+tipo must hit the live set")
        assertTrue(byTipo.all { it.tipo == "Projeto de Resolução" }, "§2: AND — tipo applied")
        assertTrue(byTipo.all { fold(it.title).contains("regime") }, "§2: q applied")

        val byEstado = runBlocking {
            live.api.iniciativas(QueryParams(q = "Lei", estado = "Entrada"))
        }.let { rows("§5.6 q+estado", it) }
        assertTrue(byEstado.isNotEmpty(), "§5.6: q+estado must hit the live set")
        assertTrue(byEstado.all { it.estado == "Entrada" }, "§2: AND — estado applied")
        assertTrue(byEstado.all { fold(it.title).contains("lei") }, "§2: q applied")
    }
}
