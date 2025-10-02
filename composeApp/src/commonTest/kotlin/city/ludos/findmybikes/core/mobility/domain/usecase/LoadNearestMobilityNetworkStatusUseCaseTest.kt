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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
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
        setDetails: SetCurrentMobilityNetworkUseCase,
        refresh: RefreshMobilityNetworkStatusUseCase,
    ) = LoadNearestMobilityNetworkStatusUseCase(
        getLocationUseCase = locationRepo,
        getMobilityNetworkListUseCase = listUseCase,
        getNearestMobilityNetworkDetailsUseCase = nearest,
        setCurrentMobilityNetworkUseCase = setDetails,
        refreshMobilityNetworkStatusUseCase = refresh,
    )

    @Test
    fun `happy path sets current details, refreshes, and updates lastUpdated`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)
            try {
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
                        nowProvider = { Instant.fromEpochMilliseconds(0) },
                    )
                val listUseCase =
                    GetMobilityNetworkListUseCase(
                        mobilityRepository = mobilityRepo,
                        appStateRepository = appStateRepo,
                    )
                val setDetailsUseCase = SetCurrentMobilityNetworkUseCase(mobilityRepo)

                val refreshUseCase =
                    RefreshMobilityNetworkStatusUseCase(
                        mobilityRepository = mobilityRepo,
                        appStateRepository = appStateRepo,
                        scope = TestScope(dispatcher),
                    )

                val useCase =
                    makeUseCase(
                        locationUseCase,
                        listUseCase,
                        setDetails = setDetailsUseCase,
                        refresh = refreshUseCase,
                    )

                advanceUntilIdle()
                val result = useCase()

                assertTrue(result.isSuccess)

                val current = mobilityRepo.currentMobilityNetworkDetailsFlow.filterNotNull().first()
                assertNotNull(current)
                assertEquals("near", current.id)

                // New API: station list flow emits the actual list (not Result)
                val stationList = mobilityRepo.currentMobilityNetworkStationListFlow.first()
                assertTrue(stationList.isNotEmpty())

                // This checks the NETWORK LIST lastUpdated timestamp (set by GetMobilityNetworkListUseCase).
                val lastUpdated = appStateRepo.getMobilityNetworkListLastUpdated()
                assertEquals(Instant.fromEpochMilliseconds(0), lastUpdated)
            } finally {
                Dispatchers.resetMain()
            }
        }

    @Test
    fun `failure in network list yields failure and does not update lastUpdated`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)
            try {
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

                val refreshUseCase =
                    RefreshMobilityNetworkStatusUseCase(
                        mobilityRepository = mobilityRepo,
                        appStateRepository = appStateRepo,
                        scope = TestScope(dispatcher),
                    )

                val useCase =
                    makeUseCase(
                        locationUseCase,
                        listUseCase,
                        setDetails = SetCurrentMobilityNetworkUseCase(mobilityRepo),
                        refresh = refreshUseCase,
                    )

                val result = useCase()

                assertTrue(result.isFailure)
                val ex = result.exceptionOrNull()!!
                assertTrue(ex is RuntimeException)
                assertEquals(failure.message, ex.message)

                val lastUpdated = appStateRepo.getMobilityNetworkListLastUpdated()
                assertEquals(null, lastUpdated)
            } finally {
                Dispatchers.resetMain()
            }
        }

    @Test
    fun `empty network list results in EmptyLocationList and still updates lastUpdated due to success from repo`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)
            try {
                val locationUseCase =
                    GetUserOriginFlowUseCase(
                        FakeSuccessLocationRepository(Result.success(Coordinates(0.0, 0.0))),
                    )
                val mobilityRepo =
                    FakeSuccessMobilityRepository(
                        stationList = dummyMobilityNetworkMultipleStations().stationList,
                        networkList = emptyList(),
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

                val refreshUseCase =
                    RefreshMobilityNetworkStatusUseCase(
                        mobilityRepository = mobilityRepo,
                        appStateRepository = appStateRepo,
                        scope = TestScope(dispatcher),
                    )

                val useCase =
                    makeUseCase(
                        locationUseCase,
                        listUseCase,
                        setDetails = SetCurrentMobilityNetworkUseCase(mobilityRepo),
                        refresh = refreshUseCase,
                    )

                val result = useCase()

                assertTrue(result.isFailure)
                assertTrue(result.exceptionOrNull() is EmptyLocationList)

                // current details should remain null
                val current = mobilityRepo.currentMobilityNetworkDetailsFlow.first()
                assertEquals(null, current)

                val lastUpdated = appStateRepo.getMobilityNetworkListLastUpdated()
                assertEquals(Instant.fromEpochMilliseconds(0), lastUpdated)
            } finally {
                Dispatchers.resetMain()
            }
        }
}
