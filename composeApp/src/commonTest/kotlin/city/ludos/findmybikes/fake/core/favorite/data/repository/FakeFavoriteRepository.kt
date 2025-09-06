/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city
 *
 * Created on September 07, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.core.favorite.data.repository

import city.ludos.findmybikes.core.domain.favorite.repository.FavoriteRepositoryInterface
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Simple in-memory favorite store for tests.
 */
class FakeFavoriteRepository : FavoriteRepositoryInterface {
    private val mutex = Mutex()
    private val favorites = mutableSetOf<Pair<String, TripStep.Destination>>()

    override suspend fun addFavorite(
        mobilityNetworkId: String,
        favoriteDestination: TripStep.Destination,
    ) {
        mutex.withLock { favorites += (mobilityNetworkId to favoriteDestination) }
    }

    override suspend fun isFavoriteDestination(
        mobilityNetworkId: String,
        destination: TripStep.Destination,
    ): Boolean =
        mutex.withLock {
            favorites.contains(mobilityNetworkId to destination)
        }

    // Optional helpers for tests
    suspend fun clear() = mutex.withLock { favorites.clear() }

    suspend fun contains(
        mobilityNetworkId: String,
        destination: TripStep.Destination,
    ) = mutex.withLock { favorites.contains(mobilityNetworkId to destination) }
}
