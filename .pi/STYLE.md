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

---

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
- Naming: `PascalCase` types, `camelCase` members, `SCREAMING_SNAKE` constants.
  Boolean properties read as predicates (`isLoading`, `hasMore`).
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

Exact layout (binding):

```
shared/src/commonMain/kotlin/net/ptrack/shared/
  model/     # contract DTOs + domain models + envelope/boundary types + mappers
             # (no logic beyond mapping)
    DeputadoDto.kt / Deputado.kt / Mappers.kt / Envelope.kt   (also Iniciativa, Voto,
                                                 Legislatura, Partido, ServiceMeta types)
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
  deputados/          # feature slice: ui/ Screen+Components, DeputadosViewModel
  iniciativas/        # feature slice
  votos/              # feature slice (roll-call per iniciativa, history per deputado)
  search/             # FR-33 — reuses list screens' composables via shared core/ui
  sobre/              # about/attribution/disclaimer screen
    <feature>/ui/ + <feature>/<X>ViewModel.kt     # no data/ or domain/ in app
```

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

- Contract types: `<Name>Dto` (`DeputadoDto`, `IniciativaDto`, `VoteRecordDto`),
  `@Serializable`, every field annotated `@SerialName("snake_case")` matching
  `API_CONTRACT.md` exactly (AD-8). Envelope/pagination/error types: `Envelope<T>`,
  `Meta`, `Pagination`, `ApiErrorPayload` — also `Dto`-free names pinned above, and,
  per §2's amendment, declared in `model/` (`api/` decodes into them).
- Domain types: plain `Deputado`, `Iniciativa`, `VoteRecord`, `VoteValue`
  (`favorable|against|abstention|absent|other` + `rawVote`, FR-6). Kotlin-idiomatic
  camelCase, non-null where the contract guarantees a value.
- Mapping lives in `model/Mappers.kt` as `fun DeputadoDto.toDomain(): Deputado`
  (extension, pure, total). DTOs never leave `:shared`'s model/api packages; UI and
  ViewModel code touching a `*Dto` is a defect.
- Tolerant decoding (contract §8): decode into `JsonElement`-backed or
  defaulted-nullable backing fields inside `Dto`s, normalize in `toDomain()`; unknown
  fields ignored (`ignoreUnknownKeys = true`), missing optional → `null`/default,
  never a crash. Vote vocabulary fallback → `other` with `rawVote` preserved.
- Dates: contract date/timestamp fields are carried as ISO 8601 `String` (contract
  §1) — no `kotlinx-datetime` dependency in `:shared` unless a spec-approved item
  needs parsing/timezone math; formatting for display is a UI concern.
- List vs detail payloads: when the contract publishes a reduced list shape and a
  richer detail shape for the same resource, both may exist as separate `*Dto`s
  (e.g. `IniciativaDto` / `IniciativaDetailDto`) with one domain type each.

## 4. Error-model convention

- `api/ApiError.kt`: `sealed interface ApiError` with
  `InvalidParameter(message)`, `NotFound(message)`, `InternalError(message)`,
  `ServiceUnavailable(message)` (contract codes, FR-3) and client-local
  `Network(detail)` / `Decoding(detail)`. Factory `ApiError.from(code, message)` maps
  the `{"error":{...}}` body; anything unparseable becomes `Decoding` — never `throw`
  a raw exception to callers.
- `PtrackApi` methods return `ApiResult<T>` (`Success(data, meta) | Failure(ApiError)`).
  No exceptions across the repository boundary; no `runCatching` scattered in UI.
- UI: `Failure` → `UiState.Error(message = apiError.userMessage, retryable = true)`
  rendered by `core/ui/ErrorView` with retry. Raw stack traces, `toString()` of
  exceptions, or hardcoded English error text in features = defects.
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
  same commit; keys are `snake_case` namespaced (`deputados.list.title`). Compose code
  must call `strings[LocalLocale.current]["some.key"]` (or the pinned helper) — a
  hardcoded UI string literal in `:app` is a defect.
- Official-record values (names, titles, numbers, states, vote values) are never put
  in the registry and never translated (NFR-11, NFR-3).

## 6. Doc comments (KDoc)

- `/** … */` KDoc on every public declaration in `:shared` and every public screen/
  ViewModel/composable in `:app`: one-line summary starting with the declaration name,
  `@param`/`@return` only when non-obvious, `@throws` not used (no thrown errors by §4).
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
2. No new top-level folder/package under `net.ptrack.shared` or `net.ptrack.app`
   beyond §2 without a spec amendment.
3. Dependency arrows (§2) hold — no feature↔feature, no `shared`→`app`, no `model`→
   `api`, no `*Dto` leaking past `model`/`api`. Envelope/Meta/Attribution/Pagination
   and ServiceMeta types live in `model/` (§2 amendment); envelope types in `api/`
   are a defect.
4. All JSON via `*Dto` + `@SerialName` snake_case; tolerant decoding; no `Json.decode`
   of contract types in UI.
5. Errors only via `ApiResult`/`ApiError`; error UI shows `error.message` + retry;
   attribution from `meta.attribution`.
6. No hardcoded UI string; language added = one JSON + one registry entry only;
   pt-PT/en parity test green.
7. Official-record values untranslated; vote vocabulary per FR-6.
8. KDoc present on all public API (§6); files < 200 lines, functions < 30 lines.
9. Verification gates (§7) green; `commonMain` free of platform-only APIs.
10. No secrets, no analytics/tracking dependencies (NFR-5, NFR-12).
