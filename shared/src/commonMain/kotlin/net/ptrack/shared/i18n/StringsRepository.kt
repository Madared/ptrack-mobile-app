package net.ptrack.shared.i18n

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Runtime-switchable holder of the active display locale (FR-35, AD-10).
 *
 * The locale is exposed as [StateFlow] state for the UI; [get] resolves keyed strings
 * against it with default-locale fallback. Language additions never touch this class —
 * they are data in [LocaleRegistry].
 *
 * @param initialLocale starting locale; falls back to [LocaleRegistry.default] when unregistered.
 */
class StringsRepository(initialLocale: String = LocaleRegistry.default) {
    private val _locale = MutableStateFlow(
        if (initialLocale in LocaleRegistry.supported) initialLocale else LocaleRegistry.default,
    )

    /** Active locale as observable state; the UI recomputes resolved strings on change. */
    val locale: StateFlow<String> = _locale.asStateFlow()

    /**
     * Switches the active locale at runtime.
     *
     * Unknown codes are ignored (input validation at the boundary) — the active locale
     * never leaves [LocaleRegistry.supported].
     */
    fun switchLocale(code: String) {
        if (code in LocaleRegistry.supported) _locale.value = code
    }

    /**
     * Resolves [key] in the active locale.
     *
     * @return the localized UI-chrome string; see [Strings.get] for the fallback chain.
     */
    fun get(key: String): String = Strings.get(key, _locale.value)
}
