package net.ptrack.shared.model

/** A legislature known to the API (`API_CONTRACT.md` §5.1); all ingested legislatures (§5 note). */
data class Legislatura(
    val id: String,
    val number: Int,
    /** ISO 8601 date, rendered verbatim (NFR-11). */
    val startDate: String,
    /** `null` while the legislature is ongoing (§5.1). */
    val endDate: String?,
)
