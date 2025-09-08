/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 05, 2025 by nackko.
 */

package city.ludos.findmybikes.core.favorite.data.repository

import city.ludos.findmybikes.core.domain.favorite.entity.Favorite
import city.ludos.findmybikes.core.domain.favorite.repository.FavoriteRepositoryInterface
import city.ludos.findmybikes.core.domain.location.entity.toCompleteDisplayString
import city.ludos.findmybikes.core.favorite.data.datasource.FavoriteDataSource
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import kotlinx.coroutines.flow.Flow

class FavoriteRepository(
    private val favoriteDataSource: FavoriteDataSource,
) : FavoriteRepositoryInterface {
    override suspend fun addFavorite(
        mobilityNetworkId: String,
        favoriteDestination: TripStep.Destination,
    ) = when (favoriteDestination) {
        is TripStep.Destination.DestinationAddress -> {
            val favoriteId =
                favoriteDestination.generateFavoriteId(
                    mobilityNetworkId = mobilityNetworkId,
                )
            favoriteDataSource.inTransaction {
                favoriteDataSource.insertAddressFavoriteBase(
                    id = favoriteId,
                    mobilityNetworkId = mobilityNetworkId,
                )
                favoriteDataSource.insertAddressFavoriteData(
                    baseId = favoriteId,
                    latitude = favoriteDestination.coordinates.latitude,
                    longitude = favoriteDestination.coordinates.longitude,
                    address = favoriteDestination.address,
                )
            }
        }
        is TripStep.Destination.DestinationPlace -> {
            val favoriteId =
                favoriteDestination.generateFavoriteId(
                    mobilityNetworkId = mobilityNetworkId,
                )

            favoriteDataSource.inTransaction {
                favoriteDataSource.insertPlaceFavoriteBase(
                    id = favoriteId,
                    mobilityNetworkId = mobilityNetworkId,
                )
                favoriteDataSource.insertPlaceFavoriteData(
                    baseId = favoriteId,
                    name = favoriteDestination.name,
                    latitude = favoriteDestination.coordinates.latitude,
                    longitude = favoriteDestination.coordinates.longitude,
                    address = favoriteDestination.address,
                    attributions = "None",
                )
            }
        }
        is TripStep.Destination.DestinationStation -> {
            val favoriteId =
                favoriteDestination.generateFavoriteId(
                    mobilityNetworkId = mobilityNetworkId,
                )
            favoriteDataSource.inTransaction {
                favoriteDataSource.insertStationFavoriteBase(
                    id = favoriteId,
                    mobilityNetworkId = mobilityNetworkId,
                )
                favoriteDataSource.insertStationFavoriteRef(
                    baseId = favoriteId,
                    stationId = favoriteDestination.stationId,
                )
            }
        }
    }

    override suspend fun isFavoriteDestination(
        mobilityNetworkId: String,
        destination: TripStep.Destination,
    ): Boolean =
        favoriteDataSource
            .isFavoriteDestination(destination.generateFavoriteId(mobilityNetworkId = mobilityNetworkId))

    override fun getFavoriteList(mobilityNetworkId: String): Flow<List<Favorite>> =
        favoriteDataSource.getFavoriteListByMobilityNetwork(
            mobilityNetworkId = mobilityNetworkId,
        )
}

fun TripStep.Destination.generateFavoriteId(mobilityNetworkId: String) =
    when (this) {
        is TripStep.Destination.DestinationAddress -> {
            "${ADDRESS_FAVORITE_ID_PREFIX}${mobilityNetworkId}_" +
                address
                    .toCompleteDisplayString()
                    .lowercase()
                    .trim()
                    .hashCode()
                    .toString(16)
        }
        is TripStep.Destination.DestinationPlace -> {
            "${PLACE_FAVORITE_ID_PREFIX}${mobilityNetworkId}_" +
                name
                    .lowercase()
                    .trim()
                    .hashCode()
                    .toString(16) + "_" +
                address
                    ?.toCompleteDisplayString()
                    ?.lowercase()
                    .orEmpty()
                    .trim()
                    .hashCode()
                    .toString(16)
        }
        is TripStep.Destination.DestinationStation -> {
            "${STATION_FAVORITE_ID_PREFIX}${mobilityNetworkId}_$stationId"
        }
    }

private const val ADDRESS_FAVORITE_ID_PREFIX = "ADDRESS_"
private const val PLACE_FAVORITE_ID_PREFIX = "PLACE_"
private const val STATION_FAVORITE_ID_PREFIX = "STATION_"
