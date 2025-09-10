/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 06, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.core.favorite.data.datasource

import city.ludos.findmybikes.core.domain.favorite.entity.Favorite
import city.ludos.findmybikes.core.domain.location.entity.Address
import city.ludos.findmybikes.core.favorite.data.datasource.FavoriteDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * In-memory FavoriteDataSource for tests.
 *
 * - Records all insert* calls so tests can verify what was written.
 * - Emits per-id presence via Flow<Boolean>.
 * - Emits per-network favorite lists via Flow<List<Favorite>>.
 * - No synchronization; just MutableStateFlow.
 */
internal class FakeFavoriteDataSource : FavoriteDataSource {
    // ---- Call recording structs (for assertions in tests) ----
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
        val address: Address?, // nullable per API
    )

    data class StationBase(
        val id: String,
        val networkId: String,
    )

    data class StationRef(
        val baseId: String,
        val stationId: String,
    )

    // ---- Recorded calls (public vals so tests can assert) ----
    val addressBases = mutableListOf<AddressBase>()
    val addressDatas = mutableListOf<AddressData>()
    val placeBases = mutableListOf<PlaceBase>()
    val placeDatas = mutableListOf<PlaceData>()
    val stationBases = mutableListOf<StationBase>()
    val stationRefs = mutableListOf<StationRef>()

    // ---- Flows ----
    // Per-favorite-id presence flow (true if present)
    private val presenceById: MutableMap<String, MutableStateFlow<Boolean>> = mutableMapOf()

    // Per-network favorites list flow
    private val favoritesByNetwork: MutableMap<String, MutableStateFlow<List<Favorite>>> = mutableMapOf()

    private fun presenceFlowFor(id: String): MutableStateFlow<Boolean> = presenceById.getOrPut(id) { MutableStateFlow(false) }

    private fun favoritesFlowFor(networkId: String): MutableStateFlow<List<Favorite>> =
        favoritesByNetwork.getOrPut(networkId) { MutableStateFlow(emptyList()) }

    // ---- API ----

    override fun <T> inTransaction(block: () -> T): T = block()

    override fun isFavoriteId(favoriteId: String): Flow<Boolean> = presenceFlowFor(favoriteId)

    override fun getFavoriteListByMobilityNetwork(mobilityNetworkId: String): Flow<List<Favorite>> = favoritesFlowFor(mobilityNetworkId)

    override fun insertStationFavoriteBase(
        id: String,
        mobilityNetworkId: String,
    ) {
        stationBases += StationBase(id, mobilityNetworkId)
        presenceFlowFor(id).value = true
        // Note: we don't synthesize a Favorite object here; tests can seed lists via setFavoritesForNetwork()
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
        presenceFlowFor(id).value = true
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
        presenceFlowFor(id).value = true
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

    // ---- Test helpers ----

    /** Replace (or seed) the emitted favorites list for a given network. */
    fun setFavoritesForNetwork(
        mobilityNetworkId: String,
        favorites: List<Favorite>,
    ) {
        favoritesFlowFor(mobilityNetworkId).value = favorites
    }

    /** Force presence for a given favorite id (useful when you don't call insert*Base). */
    fun setFavoriteIdPresent(
        favoriteId: String,
        present: Boolean,
    ) {
        presenceFlowFor(favoriteId).value = present
    }

    /** Clear all recorded state. */
    fun clearAll() {
        addressBases.clear()
        addressDatas.clear()
        placeBases.clear()
        placeDatas.clear()
        stationBases.clear()
        stationRefs.clear()
        presenceById.values.forEach { it.value = false }
        favoritesByNetwork.values.forEach { it.value = emptyList() }
        presenceById.clear()
        favoritesByNetwork.clear()
    }
}
