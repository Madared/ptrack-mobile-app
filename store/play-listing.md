# DRAFT — Google Play store listing (PTrack)

> **STATUS: DRAFT — not submitted.** Text for a future Google Play Console listing.
> Sources: `plan.md` step 6 (Store-readiness checklist) + "Legality summary";
> `docs/SPEC.md` FR-24, NFR-1, NFR-5, NFR-6; `docs/REPO_READINESS.md` §3 item 7.
> No Play Console action has been taken.

## App identity

- **App title** (≤ 30 characters): `PTrack` (working title; short and distinctive —
  long-form alternative to test: `PTrack – Parlamento Português`)
- **Full title for listing header (en):** PTrack — Votes and initiatives of the
  Portuguese Parliament
- **Developer name:** (TBD — must not imply government affiliation)

## Short description (≤ 80 characters)

- **pt-PT:** `Votos e iniciativas dos deputados na AR, com fonte oficial.`
- **en:** `MP votes and initiatives from the Portuguese Parliament, official source.`

## Full description

### pt-PT

PTrack apresenta os votos nominais dos deputados e as iniciativas legislativas da
Assembleia da República de forma simples e transparente.

- Consulte como cada deputado votou em cada iniciativa
- Veja iniciativas, datas e votações associadas
- Dados exclusivamente de registos oficiais
- Sem contas, sem rastreadores e sem analítica

**Fonte dos dados:** todos os dados provêm dos conjuntos de dados abertos da
**Assembleia da República**, disponibilizados em
<https://www.parlamento.pt/Cidadania/Paginas/DadosAbertos.aspx>. Obrigatório apenas
mencionar a fonte — Assembleia da República.

**Aviso de não filiação:** PTrack não é uma entidade governamental ou política e não
representa qualquer governo ou partido. É um projeto independente de reutilização de
dados abertos.

### en

PTrack shows nominal votes of Members of Parliament and legislative initiatives from
the Portuguese Parliament (Assembleia da República), simply and transparently.

- See how each MP voted on each initiative
- Browse initiatives, dates and related votes
- Official records only
- No accounts, no trackers, no analytics

**Data source:** all data comes from the **Assembleia da República** open-data
datasets, published at
<https://www.parlamento.pt/Cidadania/Paginas/DadosAbertos.aspx>. Attribution is the
only requirement — mention the source: Assembleia da República.

**Non-affiliation disclaimer:** PTrack is not a government or political entity and
does not represent any government or political party. It is an independent
open-data reuse project.

## Category

- **Primary category:** News & Magazines (government/parliamentary information;
  to be re-checked against the current Play Console category list at submission time)
- **Tags (as applicable):** news, politics, government information
- **Content rating:** complete the Play Console questionnaire at submission time;
  expected: Everyone
- **Target audience:** general (18+ not required)
- **Is this a government app?** → see declaration below (required before release)

## Google Play — Government apps items (plan.md step 6; SPEC FR-24, NFR-6)

### (a) Government apps declaration (Play Console → App content)

Text to declare in the Play Console **App content → Government apps** page:

> This app communicates government information: it displays public records of the
> Portuguese Parliament (Assembleia da República), specifically votes and legislative
> initiatives of Members of Parliament, sourced from the official open-data portal.
> The app does not provide or request access to any government services, accounts, or
> systems, and is not operated by or on behalf of any government or political entity.

### (b) Easy-to-see source information in the listing

The full description above visibly attributes the source, as required for reuse of AR
open data ("devendo apenas ser mencionada a fonte"):

> **Fonte dos dados / Data source:** Assembleia da República —
> <https://www.parlamento.pt/Cidadania/Paginas/DadosAbertos.aspx>

This attribution must also be mirrored in-app (About / footer, SPEC NFR-1) together
with the last-updated date (NFR-2).

### (c) Clear non-affiliation disclaimer

Displayed in the listing (full description) and in-app (About, FR-20/FR-24).
Single source: `design.md` §7.6 `sobre.naoafiliacao.corpo` is authoritative —
quoted here byte-for-byte, never paraphrased (FR-24, NFR-6; design.md §9).
<!-- Edit design.md §7.6 first, then re-sync this block. -->

**pt-PT:**

> O PTrack é uma aplicação independente, de código aberto, sem qualquer ligação à Assembleia da República, a qualquer órgão de soberania, a qualquer partido político ou a qualquer grupo parlamentar. Não representa nem fala em nome de nenhuma destas entidades. Os dados são cópias de registos públicos e podem conter erros da fonte.

**en:**

> PTrack is an independent, open-source application with no connection to the Assembly of the Republic, to any sovereign body, to any political party or parliamentary group. It does not represent or speak for any of them. The data are copies of public records and may contain source errors.

## Privacy

- Privacy notice draft: [`privacy-notice.md`](./privacy-notice.md) (FR-26) — to be
  linked from the Play listing ("Data safety" form and/or website field) and from the
  in-app About section.
- Data safety form expectations (NFR-5): no accounts, no analytics, no third-party
  trackers; the app collects no personal data beyond what is technically incidental.

## Submission checklist (deferred)

- [ ] Google Play **Government apps declaration** filed (item a)
- [ ] Source attribution visible in listing + in-app (item b)
- [ ] Non-affiliation disclaimer visible in listing + in-app (item c)
- [ ] Category confirmed against current Play Console list
- [ ] Data safety form filled per privacy notice (no data collected)
- [ ] Apple App Review guidelines re-checked before any App Store submission
  (no app-specific political-content rule found at scaffold time — plan.md step 6)
