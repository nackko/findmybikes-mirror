/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 05, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.database.favorite.data.datasource

import city.ludos.findmybikes.core.data.database.FindmybikesDatabase
import city.ludos.findmybikes.core.data.database.SelectAllFavorites
import city.ludos.findmybikes.core.domain.favorite.entity.Favorite
import city.ludos.findmybikes.core.favorite.data.datasource.FavoriteDataSource
import city.ludos.findmybikes.framework.database.favorite.data.toDomain

class SqlDelightFavoriteDataSource(
    private val database: FindmybikesDatabase,
    private val selectAllMapper: (SelectAllFavorites) -> Favorite = { dbFavorite ->
        dbFavorite.toDomain()
    },
) : FavoriteDataSource {
    override fun <T> inTransaction(block: () -> T) =
        database.transactionWithResult {
            block()
        }

    override fun isFavoriteDestination(favoriteId: String): Boolean =
        database.favoritesQueries.selectFavoriteById(id = favoriteId).executeAsOneOrNull() != null

    override fun getFavoriteListByMobilityNetwork(mobilityNetworkId: String) =
        database.favoritesQueries
            .selectAllFavorites(network_id = mobilityNetworkId)
            .executeAsList()
            .map { selectAllMapper(it) }

    override fun insertStationFavoriteBase(
        id: String,
        mobilityNetworkId: String,
    ) {
        database.favoritesQueries
            .insertStationFavoriteBase(
                id = id,
                network_id = mobilityNetworkId,
            )
    }

    override fun insertStationFavoriteRef(
        baseId: String,
        stationId: String,
    ) {
        database.favoritesQueries
            .insertStationFavoriteRef(
                base_id = baseId,
                station_id = stationId,
            )
    }

    override fun insertPlaceFavoriteBase(
        id: String,
        mobilityNetworkId: String,
    ) {
        database.favoritesQueries
            .insertPlaceFavoriteBase(
                id = id,
                network_id = mobilityNetworkId,
            )
    }

    override fun insertPlaceFavoriteData(
        baseId: String,
        name: String,
        latitude: Double,
        longitude: Double,
        attributions: String,
    ) {
        database.favoritesQueries
            .insertPlaceFavoriteData(
                base_id = baseId,
                name = name,
                latitude = latitude,
                longitude = longitude,
                attributions = attributions,
            )
    }

    override fun insertAddressFavoriteBase(
        id: String,
        mobilityNetworkId: String,
    ) {
        database.favoritesQueries
            .insertAddressFavoriteBase(
                id = id,
                network_id = mobilityNetworkId,
            )
    }

    override fun insertAddressFavoriteData(
        baseId: String,
        name: String,
        latitude: Double,
        longitude: Double,
    ) {
        database.favoritesQueries
            .insertAddressFavoriteData(
                base_id = baseId,
                name = name,
                latitude = latitude,
                longitude = longitude,
            )
    }
}
