/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 26, 2025 by nackko.
 */

package city.ludos.findmybikes.core.domain.appstate.repository

import city.ludos.findmybikes.core.domain.appstate.entity.Dependency
import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection
import city.ludos.findmybikes.core.domain.favorite.entity.Favorite
import city.ludos.findmybikes.feature.destinationsheet.ui.component.FavoriteId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@OptIn(ExperimentalTime::class)
interface AppStateRepositoryInterface {
    val isCityBikEsRequestInFlight: Flow<Boolean>

    val isFavoriteListInEditMode: Flow<Boolean>

    fun setIsFavoriteListInEditMode(isInEditMode: Boolean)

    val editingFavoriteId: Flow<FavoriteId?>

    fun setEditingFavoriteId(favoriteId: FavoriteId?)

    fun getPendingFavoriteChanges(): Flow<List<Favorite>?>

    suspend fun setPendingFavoriteChanges(favoriteList: List<Favorite>)

    suspend fun discardPendingFavoriteChanges()

    suspend fun getDependencyList(): List<Dependency>

    suspend fun getOdblLicense(): String

    suspend fun getApache2License(): String

    fun hasPendingFavoriteChanges(): Flow<Boolean>

    val tabSelection: Flow<TabSelection>

    fun setTabSelection(tabSelection: TabSelection)

    val isOriginStationFilterActive: Flow<Boolean>

    fun setOriginStationFilterActive(isActive: Boolean)

    val mobilityNetworkStationListLastUpdated: StateFlow<Instant?>

    suspend fun setMobilityNetworkStationListLastUpdatedAsNow()

    suspend fun getMobilityNetworkListLastUpdated(): Instant?

    suspend fun setMobilityNetworkListLastUpdatedAsNow()
}
