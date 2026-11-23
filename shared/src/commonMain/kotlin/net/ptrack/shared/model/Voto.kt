package net.ptrack.shared.model

/**
 * Common shape of a published vote record (`API_CONTRACT.md` §5.5/§5.8 — STYLE.md §3's
 * `VoteRecord` domain concept): who/what was voted on is endpoint-specific, the normalised
 * [Vote] and the vote date are not.
 */
sealed interface VoteRecord {
    /** Always one of the five §4 values; consumers switch on this, never on `rawVote` (FR-6). */
    val vote: Vote

    /** ISO 8601 date of the vote event, rendered verbatim (NFR-11). */
    val voteDate: String
}

/**
 * A vote cast by one deputado on one iniciativa (§5.5). The two vote-record shapes stay
 * separate because §5.5 identifies the iniciativa while §5.8 identifies the deputado.
 */
data class VotoDeputado(
    val iniciativaId: String,
    val iniciativaTitle: String,
    override val vote: Vote,
    override val voteDate: String,
) : VoteRecord

/** A roll-call vote of one deputado on one iniciativa (§5.8). */
data class VotoIniciativa(
    val deputadoId: String,
    val deputadoName: String,
    /** Affiliation at vote time as recorded in the official record; `null` when unstated. */
    val partyAcronym: String?,
    override val vote: Vote,
    override val voteDate: String,
) : VoteRecord
