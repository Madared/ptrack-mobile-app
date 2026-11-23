package net.ptrack.shared.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * `GET /api/v1/meta` payload (`API_CONTRACT.md` §5.9). Named `ServiceMetaDto` because the
 * Dto-free name `Meta` is pinned by STYLE.md §3 for the §2 envelope `meta` block.
 */
@Serializable
data class ServiceMetaDto(
    @SerialName("service") val service: String,
    @SerialName("api_version") val apiVersion: String,
    @SerialName("attribution") val attribution: Attribution,
    @SerialName("datasets") val datasets: List<DatasetDto> = emptyList(),
    @SerialName("filters") val filters: FiltersDto = FiltersDto(),
)

/** A `datasets[]` entry (§5.9): per-dataset ingestion freshness — never hard-coded (NFR-2). */
@Serializable
data class DatasetDto(
    @SerialName("name") val name: String,
    @SerialName("last_updated") val lastUpdated: String,
    @SerialName("source_url") val sourceUrl: String,
)

/**
 * The `filters` catalog (§5.9): accepted `tipo`/`estado` values across all ingested
 * legislatures (grows during backfill) plus the `q`-searchable fields per list endpoint.
 * Consumers SHOULD build filter and search UIs from this instead of hard-coding.
 */
@Serializable
data class FiltersDto(
    @SerialName("iniciativas") val iniciativas: IniciativaFiltersDto = IniciativaFiltersDto(),
    @SerialName("iniciativas_searchable_fields")
    val iniciativasSearchableFields: List<String> = emptyList(),
    @SerialName("deputados_searchable_fields")
    val deputadosSearchableFields: List<String> = emptyList(),
)

/** The `filters.iniciativas` value catalog (§5.9). */
@Serializable
data class IniciativaFiltersDto(
    @SerialName("tipo") val tipo: List<String> = emptyList(),
    @SerialName("estado") val estado: List<String> = emptyList(),
)
