package net.ptrack.shared.i18n

// TODO(macOS pass, AD-9): bundle ptrack/i18n resources into the iOS framework and read them from NSBundle.
/** iOS actual: resources are not bundled yet, so every locale resolves as unavailable and callers fall back to the default locale. */
actual fun readTranslationResource(path: String): String? = null
