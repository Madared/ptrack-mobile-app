# ptrack-mobile

Kotlin Multiplatform mobile client for **PTrack** — a read-only transparency app for Portugal's [Assembleia da República](https://www.parlamento.pt): MPs (deputados), legislative initiatives (iniciativas), and their roll-call votes. The app consumes the `/api/v1` REST contract served by `ptrack-backend` and ships no data of its own.

## Stack

| | |
|---|---|
| Language | Kotlin **2.0.21** (Kotlin Multiplatform) |
| Build | Gradle **8.10.2** (wrapper), AGP **8.7.3** |
| JVM | **17** (Kotlin `JvmTarget` and `compileOptions` aligned) |
| Android SDK | installed at `/root/android-sdk` — set via **`local.properties`** (`sdk.dir=…`, untracked convention; copy from a teammate or create locally) |
| Modules | `:shared` today (KMP library: models, API client, string registry); **Android application module planned** (FR-21) — `settings.gradle.kts` currently includes only `:shared` |

## Build gates (NFR-13)

Intended full gate set — run from this directory:

```bash
./gradlew :shared:compileKotlinJvm :shared:jvmTest :shared:assembleDebug
```

- `:shared:compileKotlinJvm` and `:shared:jvmTest` verified green at scaffold commit `3391dc8`; `:shared:assembleDebug` emits `shared/build/outputs/aar/shared-debug.aar` (`:shared` is an Android library today).
- Once the Android application module lands (FR-21), the gate extends to that module's `assembleDebug` (and a launch check).
- **FR-21 landed:** the NFR-13 gate is now `./gradlew :shared:compileKotlinJvm :shared:jvmTest :shared:assembleDebug :app:assembleDebug` (APK at `app/build/outputs/apk/debug/app-debug.apk`; launch check is static in this container — manifest and `MainActivity` verified, no emulator).
- iOS is **not** part of any gate here — see the constraint below.

> ⚠️ **iOS constraint (AD-9 — prominent):** the `iosArm64()` / `iosSimulatorArm64()` targets in `shared/build.gradle.kts` are **declared-only**. iOS cannot be built or attested in this Linux container (no Kotlin/Native toolchain / Xcode). iOS build + attestation is deferred to a future macOS pass and is **NOT a v0 gate** (SPEC NFR-13, REPO_READINESS §3). The `:shared` API client and the AD-10 string registry are deliberately designed so that later iOS consumption requires **no contract or registry-architecture changes**.

## Untracked files (convention)

These stay **untracked** — never commit them:

- `local.properties` — machine-local `sdk.dir` (gitignored)
- `kls_database.db` — local artifact, not part of the app
- `.kotlin/` — Kotlin session files (gitignored)

## Development: mock-first

Until the backend is live (REPO_READINESS §4), the `:shared` API client runs against a **contract-derived mock** — a Ktor `MockEngine` / fake implementation serving responses that match [`docs/API_CONTRACT.md`](../docs/API_CONTRACT.md) shape-for-shape, selected by a build-config flag. The base URL is a **single configuration value**: pointing the app at the real backend later is that one change, nothing else.

- Dev base URL (contract): `http://localhost:8080/api/v1`
- Consumers MUST tolerate unknown fields and unknown `vote` values (contract §8); unknown votes render as "other"-style.
- Filter and search catalogs come from `GET /api/v1/meta` (`filters`) — never hard-coded (contract §5.9).

## Live conformance suite

Once a `ptrack-backend` is running at the contract §1 base URL, the client can be verified against
real data instead of the fixtures. The suite lives in `shared/src/jvmTest/.../api/Live*Test.kt`, is
excluded from the standard gate by a JUnit4 category, and runs on its own:

```bash
./gradlew :shared:liveTest                       # against ApiConfig.DEV_BASE_URL (localhost:8080)
./gradlew :shared:liveTest -PliveBaseUrl=<url>   # point it elsewhere
```

- **CI-safe by design:** `:shared:jvmTest` (the NFR-13 gate) never runs these tests, and when the
  backend is unreachable every live test *skips* with a message — it cannot fail a run.
- It asserts envelope/attribution freshness (§2, §7), the `?q=` search rules (§2, D8), pagination and
  the error model (§2, §3), multi-legislatura spanning (§5) and tolerant vote decoding (§4, FR-6).
- Switching the app itself from fixtures to the live backend is still the one build-config flag
  (`USE_MOCK_API=false`, i.e. the `release` variant): `./gradlew :app:assembleRelease`.
  No emulator in this container, so screen rendering is verified at client level — the screens
  consume the same `ApiResult` stream the suite exercises.

## Governing requirements

- **FR-21** — New Android application module in this repo: deputados list/detail + iniciativas list/detail, navigation, pagination, loading/empty/error states.
- **FR-22** — `:shared` holds the typed API client + models matching `API_CONTRACT.md` field-for-field, consumed by the Android app.
- **FR-23** — AR attribution notice with last-updated date visible in-app (About/footer), sourced from `meta.attribution`.
- **FR-24** — Non-affiliation disclaimer visible in-app; store listing carries the Google Play government-apps items (declaration, source attribution, non-affiliation disclaimer).
- **FR-25** — API failures render per the contract error model: user-visible `error.message` + retry; never a crash or raw stack trace.
- **FR-33** — Search boxes on both list screens wired to `?q=` (name / title+number), reusing list rendering and states.
- **FR-35** — pt-PT (default) + en, runtime-switchable via the shared string registry (AD-10); adding a language = new JSON resource only; official-record values stay Portuguese.
- **FR-24/FR-26 (store items)** — Google Play listing must include the government-apps declaration and non-affiliation disclaimer (FR-24) and link the GDPR privacy notice (FR-26).

## Documentation

| Doc | Role |
|---|---|
| [`../docs/SPEC.md`](../docs/SPEC.md) | Requirements + architecture decisions (AD-9 Android-first, AD-10 language registry) |
| [`../docs/API_CONTRACT.md`](../docs/API_CONTRACT.md) | The REST contract — the only coordination artifact; where code and contract disagree, the contract wins |
| [`../docs/REPO_READINESS.md`](../docs/REPO_READINESS.md) | Per-repo v0 work package (§3 is this repo's scope and acceptance criteria) |
| [`../plan.md`](../plan.md) | Original plan: scaffold state, deviations, app-store checklist |

## Branch model (ratified)

- `main` is the working trunk; feature work happens on `feat/<slug>` branches.
- Feature branches are merged back with `git merge --no-ff` (merge commits preserved).
- Keep the build gates green on `main`.
