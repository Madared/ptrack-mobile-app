package net.ptrack.app.core.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import net.ptrack.app.core.RecordDate
import net.ptrack.app.core.rememberLocale
import net.ptrack.app.core.ui.theme.PtrackSpacing
import net.ptrack.app.core.ui.theme.PtrackType
import net.ptrack.shared.i18n.Strings
import net.ptrack.shared.model.Deputado
import net.ptrack.shared.model.Iniciativa
import net.ptrack.shared.model.VoteRecord

/**
 * design.md §3.1 — the three list-row variants of [RecordListRow]. All obey the alignment
 * grammar (record text left, numbers in the right rail); an optional field that is missing
 * omits its element and collapses the line rather than printing "—" (§8.19).
 */

/** Deputado row: `name` + mandate badge over `PartyBadge` + `constituency`. */
@Composable
fun DeputadoRow(item: Deputado, legislatureNumber: Int?, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    RecordListRow(
        statement = statement(item.name, item.party?.acronym, item.constituency, legislatureNumber?.toString()),
        onNavigate = onOpen,
        modifier = modifier,
    ) {
        RowLine(
            leading = { RecordValue(item.name, RecordKind.Item, clamp = 2) },
            trailing = { LegislatureBadge(legislatureNumber, inline = true) },
        )
        Row(horizontalArrangement = Arrangement.spacedBy(PtrackSpacing.Esp2)) {
            PartyBadge(item.party?.acronym)
            item.constituency?.let { RecordValue(it, RecordKind.Meta) }
        }
    }
}

/**
 * Iniciativa row: title (2-line clamp + `…`) with `last_event_date` in the rail, then `tipo` and
 * `estado` badges, then an authors line that is omitted entirely when the record lists none.
 */
@Composable
fun IniciativaRow(item: Iniciativa, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    val locale = rememberLocale()
    val date = item.lastEventDate?.let { RecordDate.format(it, "data.formato", locale) }
    val authors = authorsLine(item, locale)
    RecordListRow(
        statement = statement(item.title, item.tipo, item.estado, date, authors),
        onNavigate = onOpen,
        modifier = modifier,
        tall = item.title.length > LongTitleChars,
    ) {
        RowLine(
            leading = { RecordValue(item.title, RecordKind.Item, clamp = 2) },
            trailing = { date?.let { ChromeText(it, ChromeKind.MetaTabular) } },
        )
        Row(horizontalArrangement = Arrangement.spacedBy(PtrackSpacing.Esp2)) {
            RecordBadge(item.tipo)
            RecordBadge(item.estado)
        }
        if (item.authors.isNotEmpty()) AuthorsLine(item)
    }
}

/**
 * §2.3(3) authors line: the record names sit in PT Serif and our `+%d mais` in chrome, so the
 * two faces share the line — the §1.3 seam. An empty `authors` array omits the line (§3.1).
 */
@Composable
private fun AuthorsLine(item: Iniciativa) {
    val locale = rememberLocale()
    val shown = item.authors.take(2).joinToString(", ") { "${it.name} (${it.partyAcronym})" }
    val hidden = item.authors.size - 2
    RecordListSentence(
        records = shown,
        tail = if (hidden > 0) Strings.format("authors.mais", locale, hidden) else "",
        style = PtrackType.Meta,
    )
}

/**
 * Vote row (§3.1, both detail screens): record title or name on line 1 with the date in the
 * rail, the [VoteChip] on line 2 — inert inside a row, because only the row navigates (§3.5).
 */
@Composable
fun VoteRow(
    title: String,
    partyAcronym: String?,
    vote: VoteRecord,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val locale = rememberLocale()
    val date = RecordDate.format(vote.voteDate, "data.formato", locale)
    RecordListRow(
        // §3.5: a `raw_vote` truncated inside the chip is announced in full on this node.
        statement = statement(title, partyAcronym, date, vote.vote.rawVote),
        onNavigate = onOpen,
        modifier = modifier,
    ) {
        RowLine(leading = { RecordValue(title, RecordKind.Item, clamp = 2) }, trailing = { ChromeText(date, ChromeKind.MetaTabular) })
        Row(horizontalArrangement = Arrangement.spacedBy(PtrackSpacing.Esp2)) {
            VoteChip(vote.vote)
            PartyBadge(partyAcronym)
        }
    }
}

/**
 * Authors summary: at most 2 names, then `+%d mais`; an empty `authors` array omits the line
 * entirely (§3.1). Names and acronyms are record values interpolated into a chrome sentence.
 */
internal fun authorsLine(item: Iniciativa, locale: String): String? {
    if (item.authors.isEmpty()) return null
    val shown = item.authors.take(2).joinToString(", ") { "${it.name} (${it.partyAcronym})" }
    val hidden = item.authors.size - 2
    return if (hidden > 0) "$shown ${Strings.format("authors.mais", locale, hidden)}" else shown
}

/** Reading-order statement of a row (§3.1 semantics); absent spans are skipped. */
private fun statement(vararg parts: String?): String = parts.filter { !it.isNullOrBlank() }.joinToString(", ")

/** Title length past which the §3.1 row takes the 88dp two-line shape. */
private const val LongTitleChars = 34
