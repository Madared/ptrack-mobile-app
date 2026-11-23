package net.ptrack.shared.model

/*
 * Contract DTO → domain mapping (STYLE.md §3): every mapper below is pure and total —
 * optional contract fields become `null`/empty, and `vote` strings are normalised through
 * Vote.of so no unknown value can reach consumers (§4, §8). Dates stay ISO strings: they are
 * rendered verbatim from data (NFR-11), so no date type or platform library is needed.
 * Detail and list payloads map onto the same domain type, which is why both are separate
 * DTOs: each mirrors the exact field-for-field shape the contract publishes for its endpoint.
 */

/** §5.1 legislatura reference entry. */
fun LegislaturaDto.toDomain(): Legislatura = Legislatura(id, number, startDate, endDate)

/** §5.2 reference entry. */
fun PartidoDto.toDomain(): Partido = Partido(id, acronym, name)

/** §5.3 `party` affiliation object. */
fun PartidoRefDto.toDomain(): PartidoRef = PartidoRef(id, acronym)

/** §5.3 list item (no `source_url` on list payloads). */
fun DeputadoDto.toDomain(): Deputado =
    Deputado(id, name, party?.toDomain(), constituency, legislaturaId)

/** §5.4 detail item, carrying the AR source link. */
fun DeputadoDetailDto.toDomain(): Deputado =
    Deputado(id, name, party?.toDomain(), constituency, legislaturaId, sourceUrl)

/** §5.5 vote history row. */
fun VotoDeputadoDto.toDomain(): VotoDeputado =
    VotoDeputado(iniciativaId, iniciativaTitle, Vote.of(vote, rawVote), voteDate)

/** §5.8 roll-call row. */
fun VotoIniciativaDto.toDomain(): VotoIniciativa =
    VotoIniciativa(deputadoId, deputadoName, partyAcronym, Vote.of(vote, rawVote), voteDate)

/** §5.6 list item. */
fun IniciativaDto.toDomain(): Iniciativa =
    Iniciativa(id, title, tipo, estado, legislaturaId, authors.map { it.toDomain() }, lastEventDate, sourceUrl)

/** §5.7 detail, split into the listed fields plus events and vote counts. */
fun IniciativaDetailDto.toDomain(): IniciativaDetail =
    IniciativaDetail(toIniciativa(), events.map { it.toDomain() }, votesSummary?.toDomain())

/** The §5.6 fields of a §5.7 detail payload. */
fun IniciativaDetailDto.toIniciativa(): Iniciativa =
    Iniciativa(id, title, tipo, estado, legislaturaId, authors.map { it.toDomain() }, lastEventDate, sourceUrl)

/** §5.6 `authors[]` entry. */
fun IniciativaAuthorDto.toDomain(): IniciativaAuthor = IniciativaAuthor(name, partyAcronym)

/** §5.7 `events[]` entry. */
fun IniciativaEventDto.toDomain(): IniciativaEvent = IniciativaEvent(date, tipo, descricao)

/** §5.7 `votes_summary` counts. */
fun VotesSummaryDto.toDomain(): VotesSummary = VotesSummary(favorable, against, abstention, absent, other)

/** §5.9 service metadata. */
fun ServiceMetaDto.toDomain(): ServiceMeta =
    ServiceMeta(service, apiVersion, attribution, datasets.map { it.toDomain() }, filters.toDomain())

/** §5.9 `datasets[]` entry. */
fun DatasetDto.toDomain(): Dataset = Dataset(name, lastUpdated, sourceUrl)

/** §5.9 `filters` catalog. */
fun FiltersDto.toDomain(): ServiceFilters =
    ServiceFilters(iniciativas.toDomain(), iniciativasSearchableFields, deputadosSearchableFields)

/** §5.9 `filters.iniciativas` catalog. */
fun IniciativaFiltersDto.toDomain(): IniciativaFilterValues = IniciativaFilterValues(tipo, estado)
