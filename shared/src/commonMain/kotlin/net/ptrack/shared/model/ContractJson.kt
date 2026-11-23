package net.ptrack.shared.model

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json

/**
 * The single tolerant [Json] configuration every `API_CONTRACT.md` payload is decoded with
 * (contract §8, STYLE.md §3): unknown fields and unknown `vote` values must never crash the
 * client, and optional fields arrive either as `null` or absent.
 *
 * * `ignoreUnknownKeys` — additive v1 fields (§8) are silently skipped.
 * * `coerceInputValues` — `null` for a field with a default falls back to the default.
 * * `explicitNulls = false` — optional properties tolerate `null` and absence alike.
 *
 * Enum-like strings (`vote`) are kept as raw backing strings on the DTOs and normalised in
 * `toDomain()` ([Vote.of]), so no unknown value can fail decoding.
 *
 * Lives in `shared.model` (not `shared.api`) because the api layer will reuse this exact
 * configuration and `shared:model` must not depend on `shared:api` (STYLE.md §2 arrows).
 */
@OptIn(ExperimentalSerializationApi::class)
val ContractJson: Json = Json {
    ignoreUnknownKeys = true
    coerceInputValues = true
    explicitNulls = false
}
