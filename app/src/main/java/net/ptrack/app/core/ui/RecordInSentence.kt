package net.ptrack.app.core.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.withStyle
import net.ptrack.app.core.rememberLocale
import net.ptrack.app.core.ui.theme.PtrackFonts
import net.ptrack.shared.i18n.Strings

/**
 * The one seam design.md §1.3 describes: when a record value and a chrome label occupy the
 * same sentence, the record span takes the `Registo` face and the chrome keeps its own, so the
 * two faces sit side by side on one line. §7.5 requires exactly this for the empty panels,
 * which echo what the user typed (a name, a title or number) inside a localized sentence, and
 * §2.3(3) for the authors line, which is a sentence of record names closed by our `+%d mais`.
 *
 * Getting this wrong is an §11 A2 / G5 fail: switching locale must move only the sans spans.
 *
 * @param key registry key whose template holds one `%s` at the record span
 * @param record the value as published (or as typed by the user, which is record-shaped text)
 * @param style the chrome style of the sentence; the record span re-faces it
 * @param recordFont which serif face the interpolated span takes
 */
@Composable
fun RecordInSentence(
    key: String,
    record: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    recordFont: FontFamily = PtrackFonts.Serif,
) {
    val locale = rememberLocale()
    Text(text = annotated(Strings.get(key, locale), record, recordFont), style = style, modifier = modifier)
}

/**
 * A chrome sentence whose leading span is a list of record values: `Maria Silva (PSD),
 * João Costa (PS)` + our `+3 mais` (§2.3(3)). Passing an empty tail leaves the record part
 * alone, so the chrome half never invents a separator.
 */
@Composable
fun RecordListSentence(
    records: String,
    tail: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
) {
    Text(text = recordThenChrome(records, tail), style = style, modifier = modifier)
}

private fun annotated(template: String, record: String, font: FontFamily): AnnotatedString {
    if (!template.contains("%s")) return buildAnnotatedString { append(template) }
    val at = template.indexOf("%s")
    return buildAnnotatedString {
        append(template.take(at))
        withStyle(SpanStyle(fontFamily = font)) { append(record) }
        append(template.substring(at + 2))
    }
}

private fun recordThenChrome(records: String, tail: String): AnnotatedString = buildAnnotatedString {
    withStyle(SpanStyle(fontFamily = PtrackFonts.Serif)) { append(records) }
    if (tail.isNotBlank()) {
        append(" ")
        append(tail)
    }
}
