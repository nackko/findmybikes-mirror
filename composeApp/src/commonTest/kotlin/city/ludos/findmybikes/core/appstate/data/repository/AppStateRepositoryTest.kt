/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 26, 2025 by nackko.
 */

package city.ludos.findmybikes.core.appstate.data.repository

import city.ludos.findmybikes.core.domain.appstate.entity.DestinationSheetVisibility.EXPANDED
import city.ludos.findmybikes.core.domain.appstate.entity.DestinationSheetVisibility.HIDDEN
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

    // --------------------- Tab selection ---------------------

    @Test
    fun `tabSelection flow emits default DESTINATION value`() =
        runTest {
            val repository = newRepo(scope = backgroundScope)
            assertEquals(TabSelection.DESTINATION, repository.tabSelection.first())
        }

    @Test
    fun `tabSelection flow updates value when set`() =
        runTest {
            val repository = newRepo(scope = backgroundScope)
            repository.setTabSelection(TabSelection.ORIGIN)
            assertEquals(TabSelection.ORIGIN, repository.tabSelection.first())
        }

    // --------------------- Destination sheet visibility ---------------------

    @Test
    fun `destinationSheetVisibility defaults to Expanded and updates to Expanded then back to Hidden`() =
        runTest {
            val repository = newRepo(scope = backgroundScope)

            // Default should be Expanded
            assertEquals(EXPANDED, repository.destinationSheetVisibility.first())

            // Set to HIDDEN
            repository.setDestinationSheetVisibility(HIDDEN)
            assertEquals(HIDDEN, repository.destinationSheetVisibility.first())

            // Back to EXPANDED
            repository.setDestinationSheetVisibility(EXPANDED)
            assertEquals(EXPANDED, repository.destinationSheetVisibility.first())
        }

    @Test
    fun `destinationSheetVisibility persists across repository instances`() =
        runTest {
            val ds = FakeInMemoryAppStateDataSource()
            val repo1 = newRepo(ds = ds, scope = backgroundScope)
            repo1.setDestinationSheetVisibility(EXPANDED)

            val repo2 = newRepo(ds = ds, scope = backgroundScope)
            assertEquals(EXPANDED, repo2.destinationSheetVisibility.first())
        }

    // --------------------- Favorites edit mode ---------------------

    @Test
    fun `isFavoriteListInEditMode toggles via setter`() =
        runTest {
            val repository = newRepo(scope = backgroundScope)

            // default false
            assertFalse(repository.isFavoriteListInEditMode.first())

            repository.setIsFavoriteListInEditMode(true)
            assertTrue(repository.isFavoriteListInEditMode.first())

            repository.setIsFavoriteListInEditMode(false)
            assertFalse(repository.isFavoriteListInEditMode.first())
        }

    // --------------------- Mobility network last updated (list) ---------------------

    @Test
    fun `getMobilityNetworkListLastUpdated returns null when datasource has no value`() =
        runTest {
            val repository = newRepo(FakeInMemoryAppStateDataSource(initialValue = null), scope = backgroundScope)
            val actual: Instant? = repository.getMobilityNetworkListLastUpdated()
            assertEquals(null, actual)
        }

    @Test
    fun `setMobilityNetworkListLastUpdatedAsNow stores epoch millis and get returns matching Instant`() =
        runTest {
            val fake = FakeInMemoryAppStateDataSource()
            val repository = newRepo(ds = fake, scope = backgroundScope)

            repository.setMobilityNetworkListLastUpdatedAsNow()

            val storedMillis = fake.getMobilityNetworkListLastUpdated()
            assertNotNull(storedMillis)
            val expectedInstant = Instant.fromEpochMilliseconds(storedMillis)
            val actualInstant = repository.getMobilityNetworkListLastUpdated()
            assertEquals(expectedInstant, actualInstant)
        }

    @Test
    fun `setting MobilityNetworkListLastUpdated does not change StationListLastUpdated flow`() =
        runTest {
            val fake = FakeInMemoryAppStateDataSource()
            val repository = newRepo(ds = fake, scope = backgroundScope)

            // StationListLastUpdated starts null
            advanceUntilIdle()
            assertEquals(null, repository.mobilityNetworkStationListLastUpdated.value)

            // Update the list-level timestamp only
            repository.setMobilityNetworkListLastUpdatedAsNow()

            // StationListLastUpdated remains null
            advanceUntilIdle()
            assertEquals(null, repository.mobilityNetworkStationListLastUpdated.value)
        }

    // --------------------- Mobility network station list last updated (flow) ---------------------

    @Test
    fun `mobilityNetworkStationListLastUpdated is null by default`() =
        runTest {
            val repository = newRepo(scope = backgroundScope)
            advanceUntilIdle()
            assertEquals(null, repository.mobilityNetworkStationListLastUpdated.value)
        }

    @Test
    fun `setMobilityNetworkStationListLastUpdatedAsNow stores in datasource and updates flow`() =
        runTest {
            val fake = FakeInMemoryAppStateDataSource()
            val repository = newRepo(ds = fake, scope = backgroundScope)

            // Write to the datasource via the repository
            repository.setMobilityNetworkStationListLastUpdatedAsNow()

            // Read the raw stored millis from the fake (truth source)
            val storedMillis = fake.getMobilityNetworkStationListLastUpdated().first()
            assertNotNull(storedMillis)
            val expectedInstant = Instant.fromEpochMilliseconds(storedMillis)

            // Await the first non-null emission from the repo's StateFlow
            val flowInstant = repository.mobilityNetworkStationListLastUpdated.first { it != null }!!

            assertEquals(expectedInstant.toEpochMilliseconds(), flowInstant.toEpochMilliseconds())
        }

    @Test
    fun `mobilityNetworkStationListLastUpdated initializes from datasource on repository creation`() =
        runTest {
            val fake = FakeInMemoryAppStateDataSource()
            val presetMillis = 1_725_000_000_000L // 2024-08-30T06:40:00Z
            fake.setMobilityNetworkStationListLastUpdated(presetMillis)

            val repository = newRepo(ds = fake, scope = backgroundScope)

            val expected = Instant.fromEpochMilliseconds(presetMillis)
            // Await the first non-null emission instead of reading .value immediately
            val actual = repository.mobilityNetworkStationListLastUpdated.first { it != null }!!

            assertEquals(expected, actual)
        }

    // --------------------- Active network request counter mirroring ---------------------

    @Test
    fun `isCityBikEsRequestInFlight mirrors ActiveNetworkRequestCounter`() =
        runTest {
            val counter = ActiveNetworkRequestCounter()
            val repository = newRepo(counter = counter, scope = backgroundScope)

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

    @Test
    fun `isCityBikEsRequestInFlight remains true while counter greater than zero`() =
        runTest {
            val counter = ActiveNetworkRequestCounter()
            val repository = newRepo(counter = counter, scope = backgroundScope)

            // +2
            counter.increase()
            counter.increase()
            advanceUntilIdle()
            assertTrue(repository.isCityBikEsRequestInFlight.first())

            // -1 (still > 0)
            counter.decrease()
            advanceUntilIdle()
            assertTrue(repository.isCityBikEsRequestInFlight.first())

            // -1 (back to 0)
            counter.decrease()
            advanceUntilIdle()
            assertFalse(repository.isCityBikEsRequestInFlight.first())
        }
}
