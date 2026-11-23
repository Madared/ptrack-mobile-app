package net.ptrack.app.sobre.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.ui.Modifier
import net.ptrack.app.core.LocalAppGraph
import net.ptrack.app.core.PtrackLinks
import net.ptrack.app.core.RecordDate
import net.ptrack.app.core.appViewModel
import net.ptrack.app.core.rememberLocale
import net.ptrack.app.core.string
import net.ptrack.app.core.ui.ChromeKind
import net.ptrack.app.core.ui.ChromeText
import net.ptrack.app.core.ui.ControlRule
import net.ptrack.app.core.ui.Definition
import net.ptrack.app.core.ui.DefinitionList
import net.ptrack.app.core.ui.DetailSection
import net.ptrack.app.core.ui.LanguageHelper
import net.ptrack.app.core.ui.LanguageSwitcher
import net.ptrack.app.core.ui.RecordKind
import net.ptrack.app.core.ui.RecordValue
import net.ptrack.app.core.ui.SourceLink
import net.ptrack.app.navigation.ScreenFrame
import net.ptrack.app.navigation.TopBarTitle
import net.ptrack.app.sobre.SobreViewModel
import net.ptrack.shared.model.Attribution
import net.ptrack.shared.model.ServiceMeta

/**
 * design.md §2.3(5) — Sobre (FR-24, FR-26, FR-35, §11 C11): the language switcher, the data
 * source at full precision, the non-affiliation disclaimer, and the privacy / attribution /
 * legal links. It is a tab, so the disclaimer and the notice are never more than two taps from
 * anywhere (§8.23), and the attribution bar anchors here on `Fonte dos dados` (§11 F5).
 *
 * The disclaimer is the §7.6 registry text, which design declares final — shown as-is, never
 * paraphrased, never generated, and never shortened to fit (FR-24). It is chrome, so Plex Sans
 * (§8.2).
 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun SobreScreen(anchorToSource: Boolean = false) {
    val graph = LocalAppGraph.current
    val vm = appViewModel("sobre", graph) { g, _ -> SobreViewModel(g) }
    val meta by vm.meta.collectAsState()
    val attribution by vm.attribution.collectAsState()
    val locale by vm.locale.collectAsState()
    // Opening Sobre straight from the tab bar still fills Fonte dos dados: the
    // catalogue is read here, not assumed from a list screen (§2.3(5), §5.9).
    LaunchedEffect(Unit) { vm.refresh() }

    ScreenFrame(TopBarTitle.chrome("screen.sobre.title")) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxWidth().verticalScroll(rememberScrollState())) {
            LanguageBlock(locale, vm::switchLocale)
            SourceBlock(meta, attribution, anchorToSource)
            DisclaimerBlock()
            PrivacyBlock(attribution)
        }
    }
}

/** §2.3(5) Idioma: the switcher plus the line explaining why the record stays Portuguese. */
@Composable
private fun LanguageBlock(locale: String, onSwitch: (String) -> Unit) {
    DetailSection(labelKey = "sobre.idioma.titulo") {
        LanguageSwitcher(locale = locale, onSelect = onSwitch)
        LanguageHelper()
    }
}

/**
 * §2.3(5) Fonte dos dados: `source_name` in serif as a record value, `data_as_of` at full UTC
 * precision, then one row per `datasets[]` name. Every value is read from `/meta` or from the
 * last response — never hard-coded, never the device clock (NFR-1, NFR-2, §11 F3/F5).
 *
 * While the service has not answered, the block shows the §3.8 loading state rather than a
 * plausible-looking date (§8.19).
 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun SourceBlock(meta: ServiceMeta?, attribution: Attribution?, anchorToSource: Boolean) {
    val source = attribution ?: meta?.attribution ?: return
    val locale = rememberLocale()
    // §3.9: the attribution bar opens Sobre anchored here, on the source block.
    val bringIntoView = remember { BringIntoViewRequester() }
    LaunchedEffect(anchorToSource) { if (anchorToSource) bringIntoView.bringIntoView() }
    DetailSection(labelKey = "sobre.fonte.titulo", modifier = Modifier.bringIntoViewRequester(bringIntoView)) {
        RecordValue(text = source.sourceName, kind = RecordKind.Meta)
        ChromeText(text = string("sobre.fonte.atualizado", RecordDate.formatFull(source.dataAsOf, locale)), kind = ChromeKind.Meta)
        ControlRule()
        DefinitionList(sourceRows(meta, source, locale))
        SourceLink(url = PtrackLinks.sourcePageUrl(source.sourceUrl), labelKey = "sobre.atribuicao.ligacao")
    }
}

/** `data_as_of` plus one row per dataset the service publishes (§5.9, FR-31). */
@Composable
private fun sourceRows(meta: ServiceMeta?, source: Attribution, locale: String): List<Definition> {
    val rows = mutableListOf(
        Definition(
            label = string("atribuicao.rotulo"),
            value = RecordDate.formatFull(source.dataAsOf, locale),
        ),
    )
    meta?.datasets?.forEach { dataset ->
        rows += Definition(
            label = dataset.name,
            labelIsRecord = true,
            value = RecordDate.formatFull(dataset.lastUpdated, locale),
        )
    }
    return rows
}

/** FR-24, NFR-6: the non-affiliation notice, verbatim from §7.6. */
@Composable
private fun DisclaimerBlock() {
    DetailSection(labelKey = "sobre.naoafiliacao.titulo") {
        ChromeText(text = string("sobre.naoafiliacao.corpo"), kind = ChromeKind.Body)
    }
}

/**
 * §2.3(5) Privacidade: our own statement, then one link per row, never joined by a separator
 * (§8.14). The GDPR notice row is omitted while [PtrackLinks.PRIVACY_NOTICE_URL] is empty —
 * publication is a one-line change in that file (§8.19).
 */
@Composable
private fun PrivacyBlock(attribution: Attribution?) {
    val source = attribution?.sourceUrl
    DetailSection(labelKey = "sobre.privacidade.titulo") {
        ChromeText(text = string("sobre.privacidade.corpo"), kind = ChromeKind.Body)
        SourceLink(url = PtrackLinks.privacyNoticeUrl(), labelKey = "sobre.privacidade.ligacao")
        SourceLink(url = PtrackLinks.sourcePageUrl(source), labelKey = "sobre.atribuicao.ligacao")
        SourceLink(url = PtrackLinks.sourcePageUrl(source), labelKey = "sobre.legal.ligacao")
    }
}
