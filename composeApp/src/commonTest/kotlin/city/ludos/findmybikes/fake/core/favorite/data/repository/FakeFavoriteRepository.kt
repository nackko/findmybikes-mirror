/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025
 *
 * Created on September 07, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.core.favorite.data.repository

import city.ludos.findmybikes.core.domain.favorite.entity.Favorite
import city.ludos.findmybikes.core.domain.favorite.repository.FavoriteRepositoryInterface
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.feature.destinationsheet.ui.component.FavoriteId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/**
 * In-memory FavoriteRepository fake with live by-id lookups.
 *
 * - Per-network lists are backed by MutableStateFlow.
 * - Also maintains a global index (id -> Favorite) so getFavoriteById is always "hot".
 * - add/upsert/delete keep both the per-network lists and the global index in sync.
 */
class FakeFavoriteRepository(
    private val toFavorite: (TripStep.Destination) -> Favorite,
) : FavoriteRepositoryInterface {
    private val favoritesByNetworkFlow = mutableMapOf<String, MutableStateFlow<List<Favorite>>>()
    private val favoriteIdToNetworkId = mutableMapOf<String, String>()

    // Global live index of all favorites (across networks)
    private val favIndex = MutableStateFlow<Map<String, Favorite>>(emptyMap())

    private fun flowFor(networkId: String): MutableStateFlow<List<Favorite>> =
        favoritesByNetworkFlow.getOrPut(networkId) { MutableStateFlow(emptyList()) }

    // -------------------- FavoriteRepositoryInterface --------------------

    override suspend fun addFavorite(
        mobilityNetworkId: String,
        favoriteDestination: TripStep.Destination,
    ) {
        val flow = flowFor(mobilityNetworkId)
        flow.update { current ->
            // Idempotent by destination equality
            if (current.any { it.destination == favoriteDestination }) {
                current
            } else {
                val fav = toFavorite(favoriteDestination)
                favoriteIdToNetworkId[fav.id] = mobilityNetworkId
                // update list
                val newList = current + fav
                // update flows
                flow.value = newList
                // update global index
                favIndex.update { it + (fav.id to fav) }
                newList
            }
        }
    }

    override fun isFavoriteDestination(
        mobilityNetworkId: String,
        destination: TripStep.Destination,
    ): Flow<Boolean> = flowFor(mobilityNetworkId).map { list -> list.any { it.destination == destination } }

    override fun getFavoriteList(mobilityNetworkId: String): Flow<List<Favorite>> = flowFor(mobilityNetworkId)

    override fun getFavoriteById(favoriteId: String): Flow<Favorite?> = favIndex.map { it[favoriteId] }

    override suspend fun deleteFavorite(favoriteId: FavoriteId) {
        // Fast path if we know the owning network
        favoriteIdToNetworkId.remove(favoriteId)?.let { networkId ->
            val flow = flowFor(networkId)
            val list = flow.value
            val newList = list.filterNot { it.id == favoriteId }
            if (newList.size != list.size) {
                flow.value = newList
            }
        } ?: run {
            // Fallback: scan all networks
            favoritesByNetworkFlow.values.forEach { flow ->
                val list = flow.value
                val newList = list.filterNot { it.id == favoriteId }
                if (newList.size != list.size) {
                    flow.value = newList
                }
            }
        }
        // Update global index
        favIndex.update { it - favoriteId }
    }

    override suspend fun updateFavoriteDisplayName(
        displayName: String,
        favoriteId: FavoriteId,
    ) {
        // Update global index first
        val updated =
            favIndex.value[favoriteId]?.copy(displayName = displayName) ?: return
        favIndex.update { it + (favoriteId to updated) }

        // Also update the per-network list (for list observers)
        val networkId = favoriteIdToNetworkId[favoriteId]
        if (networkId != null) {
            val flow = flowFor(networkId)
            val list = flow.value
            val idx = list.indexOfFirst { it.id == favoriteId }
            if (idx >= 0) {
                flow.value = list.toMutableList().apply { this[idx] = updated }
            }
        } else {
            // Fallback across all networks
            favoritesByNetworkFlow.values.forEach { flow ->
                val list = flow.value
                val idx = list.indexOfFirst { it.id == favoriteId }
                if (idx >= 0) {
                    flow.value = list.toMutableList().apply { this[idx] = updated }
                }
            }
        }
    }

    override suspend fun updateFavoriteUiIndex(
        uiIndex: Int,
        favoriteId: FavoriteId,
    ) {
        // Update global index first
        val updated =
            favIndex.value[favoriteId]?.copy(uiIndex = uiIndex) ?: return
        favIndex.update { it + (favoriteId to updated) }

        // Also update the per-network list
        val networkId = favoriteIdToNetworkId[favoriteId]
        if (networkId != null) {
            val flow = flowFor(networkId)
            val list = flow.value
            val idx = list.indexOfFirst { it.id == favoriteId }
            if (idx >= 0) {
                flow.value = list.toMutableList().apply { this[idx] = updated }
            }
        } else {
            favoritesByNetworkFlow.values.forEach { flow ->
                val list = flow.value
                val idx = list.indexOfFirst { it.id == favoriteId }
                if (idx >= 0) {
                    flow.value = list.toMutableList().apply { this[idx] = updated }
                }
            }
        }
    }

    // -------------------- Test helpers --------------------

    /** Replace the emitted list for a network (useful for seeding scenarios). */
    fun setFavoritesForNetwork(
        mobilityNetworkId: String,
        favorites: List<Favorite>,
    ) {
        val flow = flowFor(mobilityNetworkId)

        // Remove old id->network mappings for ids that disappear
        val previousIds = flow.value.map { it.id }.toSet()
        val newIds = favorites.map { it.id }.toSet()
        val removed = previousIds - newIds
        removed.forEach { removedId ->
            if (favoriteIdToNetworkId[removedId] == mobilityNetworkId) {
                favoriteIdToNetworkId.remove(removedId)
            }
        }

        // Update flow and mapping
        flow.value = favorites
        favorites.forEach { fav -> favoriteIdToNetworkId[fav.id] = mobilityNetworkId }

        // Refresh global index for this network’s ids
        favIndex.update { idx ->
            val minusRemoved = idx - removed
            minusRemoved + favorites.associateBy { it.id }
        }
    }

    /** Upsert a single favorite into [mobilityNetworkId] and keep mappings in sync. */
    fun upsertFavorite(
        mobilityNetworkId: String,
        favorite: Favorite,
    ) {
        val flow = flowFor(mobilityNetworkId)
        val list = flow.value.toMutableList()
        val idx = list.indexOfFirst { it.id == favorite.id }
        if (idx >= 0) list[idx] = favorite else list += favorite
        flow.value = list

        favoriteIdToNetworkId[favorite.id] = mobilityNetworkId
        favIndex.update { it + (favorite.id to favorite) }
    }

    /** Remove a single favorite by id regardless of network (updates flows & mappings). */
    fun removeFavoriteById(id: String) {
        favoriteIdToNetworkId.remove(id)?.let { networkId ->
            val flow = flowFor(networkId)
            flow.value = flow.value.filterNot { it.id == id }
        } ?: run {
            favoritesByNetworkFlow.values.forEach { flow ->
                flow.value = flow.value.filterNot { it.id == id }
            }
        }
        favIndex.update { it - id }
    }

    /** Clear everything. */
    fun clearAll() {
        favoritesByNetworkFlow.values.forEach { it.value = emptyList() }
        favoritesByNetworkFlow.clear()
        favoriteIdToNetworkId.clear()
        favIndex.value = emptyMap()
    }
}
