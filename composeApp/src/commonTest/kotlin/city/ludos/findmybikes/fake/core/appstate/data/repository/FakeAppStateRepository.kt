/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025
 *
 * Created on July 26, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.core.appstate.data.repository

import city.ludos.findmybikes.core.domain.appstate.entity.Dependency
import city.ludos.findmybikes.core.domain.appstate.entity.DestinationSheetVisibility
import city.ludos.findmybikes.core.domain.appstate.entity.DestinationSheetVisibility.HIDDEN
import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection
import city.ludos.findmybikes.core.domain.appstate.repository.AppStateRepositoryInterface
import city.ludos.findmybikes.core.domain.favorite.entity.Favorite
import city.ludos.findmybikes.feature.destinationsheet.ui.component.FavoriteId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@OptIn(ExperimentalTime::class)
internal class FakeEmptyAppStateRepository(
    initialTabSelection: TabSelection = TabSelection.DESTINATION,
    initialDestinationSheetVisibility: DestinationSheetVisibility = HIDDEN,
    private val nowProvider: () -> Instant = { Instant.fromEpochMilliseconds(0) },
) : AppStateRepositoryInterface {
    // ---- CityBikEs network activity -------------------------------------------------------------
    private val _isCityBikEsRequestInFlight = MutableStateFlow(false)
    override val isCityBikEsRequestInFlight: Flow<Boolean> = _isCityBikEsRequestInFlight.asStateFlow()

    /** Test helper to toggle the "busy" flag. */
    fun setNetworkBusy(value: Boolean) {
        _isCityBikEsRequestInFlight.value = value
    }

    // ---- Favorites edit mode --------------------------------------------------------------------
    private val _isFavoriteListInEditMode = MutableStateFlow(false)
    override val isFavoriteListInEditMode: Flow<Boolean> = _isFavoriteListInEditMode.asStateFlow()

    override fun setIsFavoriteListInEditMode(isInEditMode: Boolean) {
        _isFavoriteListInEditMode.value = isInEditMode
    }

    // Currently edited favorite id (nullable when none)
    private val _editingFavoriteId = MutableStateFlow<FavoriteId?>(null)
    override val editingFavoriteId: Flow<FavoriteId?> = _editingFavoriteId.asStateFlow()

    override fun setEditingFavoriteId(favoriteId: FavoriteId?) {
        _editingFavoriteId.value = favoriteId
    }

    // ---- Pending favorite changes ---------------------------------------------------------------
    private val _pendingFavoriteChanges = MutableStateFlow<List<Favorite>?>(null)

    override fun getPendingFavoriteChanges(): Flow<List<Favorite>?> = _pendingFavoriteChanges.asStateFlow()

    override suspend fun setPendingFavoriteChanges(favoriteList: List<Favorite>) {
        _pendingFavoriteChanges.value = favoriteList
    }

    override suspend fun discardPendingFavoriteChanges() {
        _pendingFavoriteChanges.value = null
    }

    override suspend fun getDependencyList(): List<Dependency> = emptyList()

    override suspend fun getOdblLicense(): String = ""

    override suspend fun getApache2License(): String = ""

    override fun hasPendingFavoriteChanges(): Flow<Boolean> = _pendingFavoriteChanges.map { it != null }

    // ---- Tab selection --------------------------------------------------------------------------
    private val _tabSelection = MutableStateFlow(initialTabSelection)
    override val tabSelection: Flow<TabSelection> = _tabSelection.asStateFlow()

    override fun setTabSelection(tabSelection: TabSelection) {
        _tabSelection.value = tabSelection
    }

    // ---- Origin station filter activity ---------------------------------------------------------
    private val _isOriginStationFilterActive = MutableStateFlow(false)
    override val isOriginStationFilterActive: Flow<Boolean> = _isOriginStationFilterActive.asStateFlow()

    override fun setOriginStationFilterActive(isActive: Boolean) {
        _isOriginStationFilterActive.value = isActive
    }

    // ---- "Last updated" instants ----------------------------------------------------------------
    private val _mobilityNetworkStationListLastUpdated = MutableStateFlow<Instant?>(null)
    override val mobilityNetworkStationListLastUpdated: StateFlow<Instant?> =
        _mobilityNetworkStationListLastUpdated.asStateFlow()

    override suspend fun setMobilityNetworkStationListLastUpdatedAsNow() {
        _mobilityNetworkStationListLastUpdated.value = nowProvider()
    }

    private var mobilityNetworkListLastUpdated: Instant? = null

    override suspend fun getMobilityNetworkListLastUpdated(): Instant? = mobilityNetworkListLastUpdated

    override suspend fun setMobilityNetworkListLastUpdatedAsNow() {
        mobilityNetworkListLastUpdated = nowProvider()
    }
}
