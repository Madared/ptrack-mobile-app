package net.ptrack.shared.model

/** A legislative initiative as listed by the API (`API_CONTRACT.md` §5.6). */
data class Iniciativa(
    val id: String,
    /** Portuguese title as published; never translated (NFR-11). */
    val title: String,
    val tipo: String,
    /** Current state as published; `null`/absent when the record does not state it (§5.6). */
    val estado: String?,
    val legislaturaId: String,
    val authors: List<IniciativaAuthor>,
    val lastEventDate: String?,
    val sourceUrl: String,
)

/** `GET /api/v1/iniciativas/{id}` detail (§5.7): a listed initiative plus its events and counts. */
data class IniciativaDetail(
    val iniciativa: Iniciativa,
    val events: List<IniciativaEvent>,
    /** `null` when the iniciativa has no roll-call votes (§5.7). */
    val votesSummary: VotesSummary?,
)

/** An `authors[]` entry (§5.6). */
data class IniciativaAuthor(
    val name: String,
    val partyAcronym: String,
)

/**
 * An `events[]` entry (§5.7); values are official-record text. [descricao] is `null` when the
 * record publishes no prose for the event — live data: most procedural events — and consumers
 * then omit the line (§3.7/§8.19, never an empty row).
 */
data class IniciativaEvent(
    val date: String,
    val tipo: String,
    val descricao: String?,
)

/** A `votes_summary` (§5.7), one count per §4 vocabulary value. */
data class VotesSummary(
    val favorable: Int,
    val against: Int,
    val abstention: Int,
    val absent: Int,
    val other: Int,
) {
    /** Total count for [value]; unknown vocabulary values never occur because [VoteValue] is closed. */
    fun countOf(value: VoteValue): Int = when (value) {
        VoteValue.FAVORABLE -> favorable
        VoteValue.AGAINST -> against
        VoteValue.ABSTENTION -> abstention
        VoteValue.ABSENT -> absent
        VoteValue.OTHER -> other
    }
}
