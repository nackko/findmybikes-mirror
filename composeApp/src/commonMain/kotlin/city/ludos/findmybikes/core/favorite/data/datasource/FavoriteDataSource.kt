/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 05, 2025 by nackko.
 */

package city.ludos.findmybikes.core.favorite.data.datasource

import city.ludos.findmybikes.core.domain.favorite.entity.Favorite

interface FavoriteDataSource {
    fun <T> inTransaction(block: () -> T): T

    fun isFavoriteDestination(favoriteId: String): Boolean

    fun getFavoriteListByMobilityNetwork(mobilityNetworkId: String): List<Favorite>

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
    )

    fun insertAddressFavoriteBase(
        id: String,
        mobilityNetworkId: String,
    )

    fun insertAddressFavoriteData(
        baseId: String,
        name: String,
        latitude: Double,
        longitude: Double,
    )
}
