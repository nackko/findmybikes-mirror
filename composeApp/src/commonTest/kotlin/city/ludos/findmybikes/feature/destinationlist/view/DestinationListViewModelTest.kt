/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 4, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationlist.view

import androidx.lifecycle.viewModelScope
import city.ludos.findmybikes.core.domain.list.usecase.GetRowStylingUseCase
import city.ludos.findmybikes.core.location.domain.usecase.Get20BestTripListUseCaseFlow
import city.ludos.findmybikes.core.location.domain.usecase.GetTripDestinationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripDestinationStationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripDestinationStationUseCase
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
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalCoroutinesApi::class, ExperimentalTime::class)
class DestinationListViewModelTest {
    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `uiState initial value matches default UiState when no destination and no destinationStation`() =
        runTest {
            val testDispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(testDispatcher)

            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkSingleStation().stationList,
                )
            val getCurrentMobilityNetworkDetailsFlowUseCase = GetCurrentMobilityNetworkDetailsFlowUseCase(mobilityRepo)
            val getCurrentMobilityNetworkStationListFlowUseCase = GetCurrentMobilityNetworkStationListFlowUseCase(mobilityRepo)
            val appStateRepo = FakeEmptyAppStateRepository()
            val refreshMobilityNetworkStatusUseCase = RefreshMobilityNetworkStatusUseCase(mobilityRepo, appStateRepo)

            val setTripDestinationStationRepo = FakeEmptyLocationRepository()
            val setTripDestinationStationUseCase = SetTripDestinationStationUseCase(setTripDestinationStationRepo)

            val destinationFlowRepo = FakeEmptyLocationRepository()
            val getTripDestinationFlowUseCase = GetTripDestinationFlowUseCase(destinationFlowRepo)
            val getTripDestinationStationFlowUseCase = GetTripDestinationStationFlowUseCase(setTripDestinationStationRepo)

            val userOriginRepo = FakeSuccessLocationRepository()
            val getUserOriginFlowUseCase = GetUserOriginFlowUseCase(userOriginRepo)

            val bestTripFlowUseCase =
                Get20BestTripListUseCaseFlow(
                    getUserOriginFlowUseCase = getUserOriginFlowUseCase,
                    getCurrentMobilityNetworkStationListFlowUseCase = getCurrentMobilityNetworkStationListFlowUseCase,
                    getTripDestinationUseCase = getTripDestinationFlowUseCase,
                    scope = backgroundScope,
                )

            val getRowStylingUseCase = GetRowStylingUseCase(FakeRowStylingStrategy())

            val vm =
                DestinationListViewModel(
                    getCurrentMobilityNetworkDetailsFlowUseCase = getCurrentMobilityNetworkDetailsFlowUseCase,
                    getCurrentMobilityNetworkStationListFlowUseCase = getCurrentMobilityNetworkStationListFlowUseCase,
                    refreshMobilityNetworkStatusUseCase = refreshMobilityNetworkStatusUseCase,
                    setTripDestinationStationUseCase = setTripDestinationStationUseCase,
                    get20BestTripListUseCaseFlow = bestTripFlowUseCase,
                    getTripDestinationUseCase = getTripDestinationFlowUseCase,
                    getTripDestinationStationUseCase = getTripDestinationStationFlowUseCase,
                    getRowStylingUseCase = getRowStylingUseCase,
                )

            try {
                assertEquals(
                    expected = OriginListUiState(),
                    actual = vm.uiState.value,
                )
            } finally {
                vm.viewModelScope.cancel()
                Dispatchers.resetMain()
            }
        }

    @Test
    fun `onRowClick updates selectedTripDestinationStationId`() =
        runTest {
            val testDispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(testDispatcher)

            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                )
            val getCurrentMobilityNetworkDetailsFlowUseCase = GetCurrentMobilityNetworkDetailsFlowUseCase(mobilityRepo)
            val getCurrentMobilityNetworkStationListFlowUseCase = GetCurrentMobilityNetworkStationListFlowUseCase(mobilityRepo)
            val appStateRepo = FakeEmptyAppStateRepository()
            val refreshMobilityNetworkStatusUseCase = RefreshMobilityNetworkStatusUseCase(mobilityRepo, appStateRepo)

            val setTripDestinationStationRepo = FakeEmptyLocationRepository()
            val setTripDestinationStationUseCase = SetTripDestinationStationUseCase(setTripDestinationStationRepo)
            val getTripDestinationStationFlowUseCase = GetTripDestinationStationFlowUseCase(setTripDestinationStationRepo)

            val destinationRepo = FakeEmptyLocationRepository()
            val getTripDestinationFlowUseCase = GetTripDestinationFlowUseCase(destinationRepo)

            val userOriginRepo = FakeSuccessLocationRepository()
            val getUserOriginFlowUseCase = GetUserOriginFlowUseCase(userOriginRepo)

            val bestTripFlowUseCase =
                Get20BestTripListUseCaseFlow(
                    getUserOriginFlowUseCase = getUserOriginFlowUseCase,
                    getCurrentMobilityNetworkStationListFlowUseCase = getCurrentMobilityNetworkStationListFlowUseCase,
                    getTripDestinationUseCase = getTripDestinationFlowUseCase,
                    scope = backgroundScope,
                )

            val getRowStylingUseCase = GetRowStylingUseCase(FakeRowStylingStrategy())

            val vm =
                DestinationListViewModel(
                    getCurrentMobilityNetworkDetailsFlowUseCase = getCurrentMobilityNetworkDetailsFlowUseCase,
                    getCurrentMobilityNetworkStationListFlowUseCase = getCurrentMobilityNetworkStationListFlowUseCase,
                    refreshMobilityNetworkStatusUseCase = refreshMobilityNetworkStatusUseCase,
                    setTripDestinationStationUseCase = setTripDestinationStationUseCase,
                    get20BestTripListUseCaseFlow = bestTripFlowUseCase,
                    getTripDestinationUseCase = getTripDestinationFlowUseCase,
                    getTripDestinationStationUseCase = getTripDestinationStationFlowUseCase,
                    getRowStylingUseCase = getRowStylingUseCase,
                )

            try {
                advanceUntilIdle()
                assertNull(vm.uiState.value.selectedTripDestinationStationId)

                vm.onRowClick("st-2")
                advanceUntilIdle()
                assertEquals("st-2", vm.uiState.value.selectedTripDestinationStationId)

                vm.onRowClick("st-1")
                advanceUntilIdle()
                assertEquals("st-1", vm.uiState.value.selectedTripDestinationStationId)
            } finally {
                vm.viewModelScope.cancel()
                Dispatchers.resetMain()
            }
        }

    @Test
    fun `onPullToRefresh sets refreshing and then clears it on success`() =
        runTest {
            val testDispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(testDispatcher)

            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                )
            val getCurrentMobilityNetworkDetailsFlowUseCase = GetCurrentMobilityNetworkDetailsFlowUseCase(mobilityRepo)
            val getCurrentMobilityNetworkStationListFlowUseCase = GetCurrentMobilityNetworkStationListFlowUseCase(mobilityRepo)
            val appStateRepo = FakeEmptyAppStateRepository()
            val refreshMobilityNetworkStatusUseCase = RefreshMobilityNetworkStatusUseCase(mobilityRepo, appStateRepo)

            val setTripDestinationStationRepo = FakeEmptyLocationRepository()
            val setTripDestinationStationUseCase = SetTripDestinationStationUseCase(setTripDestinationStationRepo)
            val getTripDestinationStationFlowUseCase = GetTripDestinationStationFlowUseCase(setTripDestinationStationRepo)

            val destinationRepo = FakeEmptyLocationRepository()
            val getTripDestinationFlowUseCase = GetTripDestinationFlowUseCase(destinationRepo)

            val userOriginRepo = FakeSuccessLocationRepository()
            val getUserOriginFlowUseCase = GetUserOriginFlowUseCase(userOriginRepo)

            val bestTripFlowUseCase =
                Get20BestTripListUseCaseFlow(
                    getUserOriginFlowUseCase = getUserOriginFlowUseCase,
                    getCurrentMobilityNetworkStationListFlowUseCase = getCurrentMobilityNetworkStationListFlowUseCase,
                    getTripDestinationUseCase = getTripDestinationFlowUseCase,
                    scope = backgroundScope,
                )

            val getRowStylingUseCase = GetRowStylingUseCase(FakeRowStylingStrategy())

            val vm =
                DestinationListViewModel(
                    getCurrentMobilityNetworkDetailsFlowUseCase = getCurrentMobilityNetworkDetailsFlowUseCase,
                    getCurrentMobilityNetworkStationListFlowUseCase = getCurrentMobilityNetworkStationListFlowUseCase,
                    refreshMobilityNetworkStatusUseCase = refreshMobilityNetworkStatusUseCase,
                    setTripDestinationStationUseCase = setTripDestinationStationUseCase,
                    get20BestTripListUseCaseFlow = bestTripFlowUseCase,
                    getTripDestinationUseCase = getTripDestinationFlowUseCase,
                    getTripDestinationStationUseCase = getTripDestinationStationFlowUseCase,
                    getRowStylingUseCase = getRowStylingUseCase,
                )

            try {
                advanceUntilIdle()
                assertFalse(vm.uiState.value.isRefreshing)

                vm.onPullToRefresh()
                assertTrue(vm.uiState.value.isRefreshing)
                advanceUntilIdle()
                assertFalse(vm.uiState.value.isRefreshing)
            } finally {
                vm.viewModelScope.cancel()
                Dispatchers.resetMain()
            }
        }

    @Test
    fun `onPullToRefresh with failing mobility status ends with not refreshing`() =
        runTest {
            val testDispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(testDispatcher)

            val mobilityRepo = FakeFailureMobilityRepository(RuntimeException("fail"))
            val getCurrentMobilityNetworkDetailsFlowUseCase = GetCurrentMobilityNetworkDetailsFlowUseCase(mobilityRepo)
            val getCurrentMobilityNetworkStationListFlowUseCase = GetCurrentMobilityNetworkStationListFlowUseCase(mobilityRepo)
            val appStateRepo = FakeEmptyAppStateRepository()
            val refreshMobilityNetworkStatusUseCase = RefreshMobilityNetworkStatusUseCase(mobilityRepo, appStateRepo)

            val setTripDestinationStationRepo = FakeEmptyLocationRepository()
            val setTripDestinationStationUseCase = SetTripDestinationStationUseCase(setTripDestinationStationRepo)
            val getTripDestinationStationFlowUseCase = GetTripDestinationStationFlowUseCase(setTripDestinationStationRepo)

            val destinationRepo = FakeEmptyLocationRepository()
            val getTripDestinationFlowUseCase = GetTripDestinationFlowUseCase(destinationRepo)

            val userOriginRepo = FakeSuccessLocationRepository()
            val getUserOriginFlowUseCase = GetUserOriginFlowUseCase(userOriginRepo)

            val bestTripFlowUseCase =
                Get20BestTripListUseCaseFlow(
                    getUserOriginFlowUseCase = getUserOriginFlowUseCase,
                    getCurrentMobilityNetworkStationListFlowUseCase = getCurrentMobilityNetworkStationListFlowUseCase,
                    getTripDestinationUseCase = getTripDestinationFlowUseCase,
                    scope = backgroundScope,
                )

            val getRowStylingUseCase = GetRowStylingUseCase(FakeRowStylingStrategy())

            val vm =
                DestinationListViewModel(
                    getCurrentMobilityNetworkDetailsFlowUseCase = getCurrentMobilityNetworkDetailsFlowUseCase,
                    getCurrentMobilityNetworkStationListFlowUseCase = getCurrentMobilityNetworkStationListFlowUseCase,
                    refreshMobilityNetworkStatusUseCase = refreshMobilityNetworkStatusUseCase,
                    setTripDestinationStationUseCase = setTripDestinationStationUseCase,
                    get20BestTripListUseCaseFlow = bestTripFlowUseCase,
                    getTripDestinationUseCase = getTripDestinationFlowUseCase,
                    getTripDestinationStationUseCase = getTripDestinationStationFlowUseCase,
                    getRowStylingUseCase = getRowStylingUseCase,
                )

            try {
                vm.onPullToRefresh()
                advanceUntilIdle()
                assertFalse(vm.uiState.value.isRefreshing)
            } finally {
                vm.viewModelScope.cancel()
                Dispatchers.resetMain()
            }
        }
}
