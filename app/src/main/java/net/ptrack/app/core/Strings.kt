package net.ptrack.app.core

import androidx.compose.runtime.getValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import net.ptrack.shared.i18n.LocaleRegistry
import net.ptrack.shared.i18n.Strings
import net.ptrack.shared.i18n.StringsRepository

/**
 * Registry access for Compose (STYLE §5): the ONLY way a composable resolves text.
 *
 * Every user-facing string in :app is a keyed lookup — a literal in a composable is a defect
 * (design §8.22, §11 G7). Official-record values never come through here: they are rendered
 * straight from the API payload in PT Serif, untranslated in every locale (NFR-11).
 */
val LocalStrings = androidx.compose.runtime.staticCompositionLocalOf<StringsRepository> {
    error("StringsRepository not provided: mount the app inside PtrackAppContent()")
}

/**
 * The locale the tree is currently rendering; subscribing here makes a language switch
 * recompose every chrome string in place while record values stay put (§11 G1, G5).
 */
@Composable
fun rememberLocale(): String {
    val repo: StringsRepository = LocalStrings.current
    val locale by repo.locale.collectAsState()
    return locale
}

/** Resolves registry [key] in the active locale (pt-PT fallback per `Strings.get`). */
@Composable
fun string(key: String): String = Strings.get(key, rememberLocale())

/**
 * Resolves registry [key] and substitutes positional `%s`/`%d` arguments (design §7).
 *
 * @param args interpolated in template order by the registry, so no `String.format` call —
 *   and no platform-locale formatting — appears in a composable
 */
@Composable
fun string(key: String, vararg args: Any): String = Strings.format(key, rememberLocale(), *args)

/** Locale codes for the language switcher: the registry list, never a hard-coded pair (§3.11). */
val supportedLocales: List<String> get() = LocaleRegistry.supported
