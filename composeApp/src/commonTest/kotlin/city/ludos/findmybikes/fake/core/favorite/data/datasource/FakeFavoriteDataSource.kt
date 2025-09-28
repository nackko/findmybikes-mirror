/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025
 *
 * Created on July 26, 2025 by nackko.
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
 * - Emits per-id presence and Favorite via Flow.
 * - Emits per-network favorite lists via Flow<List<Favorite>>.
 * - Supports update/delete ops and keeps flows in sync.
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

    // Per-favorite-id Favorite flow (null when absent)
    private val favoriteById: MutableMap<String, MutableStateFlow<Favorite?>> = mutableMapOf()

    // Per-network favorites list flow
    private val favoritesByNetwork: MutableMap<String, MutableStateFlow<List<Favorite>>> = mutableMapOf()

    // Mapping to locate which network a favorite id belongs to (for updates/deletes)
    private val favoriteIdToNetworkId: MutableMap<String, String> = mutableMapOf()

    private fun presenceFlowFor(id: String): MutableStateFlow<Boolean> = presenceById.getOrPut(id) { MutableStateFlow(false) }

    private fun favoriteFlowFor(id: String): MutableStateFlow<Favorite?> = favoriteById.getOrPut(id) { MutableStateFlow(null) }

    private fun favoritesFlowFor(networkId: String): MutableStateFlow<List<Favorite>> =
        favoritesByNetwork.getOrPut(networkId) { MutableStateFlow(emptyList()) }

    // ---- API ----

    override fun <T> inTransaction(block: () -> T): T = block()

    override fun isFavoriteId(favoriteId: String): Flow<Boolean> = presenceFlowFor(favoriteId)

    override fun getFavoriteById(favoriteId: String): Flow<Favorite?> = favoriteFlowFor(favoriteId)

    override fun getFavoriteListByMobilityNetwork(mobilityNetworkId: String): Flow<List<Favorite>> = favoritesFlowFor(mobilityNetworkId)

    override fun insertStationFavoriteBase(
        id: String,
        mobilityNetworkId: String,
    ) {
        stationBases += StationBase(id, mobilityNetworkId)
        favoriteIdToNetworkId[id] = mobilityNetworkId
        presenceFlowFor(id).value = true
        // Leave favoriteFlowFor(id) as null until tests seed a concrete Favorite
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
        favoriteIdToNetworkId[id] = mobilityNetworkId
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
        favoriteIdToNetworkId[id] = mobilityNetworkId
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

    override fun updateFavoriteUiIndex(
        uiIndex: Int,
        favoriteId: String,
    ) {
        favoriteIdToNetworkId[favoriteId]?.let { networkId ->
            val flow = favoritesFlowFor(networkId)
            val list = flow.value
            val idx = list.indexOfFirst { it.id == favoriteId }
            if (idx >= 0) {
                val updated = list[idx].copy(uiIndex = uiIndex)
                flow.value = list.toMutableList().apply { this[idx] = updated }
                favoriteFlowFor(favoriteId).value = updated
            }
        }
    }

    override fun updateFavoriteDisplayName(
        displayName: String,
        favoriteId: String,
    ) {
        favoriteIdToNetworkId[favoriteId]?.let { networkId ->
            val flow = favoritesFlowFor(networkId)
            val list = flow.value
            val idx = list.indexOfFirst { it.id == favoriteId }
            if (idx >= 0) {
                val updated = list[idx].copy(displayName = displayName)
                flow.value = list.toMutableList().apply { this[idx] = updated }
                favoriteFlowFor(favoriteId).value = updated
            }
        }
    }

    override fun deleteFavorite(favoriteId: String) {
        favoriteIdToNetworkId.remove(favoriteId)?.let { networkId ->
            val flow = favoritesFlowFor(networkId)
            val list = flow.value
            val newList = list.filterNot { it.id == favoriteId }
            if (newList.size != list.size) {
                flow.value = newList
            }
        }
        presenceFlowFor(favoriteId).value = false
        favoriteFlowFor(favoriteId).value = null
    }

    // ---- Test helpers ----

    /** Replace (or seed) the emitted favorites list for a given network. */
    fun setFavoritesForNetwork(
        mobilityNetworkId: String,
        favorites: List<Favorite>,
    ) {
        val flow = favoritesFlowFor(mobilityNetworkId)
        val prevIds = flow.value.map { it.id }.toSet()
        val newIds = favorites.map { it.id }.toSet()

        // Update the list
        flow.value = favorites

        // Clear removed ids
        val removed = prevIds - newIds
        removed.forEach { id ->
            if (favoriteIdToNetworkId[id] == mobilityNetworkId) {
                favoriteIdToNetworkId.remove(id)
            }
            presenceFlowFor(id).value = false
            favoriteFlowFor(id).value = null
        }

        // Set new/updated ids
        favorites.forEach { fav ->
            favoriteIdToNetworkId[fav.id] = mobilityNetworkId
            presenceFlowFor(fav.id).value = true
            favoriteFlowFor(fav.id).value = fav
        }
    }

    /**
     * Upsert a single favorite by id into the given network and keep flows in sync.
     * (Pass a non-null Favorite to upsert; use [removeFavoriteById] to remove.)
     */
    fun setFavoriteForId(
        mobilityNetworkId: String,
        favorite: Favorite,
    ) {
        val listFlow = favoritesFlowFor(mobilityNetworkId)
        val list = listFlow.value.toMutableList()
        val idx = list.indexOfFirst { it.id == favorite.id }
        if (idx >= 0) list[idx] = favorite else list += favorite
        listFlow.value = list

        favoriteIdToNetworkId[favorite.id] = mobilityNetworkId
        presenceFlowFor(favorite.id).value = true
        favoriteFlowFor(favorite.id).value = favorite
    }

    /** Remove a single favorite by id regardless of network, and keep flows in sync. */
    fun removeFavoriteById(favoriteId: String) {
        favoriteIdToNetworkId.remove(favoriteId)?.let { networkId ->
            val flow = favoritesFlowFor(networkId)
            flow.value = flow.value.filterNot { it.id == favoriteId }
        }
        presenceFlowFor(favoriteId).value = false
        favoriteFlowFor(favoriteId).value = null
    }

    /** Force presence for a given favorite id (useful when you don't call insert*Base). */
    fun setFavoriteIdPresent(
        favoriteId: String,
        present: Boolean,
    ) {
        presenceFlowFor(favoriteId).value = present
        if (!present) {
            favoriteFlowFor(favoriteId).value = null
        }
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
        favoriteById.values.forEach { it.value = null }
        favoritesByNetwork.values.forEach { it.value = emptyList() }

        presenceById.clear()
        favoriteById.clear()
        favoritesByNetwork.clear()
        favoriteIdToNetworkId.clear()
    }
}
