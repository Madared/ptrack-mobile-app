package net.ptrack.shared.api

import net.ptrack.shared.model.Deputado
import net.ptrack.shared.model.Iniciativa
import net.ptrack.shared.model.IniciativaDetail
import net.ptrack.shared.model.Legislatura
import net.ptrack.shared.model.Partido
import net.ptrack.shared.model.ServiceMeta
import net.ptrack.shared.model.VotoDeputado
import net.ptrack.shared.model.VotoIniciativa

/**
 * The v1 API facade (`API_CONTRACT.md` §5) — one `suspend` method per endpoint §5.1–§5.9,
 * every one returning [ApiResult] so no exception ever crosses to the UI layer (STYLE.md §4,
 * FR-22). [HttpPtrackApi] implements it over Ktor; the mock demo/route ([MockFixtures])
 * serves it from contract-example fixtures without changing a single call site.
 *
 * Success payloads are domain types (no `*Dto` leaves `model`/`api`, STYLE.md §3) plus the
 * envelope `meta` (attribution for FR-19/FR-23 rendering, pagination for FR-4).
 */
interface PtrackApi {

    /** `GET /api/v1/legislaturas` (§5.1): all ingested legislatures, `number` descending. */
    suspend fun legislaturas(): ApiResult<List<Legislatura>>

    /** `GET /api/v1/partidos` (§5.2): parties appearing in any ingested legislature. */
    suspend fun partidos(): ApiResult<List<Partido>>

    /** `GET /api/v1/deputados` (§5.3): mandates across legislatures; name search via `query.q`. */
    suspend fun deputados(query: QueryParams = QueryParams()): ApiResult<List<Deputado>>

    /** `GET /api/v1/deputados/{id}` (§5.4): detail including the AR `sourceUrl`. */
    suspend fun deputado(id: String): ApiResult<Deputado>

    /** `GET /api/v1/deputados/{id}/votos` (§5.5): vote history across all mandates. */
    suspend fun deputadoVotos(id: String, query: QueryParams = QueryParams()): ApiResult<List<VotoDeputado>>

    /** `GET /api/v1/iniciativas` (§5.6): title/number search via `query.q`; filters `tipo`/`estado`. */
    suspend fun iniciativas(query: QueryParams = QueryParams()): ApiResult<List<Iniciativa>>

    /** `GET /api/v1/iniciativas/{id}` (§5.7): detail with events and vote counts. */
    suspend fun iniciativa(id: String): ApiResult<IniciativaDetail>

    /** `GET /api/v1/iniciativas/{id}/votos` (§5.8): roll-call votes on one iniciativa. */
    suspend fun iniciativaVotos(id: String, query: QueryParams = QueryParams()): ApiResult<List<VotoIniciativa>>

    /** `GET /api/v1/meta` (§5.9): service, datasets and the filter/search catalogs (§8.5). */
    suspend fun meta(): ApiResult<ServiceMeta>
}
