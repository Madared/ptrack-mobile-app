package net.ptrack.app.core

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import net.ptrack.shared.api.ApiResult

/**
 * The shape both detail screens share (FR-21, FR-25): load one record by its opaque id, expose
 * exactly one [UiState] branch, and re-issue the same request on retry.
 *
 * The id lives in the [SavedStateHandle], so a process death restores the same record; a
 * `not_found` for an unknown id renders the §3.8 404 panel with a working back action and no
 * path here leaks an exception or shows a blank page (§11 C10, E12, STYLE §4).
 *
 * @param graph the composition root
 * @param saved this screen's saved-state bag
 */
abstract class DetailViewModel<T>(protected val graph: AppGraph, protected val saved: SavedStateHandle) : ViewModel() {

    /** Opaque record id this screen shows (AD-6: never parsed, never reformatted). */
    var id: String = saved.get<String>(KEY_ID).orEmpty()
        private set

    private val _state = MutableStateFlow<UiState<T>>(UiState.Loading)

    /** Detail branch: Loading, Success(record), or Error with a retry affordance. */
    val state: StateFlow<UiState<T>> = _state.asStateFlow()

    /** Loads record [value] and remembers it for the retry and for restore after death. */
    fun load(value: String) {
        id = value
        saved[KEY_ID] = value
        _state.value = UiState.Loading
        viewModelScope.launch {
            _state.value = when (val result = fetch(value)) {
                is ApiResult.Success -> {
                    graph.attribution.capture(result.meta.attribution)
                    UiState.Success(result.data)
                }

                is ApiResult.Failure -> result.error.toUiError()
            }
        }
    }

    /** Re-issues the failed request (FR-25, §11 E8). */
    fun retry() = load(id)

    /** The facade call for this record. */
    protected abstract suspend fun fetch(value: String): ApiResult<T>

    private companion object {
        const val KEY_ID = "record.id"
    }
}
