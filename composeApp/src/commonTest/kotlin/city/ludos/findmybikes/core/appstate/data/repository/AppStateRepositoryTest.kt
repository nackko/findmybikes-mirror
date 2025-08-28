/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 26, 2025 by nackko.
 */

package city.ludos.findmybikes.core.appstate.data.repository

import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection
import city.ludos.findmybikes.fake.core.appstate.data.datasource.FakeInMemoryAppStateDataSource
import city.ludos.findmybikes.framework.network.ActiveNetworkRequestCounter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@OptIn(ExperimentalTime::class, ExperimentalCoroutinesApi::class)
class AppStateRepositoryTest {
    private fun newRepo(
        ds: FakeInMemoryAppStateDataSource = FakeInMemoryAppStateDataSource(),
        counter: ActiveNetworkRequestCounter = ActiveNetworkRequestCounter(),
        scope: CoroutineScope,
    ) = AppStateRepository(
        appStateDataSource = ds,
        cityBikEsRequestCounter = counter,
        scope = scope,
    )

    @Test
    fun `tabSelection flow emits default DESTINATION value`() =
        runTest {
            val repository = newRepo(scope = this)
            assertEquals(TabSelection.DESTINATION, repository.tabSelection.value)
        }

    @Test
    fun `tabSelection flow updates value when set`() =
        runTest {
            val repository = newRepo(scope = this)
            repository.setTabSelection(TabSelection.ORIGIN)
            assertEquals(TabSelection.ORIGIN, repository.tabSelection.value)
        }

    @Test
    fun `getMobilityNetworkListLastUpdated returns null when datasource has no value`() =
        runTest {
            val repository = newRepo(FakeInMemoryAppStateDataSource(initialValue = null), scope = this)
            val actual: Instant? = repository.getMobilityNetworkListLastUpdated()
            assertEquals(null, actual)
        }

    @Test
    fun `setMobilityNetworkListLastUpdatedAsNow stores epoch millis and get returns matching Instant`() =
        runTest {
            val fake = FakeInMemoryAppStateDataSource()
            val repository = newRepo(ds = fake, scope = this)

            repository.setMobilityNetworkListLastUpdatedAsNow()

            val storedMillis = fake.getMobilityNetworkListLastUpdated()
            assertNotNull(storedMillis)
            val expectedInstant = Instant.fromEpochMilliseconds(storedMillis)
            val actualInstant = repository.getMobilityNetworkListLastUpdated()
            assertEquals(expectedInstant, actualInstant)
        }

    @Test
    fun `mobilityNetworkStationListLastUpdated is null by default`() =
        runTest {
            val repository = newRepo(scope = this)
            advanceUntilIdle()
            assertEquals(null, repository.mobilityNetworkStationListLastUpdated.value)
        }

    @Test
    fun `setMobilityNetworkStationListLastUpdatedAsNow stores in datasource and updates flow`() =
        runTest {
            val fake = FakeInMemoryAppStateDataSource()
            val repository = newRepo(ds = fake, scope = this)

            advanceUntilIdle()
            repository.setMobilityNetworkStationListLastUpdatedAsNow()

            val storedMillis = fake.getMobilityNetworkStationListLastUpdated()
            assertNotNull(storedMillis)
            val expectedInstant = Instant.fromEpochMilliseconds(storedMillis)
            val flowInstant = repository.mobilityNetworkStationListLastUpdated.value
            assertEquals(expectedInstant.toEpochMilliseconds(), flowInstant?.toEpochMilliseconds())
        }

    @Test
    fun `mobilityNetworkStationListLastUpdated initializes from datasource on repository creation`() =
        runTest {
            val fake = FakeInMemoryAppStateDataSource()
            val presetMillis = 1_725_000_000_000L
            fake.setMobilityNetworkStationListLastUpdated(presetMillis)

            val repository = newRepo(ds = fake, scope = this)
            advanceUntilIdle()

            val expected = Instant.fromEpochMilliseconds(presetMillis)
            assertEquals(expected, repository.mobilityNetworkStationListLastUpdated.value)
        }

    @Test
    fun `isCityBikEsRequestInFlight mirrors ActiveNetworkRequestCounter`() =
        runTest {
            val counter = ActiveNetworkRequestCounter()
            val repository = newRepo(counter = counter, scope = this)

            // initial false
            assertFalse(repository.isCityBikEsRequestInFlight.first())

            // start one request
            counter.increase()
            advanceUntilIdle()
            assertTrue(repository.isCityBikEsRequestInFlight.first())

            // finish it
            counter.decrease()
            advanceUntilIdle()
            assertFalse(repository.isCityBikEsRequestInFlight.first())
        }
}
