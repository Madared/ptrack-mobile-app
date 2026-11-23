package net.ptrack.shared.i18n

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Covers FR-35 runtime locale switching, default-locale fallback and pt-PT/en parity
 * (STYLE §5) through the production path — resources load via the JVM actual.
 */
class StringsTest {

    @Test
    fun `default locale is pt-PT when unset`() {
        assertEquals("pt-PT", StringsRepository().locale.value)
        assertEquals("pt-PT", LocaleRegistry.default)
    }

    @Test
    fun `switching to en resolves en strings`() {
        val repository = StringsRepository()
        repository.switchLocale("en")
        assertEquals("en", repository.locale.value)
        assertEquals("About", repository.get("nav.sobre"))
        assertEquals("Constituency", repository.get("detail.circulo"))
        assertEquals("Abstention", repository.get("vote.abstention"))
    }

    @Test
    fun `unknown locale code is ignored`() {
        val repository = StringsRepository()
        repository.switchLocale("fr")
        assertEquals("pt-PT", repository.locale.value)
        assertEquals("Sobre", repository.get("nav.sobre"))
    }

    @Test
    fun `missing key in en falls back to pt-PT`() {
        val enMissingSobre = Strings.translations("en") - "nav.sobre"
        assertEquals(
            "Sobre",
            resolve("nav.sobre", enMissingSobre, Strings.translations("pt-PT")),
        )
    }

    @Test
    fun `unavailable locale resource falls back to the default locale`() {
        // A locale with no loadable resource (e.g. iOS actual returns null) resolves as empty
        // and must fall back to pt-PT — never throw, never show a blank.
        assertEquals("Sobre", Strings.get("nav.sobre", "unregistered"))
    }

    @Test
    fun `unknown key resolves to itself as last resort`() {
        assertEquals("no.such.key", Strings.get("no.such.key", "pt-PT"))
    }

    @Test
    fun `jvm actual loads both translation resources from the classpath`() {
        assertNotNull(readTranslationResource("ptrack/i18n/pt-PT.json"))
        assertNotNull(readTranslationResource("ptrack/i18n/en.json"))
    }

    @Test
    fun `en keys are a subset of pt-PT keys (parity, STYLE section 5)`() {
        val ptKeys = Strings.translations("pt-PT").keys
        val enKeys = Strings.translations("en").keys
        assertTrue(ptKeys.isNotEmpty(), "pt-PT must be the complete source of truth")
        assertTrue(enKeys.isNotEmpty(), "en must ship translations")
        val extra = enKeys - ptKeys
        assertTrue(extra.isEmpty(), "keys present in en but missing in pt-PT: $extra")
    }

    @Test
    fun `pt-PT carries every seed key category (NFR-11 chrome only)`() {
        val pt = Strings.translations("pt-PT")
        val seeds = listOf(
            "nav.deputados", "nav.iniciativas", "nav.sobre",
            "deputados.list.search_hint", "iniciativas.list.search_hint",
            "deputados.list.empty", "iniciativas.list.empty",
            "common.filters", "common.legislature", "common.page_of", "common.load_more",
            "common.retry", "common.loading",
            "detail.partido", "detail.circulo", "detail.tipo", "detail.estado",
            "detail.autores", "detail.eventos", "detail.resumo_votos", "detail.voto",
            "detail.data", "detail.fonte",
            "vote.favorable", "vote.against", "vote.abstention", "vote.absent", "vote.other",
            "footer.attribution",
            "about.disclaimer", "about.privacy_notice", "about.data_updated",
        )
        val missing = seeds - pt.keys
        assertTrue(missing.isEmpty(), "missing pt-PT seed keys: $missing")
    }
}
