/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city
 *
 * Created on September 07, 2025 by nackko. (updated)
 */

package city.ludos.findmybikes.fake.core.favorite.data.repository

import city.ludos.findmybikes.core.domain.favorite.entity.Favorite
import city.ludos.findmybikes.core.domain.favorite.repository.FavoriteRepositoryInterface
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Simple in-memory favorite store for tests.
 *
 * Note: we inject a mapper from Destination -> Favorite to avoid assuming
 * the Favorite data shape here. Your tests can supply any suitable mapping.
 */
class FakeFavoriteRepository(
    private val toFavorite: (TripStep.Destination) -> Favorite,
) : FavoriteRepositoryInterface {
    private val mutex = Mutex()

    // Set used to answer isFavoriteDestination quickly
    private val favoritesKeyedByNetworkAndDest = mutableSetOf<Pair<String, TripStep.Destination>>()

    // Per-network flow of favorites exposed by getFavoriteList()
    private val favoritesByNetworkFlow = mutableMapOf<String, MutableStateFlow<List<Favorite>>>()

    override suspend fun addFavorite(
        mobilityNetworkId: String,
        favoriteDestination: TripStep.Destination,
    ) {
        mutex.withLock {
            val key = mobilityNetworkId to favoriteDestination
            // if it's already there, keep the flow stable (idempotent add)
            if (favoritesKeyedByNetworkAndDest.add(key)) {
                val flow = favoritesByNetworkFlow.getOrPut(mobilityNetworkId) { MutableStateFlow(emptyList()) }
                val current = flow.value
                flow.value = current + toFavorite(favoriteDestination)
            }
        }
    }

    override suspend fun isFavoriteDestination(
        mobilityNetworkId: String,
        destination: TripStep.Destination,
    ): Boolean = mutex.withLock { (mobilityNetworkId to destination) in favoritesKeyedByNetworkAndDest }

    override fun getFavoriteList(mobilityNetworkId: String): Flow<List<Favorite>> =
        favoritesByNetworkFlow.getOrPut(mobilityNetworkId) { MutableStateFlow(emptyList()) }

    // --- Optional helpers for tests ---

    suspend fun clear() {
        mutex.withLock {
            favoritesKeyedByNetworkAndDest.clear()
            favoritesByNetworkFlow.values.forEach { it.value = emptyList() }
        }
    }

    /** Replace the emitted list for a network (useful for seeding scenarios). */
    suspend fun setFavoritesForNetwork(
        mobilityNetworkId: String,
        favorites: List<Favorite>,
    ) {
        mutex.withLock {
            val flow = favoritesByNetworkFlow.getOrPut(mobilityNetworkId) { MutableStateFlow(emptyList()) }
            flow.value = favorites
        }
    }
}
