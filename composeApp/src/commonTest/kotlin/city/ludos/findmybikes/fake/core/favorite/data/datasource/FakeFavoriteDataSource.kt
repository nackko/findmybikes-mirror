/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 06, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.core.favorite.data.datasource

import city.ludos.findmybikes.core.domain.favorite.entity.Favorite
import city.ludos.findmybikes.core.favorite.data.datasource.FavoriteDataSource

internal class FakeFavoriteDataSource : FavoriteDataSource {
    // Records for verification
    data class AddressBase(
        val id: String,
        val networkId: String,
    )

    data class AddressData(
        val baseId: String,
        val name: String,
        val lat: Double,
        val lon: Double,
    )

    data class PlaceBase(
        val id: String,
        val networkId: String,
    )

    data class PlaceData(
        val baseId: String,
        val name: String,
        val lat: Double,
        val lon: Double,
        val attributions: String,
    )

    data class StationBase(
        val id: String,
        val networkId: String,
    )

    data class StationRef(
        val baseId: String,
        val stationId: String,
    )

    val addressBases = mutableListOf<AddressBase>()
    val addressDatas = mutableListOf<AddressData>()

    val placeBases = mutableListOf<PlaceBase>()
    val placeDatas = mutableListOf<PlaceData>()

    val stationBases = mutableListOf<StationBase>()
    val stationRefs = mutableListOf<StationRef>()

    // Simple presence set to answer isFavoriteDestination()
    private val favoriteIds = mutableSetOf<String>()

    override fun <T> inTransaction(block: () -> T): T = block()

    override fun insertAddressFavoriteBase(
        id: String,
        mobilityNetworkId: String,
    ) {
        addressBases += AddressBase(id, mobilityNetworkId)
        favoriteIds += id
    }

    override fun insertAddressFavoriteData(
        baseId: String,
        name: String,
        latitude: Double,
        longitude: Double,
    ) {
        addressDatas += AddressData(baseId, name, latitude, longitude)
    }

    override fun insertPlaceFavoriteBase(
        id: String,
        mobilityNetworkId: String,
    ) {
        placeBases += PlaceBase(id, mobilityNetworkId)
        favoriteIds += id
    }

    override fun insertPlaceFavoriteData(
        baseId: String,
        name: String,
        latitude: Double,
        longitude: Double,
        attributions: String,
    ) {
        placeDatas += PlaceData(baseId, name, latitude, longitude, attributions)
    }

    override fun insertStationFavoriteBase(
        id: String,
        mobilityNetworkId: String,
    ) {
        stationBases += StationBase(id, mobilityNetworkId)
        favoriteIds += id
    }

    override fun insertStationFavoriteRef(
        baseId: String,
        stationId: String,
    ) {
        stationRefs += StationRef(baseId, stationId)
    }

    override fun isFavoriteDestination(favoriteId: String): Boolean = favoriteId in favoriteIds

    override fun getFavoriteListByMobilityNetwork(mobilityNetworkId: String): List<Favorite> {
        TODO("Not yet implemented")
    }
}
