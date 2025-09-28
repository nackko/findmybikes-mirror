/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 05, 2025 by nackko.
 */

package city.ludos.findmybikes.core.domain.favorite.repository

import city.ludos.findmybikes.core.domain.favorite.entity.Favorite
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.feature.destinationsheet.ui.component.FavoriteId
import kotlinx.coroutines.flow.Flow

interface FavoriteRepositoryInterface {
    suspend fun addFavorite(
        mobilityNetworkId: String,
        favoriteDestination: TripStep.Destination,
    )

    fun isFavoriteDestination(
        mobilityNetworkId: String,
        destination: TripStep.Destination,
    ): Flow<Boolean>

    fun getFavoriteList(mobilityNetworkId: String): Flow<List<Favorite>>

    fun getFavoriteById(favoriteId: String): Flow<Favorite?>

    suspend fun deleteFavorite(favoriteId: FavoriteId)

    suspend fun updateFavoriteDisplayName(
        displayName: String,
        favoriteId: FavoriteId,
    )

    suspend fun updateFavoriteUiIndex(
        uiIndex: Int,
        favoriteId: FavoriteId,
    )
}
