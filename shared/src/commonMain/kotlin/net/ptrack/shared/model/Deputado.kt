package net.ptrack.shared.model

/**
 * A deputado mandate (`API_CONTRACT.md` §5.3 list, §5.4 detail). One instance per mandate, so
 * the same `id` can appear under several legislatures (§5 multi-legislatura note).
 *
 * @property sourceUrl AR biography page (§5.4); `null` on list payloads, which do not carry it.
 */
data class Deputado(
    val id: String,
    val name: String,
    val party: PartidoRef?,
    val constituency: String?,
    val legislaturaId: String,
    val sourceUrl: String? = null,
)
