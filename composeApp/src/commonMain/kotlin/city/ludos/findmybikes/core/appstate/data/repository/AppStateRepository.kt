/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 26, 2025 by nackko.
 */

package city.ludos.findmybikes.core.appstate.data.repository

import city.ludos.findmybikes.core.appstate.data.datasource.AppStateDataSource
import city.ludos.findmybikes.core.appstate.data.datasource.DependencyDataSource
import city.ludos.findmybikes.core.domain.appstate.entity.Dependency
import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection
import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection.DESTINATION
import city.ludos.findmybikes.core.domain.appstate.repository.AppStateRepositoryInterface
import city.ludos.findmybikes.core.domain.favorite.entity.Favorite
import city.ludos.findmybikes.feature.destinationsheet.ui.component.FavoriteId
import city.ludos.findmybikes.framework.network.ActiveNetworkRequestCounter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted.Companion.Eagerly
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@OptIn(ExperimentalTime::class)
class AppStateRepository(
    private val appStateDataSource: AppStateDataSource,
    private val dependencyDataSource: DependencyDataSource,
    cityBikEsRequestCounter: ActiveNetworkRequestCounter,
    scope: CoroutineScope,
) : AppStateRepositoryInterface {
    override val isCityBikEsRequestInFlight: Flow<Boolean> = cityBikEsRequestCounter.isNetworkBusy

    private val _isFavoriteListInEditMode: MutableStateFlow<Boolean> = MutableStateFlow(false)

    override val isFavoriteListInEditMode: Flow<Boolean> = _isFavoriteListInEditMode

    private val _editingFavoriteId: MutableStateFlow<FavoriteId?> = MutableStateFlow(null)

    override val editingFavoriteId: Flow<FavoriteId?> = _editingFavoriteId

    override fun setIsFavoriteListInEditMode(isInEditMode: Boolean) {
        _isFavoriteListInEditMode.value = isInEditMode
    }

    override fun setEditingFavoriteId(favoriteId: FavoriteId?) {
        _editingFavoriteId.value = favoriteId
    }

    private val _pendingFavoriteChanges = MutableStateFlow<List<Favorite>?>(null)

    override fun getPendingFavoriteChanges(): Flow<List<Favorite>?> = _pendingFavoriteChanges

    override suspend fun setPendingFavoriteChanges(favoriteList: List<Favorite>) {
        _pendingFavoriteChanges.value = favoriteList
    }

    override suspend fun discardPendingFavoriteChanges() {
        _pendingFavoriteChanges.value = null
    }

    override suspend fun getDependencyList(): List<Dependency> = dependencyDataSource.fetchDependencies()

    override suspend fun getOdblLicense(): String = dependencyDataSource.fetchOdblLicense()

    override suspend fun getApache2License(): String = dependencyDataSource.fetchApache2License()

    override fun hasPendingFavoriteChanges(): Flow<Boolean> = _pendingFavoriteChanges.map { it != null }

    private val _tabSelection: MutableStateFlow<TabSelection> = MutableStateFlow(DESTINATION)

    override val tabSelection: Flow<TabSelection> = _tabSelection

    override fun setTabSelection(tabSelection: TabSelection) {
        _tabSelection.value = tabSelection
    }

    private val _isOriginStationFilterActive: MutableStateFlow<Boolean> = MutableStateFlow(false)

    override val isOriginStationFilterActive: Flow<Boolean> = _isOriginStationFilterActive

    override fun setOriginStationFilterActive(isActive: Boolean) {
        _isOriginStationFilterActive.value = isActive
    }

    override val mobilityNetworkStationListLastUpdated: StateFlow<Instant?> =
        appStateDataSource
            .getMobilityNetworkStationListLastUpdated()
            .map { epochMilliseconds ->
                epochMilliseconds?.let { _ -> Instant.fromEpochMilliseconds(epochMilliseconds) }
            }.stateIn(
                scope = scope,
                started = Eagerly,
                initialValue = null,
            )

    override suspend fun setMobilityNetworkStationListLastUpdatedAsNow() {
        val now = Clock.System.now()
        appStateDataSource.setMobilityNetworkStationListLastUpdated(
            mobilityNetworkStationListLastUpdated = now.toEpochMilliseconds(),
        )
    }

    override suspend fun getMobilityNetworkListLastUpdated(): Instant? =
        appStateDataSource.getMobilityNetworkListLastUpdated()?.let { lastUpdatedEpochMillis ->
            Instant.fromEpochMilliseconds(epochMilliseconds = lastUpdatedEpochMillis)
        }

    override suspend fun setMobilityNetworkListLastUpdatedAsNow() =
        appStateDataSource.setMobilityNetworkListLastUpdated(
            mobilityNetworkListLastUpdated = Clock.System.now().toEpochMilliseconds(),
        )
}
