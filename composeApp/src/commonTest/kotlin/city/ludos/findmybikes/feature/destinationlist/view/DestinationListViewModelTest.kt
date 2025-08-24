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
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class DestinationListViewModelTest {
    private lateinit var previousMain: kotlinx.coroutines.CoroutineDispatcher

    @BeforeTest
    fun setUp() {
        // nothing here; each test sets its own Main dispatcher
    }

    @AfterTest
    fun tearDown() {
        // ensure we reset in case a test forgot
        Dispatchers.resetMain()
    }

    @Test
    fun `uiState initial value matches default UiState when no destination and no destinationStation`() =
        runTest {
            val testDispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(testDispatcher)

            // arrange: mobility status succeeds, but no destination and no destinationStation
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkSingleStation().stationList,
                )
            val getCurrentMobilityNetworkDetailsFlowUseCase = GetCurrentMobilityNetworkDetailsFlowUseCase(mobilityRepo)
            val getCurrentMobilityNetworkStationListFlowUseCase = GetCurrentMobilityNetworkStationListFlowUseCase(mobilityRepo)
            val refreshMobilityNetworkStatusUseCase = RefreshMobilityNetworkStatusUseCase(mobilityRepo)

            val setTripDestinationStationRepo = FakeEmptyLocationRepository()
            val setTripDestinationStationUseCase = SetTripDestinationStationUseCase(setTripDestinationStationRepo)

            val destinationFlowRepo = FakeEmptyLocationRepository() // no destination
            val getTripDestinationFlowUseCase = GetTripDestinationFlowUseCase(destinationFlowRepo)
            val getTripDestinationStationFlowUseCase = GetTripDestinationStationFlowUseCase(setTripDestinationStationRepo)

            // user origin is needed for best-trip flow but destination is null, so best-trip should be gated off
            val userOriginRepo = FakeSuccessLocationRepository()
            val getUserOriginFlowUseCase = GetUserOriginFlowUseCase(userOriginRepo)

            val bestTripFlowUseCase =
                Get20BestTripListUseCaseFlow(
                    getUserOriginFlowUseCase = getUserOriginFlowUseCase,
                    getCurrentMobilityNetworkStationListFlowUseCase = getCurrentMobilityNetworkStationListFlowUseCase,
                    getTripDestinationUseCase = getTripDestinationFlowUseCase,
                    scope = backgroundScope, // tie to test lifecycle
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
                // before any emission, should be default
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

            // arrange: mobility + no special preconditions (we only need station list to exist)
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                )
            val getCurrentMobilityNetworkDetailsFlowUseCase = GetCurrentMobilityNetworkDetailsFlowUseCase(mobilityRepo)
            val getCurrentMobilityNetworkStationListFlowUseCase = GetCurrentMobilityNetworkStationListFlowUseCase(mobilityRepo)
            val refreshMobilityNetworkStatusUseCase = RefreshMobilityNetworkStatusUseCase(mobilityRepo)

            val setTripDestinationStationRepo = FakeEmptyLocationRepository()
            val setTripDestinationStationUseCase = SetTripDestinationStationUseCase(setTripDestinationStationRepo)
            val getTripDestinationStationFlowUseCase = GetTripDestinationStationFlowUseCase(setTripDestinationStationRepo)

            // no destination needed for this test (best-trip path gated off)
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

                // initially null
                assertNull(vm.uiState.value.selectedTripDestinationStationId)

                // pick a station from the mobility network (e.g., "st-2")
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
            val refreshMobilityNetworkStatusUseCase = RefreshMobilityNetworkStatusUseCase(mobilityRepo)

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
                assertFalse(vm.uiState.value.isRefreshing, "Expected not refreshing before pull-to-refresh")

                vm.onPullToRefresh()
                // immediate reflection
                assertTrue(vm.uiState.value.isRefreshing, "Expected isRefreshing true immediately after onPullToRefresh()")
                advanceUntilIdle()
                assertFalse(vm.uiState.value.isRefreshing, "Expected isRefreshing false after refresh completes")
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
            val refreshMobilityNetworkStatusUseCase = RefreshMobilityNetworkStatusUseCase(mobilityRepo)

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
                assertFalse(vm.uiState.value.isRefreshing, "Expected isRefreshing false even when refresh fails")
            } finally {
                vm.viewModelScope.cancel()
                Dispatchers.resetMain()
            }
        }
}
