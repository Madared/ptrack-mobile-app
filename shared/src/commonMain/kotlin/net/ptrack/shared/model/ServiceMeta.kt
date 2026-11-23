package net.ptrack.shared.model

/** Service metadata exposed by `GET /api/v1/meta` (`API_CONTRACT.md` §5.9). */
data class ServiceMeta(
    val service: String,
    val apiVersion: String,
    val attribution: Attribution,
    val datasets: List<Dataset>,
    val filters: ServiceFilters,
)

/** One ingested dataset with its ingestion timestamp (§5.9, SPEC FR-31). */
data class Dataset(
    val name: String,
    val lastUpdated: String,
    val sourceUrl: String,
)

/** Accepted filter values plus the `q`-searchable fields per list endpoint (§5.9). */
data class ServiceFilters(
    val iniciativas: IniciativaFilterValues,
    val iniciativasSearchableFields: List<String>,
    val deputadosSearchableFields: List<String>,
)

/** The published `tipo`/`estado` catalogs for `GET /api/v1/iniciativas` (§5.9). */
data class IniciativaFilterValues(
    val tipo: List<String>,
    val estado: List<String>,
)
