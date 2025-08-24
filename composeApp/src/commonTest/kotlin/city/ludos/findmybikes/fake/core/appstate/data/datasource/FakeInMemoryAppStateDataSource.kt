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
    private var stored: Long? = initialValue

    override suspend fun getMobilityNetworkListLastUpdated(): Long? = stored

    override suspend fun setMobilityNetworkListLastUpdated(mobilityNetworkListLastUpdated: Long) {
        stored = mobilityNetworkListLastUpdated
    }
}
