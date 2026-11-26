package net.ptrack.shared.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * `GET /api/v1/deputados` list item (`API_CONTRACT.md` §5.3). One entry per mandate — the
 * same person may appear once per legislature with the same `id` and different
 * `legislatura_id`; consumers must not assume unique names.
 */
@Serializable
data class DeputadoDto(
    @SerialName("id") val id: String,
    @SerialName("name") val name: String,
    @SerialName("party") val party: PartidoRefDto? = null,
    @SerialName("constituency") val constituency: String? = null,
    @SerialName("legislatura_id") val legislaturaId: String,
)

/**
 * `GET /api/v1/deputados/{id}` detail (§5.4): the §5.3 fields plus `source_url`. §5.4 declares
 * `source_url` non-null, but the live producer publishes `null` for deputies with no AR biography
 * page, so it is decoded tolerantly (§8: a declared value that arrives absent is never a crash)
 * — reported to team-lead as a producer deviation.
 */
@Serializable
data class DeputadoDetailDto(
    @SerialName("id") val id: String,
    @SerialName("name") val name: String,
    @SerialName("party") val party: PartidoRefDto? = null,
    @SerialName("constituency") val constituency: String? = null,
    @SerialName("legislatura_id") val legislaturaId: String,
    @SerialName("source_url") val sourceUrl: String? = null,
)
