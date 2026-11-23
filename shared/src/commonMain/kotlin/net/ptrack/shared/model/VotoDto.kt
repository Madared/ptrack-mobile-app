package net.ptrack.shared.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * `GET /api/v1/deputados/{id}/votos` item (`API_CONTRACT.md` §5.5).
 *
 * `vote` is kept as the contract string (§3: tolerant backing field) and normalised to a
 * [Vote] in [toDomain]; unknown values never fail decoding (§8).
 */
@Serializable
data class VotoDeputadoDto(
    @SerialName("iniciativa_id") val iniciativaId: String,
    @SerialName("iniciativa_title") val iniciativaTitle: String,
    @SerialName("vote") val vote: String = "",
    @SerialName("raw_vote") val rawVote: String? = null,
    @SerialName("vote_date") val voteDate: String,
)

/** `GET /api/v1/iniciativas/{id}/votos` item (§5.8). Same tolerant `vote` backing field. */
@Serializable
data class VotoIniciativaDto(
    @SerialName("deputado_id") val deputadoId: String,
    @SerialName("deputado_name") val deputadoName: String,
    @SerialName("party_acronym") val partyAcronym: String? = null,
    @SerialName("vote") val vote: String = "",
    @SerialName("raw_vote") val rawVote: String? = null,
    @SerialName("vote_date") val voteDate: String,
)
