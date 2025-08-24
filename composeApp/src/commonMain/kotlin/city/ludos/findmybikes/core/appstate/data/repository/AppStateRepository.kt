/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 26, 2025 by nackko.
 */

package city.ludos.findmybikes.core.appstate.data.repository

import city.ludos.findmybikes.core.appstate.data.datasource.AppStateDataSource
import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection
import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection.DESTINATION
import city.ludos.findmybikes.core.domain.appstate.repository.AppStateRepositoryInterface
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

class AppStateRepository(
    private val appStateDataSource: AppStateDataSource,
) : AppStateRepositoryInterface {
    private val _tabSelection: MutableStateFlow<TabSelection> = MutableStateFlow(DESTINATION)

    override val tabSelection: StateFlow<TabSelection> = _tabSelection

    override fun setTabSelection(tabSelection: TabSelection) {
        _tabSelection.value = tabSelection
    }

    @OptIn(ExperimentalTime::class)
    override suspend fun getMobilityNetworkListLastUpdated(): Instant? =
        appStateDataSource.getMobilityNetworkListLastUpdated()?.let { lastUpdatedEpochMillis ->
            Instant.fromEpochMilliseconds(epochMilliseconds = lastUpdatedEpochMillis)
        }

    @OptIn(ExperimentalTime::class)
    override suspend fun setMobilityNetworkListLastUpdatedAsNow() =
        appStateDataSource.setMobilityNetworkListLastUpdated(
            mobilityNetworkListLastUpdated = Clock.System.now().toEpochMilliseconds(),
        )
}
