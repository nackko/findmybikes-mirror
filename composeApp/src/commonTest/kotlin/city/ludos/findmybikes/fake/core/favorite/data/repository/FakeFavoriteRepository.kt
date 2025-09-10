/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city
 *
 * Created on September 07, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.core.favorite.data.repository

import city.ludos.findmybikes.core.domain.favorite.entity.Favorite
import city.ludos.findmybikes.core.domain.favorite.repository.FavoriteRepositoryInterface
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/**
 * Simple in-memory favorite store for tests.
 *
 * - Per-network favorites are exposed via a MutableStateFlow.
 * - addFavorite is idempotent per destination (doesn't duplicate).
 * - isFavoriteDestination is derived from the corresponding network flow.
 */
class FakeFavoriteRepository(
    private val toFavorite: (TripStep.Destination) -> Favorite,
) : FavoriteRepositoryInterface {
    private val favoritesByNetworkFlow = mutableMapOf<String, MutableStateFlow<List<Favorite>>>()

    private fun flowFor(networkId: String): MutableStateFlow<List<Favorite>> =
        favoritesByNetworkFlow.getOrPut(networkId) { MutableStateFlow(emptyList()) }

    override suspend fun addFavorite(
        mobilityNetworkId: String,
        favoriteDestination: TripStep.Destination,
    ) {
        val flow = flowFor(mobilityNetworkId)
        flow.update { current ->
            // Idempotent add: do not duplicate same destination
            if (current.any { it.destination == favoriteDestination }) {
                current
            } else {
                current + toFavorite(favoriteDestination)
            }
        }
    }

    override fun isFavoriteDestination(
        mobilityNetworkId: String,
        destination: TripStep.Destination,
    ): Flow<Boolean> = flowFor(mobilityNetworkId).map { list -> list.any { it.destination == destination } }

    override fun getFavoriteList(mobilityNetworkId: String): Flow<List<Favorite>> = flowFor(mobilityNetworkId)

    // --- Optional test helpers ---

    /** Replace the emitted list for a network (useful for seeding scenarios). */
    fun setFavoritesForNetwork(
        mobilityNetworkId: String,
        favorites: List<Favorite>,
    ) {
        flowFor(mobilityNetworkId).value = favorites
    }

    /** Clear all stored favorites across all networks. */
    fun clearAll() {
        favoritesByNetworkFlow.values.forEach { it.value = emptyList() }
        favoritesByNetworkFlow.clear()
    }
}
