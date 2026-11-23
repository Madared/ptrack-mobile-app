package net.ptrack.shared.i18n

/** Android actual: reads the translation resource from the classpath (kept out of commonMain per AD-9). */
actual fun readTranslationResource(path: String): String? =
    object {}.javaClass.classLoader
        ?.getResourceAsStream(path)
        ?.use { it.readBytes().decodeToString() }
