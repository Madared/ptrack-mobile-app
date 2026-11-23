package net.ptrack.shared.api

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import io.ktor.serialization.JsonConvertException
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.SerializationException
import net.ptrack.shared.model.Deputado
import net.ptrack.shared.model.DeputadoDetailDto
import net.ptrack.shared.model.DeputadoDto
import net.ptrack.shared.model.Envelope
import net.ptrack.shared.model.Iniciativa
import net.ptrack.shared.model.IniciativaDetail
import net.ptrack.shared.model.IniciativaDetailDto
import net.ptrack.shared.model.IniciativaDto
import net.ptrack.shared.model.Legislatura
import net.ptrack.shared.model.LegislaturaDto
import net.ptrack.shared.model.Partido
import net.ptrack.shared.model.PartidoDto
import net.ptrack.shared.model.ServiceMeta
import net.ptrack.shared.model.ServiceMetaDto
import net.ptrack.shared.model.VotoDeputado
import net.ptrack.shared.model.VotoDeputadoDto
import net.ptrack.shared.model.VotoIniciativa
import net.ptrack.shared.model.VotoIniciativaDto
import net.ptrack.shared.model.toDomain

/**
 * [PtrackApi] over Ktor (`API_CONTRACT.md` §5): each endpoint is one `GET`; the engine is
 * constructor-injected so `commonMain` stays platform-neutral (AD-9, STYLE.md §1) and tests
 * run against the multiplatform mock. Decoding goes through the tolerant `ContractJson`
 * installed via content negotiation (see [PtrackApiFactory]).
 *
 * Error boundary (STYLE.md §4): non-2xx responses are mapped by [ApiError.fromResponse];
 * an unparseable 2xx envelope becomes [ApiError.Decoding]; a transport failure or timeout
 * becomes [ApiError.Network]. Nothing is ever thrown to callers — coroutine cancellation
 * excepted, since that is not a failure.
 *
 * @param http Ktor client with `ContractJson` content negotiation installed
 * @param baseUrl the single config value (contract §1), see [ApiConfig.DEV_BASE_URL]
 */
class HttpPtrackApi(
    private val http: HttpClient,
    private val baseUrl: String = ApiConfig.DEV_BASE_URL,
) : PtrackApi {

    override suspend fun legislaturas(): ApiResult<List<Legislatura>> =
        envelope<List<LegislaturaDto>>("legislaturas").map { it.data.map(LegislaturaDto::toDomain) }

    override suspend fun partidos(): ApiResult<List<Partido>> =
        envelope<List<PartidoDto>>("partidos").map { it.data.map(PartidoDto::toDomain) }

    override suspend fun deputados(query: QueryParams): ApiResult<List<Deputado>> =
        envelope<List<DeputadoDto>>("deputados", query).map { it.data.map(DeputadoDto::toDomain) }

    override suspend fun deputado(id: String): ApiResult<Deputado> =
        envelope<DeputadoDetailDto>("deputados/$id").map { it.data.toDomain() }

    override suspend fun deputadoVotos(id: String, query: QueryParams): ApiResult<List<VotoDeputado>> =
        envelope<List<VotoDeputadoDto>>("deputados/$id/votos", query).map { it.data.map(VotoDeputadoDto::toDomain) }

    override suspend fun iniciativas(query: QueryParams): ApiResult<List<Iniciativa>> =
        envelope<List<IniciativaDto>>("iniciativas", query).map { it.data.map(IniciativaDto::toDomain) }

    override suspend fun iniciativa(id: String): ApiResult<IniciativaDetail> =
        envelope<IniciativaDetailDto>("iniciativas/$id").map { it.data.toDomain() }

    override suspend fun iniciativaVotos(id: String, query: QueryParams): ApiResult<List<VotoIniciativa>> =
        envelope<List<VotoIniciativaDto>>("iniciativas/$id/votos", query).map { it.data.map(VotoIniciativaDto::toDomain) }

    override suspend fun meta(): ApiResult<ServiceMeta> =
        envelope<ServiceMetaDto>("meta").map { it.data.toDomain() }

    /**
     * Single request pipeline: GET [path] under [baseUrl] with optional [query] and decode
     * the §2 envelope (list endpoints get default pagination; reference/meta endpoints send
     * no query, per their §5.1/§5.2/§5.9 "no pagination" note).
     */
    private suspend inline fun <reified D> envelope(
        path: String,
        query: QueryParams? = null,
    ): ApiResult<Envelope<D>> = try {
        val response = http.get("$baseUrl/$path") { query?.appendTo(url) }
        if (!response.status.isSuccess()) {
            ApiResult.Failure(ApiError.fromResponse(response.status.value, response.bodyAsText()))
        } else {
            val envelope: Envelope<D> = response.body()
            ApiResult.Success(envelope, envelope.meta)
        }
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (decoding: SerializationException) {
        ApiResult.Failure(ApiError.Decoding(detail = path))
    } catch (decoding: JsonConvertException) { // Ktor wraps kotlinx failures
        ApiResult.Failure(ApiError.Decoding(detail = path))
    } catch (transport: Exception) {
        ApiResult.Failure(ApiError.Network(detail = transport::class.simpleName ?: "transport"))
    }
}
