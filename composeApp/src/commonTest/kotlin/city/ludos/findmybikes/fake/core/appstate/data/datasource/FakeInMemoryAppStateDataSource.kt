/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 23, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.core.appstate.data.datasource

import city.ludos.findmybikes.core.appstate.data.datasource.AppStateDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

internal class FakeInMemoryAppStateDataSource(
    initialValue: Long? = null,
) : AppStateDataSource {
    private var networksStored: Long? = initialValue
    private val stationsStoredFlow = MutableStateFlow<Long?>(null)

    override suspend fun getMobilityNetworkListLastUpdated(): Long? = networksStored

    override suspend fun setMobilityNetworkListLastUpdated(mobilityNetworkListLastUpdated: Long) {
        networksStored = mobilityNetworkListLastUpdated
    }

    override fun getMobilityNetworkStationListLastUpdated(): Flow<Long?> = stationsStoredFlow

    override suspend fun setMobilityNetworkStationListLastUpdated(mobilityNetworkStationListLastUpdated: Long) {
        stationsStoredFlow.value = mobilityNetworkStationListLastUpdated
    }
}
