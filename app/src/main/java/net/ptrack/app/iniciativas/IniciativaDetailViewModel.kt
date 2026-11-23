package net.ptrack.app.iniciativas

import androidx.lifecycle.SavedStateHandle
import net.ptrack.app.core.AppGraph
import net.ptrack.app.core.DetailViewModel
import net.ptrack.shared.api.ApiResult
import net.ptrack.shared.model.IniciativaDetail

/**
 * Iniciativa detail (FR-21, FR-25): `GET /iniciativas/{id}` — metadata, authors, the event
 * timeline and the plenary counts (§5.7).
 *
 * The roll-call list under the board is owned by the `votos` slice and arrives as a slot from
 * navigation, so neither feature imports the other (STYLE §2 arrows).
 */
class IniciativaDetailViewModel(graph: AppGraph, saved: SavedStateHandle) : DetailViewModel<IniciativaDetail>(graph, saved) {
    override suspend fun fetch(value: String): ApiResult<IniciativaDetail> = graph.api.iniciativa(value)
}
