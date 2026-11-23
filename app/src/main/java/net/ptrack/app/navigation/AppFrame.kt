package net.ptrack.app.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalDensity
import kotlin.math.roundToInt
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import net.ptrack.app.core.AppGraph
import net.ptrack.app.core.AppGraphProvider
import net.ptrack.app.core.LocalAppGraph
import net.ptrack.app.core.ui.motionDuration
import net.ptrack.app.core.string
import net.ptrack.app.core.ui.AttributionBar
import net.ptrack.app.core.ui.ControlRule
import net.ptrack.app.core.ui.theme.LocalPtrackTokens
import net.ptrack.app.core.ui.theme.PtrackSizes
import net.ptrack.app.core.ui.theme.PtrackMotion
import net.ptrack.app.core.ui.theme.PtrackType
import net.ptrack.app.deputados.ui.DeputadoDetailScreen
import net.ptrack.app.deputados.ui.DeputadosScreen
import net.ptrack.app.iniciativas.ui.IniciativaDetailScreen
import net.ptrack.app.iniciativas.ui.IniciativasScreen
import net.ptrack.app.sobre.ui.SobreScreen
import net.ptrack.app.votos.VoteSource
import net.ptrack.app.votos.ui.VotesSection

/**
 * The app-wide frame (design §2, §2.2): fixed order top-to-bottom — screen, the 40dp
 * `BarraAtribuicao`, the 80dp `NavBar` — with the composition root and the string registry
 * provided to everything beneath.
 *
 * Home is Iniciativas because the API orders that endpoint most-recent-activity first (contract
 * §5.6): the freshest truth about the parliament is what is being voted on now. Deputados is the
 * second, lookup-shaped destination, Sobre the third (§2.2). The back stack and the selected tab
 * are `rememberSaveable`, so they survive process death and return-to-foreground (§11 C1), and
 * the attribution bar is present on all five screens (FR-23, §11 F1).
 */
@Composable
fun PtrackApp() {
    AppGraphProvider {
        val stack = rememberSaveable(saver = StackSaver) { mutableStateOf(listOf<Screen>(Screen.Iniciativas)) }
        Frame(LocalAppGraph.current, stack)
    }
}

@Composable
private fun Frame(graph: AppGraph, stack: MutableState<List<Screen>>) {
    val tokens = LocalPtrackTokens.current
    val attribution by graph.attribution.current.collectAsState()
    var anchored by rememberSaveable { mutableStateOf(false) }
    // §5 durations, resolved outside the transition spec (which is not a composable scope).
    val medium = motionDuration(PtrackMotion.Medium)
    val short = motionDuration(PtrackMotion.Short)
    val offsetPx = with(LocalDensity.current) { PtrackSizes.TransitionOffset.toPx() }.roundToInt()
    val current = stack.value.last()
    Scaffold(
        containerColor = tokens.papel,
        bottomBar = {
            // §1.4 pins the bar heights; the system navigation inset is added beneath them so
            // edge-to-edge never hides the attribution line or a destination label.
            Column(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
                ControlRule()
                AttributionBar(attribution = attribution, onOpenSource = { anchored = true; stack.value = stack.value + Screen.Sobre })
                BottomBar(selected = current.tab, onSelect = { tab -> stack.value = listOf(tab) })
            }
        },
    ) { padding ->
        Box(modifier = Modifier.fillMaxWidth().padding(padding)) {
            AnimatedContent(
                targetState = current,
                transitionSpec = { screenTransition(medium, short, offsetPx) },
                label = ScreenTransitionLabel,
            ) { screen ->
                Content(screen, stack, anchored)
            }
        }
    }
}

/**
 * design §5 screen transitions. Entering or leaving a record slides the page on the X axis
 * (260ms `EmphasizedDecelerate` from a 24dp offset) over a 140ms fade of the page behind it, and
 * pops in the mirror direction — no parallax zoom. A tab switch is deliberately flat: there the
 * nav indicator is the only thing that moves (§5). Reduced motion arrives as `medium == 0` and
 * swaps with no animation at all (§11 H5).
 *
 * @param medium slide duration, 0 under reduced motion
 * @param short fade duration of the page behind
 * @param offsetPx the §5 24dp entry offset, already converted to px
 */
private fun AnimatedContentTransitionScope<Screen>.screenTransition(
    medium: Int,
    short: Int,
    offsetPx: Int,
): ContentTransform {
    val tabSwitch = initialState.tab != targetState.tab
    if (tabSwitch || medium == 0) {
        return slideInHorizontally(tween(0)) { 0 } + fadeIn(tween(0)) togetherWith
            slideOutHorizontally(tween(0)) { 0 } + fadeOut(tween(0))
    }
    val forward = targetState is Screen.IniciativaDetail || targetState is Screen.DeputadoDetail
    val enter = slideInHorizontally(tween(medium, easing = PtrackMotion.EaseEmphasizedDecelerate)) { _ ->
        if (forward) offsetPx else -offsetPx
    } + fadeIn(tween(medium))
    val exit = slideOutHorizontally(tween(short)) { _ ->
        if (forward) -offsetPx / 2 else offsetPx / 2
    } + fadeOut(tween(short))
    return enter togetherWith exit
}

/** The five routes; detail screens receive their vote ledger as a slot from the `votos` slice. */
@Composable
private fun Content(screen: Screen, stack: MutableState<List<Screen>>, anchoredToSource: Boolean) {
    val open: (Screen) -> Unit = { stack.value = stack.value + screen }
    val back: () -> Unit = { if (stack.value.size > 1) stack.value = stack.value.dropLast(1) }
    when (screen) {
        Screen.Iniciativas -> IniciativasScreen { open(Screen.IniciativaDetail(it)) }
        Screen.Deputados -> DeputadosScreen { open(Screen.DeputadoDetail(it)) }
        Screen.Sobre -> SobreScreen(anchorToSource = anchoredToSource)

        is Screen.IniciativaDetail -> IniciativaDetailScreen(id = screen.id, onBack = back, rollCall = voteSlot(VoteSource.Iniciativa, open))

        is Screen.DeputadoDetail -> DeputadoDetailScreen(id = screen.id, onBack = back, votesSection = voteSlot(VoteSource.Deputado, open))
    }
}

/**
 * §2.2 nav bar: three destinations in the normative order, active = `VerdeSelo` icon+label with
 * a 2dp top indicator, inactive = `TintaSuave`. Tabs swap content without animation (§5) — the
 * indicator is the only motion here.
 */
@Composable
private fun BottomBar(selected: Screen, onSelect: (Screen) -> Unit) {
    val destinations = listOf(Screen.Iniciativas to "nav.iniciativas", Screen.Deputados to "nav.deputados", Screen.Sobre to "nav.sobre")
    Row(modifier = Modifier.fillMaxWidth().height(PtrackSizes.NavBar)) {
        destinations.forEach { (screen, labelKey) ->
            Destination(labelKey = labelKey, screen = screen, isSelected = screen == selected, onSelect = onSelect, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun Destination(
    labelKey: String,
    screen: Screen,
    isSelected: Boolean,
    onSelect: (Screen) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalPtrackTokens.current
    val label = string(labelKey)
    val ink = if (isSelected) tokens.selo else tokens.tintaSuave
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onSelect(screen) }
            .semantics {
                role = Role.Tab
                selected = isSelected
                contentDescription = label
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        if (isSelected) {
            // §2.2: the active mark is a 2dp bar over the destination, not a pill fill.
            Box(modifier = Modifier.size(width = PtrackSizes.IndicatorWidth, height = PtrackSizes.FileteGrosso).background(tokens.selo))
        }
        Icon(imageVector = iconOf(screen), contentDescription = null, tint = ink, modifier = Modifier.size(PtrackSizes.GlyphCampo))
        Text(text = label, style = PtrackType.Etiqueta, color = ink)
    }
}

/** §7.1 labels are the announcement; the icons are Material Symbols, decoration only (§6.9). */
private fun iconOf(screen: Screen): ImageVector = when (screen) {
    Screen.Iniciativas, is Screen.IniciativaDetail -> Icons.Filled.List
    Screen.Deputados, is Screen.DeputadoDetail -> Icons.Filled.Person
    Screen.Sobre -> Icons.Filled.Info
}

/**
 * Where the `votos` slice is mounted: the composition point wires it into a detail screen as a
 * slot, so neither the `deputados` nor the `iniciativas` slice imports it and it imports neither
 * of them (STYLE §2 arrows). A history row opens the iniciativa voted on; a roll-call row opens
 * the deputado who voted (§11 C6/C7).
 */
@Composable
private fun voteSlot(source: VoteSource, open: (Screen) -> Unit): @Composable (String) -> Unit {
    // Only the deputado record needs a section header of its own; on the iniciativa record the
    // roll-call sits inside the `Votação nominal` section the board opened (§2.3(4)).
    val labelKey = if (source == VoteSource.Deputado) "screen.deputado.votos" else null
    val onRecord: (String) -> Unit = { id ->
        open(if (source == VoteSource.Deputado) Screen.IniciativaDetail(id) else Screen.DeputadoDetail(id))
    }
    val section: @Composable (String) -> Unit = { id -> VotesSection(id, source, onRecord, labelKey) }
    return section
}

/** Label of the §5 screen-transition animation. */
private const val ScreenTransitionLabel = "screen-transition"

/** Keeps the back stack and the selected tab across process death (§2.2, §11 C1). */
private val StackSaver = listSaver<MutableState<List<Screen>>, String>(
    save = { state -> state.value.map { screen -> Screen.encode(screen) } },
    restore = { raw -> mutableStateOf(raw.mapNotNull { value -> Screen.decode(value) }.ifEmpty { listOf(Screen.Iniciativas) }) },
)
