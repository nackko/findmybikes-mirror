/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 04, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.originlist.view

import androidx.lifecycle.viewModelScope
import city.ludos.findmybikes.core.domain.list.usecase.GetRowStylingUseCase
import city.ludos.findmybikes.core.location.domain.entity.TripStep.Destination
import city.ludos.findmybikes.core.location.domain.usecase.Get20BestTripListUseCaseFlow
import city.ludos.findmybikes.core.location.domain.usecase.GetTripDestinationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripOriginStationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripOriginStationUseCase
import city.ludos.findmybikes.core.mobility.domain.entity.Station
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkDetailsFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkStationListFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetUserOriginFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.RefreshMobilityNetworkStatusUseCase
import city.ludos.findmybikes.fake.core.appstate.data.repository.FakeEmptyAppStateRepository
import city.ludos.findmybikes.fake.core.location.data.repository.FakeEmptyLocationRepository
import city.ludos.findmybikes.fake.core.location.data.repository.FakeSuccessLocationRepository
import city.ludos.findmybikes.fake.core.mobility.data.repository.FakeFailureMobilityRepository
import city.ludos.findmybikes.fake.core.mobility.data.repository.FakeSuccessMobilityRepository
import city.ludos.findmybikes.fake.core.mobility.domain.entity.dummyMobilityNetworkMultipleStations
import city.ludos.findmybikes.fake.core.mobility.domain.entity.dummyMobilityNetworkSingleStation
import city.ludos.findmybikes.fake.feature.originlist.data.FakeRowStylingStrategy
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalCoroutinesApi::class, ExperimentalTime::class)
class OriginListViewModelTest {
    private fun makeBaseDependencies(
        mobilityNetwork: List<Station>,
        userOriginSuccess: Boolean = true,
        destination: Destination? = null,
    ): OriginListViewModel {
        val mobilityRepo =
            FakeSuccessMobilityRepository(
                stationList = mobilityNetwork,
                networkList = emptyList(),
            )
        val appStateRepository = FakeEmptyAppStateRepository()
        val getCurrentMobilityNetworkDetailsFlowUseCase = GetCurrentMobilityNetworkDetailsFlowUseCase(mobilityRepo)
        val getCurrentMobilityNetworkStationListFlowUseCase = GetCurrentMobilityNetworkStationListFlowUseCase(mobilityRepo)
        val refreshMobilityNetworkStatusUseCase = RefreshMobilityNetworkStatusUseCase(mobilityRepo, appStateRepository)

        val tripOriginRepo = FakeEmptyLocationRepository()
        val getTripOriginStationFlowUseCase = GetTripOriginStationFlowUseCase(tripOriginRepo)
        val setTripOriginStationUseCase = SetTripOriginStationUseCase(tripOriginRepo)

        val userOriginRepo =
            if (userOriginSuccess) FakeSuccessLocationRepository() else FakeEmptyLocationRepository()
        val getUserOriginFlowUseCase = GetUserOriginFlowUseCase(userOriginRepo)

        val destinationRepo =
            if (destination != null) {
                FakeEmptyLocationRepository(initialDestination = destination)
            } else {
                FakeEmptyLocationRepository()
            }
        val getTripDestinationFlowUseCase = GetTripDestinationFlowUseCase(destinationRepo)

        val get20BestTripListUseCaseFlow =
            Get20BestTripListUseCaseFlow(
                getUserOriginFlowUseCase = getUserOriginFlowUseCase,
                getCurrentMobilityNetworkStationListFlowUseCase = getCurrentMobilityNetworkStationListFlowUseCase,
                getTripDestinationUseCase = getTripDestinationFlowUseCase,
                scope = TestScope(), // runTest scope will be bridged by construction below
            )

        val getRowStylingUseCase = GetRowStylingUseCase(FakeRowStylingStrategy())

        return OriginListViewModel(
            getCurrentMobilityNetworkDetailsFlowUseCase = getCurrentMobilityNetworkDetailsFlowUseCase,
            getCurrentMobilityNetworkStationListFlowUseCase = getCurrentMobilityNetworkStationListFlowUseCase,
            refreshMobilityNetworkStatusUseCase = refreshMobilityNetworkStatusUseCase,
            getTripOriginStationFlowUseCase = getTripOriginStationFlowUseCase,
            get20BestTripListUseCaseFlow = get20BestTripListUseCaseFlow,
            setTripOriginStationUseCase = setTripOriginStationUseCase,
            getUserOriginFlowUseCase = getUserOriginFlowUseCase,
            getTripDestinationUseCase = getTripDestinationFlowUseCase,
            getRowStylingUseCase = getRowStylingUseCase,
        )
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `uiState updates on success with single station and no destination`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            // arrange: user origin available, single station network, no destination => combine path
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkSingleStation().stationList,
                )
            val fakeAppStateRepository = FakeEmptyAppStateRepository()
            val getCurrentMobilityNetworkDetailsFlowUseCase = GetCurrentMobilityNetworkDetailsFlowUseCase(mobilityRepo)
            val getCurrentMobilityNetworkStationListFlowUseCase = GetCurrentMobilityNetworkStationListFlowUseCase(mobilityRepo)
            val refreshMobilityNetworkStatusUseCase = RefreshMobilityNetworkStatusUseCase(mobilityRepo, fakeAppStateRepository)

            val tripOriginRepo = FakeEmptyLocationRepository()
            val getTripOriginStationFlowUseCase = GetTripOriginStationFlowUseCase(tripOriginRepo)
            val setTripOriginStationUseCase = SetTripOriginStationUseCase(tripOriginRepo)

            val userOriginRepo = FakeSuccessLocationRepository()
            val getUserOriginFlowUseCase = GetUserOriginFlowUseCase(userOriginRepo)

            val destinationRepo = FakeEmptyLocationRepository() // no destination
            val getTripDestinationFlowUseCase = GetTripDestinationFlowUseCase(destinationRepo)

            val bestTripFlowUseCase =
                Get20BestTripListUseCaseFlow(
                    getUserOriginFlowUseCase = getUserOriginFlowUseCase,
                    getCurrentMobilityNetworkStationListFlowUseCase = getCurrentMobilityNetworkStationListFlowUseCase,
                    getTripDestinationUseCase = getTripDestinationFlowUseCase,
                    scope = backgroundScope, // tie to test lifecycle
                )

            val getRowStylingUseCase = GetRowStylingUseCase(FakeRowStylingStrategy())

            val vm =
                OriginListViewModel(
                    getCurrentMobilityNetworkDetailsFlowUseCase = getCurrentMobilityNetworkDetailsFlowUseCase,
                    getCurrentMobilityNetworkStationListFlowUseCase = getCurrentMobilityNetworkStationListFlowUseCase,
                    refreshMobilityNetworkStatusUseCase = refreshMobilityNetworkStatusUseCase,
                    getTripOriginStationFlowUseCase = getTripOriginStationFlowUseCase,
                    get20BestTripListUseCaseFlow = bestTripFlowUseCase,
                    setTripOriginStationUseCase = setTripOriginStationUseCase,
                    getUserOriginFlowUseCase = getUserOriginFlowUseCase,
                    getTripDestinationUseCase = getTripDestinationFlowUseCase,
                    getRowStylingUseCase = getRowStylingUseCase,
                )

            try {
                // allow pipelines to settle
                advanceUntilIdle()

                val state = vm.uiState.value
                val list = state.mobilityNetworkStationList

                // assert
                assertEquals(1, list.size, "Expected exactly one station in the UI model list")
                val item = list.first()
                assertEquals("st-1", item.id)
                assertEquals("Station One", item.name)
                assertTrue(item.availabilityCount >= 0)
                assertTrue(item.duration.isNotBlank(), "Expected duration to be non-empty")
                assertNull(state.selectedTripOriginId)
            } finally {
                vm.viewModelScope.cancel()
                Dispatchers.resetMain()
            }
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `onRowClick updates selectedTripOriginId`() =
        runTest {
            // Make viewModelScope run on the test scheduler so its coroutines can be advanced.
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)
            // Arrange
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                )
            val fakeAppStateRepository = FakeEmptyAppStateRepository()
            val getCurrentMobilityNetworkDetailsFlowUseCase = GetCurrentMobilityNetworkDetailsFlowUseCase(mobilityRepo)
            val getCurrentMobilityNetworkStationListFlowUseCase = GetCurrentMobilityNetworkStationListFlowUseCase(mobilityRepo)
            val refreshMobilityNetworkStatusUseCase = RefreshMobilityNetworkStatusUseCase(mobilityRepo, fakeAppStateRepository)

            val tripOriginRepo = FakeEmptyLocationRepository()
            val getTripOriginStationFlowUseCase = GetTripOriginStationFlowUseCase(tripOriginRepo)
            val setTripOriginStationUseCase = SetTripOriginStationUseCase(tripOriginRepo)

            val userOriginRepo = FakeSuccessLocationRepository()
            val getUserOriginFlowUseCase = GetUserOriginFlowUseCase(userOriginRepo)

            val destinationRepo = FakeEmptyLocationRepository() // no destination
            val getTripDestinationFlowUseCase = GetTripDestinationFlowUseCase(destinationRepo)

            val bestTripFlowUseCase =
                Get20BestTripListUseCaseFlow(
                    getUserOriginFlowUseCase = getUserOriginFlowUseCase,
                    getCurrentMobilityNetworkStationListFlowUseCase = getCurrentMobilityNetworkStationListFlowUseCase,
                    getTripDestinationUseCase = getTripDestinationFlowUseCase,
                    scope = backgroundScope, // use backgroundScope so it’s cleaned up automatically
                )

            val getRowStylingUseCase = GetRowStylingUseCase(FakeRowStylingStrategy())

            val vm =
                OriginListViewModel(
                    getCurrentMobilityNetworkDetailsFlowUseCase = getCurrentMobilityNetworkDetailsFlowUseCase,
                    getCurrentMobilityNetworkStationListFlowUseCase = getCurrentMobilityNetworkStationListFlowUseCase,
                    refreshMobilityNetworkStatusUseCase = refreshMobilityNetworkStatusUseCase,
                    getTripOriginStationFlowUseCase = getTripOriginStationFlowUseCase,
                    get20BestTripListUseCaseFlow = bestTripFlowUseCase,
                    setTripOriginStationUseCase = setTripOriginStationUseCase,
                    getUserOriginFlowUseCase = getUserOriginFlowUseCase,
                    getTripDestinationUseCase = getTripDestinationFlowUseCase,
                    getRowStylingUseCase = getRowStylingUseCase,
                )

            try {
                // let all initialization flows run
                advanceUntilIdle()

                // initially none selected
                assertNull(vm.uiState.value.selectedTripOriginId)

                // act: click on station "st-2"
                vm.onRowClick("st-2")
                advanceUntilIdle()
                assertEquals("st-2", vm.uiState.value.selectedTripOriginId)

                // act: click on station "st-1"
                vm.onRowClick("st-1")
                advanceUntilIdle()
                assertEquals("st-1", vm.uiState.value.selectedTripOriginId)
            } finally {
                // tear down long-lived coroutines to satisfy runTest
                vm.viewModelScope.cancel()
                Dispatchers.resetMain()
            }
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `onPullToRefresh sets refreshing and then clears it on success`() =
        runTest {
            // install test dispatcher as Main so viewModelScope uses it
            val testDispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(testDispatcher)

            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                )
            val fakeAppStateRepository = FakeEmptyAppStateRepository()
            val getCurrentMobilityNetworkDetailsFlowUseCase = GetCurrentMobilityNetworkDetailsFlowUseCase(mobilityRepo)
            val getCurrentMobilityNetworkStationListFlowUseCase = GetCurrentMobilityNetworkStationListFlowUseCase(mobilityRepo)
            val refreshMobilityNetworkStatusUseCase = RefreshMobilityNetworkStatusUseCase(mobilityRepo, fakeAppStateRepository)

            val tripOriginRepo = FakeEmptyLocationRepository()
            val getTripOriginStationFlowUseCase = GetTripOriginStationFlowUseCase(tripOriginRepo)
            val setTripOriginStationUseCase = SetTripOriginStationUseCase(tripOriginRepo)

            val userOriginRepo = FakeSuccessLocationRepository()
            val getUserOriginFlowUseCase = GetUserOriginFlowUseCase(userOriginRepo)

            val destinationRepo = FakeEmptyLocationRepository()
            val getTripDestinationFlowUseCase = GetTripDestinationFlowUseCase(destinationRepo)

            val bestTripFlowUseCase =
                Get20BestTripListUseCaseFlow(
                    getUserOriginFlowUseCase = getUserOriginFlowUseCase,
                    getCurrentMobilityNetworkStationListFlowUseCase = getCurrentMobilityNetworkStationListFlowUseCase,
                    getTripDestinationUseCase = getTripDestinationFlowUseCase,
                    scope = backgroundScope, // tie to test lifecycle
                )

            val getRowStylingUseCase = GetRowStylingUseCase(FakeRowStylingStrategy())

            val vm =
                OriginListViewModel(
                    getCurrentMobilityNetworkDetailsFlowUseCase = getCurrentMobilityNetworkDetailsFlowUseCase,
                    getCurrentMobilityNetworkStationListFlowUseCase = getCurrentMobilityNetworkStationListFlowUseCase,
                    refreshMobilityNetworkStatusUseCase = refreshMobilityNetworkStatusUseCase,
                    getTripOriginStationFlowUseCase = getTripOriginStationFlowUseCase,
                    get20BestTripListUseCaseFlow = bestTripFlowUseCase,
                    setTripOriginStationUseCase = setTripOriginStationUseCase,
                    getUserOriginFlowUseCase = getUserOriginFlowUseCase,
                    getTripDestinationUseCase = getTripDestinationFlowUseCase,
                    getRowStylingUseCase = getRowStylingUseCase,
                )

            // let any initial pipelines settle
            advanceUntilIdle()

            // before refresh
            assertFalse(vm.uiState.value.isRefreshing, "Expected not refreshing before pull-to-refresh")

            // trigger refresh
            vm.onPullToRefresh()
            // immediately reflects true
            assertTrue(vm.uiState.value.isRefreshing, "Expected isRefreshing==true immediately after onPullToRefresh()")

            // advance so the launched coroutine completes and clears the flag
            advanceUntilIdle()

            // now the flag should have been cleared
            assertFalse(vm.uiState.value.isRefreshing, "Expected isRefreshing==false after refresh completes")

            // cleanup
            vm.viewModelScope.cancel()
            Dispatchers.resetMain()
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `onPullToRefresh with failing mobility status ends with not refreshing`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            // arrange: mobility repo fails
            val mobilityRepo = FakeFailureMobilityRepository(RuntimeException("fail"))
            val fakeAppStateRepository = FakeEmptyAppStateRepository()
            val getCurrentMobilityNetworkDetailsFlowUseCase = GetCurrentMobilityNetworkDetailsFlowUseCase(mobilityRepo)
            val getCurrentMobilityNetworkStationListFlowUseCase = GetCurrentMobilityNetworkStationListFlowUseCase(mobilityRepo)
            val refreshMobilityNetworkStatusUseCase = RefreshMobilityNetworkStatusUseCase(mobilityRepo, fakeAppStateRepository)

            val tripOriginRepo = FakeEmptyLocationRepository()
            val getTripOriginStationFlowUseCase = GetTripOriginStationFlowUseCase(tripOriginRepo)
            val setTripOriginStationUseCase = SetTripOriginStationUseCase(tripOriginRepo)

            val userOriginRepo = FakeSuccessLocationRepository()
            val getUserOriginFlowUseCase = GetUserOriginFlowUseCase(userOriginRepo)

            val destinationRepo = FakeEmptyLocationRepository()
            val getTripDestinationFlowUseCase = GetTripDestinationFlowUseCase(destinationRepo)

            val bestTripFlowUseCase =
                Get20BestTripListUseCaseFlow(
                    getUserOriginFlowUseCase = getUserOriginFlowUseCase,
                    getCurrentMobilityNetworkStationListFlowUseCase = getCurrentMobilityNetworkStationListFlowUseCase,
                    getTripDestinationUseCase = getTripDestinationFlowUseCase,
                    scope = backgroundScope, // important to avoid uncompleted child jobs
                )

            val getRowStylingUseCase = GetRowStylingUseCase(FakeRowStylingStrategy())

            val vm =
                OriginListViewModel(
                    getCurrentMobilityNetworkDetailsFlowUseCase = getCurrentMobilityNetworkDetailsFlowUseCase,
                    getCurrentMobilityNetworkStationListFlowUseCase = getCurrentMobilityNetworkStationListFlowUseCase,
                    refreshMobilityNetworkStatusUseCase = refreshMobilityNetworkStatusUseCase,
                    getTripOriginStationFlowUseCase = getTripOriginStationFlowUseCase,
                    get20BestTripListUseCaseFlow = bestTripFlowUseCase,
                    setTripOriginStationUseCase = setTripOriginStationUseCase,
                    getUserOriginFlowUseCase = getUserOriginFlowUseCase,
                    getTripDestinationUseCase = getTripDestinationFlowUseCase,
                    getRowStylingUseCase = getRowStylingUseCase,
                )

            try {
                // act
                vm.onPullToRefresh()
                advanceUntilIdle()

                // assert
                assertFalse(vm.uiState.value.isRefreshing, "Expected refreshing to be cleared even on failure")
            } finally {
                vm.viewModelScope.cancel()
                Dispatchers.resetMain()
            }
        }
}
