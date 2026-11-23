package net.ptrack.app.deputados

import androidx.lifecycle.SavedStateHandle
import net.ptrack.app.core.AppGraph
import net.ptrack.app.core.DetailViewModel
import net.ptrack.shared.api.ApiResult
import net.ptrack.shared.model.Deputado

/**
 * Deputado detail (FR-21, FR-25): `GET /deputados/{id}` — identity, the mandate this record
 * belongs to and the AR biography link.
 *
 * The paginated vote history under it is owned by the `votos` slice and arrives as a slot from
 * navigation, so no feature imports another feature (STYLE §2 arrows).
 */
class DeputadoDetailViewModel(graph: AppGraph, saved: SavedStateHandle) : DetailViewModel<Deputado>(graph, saved) {
    override suspend fun fetch(value: String): ApiResult<Deputado> = graph.api.deputado(value)
}
