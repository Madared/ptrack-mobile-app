package net.ptrack.app.core.ui

import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import net.ptrack.app.core.string
import net.ptrack.app.core.ui.theme.LocalPtrackTokens
import net.ptrack.app.core.ui.theme.PtrackShape
import net.ptrack.app.core.ui.theme.PtrackSizes
import net.ptrack.app.core.ui.theme.PtrackSpacing
import net.ptrack.app.core.ui.theme.PtrackType

/**
 * design.md §3.3 `SearchField` — FR-33.
 *
 * Leading `⌕` in `TintaSuave`, a placeholder that names the actual `?q=` scope ("Procurar por
 * nome" vs "Procurar título ou número"), a trailing `✕` visible only with text, 52dp tall,
 * `RaioCampo`, 1dp `ReguaForte` outline; focused swaps to the `VerdeSelo` boundary and floats
 * the label above in `Legenda`. While a query is in flight `✕` becomes a 16dp inline progress
 * and the field keeps its text and stays editable (§3.3 states).
 *
 * The field owns no search logic — the owning ViewModel debounces 300ms and issues `?q=`, and
 * results never come from filtering loaded pages (§8.10, AD-11, §11 D2/D3). IME `search` fires
 * immediately, cancelling the pending debounce.
 *
 * @param value current text, hoisted so the query survives recomposition and rotation
 * @param onValueChange text edits, including the clear action
 * @param placeholderKey registry key naming the searchable scope
 * @param labelKey registry key floated above the field while focused
 * @param onSubmit IME search pressed — load now
 * @param busy a query is in flight
 */
@Composable
fun SearchField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    placeholderKey: String,
    labelKey: String,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
    busy: Boolean = false,
) {
    val tokens = LocalPtrackTokens.current
    val label = string(labelKey)
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth().defaultMinSize(minHeight = PtrackSizes.BarraBusca),
        label = { Text(text = label, style = PtrackType.Legenda) },
        placeholder = { Text(text = string(placeholderKey), style = PtrackType.Etiqueta, color = tokens.tintaSuave) },
        leadingIcon = { Icon(imageVector = Icons.Filled.Search, contentDescription = label, tint = tokens.tintaSuave) },
        trailingIcon = { SearchTrailing(value.text, busy, onValueChange) },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSubmit() }),
        singleLine = true,
        shape = PtrackShape.RaioCampo,
        textStyle = PtrackType.Etiqueta,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = tokens.selo,
            unfocusedBorderColor = tokens.reguaForte,
            focusedLabelColor = tokens.selo,
            unfocusedLabelColor = tokens.tintaSuave,
            cursorColor = tokens.selo,
            focusedContainerColor = tokens.superficie,
            unfocusedContainerColor = tokens.superficie,
        ),
    )
}

/** `✕` exists only while there is text; a query in flight replaces it with the inline spinner. */
@Composable
private fun SearchTrailing(text: String, busy: Boolean, onValueChange: (TextFieldValue) -> Unit) {
    val tokens = LocalPtrackTokens.current
    when {
        busy -> CircularProgressIndicator(
            modifier = Modifier.padding(PtrackSpacing.Esp1).height(PtrackSizes.GlyphSpin),
            color = tokens.selo,
            strokeWidth = PtrackSizes.FileteGrosso,
        )

        text.isNotEmpty() -> IconButton(onClick = { onValueChange(TextFieldValue("")) }) {
            Icon(imageVector = Icons.Filled.Clear, contentDescription = string("search.clear"), tint = tokens.tintaSuave)
        }
    }
}
