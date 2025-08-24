/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 25, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.domain.usecase

import city.ludos.findmybikes.core.domain.MobilityNetworkException.EmptyLocationList
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.fake.core.appstate.data.repository.FakeEmptyAppStateRepository
import city.ludos.findmybikes.fake.core.location.data.repository.FakeSuccessLocationRepository
import city.ludos.findmybikes.fake.core.mobility.data.repository.FakeFailureMobilityRepository
import city.ludos.findmybikes.fake.core.mobility.data.repository.FakeSuccessMobilityRepository
import city.ludos.findmybikes.fake.core.mobility.domain.entity.dummyMobilityNetworkMultipleStations
import city.ludos.findmybikes.fake.core.mobility.domain.entity.dummyMobilityNetworkSingleStation
import city.ludos.findmybikes.fake.core.mobility.domain.entity.dummyNetworkList
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class, ExperimentalTime::class)
class LoadNearestMobilityNetworkStatusUseCaseTest {
    private fun makeUseCase(
        locationRepo: GetUserOriginFlowUseCase,
        listUseCase: GetMobilityNetworkListUseCase,
        nearest: GetNearestMobilityNetworkDetailsUseCase = GetNearestMobilityNetworkDetailsUseCase(),
        setDetails: SetCurrentMobilityNetworkDetailsUseCase,
        refresh: RefreshMobilityNetworkStatusUseCase,
    ) = LoadNearestMobilityNetworkStatusUseCase(
        getLocationUseCase = locationRepo,
        getMobilityNetworkListUseCase = listUseCase,
        getNearestMobilityNetworkDetailsUseCase = nearest,
        setCurrentMobilityNetworkDetailsUseCase = setDetails,
        refreshMobilityNetworkStatusUseCase = refresh,
    )

    @Test
    fun `happy path sets current details, refreshes, and updates lastUpdated`() =
        runTest {
            // arrange
            val dispatcher = StandardTestDispatcher(testScheduler) // keep same style even if unused

            val coords = Coordinates(0.0, 0.0)
            val locationUseCase =
                GetUserOriginFlowUseCase(
                    FakeSuccessLocationRepository(Result.success(coords)),
                )

            val netList = dummyNetworkList()
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkSingleStation().stationList,
                    networkList = netList,
                )
            val appStateRepo =
                FakeEmptyAppStateRepository(
                    nowProvider = { Instant.fromEpochMilliseconds(0) }, // deterministic
                )
            val listUseCase =
                GetMobilityNetworkListUseCase(
                    mobilityRepository = mobilityRepo,
                    appStateRepository = appStateRepo,
                )
            val setDetailsUseCase = SetCurrentMobilityNetworkDetailsUseCase(mobilityRepo)
            val refreshUseCase = RefreshMobilityNetworkStatusUseCase(mobilityRepo)
            val useCase =
                makeUseCase(
                    locationUseCase,
                    listUseCase,
                    setDetails = setDetailsUseCase,
                    refresh = refreshUseCase,
                )

            // act
            advanceUntilIdle()
            val result = useCase()

            // assert
            assertTrue(result.isSuccess)

            val current = mobilityRepo.currentMobilityNetworkDetailsFlow.value
            assertNotNull(current)
            assertEquals("near", current.id) // nearest network is "near"

            // refresh wrote the station list result (success)
            assertTrue(mobilityRepo.currentMobilityNetworkStationListFlow.value.isSuccess)

            // new behavior: lastUpdated is set by GetMobilityNetworkListUseCase on success
            val lastUpdated = appStateRepo.getMobilityNetworkListLastUpdated()
            assertEquals(Instant.fromEpochMilliseconds(0), lastUpdated)
        }

    @Test
    fun `failure in network list yields failure and does not update lastUpdated`() =
        runTest {
            val locationUseCase =
                GetUserOriginFlowUseCase(
                    FakeSuccessLocationRepository(Result.success(Coordinates(0.0, 0.0))),
                )
            val failure = RuntimeException("no list")
            val mobilityRepo = FakeFailureMobilityRepository(failure)
            val appStateRepo =
                FakeEmptyAppStateRepository(
                    nowProvider = { Instant.fromEpochMilliseconds(0) },
                )
            val listUseCase =
                GetMobilityNetworkListUseCase(
                    mobilityRepository = mobilityRepo,
                    appStateRepository = appStateRepo,
                )
            val useCase =
                makeUseCase(
                    locationUseCase,
                    listUseCase,
                    setDetails = SetCurrentMobilityNetworkDetailsUseCase(mobilityRepo),
                    refresh = RefreshMobilityNetworkStatusUseCase(mobilityRepo),
                )

            val result = useCase()

            assertTrue(result.isFailure)
            val ex = result.exceptionOrNull()!!
            assertTrue(ex is RuntimeException)
            assertEquals(failure.message, ex.message)

            // lastUpdated should remain null on failure
            val lastUpdated = appStateRepo.getMobilityNetworkListLastUpdated()
            assertEquals(null, lastUpdated)
        }

    @Test
    fun `empty network list results in EmptyLocationList and still updates lastUpdated due to success from repo`() =
        runTest {
            val locationUseCase =
                GetUserOriginFlowUseCase(
                    FakeSuccessLocationRepository(Result.success(Coordinates(0.0, 0.0))),
                )
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                    networkList = emptyList(), // repo succeeds with empty list
                )
            val appStateRepo =
                FakeEmptyAppStateRepository(
                    nowProvider = { Instant.fromEpochMilliseconds(0) },
                )
            val listUseCase =
                GetMobilityNetworkListUseCase(
                    mobilityRepository = mobilityRepo,
                    appStateRepository = appStateRepo,
                )
            val useCase =
                makeUseCase(
                    locationUseCase,
                    listUseCase,
                    setDetails = SetCurrentMobilityNetworkDetailsUseCase(mobilityRepo),
                    refresh = RefreshMobilityNetworkStatusUseCase(mobilityRepo),
                )

            val result = useCase()

            assertTrue(result.isFailure)
            assertTrue(result.exceptionOrNull() is EmptyLocationList)
            // details remain null
            assertTrue(mobilityRepo.currentMobilityNetworkDetailsFlow.value == null)

            // The list use case calls setMobilityNetworkListLastUpdatedAsNow() on any success,
            // even when the list is empty.
            val lastUpdated = appStateRepo.getMobilityNetworkListLastUpdated()
            assertEquals(Instant.fromEpochMilliseconds(0), lastUpdated)
        }
}
