/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 05, 2025 by nackko.
 */

package city.ludos.findmybikes.core.favorite.data.datasource

import city.ludos.findmybikes.core.domain.favorite.entity.Favorite
import city.ludos.findmybikes.core.domain.location.entity.Address
import kotlinx.coroutines.flow.Flow

interface FavoriteDataSource {
    fun <T> inTransaction(block: () -> T): T

    fun isFavoriteId(favoriteId: String): Flow<Boolean>

    fun getFavoriteById(favoriteId: String): Flow<Favorite?>

    fun getFavoriteListByMobilityNetwork(mobilityNetworkId: String): Flow<List<Favorite>>

    fun insertStationFavoriteBase(
        id: String,
        mobilityNetworkId: String,
    )

    fun insertStationFavoriteRef(
        baseId: String,
        stationId: String,
    )

    fun insertPlaceFavoriteBase(
        id: String,
        mobilityNetworkId: String,
    )

    fun insertPlaceFavoriteData(
        baseId: String,
        name: String,
        latitude: Double,
        longitude: Double,
        attributions: String,
        address: Address?,
    )

    fun insertAddressFavoriteBase(
        id: String,
        mobilityNetworkId: String,
    )

    fun insertAddressFavoriteData(
        baseId: String,
        latitude: Double,
        longitude: Double,
        address: Address,
    )

    fun updateFavoriteUiIndex(
        uiIndex: Int,
        favoriteId: String,
    )

    fun updateFavoriteDisplayName(
        displayName: String,
        favoriteId: String,
    )

    fun deleteFavorite(favoriteId: String)
}
