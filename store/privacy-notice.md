# DRAFT — GDPR privacy notice (PTrack)

> **STATUS: DRAFT — not published.** Bilingual (pt-PT first, then English).
> Sources: `plan.md` step 5 + "Legality summary" (GDPR posture);
> `docs/SPEC.md` FR-26, NFR-3, NFR-4, NFR-5.
> To be linked from all three apps (web footer, mobile About / store listing)
> per FR-26 before any public release.

---

## Aviso de privacidade (pt-PT)

**Estado:** RASCUNHO. Este documento não está publicado nem em vigor.

### Quem é responsável

PTrack é um projeto independente de reutilização de dados abertos.

<!-- Aviso de não afiliação: design.md §7.6 `sobre.naoafiliacao.corpo` é a única
fonte — copiado literalmente, nunca parafraseado (FR-24, NFR-6). -->
O PTrack é uma aplicação independente, de código aberto, sem qualquer ligação à Assembleia da República, a qualquer órgão de soberania, a qualquer partido político ou a qualquer grupo parlamentar. Não representa nem fala em nome de nenhuma destas entidades. Os dados são cópias de registos públicos e podem conter erros da fonte.

O responsável pelo tratamento dos dados pessoais no backend é a equipa de backend
do projeto PTrack.

### Que dados tratamos

PTrack publica **exclusivamente campos de registos oficiais** da Assembleia da
República: **nome, partido, voto, data, iniciativa e ligação à fonte**. Nada mais.

- Não recolhemos dados para além destes campos oficiais (regra de minimização,
  SPEC NFR-3).
- Não enriquecemos os dados com informações de fontes não oficiais.
- **Não há contas, não há inícios de sessão, não há analítica e não há rastreadores
  de terceiros** (SPEC NFR-5). A aplicação não recolhe dados pessoais para além do
  que é tecnicamente incidental (ex. registos técnicos mínimos necessários ao
  funcionamento do serviço, sem identificação do utilizador).

### Base jurídica do tratamento

- **RGPD art. 6.º, n.º 1, al. e)** — tratamento necessário para o cumprimento de
  uma missão de interesse público (dados parlamentares públicos).
- **RGPD art. 9.º, n.º 2, al. g)** — exceção por interesse público substancial,
  com base no direito português: os votos nominais e a filiação partidária podem
  revelar opiniões políticas (categoria especial), e a sua divulgação assenta no
  interesse público substancial da transparência parlamentar.
- **Reforço — Lei 58/2019 (derrogação do RGPD, art. 85.º)** — a proteção de dados
  não prejudica o exercício da liberdade de expressão, informação e imprensa,
  incluindo a atividade de investigação jornalística: *"A proteção de dados
  pessoais, nos termos do RGPD e da presente lei, não prejudica o exercício da
  liberdade de expressão, informação e imprensa, incluindo o exercício da
  atividade de investigação jornalística."*

### Registos de tratamento

É mantido um **registo das atividades de tratamento ao aberto do art. 30.º do
RGPD**, pela equipa de backend do projeto.

### Os seus direitos

Nos termos do RGPD, pode exercer os direitos de acesso, retificação, apagamento,
oposição e limitação, através dos contactos do responsável. Dados de registos
oficiais publicados ao aberto da legislação parlamentar podem estar isentos de
alguns destes direitos de acordo com o direito português aplicável.

---

## Privacy notice (en)

**Status:** DRAFT. This document is not published or in effect.

### Who is responsible

PTrack is an independent open-data reuse project.

<!-- Non-affiliation disclaimer: design.md §7.6 `sobre.naoafiliacao.corpo` is the
single source — quoted verbatim, never paraphrased (FR-24, NFR-6). -->
PTrack is an independent, open-source application with no connection to the Assembly of the Republic, to any sovereign body, to any political party or parliamentary group. It does not represent or speak for any of them. The data are copies of public records and may contain source errors.

The controller for personal data processed by the backend is the PTrack backend team.

### What data we process

PTrack publishes **official-records-only fields** from the Assembleia da
República: **name, party, vote, date, initiative, and source link** — nothing else.

- We collect no data beyond these official fields (data minimisation, SPEC NFR-3).
- We never enrich the data with non-official sources.
- **No accounts, no logins, no analytics, no third-party trackers** (SPEC NFR-5).
  The apps collect no personal data beyond what is technically incidental
  (minimal service logs, not user-identifying).

### Lawful basis

- **GDPR art. 6(1)(e)** — processing necessary for the performance of a task in
  the public interest (public parliamentary data).
- **GDPR art. 9(2)(g)** — substantial public interest, with basis in Portuguese
  law: nominal roll-call votes and party affiliation can reveal political
  opinions (a special category), and their publication rests on the substantial
  public interest of parliamentary transparency.
- **Reinforced by Lei 58/2019 (GDPR art. 85 derogation)** — data protection does
  not prejudice the exercise of freedom of expression, information and the press,
  including journalistic research activity.

### Processing record

An **art. 30 GDPR processing record** is maintained by the PTrack backend team.

### Your rights

Under the GDPR you may exercise rights of access, rectification, erasure,
objection and restriction via the controller's contact details. Official-record
data published under parliamentary legislation may be exempt from some of these
rights under applicable Portuguese law.

---

**Draft notes (to resolve before publication):** controller contact details; the
exact article of Portuguese law grounding art. 9(2)(g); retention/incident-log
position to be confirmed with the backend team holding the art. 30 record.
