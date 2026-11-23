package net.ptrack.shared.i18n

/**
 * Reads the classpath translation resource at [path] as UTF-8 text.
 *
 * The single platform hook of the i18n registry: all registry logic stays in commonMain
 * (AD-9), while each target reads its own classpath/bundle.
 *
 * @return the resource content, or `null` when the resource is unavailable on this platform —
 *   callers then resolve against [LocaleRegistry.default] instead of throwing.
 */
expect fun readTranslationResource(path: String): String?
