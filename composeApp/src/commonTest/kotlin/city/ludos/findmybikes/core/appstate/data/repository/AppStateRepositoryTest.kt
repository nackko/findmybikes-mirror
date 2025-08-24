/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 26, 2025 by nackko.
 */

package city.ludos.findmybikes.core.appstate.data.repository

import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection
import city.ludos.findmybikes.fake.core.appstate.data.datasource.FakeInMemoryAppStateDataSource
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

class AppStateRepositoryTest {
    @Test
    fun `tabSelection flow emits default DESTINATION value`() =
        runTest {
            val repository =
                AppStateRepository(
                    appStateDataSource = FakeInMemoryAppStateDataSource(),
                )
            assertEquals(TabSelection.DESTINATION, repository.tabSelection.value)
        }

    @Test
    fun `tabSelection flow updates value when set`() =
        runTest {
            val repository =
                AppStateRepository(
                    appStateDataSource = FakeInMemoryAppStateDataSource(),
                )

            repository.setTabSelection(TabSelection.ORIGIN)

            assertEquals(TabSelection.ORIGIN, repository.tabSelection.value)
        }

    @OptIn(ExperimentalTime::class)
    @Test
    fun `getMobilityNetworkListLastUpdated returns null when datasource has no value`() =
        runTest {
            val repository =
                AppStateRepository(
                    appStateDataSource = FakeInMemoryAppStateDataSource(initialValue = null),
                )

            val actual: Instant? = repository.getMobilityNetworkListLastUpdated()

            assertEquals(null, actual)
        }

    @OptIn(ExperimentalTime::class)
    @Test
    fun `setMobilityNetworkListLastUpdatedAsNow stores epoch millis and get returns matching Instant`() =
        runTest {
            val fake = FakeInMemoryAppStateDataSource()
            val repository = AppStateRepository(appStateDataSource = fake)

            // When
            repository.setMobilityNetworkListLastUpdatedAsNow()

            // Then: read what was stored in the datasource and compare to repository.get() mapped Instant
            val storedMillis = fake.getMobilityNetworkListLastUpdated()
            assertNotNull(storedMillis, "Datasource should have received and stored a timestamp")

            val expectedInstant = Instant.fromEpochMilliseconds(storedMillis)
            val actualInstant = repository.getMobilityNetworkListLastUpdated()

            assertEquals(expectedInstant, actualInstant, "Repository should map stored millis back to the same Instant")
        }
}
