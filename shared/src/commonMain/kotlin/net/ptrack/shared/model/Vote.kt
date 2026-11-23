package net.ptrack.shared.model

/**
 * The contract vote vocabulary (`API_CONTRACT.md` §4, SPEC FR-6). Wire values are official
 * record data and are never translated (NFR-11).
 */
enum class VoteValue(val wireValue: String) {
    FAVORABLE("favorable"),
    AGAINST("against"),
    ABSTENTION("abstention"),
    ABSENT("absent"),
    OTHER("other"),
    ;

    companion object {
        /** Tolerant mapping (§8): any unknown, missing or null wire value becomes [OTHER]. */
        fun fromWire(wire: String?): VoteValue =
            entries.firstOrNull { it.wireValue == wire } ?: OTHER
    }
}

/**
 * A normalised vote — the only vote shape consumers may branch on. Switch on [value];
 * never on [rawVote] (§4). [rawVote] preserves the original AR string when the value did
 * not map cleanly (e.g. `«Abstencão»`), including when the producer left out `raw_vote`.
 */
data class Vote(val value: VoteValue, val rawVote: String?) {
    companion object {
        /**
         * Tolerant normalisation of a DTO's backing strings (§3): [vote] is the `vote` wire
         * value, [rawVote] the optional `raw_vote`. Anything outside the §4 vocabulary becomes
         * [VoteValue.OTHER], with the original string preserved — from `raw_vote` when the
         * producer filled it, otherwise from the unrecognised `vote` value itself.
         */
        fun of(vote: String?, rawVote: String?): Vote {
            val value = VoteValue.fromWire(vote)
            return if (value == VoteValue.OTHER) Vote(value, rawVote ?: vote) else Vote(value, null)
        }
    }
}
