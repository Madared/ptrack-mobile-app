package net.ptrack.app.core

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * The §3.3 search behaviour every list field shares, in one place:
 *
 * - 300ms debounce, then `?q=`;
 * - the IME search action fires immediately and cancels the pending debounce;
 * - clearing the field removes the parameter entirely (the contract ignores a blank `q` and
 *   [net.ptrack.shared.api.QueryParams] never sends one);
 * - `page` always resets to 1 because the owner reloads through [ListPager.reload];
 * - results come from the network only — no loaded page is ever filtered locally
 *   (§8.10, AD-11, §11 D3/D5).
 *
 * @param scope the owning ViewModel's scope
 * @param onQuery called with the text to search for, once the user stops typing or submits
 */
class QueryField(private val scope: CoroutineScope, private val onQuery: (String) -> Unit) {
    private val _text = MutableStateFlow("")
    private var pending: Job? = null

    /** The field's current text; the UI binds to this so a rotation keeps what was typed. */
    val text: StateFlow<String> = _text.asStateFlow()

    /** User typed: store now, search after [DebounceMs]. */
    fun onChange(value: String) {
        _text.value = value
        pending?.cancel()
        pending = scope.launch {
            delay(DebounceMs)
            onQuery(value.trim())
        }
    }

    /** IME search or an explicit submit: fire immediately, dropping the pending debounce. */
    fun submit() {
        pending?.cancel()
        onQuery(_text.value.trim())
    }

    /** Restores a saved query (process death) without re-triggering a search. */
    fun restore(value: String) {
        _text.value = value
    }

    private companion object {
        /** §3.3 debounce window. */
        const val DebounceMs = 300L
    }
}
