package net.ptrack.shared.api

/**
 * Mock fixtures built directly from the `API_CONTRACT.md` example payloads (§2–§5, plus the
 * §3 error bodies) — the demo route selected by [ptrackMockApi] and the test oracle for
 * jvmTest. Every 2xx envelope carries attribution (§7); list envelopes echo pagination (§2);
 * §8 tolerance is exercised by `unknown_field` entries and an out-of-vocabulary `vote` row.
 * Values are official-record data rendered verbatim by consumers (NFR-11).
 */
internal object MockFixtures {

    private const val ATTRIBUTION =
        """"attribution": {
                "source_name": "Assembleia da República",
                "source_url": "https://www.parlamento.pt/Cidadania/Paginas/DadosAbertos.aspx",
                "data_as_of": "2026-11-20T03:12:44Z"
            }"""

    /** §2 success envelope around a pre-built `data` JSON value (object or array). */
    fun envelope(data: String, pagination: String? = null): String =
        if (pagination == null) """{"data": $data, "meta": {$ATTRIBUTION}}"""
        else """{"data": $data, "meta": {$ATTRIBUTION, "pagination": $pagination}}"""

    /** §2 pagination block, echoed from the requested page/page_size. */
    fun pagination(page: Int, pageSize: Int, totalItems: Int, totalPages: Int): String =
        """{"page": $page, "page_size": $pageSize, "total_items": $totalItems, "total_pages": $totalPages}"""

    /** §5.1 — current legislature ongoing (`end_date: null`) plus one historical mandate set. */
    const val LEGISLATURAS = """[
        {"id": "17", "number": 17, "start_date": "2025-06-05", "end_date": null},
        {"id": "16", "number": 16, "start_date": "2022-01-10", "end_date": "2025-06-04",
         "unknown_field": "tolerated per contract §8"}
    ]"""

    /** §5.2 reference list example. */
    const val PARTIDOS = """[
        {"id": "ps", "acronym": "PS", "name": "Partido Socialista"},
        {"id": "psd", "acronym": "PSD", "name": "Partido Social Democrata"}
    ]"""

    /**
     * §5.3 list — multi-legislatura semantics (Rev 2): the SAME person (`id` "1024") appears
     * once per mandate with the same id and different `legislatura_id`; names are not unique.
     */
    const val DEPUTADOS = """[
        {"id": "1024", "name": "Maria Silva", "party": {"id": "psd", "acronym": "PSD"},
         "constituency": "Lisboa", "legislatura_id": "17"},
        {"id": "1024", "name": "Maria Silva", "party": {"id": "ps", "acronym": "PS"},
         "constituency": "Lisboa", "legislatura_id": "16"},
        {"id": "2048", "name": "José Costa", "party": {"id": "ps", "acronym": "PS"},
         "constituency": "Porto", "legislatura_id": "17", "unknown_field": true}
    ]"""

    /** Total items behind [DEPUTADOS] — the §2 example pagination numbers (230/10 at 25). */
    const val DEPUTADOS_TOTAL_ITEMS: Int = 230

    /** §5.4 detail example, carrying `source_url`. */
    const val DEPUTADO_DETAIL = """{
        "id": "1024", "name": "Maria Silva", "party": {"id": "psd", "acronym": "PSD"},
        "constituency": "Lisboa", "legislatura_id": "17",
        "source_url": "https://www.parlamento.pt/DeputadoGP/Paginas/Biografia.aspx?BID=1024"
    }"""

    /**
     * §5.5 vote history — ALL five §4 values, a `vote: "other"` row with `raw_vote`
     * ("«Abstencão»") and one row with a hypothetical future value (§8) plus an unknown field.
     */
    const val VOTOS_DEPUTADO = """[
        {"iniciativa_id": "3139", "iniciativa_title": "Projeto de Lei n.º 12/XVII",
         "vote": "favorable", "raw_vote": null, "vote_date": "2026-03-10"},
        {"iniciativa_id": "3138", "iniciativa_title": "Projeto de Resolução n.º 8/XVII",
         "vote": "against", "raw_vote": null, "vote_date": "2026-02-27"},
        {"iniciativa_id": "3137", "iniciativa_title": "Projeto de Lei n.º 11/XVII",
         "vote": "abstention", "raw_vote": null, "vote_date": "2026-02-13"},
        {"iniciativa_id": "3136", "iniciativa_title": "Veto Presidencial",
         "vote": "absent", "raw_vote": null, "vote_date": "2026-01-30"},
        {"iniciativa_id": "3135", "iniciativa_title": "Proposta de Lei n.º 2/XVII",
         "vote": "other", "raw_vote": "«Abstencão»", "vote_date": "2026-01-16"},
        {"iniciativa_id": "3134", "iniciativa_title": "Projeto de Lei n.º 9/XVII",
         "vote": "unanimous-subcommittee", "raw_vote": null, "vote_date": "2025-12-12",
         "unknown_field": "tolerated per contract §8"}
    ]"""

    /** Total items behind [VOTOS_DEPUTADO] (fixture value, echoed in pagination). */
    const val VOTOS_DEPUTADO_TOTAL_ITEMS: Int = 31

    /** §5.6 list example row. */
    const val INICIATIVAS = """[{
        "id": "3139", "title": "Projeto de Lei n.º 12/XVII Aprova…", "tipo": "Projeto de Lei",
        "estado": "Em votação", "legislatura_id": "17",
        "authors": [{"name": "Maria Silva", "party_acronym": "PSD"}],
        "last_event_date": "2026-03-10", "source_url": "https://www.parlamento.pt/"
    }]"""

    /** Total items behind [INICIATIVAS] (fixture value). */
    const val INICIATIVAS_TOTAL_ITEMS: Int = 57

    /** §5.7 detail example: list fields plus `events` and `votes_summary`. */
    const val INICIATIVA_DETAIL = """{
        "id": "3139", "title": "Projeto de Lei n.º 12/XVII Aprova…", "tipo": "Projeto de Lei",
        "estado": "Em votação", "legislatura_id": "17",
        "authors": [{"name": "Maria Silva", "party_acronym": "PSD"}],
        "last_event_date": "2026-03-10", "source_url": "https://www.parlamento.pt/",
        "events": [{"date": "2026-03-10", "tipo": "Votação plenária",
                    "descricao": "Aprovado por unanimidade."}],
        "votes_summary": {"favorable": 12, "against": 0, "abstention": 0, "absent": 3, "other": 0}
    }"""

    /** §5.8 roll-call rows; `party_acronym` may be null when the record does not state it. */
    const val VOTOS_INICIATIVA = """[
        {"deputado_id": "1024", "deputado_name": "Maria Silva", "party_acronym": "PSD",
         "vote": "favorable", "raw_vote": null, "vote_date": "2026-03-10"},
        {"deputado_id": "2048", "deputado_name": "José Costa", "party_acronym": null,
         "vote": "other", "raw_vote": "Não expresso", "vote_date": "2026-03-10"}
    ]"""

    /** Total items behind [VOTOS_INICIATIVA] — matches the §5.7 summary (12 + 3). */
    const val VOTOS_INICIATIVA_TOTAL_ITEMS: Int = 15

    /** §5.9 service metadata example (catalogs consumers SHOULD read, §8.5). */
    const val META = """{
        "service": "ptrack-api", "api_version": "v1",
        "attribution": {
            "source_name": "Assembleia da República",
            "source_url": "https://www.parlamento.pt/Cidadania/Paginas/DadosAbertos.aspx",
            "data_as_of": "2026-11-20T03:12:44Z"
        },
        "datasets": [{"name": "iniciativas", "last_updated": "2026-11-20T03:12:44Z",
                      "source_url": "https://www.parlamento.pt/Cidadania/Paginas/DadosAbertos.aspx"}],
        "filters": {
            "iniciativas": {"tipo": ["Projeto de Lei", "Proposta de Lei"],
                            "estado": ["Em votação", "Aprovado"]},
            "iniciativas_searchable_fields": ["title", "number"],
            "deputados_searchable_fields": ["name"]
        }
    }"""

    /** §3 verbatim 400 body (details present). */
    const val INVALID_PARAMETER_BODY = """{"error": {
        "code": "invalid_parameter",
        "message": "Parâmetro inválido.",
        "details": [{"field": "page_size", "message": "must be <= 100"}]
    }}"""

    /** §3 404 body (no details). */
    const val NOT_FOUND_BODY = """{"error": {
        "code": "not_found", "message": "Recurso não encontrado."
    }}"""

    /** §3 500 body. */
    const val INTERNAL_ERROR_BODY = """{"error": {
        "code": "internal_error", "message": "Falha inesperada do serviço."
    }}"""

    /** §3 503 body (same semantics as `/readyz`). */
    const val SERVICE_UNAVAILABLE_BODY = """{"error": {
        "code": "service_unavailable", "message": "Dados indisponíveis de momento."
    }}"""

    /** A contract-violating HTML error page — must map to `internal_error`, never crash. */
    const val HTML_ERROR_PAGE = "<html><body><h1>502 Bad Gateway</h1></body></html>"
}
