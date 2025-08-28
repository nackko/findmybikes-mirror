/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 23, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.core.appstate.data.datasource

import city.ludos.findmybikes.core.appstate.data.datasource.AppStateDataSource

internal class FakeInMemoryAppStateDataSource(
    initialValue: Long? = null,
) : AppStateDataSource {
    private var networksStored: Long? = initialValue
    private var stationsStored: Long? = null

    override suspend fun getMobilityNetworkListLastUpdated(): Long? = networksStored

    override suspend fun setMobilityNetworkListLastUpdated(mobilityNetworkListLastUpdated: Long) {
        networksStored = mobilityNetworkListLastUpdated
    }

    override suspend fun getMobilityNetworkStationListLastUpdated(): Long? = stationsStored

    override suspend fun setMobilityNetworkStationListLastUpdated(mobilityNetworkStationListLastUpdated: Long) {
        stationsStored = mobilityNetworkStationListLastUpdated
    }
}
