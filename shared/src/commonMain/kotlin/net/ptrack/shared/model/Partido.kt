package net.ptrack.shared.model

/** A party / parliamentary group from the reference list (`API_CONTRACT.md` §5.2). */
data class Partido(
    val id: String,
    val acronym: String,
    val name: String,
)

/**
 * The `{id, acronym}` affiliation object carried on a deputado (§5.3) — the party's full
 * name is only published on the §5.2 reference list, so it stays absent here.
 */
data class PartidoRef(
    val id: String,
    val acronym: String,
)
