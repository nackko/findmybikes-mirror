/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 25, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.domain.usecase

import city.ludos.findmybikes.core.domain.MobilityNetworkException.EmptyLocationList
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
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
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class LoadNearestMobilityNetworkStatusUseCaseTest {
    private fun makeUseCase(
        locationRepo: GetUserOriginFlowUseCase,
        listRepo: GetMobilityNetworkListUseCase,
        nearest: GetNearestMobilityNetworkIdUseCase = GetNearestMobilityNetworkIdUseCase(),
        setId: SetCurrentMobilityNetworkIdUseCase,
        refresh: RefreshMobilityNetworkStatusUseCase,
    ) = LoadNearestMobilityNetworkStatusUseCase(
        getLocationUseCase = locationRepo,
        getMobilityNetworkListUseCase = listRepo,
        getNearestMobilityNetworkIdUseCase = nearest,
        setCurrentMobilityNetworkIdUseCase = setId,
        refreshMobilityNetworkStatusUseCase = refresh,
    )

    @Test
    fun `happy path sets current id and refreshes`() =
        runTest {
            // arrange
            val dispatcher = StandardTestDispatcher(testScheduler)

            val coords = Coordinates(0.0, 0.0)
            // <-- wrap coords in Result.success(...) here:
            val locationUseCase =
                GetUserOriginFlowUseCase(
                    FakeSuccessLocationRepository(Result.success(coords)),
                )

            val netList = dummyNetworkList()
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    status = dummyMobilityNetworkSingleStation(),
                    networkList = netList,
                )
            val listUseCase = GetMobilityNetworkListUseCase(mobilityRepo)
            val setIdUseCase = SetCurrentMobilityNetworkIdUseCase(mobilityRepo)
            val refreshUseCase = RefreshMobilityNetworkStatusUseCase(mobilityRepo)
            val useCase =
                makeUseCase(
                    locationUseCase,
                    listUseCase,
                    setId = setIdUseCase,
                    refresh = refreshUseCase,
                )

            // act
            advanceUntilIdle()
            val result = useCase()

            // assert
            assertTrue(result.isSuccess)
            // nearest is "near"
            assertEquals("near", mobilityRepo.currentMobilityNetworkIdFlow.value!!)
            // refresh wrote the status again (success)
            assertTrue(mobilityRepo.statusFlow.value.isSuccess)
        }

    @Test
    fun `failure in network list yields failure`() =
        runTest {
            val locationUseCase =
                GetUserOriginFlowUseCase(
                    // <-- and here:
                    FakeSuccessLocationRepository(Result.success(Coordinates(0.0, 0.0))),
                )
            val failure = RuntimeException("no list")
            val mobilityRepo = FakeFailureMobilityRepository(failure)
            val listUseCase = GetMobilityNetworkListUseCase(mobilityRepo)
            val useCase =
                makeUseCase(
                    locationUseCase,
                    listUseCase,
                    setId = SetCurrentMobilityNetworkIdUseCase(mobilityRepo),
                    refresh = RefreshMobilityNetworkStatusUseCase(mobilityRepo),
                )

            val result = useCase()

            assertTrue(result.isFailure)
            val ex = result.exceptionOrNull()!!
            assertTrue(ex is RuntimeException)
            assertEquals(failure.message, ex.message)
        }

    @Test
    fun `empty network list throws EmptyLocationList`() =
        runTest {
            val locationUseCase =
                GetUserOriginFlowUseCase(
                    // <-- and here:
                    FakeSuccessLocationRepository(Result.success(Coordinates(0.0, 0.0))),
                )
            // a repo that returns an empty list
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    status = dummyMobilityNetworkMultipleStations(),
                    networkList = emptyList(),
                )
            val listUseCase = GetMobilityNetworkListUseCase(mobilityRepo)
            val useCase =
                makeUseCase(
                    locationUseCase,
                    listUseCase,
                    setId = SetCurrentMobilityNetworkIdUseCase(mobilityRepo),
                    refresh = RefreshMobilityNetworkStatusUseCase(mobilityRepo),
                )

            val result = useCase()

            assertTrue(result.isFailure)
            assertTrue(result.exceptionOrNull() is EmptyLocationList)
            // id remains null
            assertTrue(mobilityRepo.currentMobilityNetworkIdFlow.value == null)
        }
}
