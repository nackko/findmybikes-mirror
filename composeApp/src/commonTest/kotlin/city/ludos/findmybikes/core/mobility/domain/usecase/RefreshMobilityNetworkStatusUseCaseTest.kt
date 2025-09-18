/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city
 *
 * Created on September 18, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.domain.usecase

import city.ludos.findmybikes.core.domain.appstate.repository.AppStateRepositoryInterface
import city.ludos.findmybikes.core.mobility.domain.repository.DataSource
import city.ludos.findmybikes.fake.core.appstate.data.repository.FakeEmptyAppStateRepository
import city.ludos.findmybikes.fake.core.mobility.data.repository.FakeFailureMobilityRepository
import city.ludos.findmybikes.fake.core.mobility.data.repository.FakeSuccessMobilityRepository
import city.ludos.findmybikes.fake.core.mobility.domain.entity.dummyMobilityNetworkDetailsList
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class, ExperimentalTime::class)
class RefreshMobilityNetworkStatusUseCaseTest {
    /**
     * Build a simple fake AppStateRepository backed by MutableStateFlows.
     * Optional fixed 'now' for deterministic timestamp assertions.
     */
    private fun newAppStateRepo(now: Instant? = null): AppStateRepositoryInterface =
        FakeEmptyAppStateRepository(
            // Sheet/tab defaults don't matter here
            initialTabSelection = city.ludos.findmybikes.core.domain.appstate.entity.TabSelection.DESTINATION,
            initialDestinationSheetVisibility = city.ludos.findmybikes.core.domain.appstate.entity.DestinationSheetVisibility.HIDDEN,
            nowProvider = { now ?: Instant.fromEpochMilliseconds(0) },
        )

    @Test
    fun `REMOTE refresh updates mobilityNetworkStationListLastUpdated`() =
        runTest {
            // Arrange a mobility repo that returns REMOTE on refresh and already has a current network set.
            val currentNetwork = dummyMobilityNetworkDetailsList().first()
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = emptyList(),
                    initialMobilityNetworkDetails = currentNetwork,
                    refreshOrigin = DataSource.REMOTE,
                )

            // Deterministic timestamp for assertion
            val fixedNow = Instant.fromEpochMilliseconds(1_777_777_777_000)
            val appStateRepo = newAppStateRepo(now = fixedNow)

            val getCurrentNetworkUseCase = GetCurrentMobilityNetworkDetailsFlowUseCase(repository = mobilityRepo)
            val useCase =
                RefreshMobilityNetworkStatusUseCase(
                    mobilityRepository = mobilityRepo,
                    appStateRepository = appStateRepo,
                    getCurrentMobilityNetworkDetailsFlowUseCase = getCurrentNetworkUseCase,
                )

            // Precondition
            assertNull(appStateRepo.mobilityNetworkStationListLastUpdated.value)

            // Act
            useCase(allowLocalData = false)
            advanceUntilIdle()

            // Assert
            val updated = appStateRepo.mobilityNetworkStationListLastUpdated.value
            assertNotNull(updated, "Expected station-list lastUpdated to be set after REMOTE refresh")
            assertEquals(fixedNow, updated)
        }

    @Test
    fun `LOCAL refresh does not update mobilityNetworkStationListLastUpdated`() =
        runTest {
            val currentNetwork = dummyMobilityNetworkDetailsList().first()
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = emptyList(),
                    initialMobilityNetworkDetails = currentNetwork,
                    refreshOrigin = DataSource.LOCAL, // LOCAL path should NOT bump timestamp
                )

            val appStateRepo = newAppStateRepo()

            val getCurrentNetworkUseCase = GetCurrentMobilityNetworkDetailsFlowUseCase(repository = mobilityRepo)
            val useCase =
                RefreshMobilityNetworkStatusUseCase(
                    mobilityRepository = mobilityRepo,
                    appStateRepository = appStateRepo,
                    getCurrentMobilityNetworkDetailsFlowUseCase = getCurrentNetworkUseCase,
                )

            assertNull(appStateRepo.mobilityNetworkStationListLastUpdated.value)

            useCase(allowLocalData = true)
            advanceUntilIdle()

            // Still null because origin was LOCAL
            assertNull(
                appStateRepo.mobilityNetworkStationListLastUpdated.value,
                "Expected station-list lastUpdated to remain null after LOCAL refresh",
            )
        }

    @Test
    fun `failure refresh does not update mobilityNetworkStationListLastUpdated`() =
        runTest {
            val mobilityRepo = FakeFailureMobilityRepository(exception = RuntimeException("boom"))

            // The use case pulls id from GetCurrentMobilityNetworkDetailsFlowUseCase(). Ensure it's set.
            val currentNetwork = dummyMobilityNetworkDetailsList().first()
            mobilityRepo.setCurrentMobilityNetworkDetails(currentNetwork)

            val appStateRepo = newAppStateRepo()

            val getCurrentNetworkUseCase = GetCurrentMobilityNetworkDetailsFlowUseCase(repository = mobilityRepo)
            val useCase =
                RefreshMobilityNetworkStatusUseCase(
                    mobilityRepository = mobilityRepo,
                    appStateRepository = appStateRepo,
                    getCurrentMobilityNetworkDetailsFlowUseCase = getCurrentNetworkUseCase,
                )

            assertNull(appStateRepo.mobilityNetworkStationListLastUpdated.value)

            // Act: repository will fail
            useCase(allowLocalData = false)
            advanceUntilIdle()

            // Assert: still null
            assertNull(
                appStateRepo.mobilityNetworkStationListLastUpdated.value,
                "Expected station-list lastUpdated to remain null on failure",
            )
        }
}
