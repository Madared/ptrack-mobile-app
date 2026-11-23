package net.ptrack.app.core

import androidx.compose.runtime.Composable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel

/**
 * The hand-written ViewModel wiring (STYLE §1: plain constructors and a composition root, no DI
 * framework).
 *
 * A screen's ViewModel is built from the [AppGraph] plus its [SavedStateHandle], so the query
 * text, the active facets and the page number survive process death and return-to-foreground
 * (design §2.2, §11 C1/E8) without the app module owning a second persistence layer.
 *
 * @param graph the process composition root, injected explicitly at the call site
 * @param create the screen's ViewModel constructor
 */
class AppViewModelFactory<T : ViewModel>(
    private val graph: AppGraph,
    private val create: (AppGraph, SavedStateHandle) -> T,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <S : ViewModel> create(modelClass: Class<S>, extras: CreationExtras): S =
        create(graph, extras.createSavedStateHandle()) as S
}

/**
 * Creates or reuses the ViewModel of one screen.
 *
 * @param key identity of the screen instance: a list screen keys on its route, a detail screen
 *   keys on the opaque record id, so two records never share state
 */
@Composable
inline fun <reified VM : ViewModel> appViewModel(key: String, graph: AppGraph, noinline factory: (AppGraph, SavedStateHandle) -> VM): VM =
    viewModel(key = key, factory = AppViewModelFactory(graph, factory), viewModelStoreOwner = requireNotNull(LocalViewModelStoreOwner.current))
