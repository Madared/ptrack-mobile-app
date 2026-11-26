# ptrack-mobile — STYLE.md

Machine-parsable headings — read these first:

Style: Idiomatic Kotlin
Architecture: Hybrid Feature-First

Status: binding. This is the single normative style file for this repo. Deviations are
defects returned to the author. Only tech-lead may change this file, and only by
rewriting it — never by silent drift in code.

Governing docs: `../docs/SPEC.md` (AD-9, AD-10, FR-21–FR-25, FR-33, FR-35, NFR-11),
`../docs/API_CONTRACT.md` (snake_case fields, tolerant decoding §8, error model §FR-3),
`../docs/REPO_READINESS.md` §3.

Amendment 2026-11-26 (§0): the product owner's English-only-identifiers directive is
binding for this repo and supersedes every earlier Portuguese-naming example in this
file. This resolves the contradiction with the backend style file, which already
mandates English identifiers.

---

## 0. Language of code — English-only identifiers (binding, owner directive 2026-11-26)

**Every identifier in this repo is English**, including the domain nouns. This covers
class, interface, object, function, property, variable, parameter, type-alias, enum-entry,
package/namespace, module, resource and file names:

| Domain (data from the AR) | Identifier (English) |
| --- | --- |
| Deputado / Deputados | `Deputy` / `Deputies` |
| Iniciativa | `Initiative` |
| Legislatura | `Legislature` |
| Partido | `Party` |
| Voto / Votação | `Vote` / `VoteRecord` |
| Sobre | `About` |

Portuguese is permitted in exactly two places, and nowhere else:

1. **i18n registry string VALUES** — the human-readable text inside
   `shared/src/commonMain/resources/ptrack/i18n/pt-PT.json` (§5). The **keys** themselves
   are English-addressed, `snake_case`, namespaced (§5).
2. **Official-record data VALUES** coming from the Assembly of the Republic — names,
   titles, party labels as published, status strings, vote strings. These are runtime
   data rendered verbatim (NFR-11, NFR-3); they are never identifiers, type names, file
   names, and never translated.

Explicitly **not** covered by this rule (they are data-facing, not identifiers, and stay
exactly as published by the frozen contract):

- `@SerialName("...")` values and JSON field names — snake_case as in `API_CONTRACT.md`
  (AD-8), e.g. `@SerialName("name_legislative_initiative")`.
- HTTP endpoint paths and query-parameter names — e.g. `GET /api/v1/deputados`,
  mirroring the contract verbatim.
- Locale codes (`"pt-PT"`, `"en"`) and the i18n resource file names derived from them.
- String literals that are the *values* in (1)/(2).

Also forbidden: Portuguese comments, KDoc prose, commit messages, log text, test names,
and half-translated hybrids (`DeputyDto` next to `deputadoList`, `selectedParty` written
as `selectedPartido`). Each of these is a merge-blocking defect returned to the author.

Transitional note: identifiers predating this amendment are legacy. They are renamed by
dedicated spec'd items dispatched through team-lead (`rename: <area> to English
identifiers`); until such an item ships, the legacy name is tolerated in that file only,
and **no new file, type, member, or package may introduce a Portuguese identifier.**

## 1. Coding style — Idiomatic Kotlin (why not OOP/Functional-as-style)

**Idiomatic Kotlin**: standard Kotlin data classes, sealed interfaces, extension
functions, `suspend` functions, coroutines + Flow, scope functions, collection
operators. No Java-style interface/class ceremony, no FP-libraries (arrow-typeclass,
Kleisli gymnastics), no DI framework until a real need appears (plain constructors + a
hand-written composition root in the app module).

Rules:
- Kotlin 2.0.21; `kotlinx-serialization-json` for all JSON; `kotlinx-coroutines` for
  async. No other serialization/HTTP/i18n frameworks without a spec-approved item.
- HTTP: `io.ktor:ktor-client-*` only, with the engine set per source set
  (Android/iOS/native engine; JVM engine for tests). Never `java.net` in `commonMain`.
- Immutability by default: `val`, `data class`, `@Immutable`-friendly composition.
  No nullable-by-default DTO fields unless the contract marks the field optional.
- Functions < 30 lines, files < 200 lines, no dead code, no premature abstraction
  (don't write it → reuse → stdlib → minimal → smallest diff).
- `expect`/`actual` is the escape hatch of last resort; keep `commonMain` free of
  JVM-only APIs so later iOS consumption (AD-9) needs no architecture change.
- Naming: `PascalCase` types, `camelCase` members, `SCREAMING_SNAKE` constants —
  **always English words (§0)**. Boolean properties read as predicates (`isLoading`,
  `hasMore`). File name matches its primary public type (`Deputy.kt`, not `Deputado.kt`).
- Coroutines: repositories/clients expose `suspend` funs or cold `Flow`; no
  `GlobalScope`, no `runBlocking` outside tests; `Dispatchers` injected via a
  `CoroutineDispatcher` parameter or small `AppDispatchers` holder, never hardcoded
  in shared logic.

## 2. Architecture — Hybrid Feature-First

Two layers of one hybrid decision (vertical slices on top, a thin shared foundation
underneath, with strict one-directional deps):

- `:shared` (KMP library) = **shared foundation**, three pinned packages. Everything
  cross-platform and testable on JVM lives here (FR-22).
- `:app` (new Android module, FR-21) = **feature-first vertical slices**. Each screen
  family owns its own package end-to-end; features never import each other's internals.

Exact layout (binding; package and file names are English per §0):

```
shared/src/commonMain/kotlin/net/ptrack/shared/
  model/     # contract DTOs + domain models + envelope/boundary types + mappers
             # (no logic beyond mapping)
    DeputyDto.kt / Deputy.kt / Mappers.kt / Envelope.kt   (also Initiative, Vote,
                                                 Legislature, Party, ServiceMeta types)
  api/       # PtrackApi (facade), HttpClient wiring, envelope/error decoding
    PtrackApi.kt  ApiError.kt  HttpPtrackApi.kt  QueryParams.kt
  i18n/      # language registry (§5)
    Strings.kt  LocaleRegistry.kt  resources ptrack/i18n/{pt-PT,en}.json
shared/src/jvmTest/kotlin/net/ptrack/shared/...    # mirrors the package it tests

app/src/main/java/net/ptrack/app/
  PTRackApp.kt        # Application + composition root (hand-written DI)
  MainActivity.kt
  navigation/         # NavHost, routes
  core/ui/            # shared Compose atoms: LoadingState, ErrorView(+retry),
                      # EmptyView, AttributionFooter (FR-23), Disclaimer (FR-24)
  deputies/           # feature slice: ui/ Screen+Components, DeputiesViewModel
  initiatives/        # feature slice
  votes/              # feature slice (roll-call per initiative, history per deputy)
  search/             # FR-33 — reuses list screens' composables via shared core/ui
  about/              # about/attribution/disclaimer screen
    <feature>/ui/ + <feature>/<X>ViewModel.kt     # no data/ or domain/ in app
```

Feature packages are the English plural nouns (`deputies/`, `initiatives/`, `votes/`,
`about/`); the `deputados/`-style names are retired by §0. Navigation route strings are
URLs rather than identifiers, but stay English (`"deputies/{id}"`) for parity with the
rest of the code.

Dependency direction (only these arrows are legal):
`app:<feature>` → `app:core/ui`, `app:navigation`, `shared:api`, `shared:model`,
`shared:i18n` → nothing else. `shared:api` → `shared:model`. `shared:model` and
`shared:i18n` → external libs only. A feature importing another feature's internals,
or `shared` importing `net.ptrack.app.*`, is a merge-blocking defect.

Envelope placement (amendment 2026-11-23, ruling on T1): `Envelope<T>`, `Meta`,
`Attribution`, `Pagination` (contract §2) and the `ServiceMeta` types (§5.9) are
**boundary types and live in `shared/model/Envelope.kt` (and `model/ServiceMeta*.kt`)**,
not in `api/`. Rationale: `api` decodes *into* them and UI/`ApiResult` consume them, so
the only legal arrow direction is `api → model`; §5.9's `ServiceMeta` embeds
`Attribution`, so placing the envelope in `api/` would force the forbidden
`model → api` arrow or duplication. The `api/` package keeps only the facade, HTTP
wiring, decoding logic, `ApiError`/`ApiResult`, and query-param building.

Data rule: UI state comes **only** from `:shared` types. No second DTO layer in the
app module; no Retrofit/Ktor in `:app`.

ViewModel convention: one `ViewModel` per screen, `StateFlow<UiState>` where `UiState`
is a sealed interface of `Loading | Success(data, pagination) | Empty | Error(message,
retryable)`; the Error branch always carries `error.message` from the contract plus a
retry affordance (FR-25). Official-record values are rendered verbatim (NFR-11).

## 3. DTO vs domain naming (contract boundary)

- Contract types: `<Name>Dto` with an English `<Name>` (§0) — `DeputyDto`,
  `InitiativeDto`, `VoteRecordDto` — `@Serializable`, every field annotated
  `@SerialName("snake_case")` matching `API_CONTRACT.md` exactly (AD-8). Envelope/
  pagination/error types: `Envelope<T>`, `Meta`, `Pagination`, `ApiErrorPayload` — also
  `Dto`-free names pinned above, and, per §2's amendment, declared in `model/` (`api/`
  decodes into them).
- Domain types: plain English `Deputy`, `Initiative`, `Legislature`, `Party`,
  `VoteRecord`, `VoteValue` (`favorable|against|abstention|absent|other` + `rawVote`,
  FR-6). Kotlin-idiomatic camelCase, non-null where the contract guarantees a value.
- Mapping lives in `model/Mappers.kt` as `fun DeputyDto.toDomain(): Deputy`
  (extension, pure, total). DTOs never leave `:shared`'s model/api packages; UI and
  ViewModel code touching a `*Dto` is a defect.
- Tolerant decoding (contract §8): decode into `JsonElement`-backed or
  defaulted-nullable backing fields inside `Dto`s, normalize in `toDomain()`; unknown
  fields ignored (`ignoreUnknownKeys = true`), missing optional → `null`/default,
  never a crash. Vote vocabulary fallback → `other` with `rawVote` preserved: `rawVote`
  holds the published Portuguese string verbatim (§0 case 2) while the enum entry naming
  that case is English (`other`).
- Dates: contract date/timestamp fields are carried as ISO 8601 `String` (contract
  §1) — no `kotlinx-datetime` dependency in `:shared` unless a spec-approved item
  needs parsing/timezone math; formatting for display is a UI concern.
- List vs detail payloads: when the contract publishes a reduced list shape and a
  richer detail shape for the same resource, both may exist as separate `*Dto`s
  (e.g. `InitiativeDto` / `InitiativeDetailDto`) with one domain type each.
- Members are English camelCase mirroring the contract field, and the wire name lives
  only in `@SerialName`: `@SerialName("party") val party: String` — never
  `@SerialName("party") val partido: String`.

## 4. Error-model convention

- `api/ApiError.kt`: `sealed interface ApiError` with
  `InvalidParameter(message)`, `NotFound(message)`, `InternalError(message)`,
  `ServiceUnavailable(message)` (contract codes, FR-3) and client-local
  `Network(detail)` / `Decoding(detail)`. Factory `ApiError.from(code, message)` maps
  the `{"error":{...}}` body; anything unparseable becomes `Decoding` — never `throw`
  a raw exception to callers.
- `PtrackApi` methods return `ApiResult<T>` (`Success(data, meta) | Failure(ApiError)`).
  No exceptions across the repository boundary; no `runCatching` scattered in UI.
- API method names are English verbs over English domain nouns — `fetchDeputies(...)`,
  `fetchDeputy(id)`, `fetchInitiative(id)`, `fetchVoteRecord(initiativeId)` — even
  though the endpoint path they hit stays `/api/v1/deputados` (§0, wire-level exception).
- UI: `Failure` → `UiState.Error(message = apiError.userMessage, retryable = true)`
  rendered by `core/ui/ErrorView` with retry. Raw stack traces, `toString()` of
  exceptions, or hardcoded error text in features = defects.
- Attribution/freshness (`meta.attribution`) is carried in `ApiResult.Success` and
  displayed from data, never hardcoded (NFR-2).

## 5. i18n registry — add-a-language rule

- `i18n/LocaleRegistry.kt`: `object LocaleRegistry { val supported = listOf("pt-PT", "en"); val default = "pt-PT" }` plus `Strings.get(key, locale)` backed by one JSON
  resource per locale at `shared/src/commonMain/resources/ptrack/i18n/<locale>.json`
  (flat `key → string`, pt-PT complete and the source of truth for keys).
- **Add-a-language rule (AD-10/FR-35):** a new language = exactly one new
  `ptrack/i18n/<locale>.json` file + one entry in `LocaleRegistry.supported`. Touching
  any application code for a language addition is a defect. A key present in `en` but
  missing in `pt-PT` fails `jvmTest` (registry parity test).
- **Add-a-file/string rule:** every new user-facing string gets a `pt-PT` entry in the
  same commit; **keys are English, `snake_case`, namespaced** (`deputies.list.title`,
  `about.attribution.body`) — a key is an address, not a translation (§0); only the JSON
  *value* is Portuguese. Compose code must call
  `strings[LocalLocale.current]["some.key"]` (or the pinned helper) — a hardcoded UI
  string literal in `:app` is a defect.
- State/selection members are English: `selectedParty`, not `selectedPartido`;
  `selectedInitiative`, `selectedVote` — including the i18n keys that reference them.
- Official-record values (names, titles, numbers, states, vote values) are never put
  in the registry and never translated (NFR-11, NFR-3); they are §0 case (2).

## 6. Doc comments (KDoc)

- `/** … */` KDoc on every public declaration in `:shared` and every public screen/
  ViewModel/composable in `:app`: one-line summary starting with the declaration name,
  `@param`/`@return` only when non-obvious, `@throws` not used (no thrown errors by §4).
- **KDoc and all comment prose are English (§0)** — including references to the domain
  ("A Deputy as published by the AR", never "Deputado"). Quoting a published wire field
  or endpoint inside the English prose is allowed and expected: `GET /api/v1/deputados`,
  `name_legislative_initiative`.
- Mappers, DTO fields mirroring contract fields, and `PtrackApi` endpoints each get a
  one-line summary citing the contract section/endpoint (e.g. `GET /api/v1/deputados`).
- No commented-out code, no changelog comments, no line-by-line noise; comments state
  constraints and legal obligations (attribution, non-affiliation) where relevant.

## 7. Verification gates (every task, before merge)

`./gradlew :shared:compileKotlinJvm :shared:jvmTest :shared:assembleDebug` and, once
`:app` exists, `:app:assembleDebug` (+ `:app:lintDebug` where configured) must be
green (NFR-13). iOS targets stay declared-only: `:shared` code must remain
`commonMain`-compilable without JVM/iOS-specific APIs.

## 8. Audit checklist (senior merge diff + QA verdict)

1. Style line above still matches the code actually written (Idiomatic Kotlin).
2. **Every identifier added or touched by this diff is English, domain nouns included
   (§0):** types, files, packages, members, enum entries, KDoc/comment prose, test names,
   i18n keys. Portuguese survives only as i18n VALUES and official-record data VALUES;
   `@SerialName` values and endpoint paths stay exactly as published. Any Portuguese
   identifier is a defect returned to the author.
3. No new top-level folder/package under `net.ptrack.shared` or `net.ptrack.app`
   beyond §2 without a spec amendment.
4. Dependency arrows (§2) hold — no feature↔feature, no `shared`→`app`, no `model`→
   `api`, no `*Dto` leaking past `model`/`api`. Envelope/Meta/Attribution/Pagination
   and ServiceMeta types live in `model/` (§2 amendment); envelope types in `api/`
   are a defect.
5. All JSON via `*Dto` + `@SerialName` snake_case; tolerant decoding; no `Json.decode`
   of contract types in UI.
6. Errors only via `ApiResult`/`ApiError`; error UI shows `error.message` + retry;
   attribution from `meta.attribution`.
7. No hardcoded UI string; language added = one JSON + one registry entry only;
   keys English; pt-PT/en parity test green.
8. Official-record values untranslated; vote vocabulary per FR-6.
9. KDoc present on all public API (§6); files < 200 lines, functions < 30 lines.
10. Verification gates (§7) green; `commonMain` free of platform-only APIs.
11. No secrets, no analytics/tracking dependencies (NFR-5, NFR-12).
