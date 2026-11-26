package net.ptrack.shared.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** `GET /api/v1/iniciativas` list item (`API_CONTRACT.md` §5.6). */
@Serializable
data class IniciativaDto(
    @SerialName("id") val id: String,
    @SerialName("title") val title: String,
    @SerialName("tipo") val tipo: String,
    @SerialName("estado") val estado: String? = null,
    @SerialName("legislatura_id") val legislaturaId: String,
    @SerialName("authors") val authors: List<IniciativaAuthorDto> = emptyList(),
    @SerialName("last_event_date") val lastEventDate: String? = null,
    @SerialName("source_url") val sourceUrl: String,
)

/**
 * `GET /api/v1/iniciativas/{id}` detail (§5.7): the §5.6 fields plus `events` and the
 * optional `votes_summary` (present only when the iniciativa has roll-call votes).
 */
@Serializable
data class IniciativaDetailDto(
    @SerialName("id") val id: String,
    @SerialName("title") val title: String,
    @SerialName("tipo") val tipo: String,
    @SerialName("estado") val estado: String? = null,
    @SerialName("legislatura_id") val legislaturaId: String,
    @SerialName("authors") val authors: List<IniciativaAuthorDto> = emptyList(),
    @SerialName("last_event_date") val lastEventDate: String? = null,
    @SerialName("source_url") val sourceUrl: String,
    @SerialName("events") val events: List<IniciativaEventDto> = emptyList(),
    @SerialName("votes_summary") val votesSummary: VotesSummaryDto? = null,
)

/** `authors[]` entry (§5.6): official name plus the party acronym as published. */
@Serializable
data class IniciativaAuthorDto(
    @SerialName("name") val name: String,
    @SerialName("party_acronym") val partyAcronym: String,
)

/**
 * An `events[]` entry (§5.7). §5.7 declares `descricao` non-null; the live producer publishes
 * `null` for most procedural events ("Entrada", "Anúncio", …), so it decodes tolerantly to
 * `null` (§8: a value that arrives absent is never a crash) and consumers omit the line.
 * Escalated to team-lead as a producer deviation from §5.7.
 */
@Serializable
data class IniciativaEventDto(
    @SerialName("date") val date: String,
    @SerialName("tipo") val tipo: String,
    @SerialName("descricao") val descricao: String? = null,
)

/** `votes_summary` (§5.7): roll-call counts keyed by the §4 vote vocabulary. */
@Serializable
data class VotesSummaryDto(
    @SerialName("favorable") val favorable: Int = 0,
    @SerialName("against") val against: Int = 0,
    @SerialName("abstention") val abstention: Int = 0,
    @SerialName("absent") val absent: Int = 0,
    @SerialName("other") val other: Int = 0,
)
