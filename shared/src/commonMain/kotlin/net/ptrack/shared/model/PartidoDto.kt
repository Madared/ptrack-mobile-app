package net.ptrack.shared.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** `GET /api/v1/partidos` list item (`API_CONTRACT.md` §5.2) — maintained reference list. */
@Serializable
data class PartidoDto(
    @SerialName("id") val id: String,
    @SerialName("acronym") val acronym: String,
    @SerialName("name") val name: String,
)

/** The `party` object on a deputado payload (§5.3): `{id, acronym}` only. */
@Serializable
data class PartidoRefDto(
    @SerialName("id") val id: String,
    @SerialName("acronym") val acronym: String,
)
