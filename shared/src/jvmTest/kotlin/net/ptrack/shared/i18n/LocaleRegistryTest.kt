package net.ptrack.shared.i18n

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Covers the AD-10 data-driven locale registry: enumeration comes from configuration
 * data (FR-35 add-a-language rule), and every registered locale ships a loadable JSON resource.
 */
class LocaleRegistryTest {

    @Test
    fun `supported locales are exactly pt-PT and en`() {
        assertEquals(listOf("pt-PT", "en"), LocaleRegistry.supported)
    }

    @Test
    fun `supported list is derived from configuration data, not code branches`() {
        // supported is computed from the locales data — adding a language means appending
        // one LocaleConfig, never editing a when()/list literal elsewhere.
        assertEquals(LocaleRegistry.locales.map { it.code }, LocaleRegistry.supported)
        assertEquals("pt-PT", LocaleRegistry.default)
        assertTrue(LocaleRegistry.default in LocaleRegistry.supported)
    }

    @Test
    fun `every registered locale has a loadable translation resource`() {
        // The add-a-language contract: one LocaleConfig entry + one JSON file is sufficient —
        // this loop consumes registry data generically, with no per-locale branch.
        assertTrue(LocaleRegistry.locales.isNotEmpty())
        for (config in LocaleRegistry.locales) {
            val raw = readTranslationResource(config.resourcePath)
            assertNotNull(raw, "missing translation resource for ${config.code}: ${config.resourcePath}")
            assertTrue(raw.isNotBlank(), "empty translation resource for ${config.code}")
        }
    }

    @Test
    fun `unregistered locale has no resource path`() {
        assertNull(LocaleRegistry.resourcePath("fr"))
    }
}
