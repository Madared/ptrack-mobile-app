package net.ptrack.shared.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * `GET /api/v1/legislaturas` list item (`API_CONTRACT.md` §5.1).
 *
 * @property endDate optional per §5.1 — `null` (or absent, §8) while the legislature is ongoing.
 */
@Serializable
data class LegislaturaDto(
    @SerialName("id") val id: String,
    @SerialName("number") val number: Int,
    @SerialName("start_date") val startDate: String,
    @SerialName("end_date") val endDate: String? = null,
)
