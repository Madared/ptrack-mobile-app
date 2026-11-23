package net.ptrack.app.core

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import net.ptrack.app.BuildConfig
import net.ptrack.shared.api.PtrackApi
import net.ptrack.shared.api.ptrackApi
import net.ptrack.shared.api.ptrackMockApi
import net.ptrack.shared.model.Attribution

/**
 * The hand-written composition root (STYLE §1: "no DI framework until a real need appears"):
 * one [AppGraph] per process holding the single API facade, the string registry, the last-seen
 * attribution and the reference catalogues. Feature slices read services through it; none owns
 * a transport, a locale table or an attribution literal.
 *
 * @param api the `:shared` facade — mock or live, decided once by [appApi]
 * @param locale active-language state, restored from and persisted to app preferences
 * @param attribution latest `meta.attribution` seen on any successful response
 * @param catalogues `/legislaturas`, `/partidos` and `/meta` — the only source of filter values
 * @param scope process scope for the catalogue loads; screens use their own `viewModelScope`
 */
class AppGraph(
    val api: PtrackApi,
    val locale: LocaleState,
    val attribution: AttributionHolder,
    val catalogues: CatalogueStore,
    val scope: CoroutineScope,
)

/**
 * Builds the process graph.
 *
 * @param context any context; only the application preferences are touched
 */
fun appGraph(context: Context): AppGraph {
    val attribution = AttributionHolder()
    val api = appApi()
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    return AppGraph(
        api = api,
        locale = LocaleState(context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)),
        attribution = attribution,
        catalogues = CatalogueStore(api, scope) { attribution.capture(it) },
        scope = scope,
    )
}

private const val PREFS = "ptrack.prefs"

/**
 * Wraps `:shared`'s string registry (AD-10) with the one platform concern it does not own:
 * remembering the chosen language across launches (design §3.11).
 *
 * @param prefs storage for the locale choice
 */
class LocaleState(private val prefs: android.content.SharedPreferences) {
    private val stored = prefs.getString(KEY, null)

    /** Registry-backed locale state; pt-PT on first launch (§11 G2). */
    val repository = net.ptrack.shared.i18n.StringsRepository(
        initialLocale = stored ?: net.ptrack.shared.i18n.LocaleRegistry.default,
    )

    /** Active locale code, straight from the registry's own state flow. */
    val locale: StateFlow<String> get() = repository.locale

    /**
     * Switches the display language at runtime and persists the choice.
     *
     * Unknown codes are ignored by the registry, so the active locale never leaves
     * `LocaleRegistry.supported`: a new language stays a JSON resource plus a registry entry
     * (AD-10, §11 G6) and this class never changes.
     */
    fun switchTo(code: String) {
        repository.switchLocale(code)
        prefs.edit().putString(KEY, repository.locale.value).apply()
    }

    private companion object {
        const val KEY = "idioma"
    }
}

/**
 * The single store of `meta.attribution` for the UI (FR-23, NFR-1, NFR-2).
 *
 * The bar shows the most recent successful response's attribution, so it survives error and
 * offline states (design §3.9) and no date is ever taken from the device clock or a build-time
 * constant (§11 F3). Empty until the first response — the bar then renders no values (§8.19).
 */
class AttributionHolder {
    private val _current = MutableStateFlow<Attribution?>(null)

    /** Latest attribution seen, or `null` before the first successful response. */
    val current: StateFlow<Attribution?> = _current.asStateFlow()

    /** Records [attribution] from a successful envelope; the newest response wins. */
    fun capture(attribution: Attribution) {
        _current.value = attribution
    }
}

/**
 * The single backend switch (REPO_READINESS §3 item 10): `BuildConfig.USE_MOCK_API` selects
 * the contract-conformant mock (default in DEBUG) or the real client at
 * `ApiConfig.DEV_BASE_URL`, so pointing at the backend later changes one build-config value
 * and no call site. Nothing else in the app knows which transport is in use.
 */
fun appApi(): PtrackApi =
    if (BuildConfig.USE_MOCK_API) ptrackMockApi()
    else ptrackApi(io.ktor.client.engine.android.Android.create {})
