/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 05, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.database.favorite.data.datasource

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOne
import app.cash.sqldelight.coroutines.mapToOneOrNull
import city.ludos.findmybikes.core.data.database.FindmybikesDatabase
import city.ludos.findmybikes.core.domain.favorite.entity.Favorite
import city.ludos.findmybikes.core.domain.location.entity.Address
import city.ludos.findmybikes.core.favorite.data.datasource.FavoriteDataSource
import city.ludos.findmybikes.framework.database.favorite.data.FavoriteDb
import city.ludos.findmybikes.framework.database.favorite.data.toDomain
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SqlDelightFavoriteDataSource(
    private val database: FindmybikesDatabase,
    private val scope: CoroutineScope,
    private val favoriteMapper: (FavoriteDb) -> Favorite = { dbFavorite ->
        dbFavorite.toDomain()
    },
) : FavoriteDataSource {
    override fun <T> inTransaction(block: () -> T) =
        database.transactionWithResult {
            block()
        }

    override fun isFavoriteId(favoriteId: String): Flow<Boolean> =
        database.favoritesQueries
            .selectFavoriteExistsById(id = favoriteId)
            .asFlow()
            .mapToOne(context = scope.coroutineContext)

    override fun getFavoriteById(favoriteId: String): Flow<Favorite?> =
        database.favoritesQueries
            .selectFavoriteById(id = favoriteId)
            .asFlow()
            .mapToOneOrNull(context = scope.coroutineContext)
            .map { favoriteDb ->
                favoriteDb?.toDomain()
            }

    override fun getFavoriteListByMobilityNetwork(mobilityNetworkId: String) =
        database.favoritesQueries
            .selectAllFavorites(network_id = mobilityNetworkId)
            .asFlow()
            .mapToList(context = scope.coroutineContext)
            .map { queryResult ->
                queryResult.map { favoriteDb -> favoriteMapper(favoriteDb) }
            }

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
        address: Address?,
    ) {
        database.favoritesQueries
            .insertPlaceFavoriteData(
                base_id = baseId,
                name = name,
                latitude = latitude,
                longitude = longitude,
                attributions = attributions,
                address = address,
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
        latitude: Double,
        longitude: Double,
        address: Address,
    ) {
        database.favoritesQueries
            .insertAddressFavoriteData(
                base_id = baseId,
                latitude = latitude,
                longitude = longitude,
                address = address,
            )
    }

    override fun updateFavoriteUiIndex(
        uiIndex: Int,
        favoriteId: String,
    ) {
        database.favoritesQueries
            .updateFavoriteUiOrderIndex(
                ui_order_index = uiIndex.toLong(),
                id = favoriteId,
            )
    }

    override fun updateFavoriteDisplayName(
        displayName: String,
        favoriteId: String,
    ) {
        database.favoritesQueries
            .updateFavoriteDisplayName(
                display_name = displayName,
                id = favoriteId,
            )
    }

    override fun deleteFavorite(favoriteId: String) {
        database.favoritesQueries
            .deleteFavorite(id = favoriteId)
    }
}
