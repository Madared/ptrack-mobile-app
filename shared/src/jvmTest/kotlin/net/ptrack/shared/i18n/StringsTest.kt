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
        assertEquals("No deputies found", repository.get("vazio.deputados.titulo"))
        assertEquals("Abstention", repository.get("voto.abstencao"))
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
    fun `format substitutes positional placeholders in template order`() {
        assertEquals("Página 3 de 12", Strings.format("lista.pagina", "pt-PT", 3, 12))
        assertEquals("Page 3 of 12", Strings.format("lista.pagina", "en", 3, 12))
        assertEquals("Dados de 10/03/2026", Strings.format("sobre.fonte.atualizado", "pt-PT", "10/03/2026"))
        assertEquals("Fonte: Assembleia da República", Strings.format("atribuicao.fonte_prefix", "pt-PT", "Assembleia da República"))
    }

    @Test
    fun `pt-PT carries the design section 7 key vocabulary (NFR-11 chrome only)`() {
        val pt = Strings.translations("pt-PT")
        val seeds = listOf(
            "app.name", "nav.deputados", "nav.iniciativas", "nav.sobre", "nav.back",
            "screen.deputados.title", "screen.iniciativas.title", "screen.sobre.title",
            "screen.deputado.votos", "screen.iniciativa.eventos", "screen.iniciativa.autores",
            "search.deputados.placeholder", "search.iniciativas.placeholder", "search.clear",
            "filter.partido", "filter.legislatura", "filter.tipo", "filter.estado",
            "filter.todos", "filter.clear", "filter.sheet.partido.title",
            "legislatura.opcao.todas", "a11y.legislatura.open", "authors.mais",
            "votacao.lista_disclosure",
            "voto.favoravel", "voto.contra", "voto.abstencao", "voto.ausente", "voto.outro",
            "voto.total", "voto.votantes", "voto.votantes_vs_cadeira",
            "lista.resultados", "lista.resultados.unico", "lista.pagina", "lista.fim",
            "mandato.etiqueta", "data.formato", "data.formato_longo", "data.utc",
            "vazio.deputados.titulo", "vazio.deputados.corpo", "vazio.iniciativas.titulo",
            "vazio.listafiltrada.titulo", "vazio.deputados.votos", "vazio.iniciativa.votos",
            "vazio.meta.titulo", "vazio.meta.corpo",
            "erro.titulo", "erro.tentar", "erro.titulo_404", "erro.corpo_503",
            "erro.titulo_offline", "erro.codigo_offline", "erro.detalhe", "erro.mensagem_servico",
            "a11y.error.ler", "a11y.loading",
            "sobre.fonte.titulo", "sobre.fonte.atualizado", "sobre.naoafiliacao.titulo",
            "sobre.naoafiliacao.corpo", "sobre.privacidade.titulo", "sobre.privacidade.corpo",
            "sobre.privacidade.ligacao", "sobre.atribuicao.ligacao", "sobre.legal.ligacao",
            "sobre.idioma.titulo", "sobre.idioma.nota",
            "atribuicao.fonte_prefix", "atribuicao.rotulo", "fonte.ligacao",
        )
        val missing = seeds - pt.keys
        assertTrue(missing.isEmpty(), "missing pt-PT seed keys: $missing")
        // design.md §7.7 / NFR-11: no entity name or date is ever a registry key (D1 ruling)
        assertTrue("footer.attribution" !in pt, "entity name must not be a registry key")
    }
}
