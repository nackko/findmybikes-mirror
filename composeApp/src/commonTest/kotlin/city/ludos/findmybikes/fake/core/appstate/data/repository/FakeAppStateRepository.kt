/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 26, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.core.appstate.data.repository

import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection
import city.ludos.findmybikes.core.domain.appstate.repository.AppStateRepositoryInterface
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@OptIn(ExperimentalTime::class)
internal class FakeEmptyAppStateRepository(
    initialTabSelection: TabSelection = TabSelection.DESTINATION,
    // Deterministic default to keep tests stable without extra wiring; override in tests as needed.
    private val nowProvider: () -> Instant = { Instant.fromEpochMilliseconds(0) },
) : AppStateRepositoryInterface {
    private val _tabSelection = MutableStateFlow(initialTabSelection)
    override val tabSelection: StateFlow<TabSelection> = _tabSelection.asStateFlow()

    private var mobilityNetworkListLastUpdated: Instant? = null

    override fun setTabSelection(tabSelection: TabSelection) {
        _tabSelection.value = tabSelection
    }

    @OptIn(ExperimentalTime::class)
    override suspend fun getMobilityNetworkListLastUpdated(): Instant? = mobilityNetworkListLastUpdated

    override suspend fun setMobilityNetworkListLastUpdatedAsNow() {
        mobilityNetworkListLastUpdated = nowProvider()
    }
}
