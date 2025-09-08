/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 06, 2025 by nackko. (updated)
 */

package city.ludos.findmybikes.fake.core.favorite.data.datasource

import city.ludos.findmybikes.core.domain.favorite.entity.Favorite
import city.ludos.findmybikes.core.domain.location.entity.Address
import city.ludos.findmybikes.core.favorite.data.datasource.FavoriteDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

internal class FakeFavoriteDataSource : FavoriteDataSource {
    // --- Call recording structs (useful for verification in tests) ---
    data class AddressBase(
        val id: String,
        val networkId: String,
    )

    data class AddressData(
        val baseId: String,
        val latitude: Double,
        val longitude: Double,
        val address: Address,
    )

    data class PlaceBase(
        val id: String,
        val networkId: String,
    )

    data class PlaceData(
        val baseId: String,
        val name: String,
        val latitude: Double,
        val longitude: Double,
        val attributions: String,
        val address: Address?, // nullable per updated API
    )

    data class StationBase(
        val id: String,
        val networkId: String,
    )

    data class StationRef(
        val baseId: String,
        val stationId: String,
    )

    // --- Recorded calls ---
    val addressBases = mutableListOf<AddressBase>()
    val addressDatas = mutableListOf<AddressData>()

    val placeBases = mutableListOf<PlaceBase>()
    val placeDatas = mutableListOf<PlaceData>()

    val stationBases = mutableListOf<StationBase>()
    val stationRefs = mutableListOf<StationRef>()

    // Simple presence set to answer isFavoriteDestination()
    private val favoriteIds = mutableSetOf<String>()

    // Backing store for Flow<List<Favorite>> per mobility network
    private val favoritesByNetwork = mutableMapOf<String, MutableStateFlow<List<Favorite>>>()

    override fun <T> inTransaction(block: () -> T): T = block()

    override fun isFavoriteDestination(favoriteId: String): Boolean = favoriteId in favoriteIds

    override fun getFavoriteListByMobilityNetwork(mobilityNetworkId: String): Flow<List<Favorite>> =
        favoritesByNetwork.getOrPut(mobilityNetworkId) { MutableStateFlow(emptyList()) }

    override fun insertStationFavoriteBase(
        id: String,
        mobilityNetworkId: String,
    ) {
        stationBases += StationBase(id, mobilityNetworkId)
        favoriteIds += id
        // Note: we don't synthesize a Favorite here; tests may seed flows via setFavoritesForNetwork()
    }

    override fun insertStationFavoriteRef(
        baseId: String,
        stationId: String,
    ) {
        stationRefs += StationRef(baseId, stationId)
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
        address: Address?,
    ) {
        placeDatas +=
            PlaceData(
                baseId = baseId,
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
        addressBases += AddressBase(id, mobilityNetworkId)
        favoriteIds += id
    }

    override fun insertAddressFavoriteData(
        baseId: String,
        latitude: Double,
        longitude: Double,
        address: Address,
    ) {
        addressDatas +=
            AddressData(
                baseId = baseId,
                latitude = latitude,
                longitude = longitude,
                address = address,
            )
    }

    // --- Test helper: seed/replace the emitted favorites for a given network ---
    fun setFavoritesForNetwork(
        mobilityNetworkId: String,
        favorites: List<Favorite>,
    ) {
        favoritesByNetwork
            .getOrPut(mobilityNetworkId) { MutableStateFlow(emptyList()) }
            .value = favorites
    }
}
