/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 14, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.originlist.ui.view

import city.ludos.findmybikes.core.location.domain.usecase.GetTripOriginStationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripOriginStationUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkIdFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetMobilityNetworkStatusFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetUserOriginFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.RefreshMobilityNetworkStatusUseCase
import city.ludos.findmybikes.fake.core.location.data.repository.FakeEmptyLocationRepository
import city.ludos.findmybikes.fake.core.location.data.repository.FakeSuccessLocationRepository
import city.ludos.findmybikes.fake.core.mobility.data.repository.FakeFailureMobilityRepository
import city.ludos.findmybikes.fake.core.mobility.data.repository.FakeSuccessMobilityRepository
import city.ludos.findmybikes.fake.core.mobility.domain.entity.dummyMobilityNetworkMultipleStations
import city.ludos.findmybikes.fake.core.mobility.domain.entity.dummyMobilityNetworkSingleStation
import city.ludos.findmybikes.fake.feature.originlist.data.FakeRowStylingStrategy
import city.ludos.findmybikes.feature.originlist.domain.usecase.GetRowStylingUseCase
import city.ludos.findmybikes.feature.originlist.ui.StationUiModel
import city.ludos.findmybikes.feature.originlist.view.OriginListUiState
import city.ludos.findmybikes.feature.originlist.view.OriginListViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class OriginListViewModelTest {
    @Test
    fun `uiState initial value matches default UiState`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val repoMobility = FakeSuccessMobilityRepository(dummyMobilityNetworkSingleStation())
            val getMobilityNetworkStatusFlowUseCase = GetMobilityNetworkStatusFlowUseCase(repoMobility)
            val refreshMobilityNetworkStatusUseCase = RefreshMobilityNetworkStatusUseCase(repoMobility)

            val fakeLocationRepo = FakeEmptyLocationRepository()
            val getTripOriginStationFlowUseCase = GetTripOriginStationFlowUseCase(fakeLocationRepo)
            val setTripOriginStationUseCase = SetTripOriginStationUseCase(fakeLocationRepo)

            val getUserOriginFlowUseCase = GetUserOriginFlowUseCase(fakeLocationRepo)
            val getRowStylingUseCase = GetRowStylingUseCase(FakeRowStylingStrategy())
            val getCurrentMobilityNetworkIdFlowUseCase = GetCurrentMobilityNetworkIdFlowUseCase(repoMobility)

            val vm =
                OriginListViewModel(
                    getCurrentMobilityNetworkIdFlowUseCase,
                    getMobilityNetworkStatusFlowUseCase,
                    refreshMobilityNetworkStatusUseCase,
                    getTripOriginStationFlowUseCase,
                    setTripOriginStationUseCase,
                    getUserOriginFlowUseCase,
                    getRowStylingUseCase,
                )

            // before any coroutines run, uiState should be the default
            assertEquals(
                expected = OriginListUiState(),
                actual = vm.uiState.value,
            )

            Dispatchers.resetMain()
        }

    @Test
    fun `uiState updates on success with single station`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val network = dummyMobilityNetworkSingleStation()
            val repoMobility = FakeSuccessMobilityRepository(network)
            val getMobilityNetworkStatusFlowUseCase = GetMobilityNetworkStatusFlowUseCase(repoMobility)
            val refreshMobilityNetworkStatusUseCase = RefreshMobilityNetworkStatusUseCase(repoMobility)

            val fakeLocationRepo = FakeSuccessLocationRepository()
            val getTripOriginStationFlowUseCase = GetTripOriginStationFlowUseCase(fakeLocationRepo)
            val setTripOriginStationUseCase = SetTripOriginStationUseCase(fakeLocationRepo)

            val getUserOriginFlowUseCase = GetUserOriginFlowUseCase(fakeLocationRepo)
            val getRowStylingUseCase = GetRowStylingUseCase(FakeRowStylingStrategy())
            val getCurrentMobilityNetworkIdFlowUseCase = GetCurrentMobilityNetworkIdFlowUseCase(repoMobility)

            val vm =
                OriginListViewModel(
                    getCurrentMobilityNetworkIdFlowUseCase,
                    getMobilityNetworkStatusFlowUseCase,
                    refreshMobilityNetworkStatusUseCase,
                    getTripOriginStationFlowUseCase,
                    setTripOriginStationUseCase,
                    getUserOriginFlowUseCase,
                    getRowStylingUseCase,
                )

            advanceUntilIdle()

            val expectedStationList =
                listOf(
                    StationUiModel(
                        walkDurationMinutes = "~6min",
                        name = "Station One",
                        id = "st-1",
                        vehicleCount = 5,
                    ),
                )
            assertEquals(
                expected =
                    OriginListUiState(
                        isProgressIndicatorVisible = false,
                        isRefreshing = false,
                        isErrorMessageVisible = false,
                        errorMessage = null,
                        selectedTripOriginId = null,
                        mobilityNetworkStationList = expectedStationList,
                    ),
                actual = vm.uiState.value,
            )

            Dispatchers.resetMain()
        }

    @Test
    fun `uiState updates on failure`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val ex = RuntimeException("Refresh failed")
            val repoMobility = FakeFailureMobilityRepository(ex)
            val getMobilityNetworkStatusFlowUseCase = GetMobilityNetworkStatusFlowUseCase(repoMobility)
            val refreshMobilityNetworkStatusUseCase = RefreshMobilityNetworkStatusUseCase(repoMobility)

            val fakeLocationRepo = FakeEmptyLocationRepository()
            val getTripOriginStationFlowUseCase = GetTripOriginStationFlowUseCase(fakeLocationRepo)
            val setTripOriginStationUseCase = SetTripOriginStationUseCase(fakeLocationRepo)
            val getUserOriginFlowUseCase = GetUserOriginFlowUseCase(FakeSuccessLocationRepository())
            val getRowStylingUseCase = GetRowStylingUseCase(FakeRowStylingStrategy())
            val getCurrentMobilityNetworkIdFlowUseCase = GetCurrentMobilityNetworkIdFlowUseCase(repoMobility)

            val vm =
                OriginListViewModel(
                    getCurrentMobilityNetworkIdFlowUseCase,
                    getMobilityNetworkStatusFlowUseCase,
                    refreshMobilityNetworkStatusUseCase,
                    getTripOriginStationFlowUseCase,
                    setTripOriginStationUseCase,
                    getUserOriginFlowUseCase,
                    getRowStylingUseCase,
                )

            // **LET INIT RUN** so the failure is observed before we refresh
            advanceUntilIdle()

            vm.onPullToRefresh()
            advanceUntilIdle()

            assertFalse(vm.uiState.value.isRefreshing)
            assertTrue(vm.uiState.value.isErrorMessageVisible)
            assertEquals("Refresh failed", vm.uiState.value.errorMessage)

            Dispatchers.resetMain()
        }

    @Test
    fun `onRowClick updates selectedStationId`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val network = dummyMobilityNetworkMultipleStations()
            val repoMobility = FakeSuccessMobilityRepository(network)
            val getStatus = GetMobilityNetworkStatusFlowUseCase(repoMobility)
            val refreshUse = RefreshMobilityNetworkStatusUseCase(repoMobility)

            val fakeLocationRepo = FakeSuccessLocationRepository()
            val getTripOriginFlowUse = GetTripOriginStationFlowUseCase(fakeLocationRepo)
            val setTripOriginUse = SetTripOriginStationUseCase(fakeLocationRepo)
            val getUserOriginFlowUseCase = GetUserOriginFlowUseCase(fakeLocationRepo)
            val getRowStylingUseCase = GetRowStylingUseCase(FakeRowStylingStrategy())
            val getCurrentMobilityNetworkIdFlowUseCase = GetCurrentMobilityNetworkIdFlowUseCase(repoMobility)

            val vm =
                OriginListViewModel(
                    getCurrentMobilityNetworkIdFlowUseCase,
                    getStatus,
                    refreshUse,
                    getTripOriginFlowUse,
                    setTripOriginUse,
                    getUserOriginFlowUseCase,
                    getRowStylingUseCase,
                )

            // let init & combine pipelines run
            advanceUntilIdle()
            assertEquals(null, vm.uiState.value.selectedTripOriginId)

            // click -> advance -> assert
            vm.onRowClick("st-2")
            advanceUntilIdle()
            assertEquals("st-2", vm.uiState.value.selectedTripOriginId)

            vm.onRowClick("st-1")
            advanceUntilIdle()
            assertEquals("st-1", vm.uiState.value.selectedTripOriginId)

            Dispatchers.resetMain()
        }

    @Test
    fun `onPullToRefresh sets refreshing and triggers reload`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val network = dummyMobilityNetworkMultipleStations()
            val repoMobility = FakeSuccessMobilityRepository(network)
            val getMobilityNetworkStatusFlowUseCase = GetMobilityNetworkStatusFlowUseCase(repoMobility)
            val refreshMobilityNetworkStatusUseCase = RefreshMobilityNetworkStatusUseCase(repoMobility)

            val fakeLocationRepo = FakeSuccessLocationRepository()
            val getTripOriginStationFlowUseCase = GetTripOriginStationFlowUseCase(fakeLocationRepo)
            val setTripOriginStationUseCase = SetTripOriginStationUseCase(fakeLocationRepo)

            val getUserOriginFlowUseCase = GetUserOriginFlowUseCase(fakeLocationRepo)
            val getRowStylingUseCase = GetRowStylingUseCase(FakeRowStylingStrategy())
            val getCurrentMobilityNetworkIdFlowUseCase = GetCurrentMobilityNetworkIdFlowUseCase(repoMobility)

            val vm =
                OriginListViewModel(
                    getCurrentMobilityNetworkIdFlowUseCase,
                    getMobilityNetworkStatusFlowUseCase,
                    refreshMobilityNetworkStatusUseCase,
                    getTripOriginStationFlowUseCase,
                    setTripOriginStationUseCase,
                    getUserOriginFlowUseCase,
                    getRowStylingUseCase,
                )

            advanceUntilIdle()
            assertFalse(vm.uiState.value.isRefreshing)
            assertEquals(null, vm.uiState.value.selectedTripOriginId)

            vm.onPullToRefresh()
            assertTrue(vm.uiState.value.isRefreshing)

            advanceUntilIdle()
            assertFalse(vm.uiState.value.isRefreshing)
            assertEquals(null, vm.uiState.value.selectedTripOriginId)

            Dispatchers.resetMain()
        }

    @Test
    fun `onPullToRefresh preserves selectedStationId during refresh`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val network = dummyMobilityNetworkMultipleStations()
            val repoMobility = FakeSuccessMobilityRepository(network)
            val getStatus = GetMobilityNetworkStatusFlowUseCase(repoMobility)
            val refreshUse = RefreshMobilityNetworkStatusUseCase(repoMobility)

            val fakeLocationRepo = FakeEmptyLocationRepository()
            val getTripOriginFlowUse = GetTripOriginStationFlowUseCase(fakeLocationRepo)
            val setTripOriginUse = SetTripOriginStationUseCase(fakeLocationRepo)
            val getUserOriginFlowUseCase = GetUserOriginFlowUseCase(fakeLocationRepo)
            val getRowStylingUseCase = GetRowStylingUseCase(FakeRowStylingStrategy())
            val getCurrentMobilityNetworkIdFlowUseCase = GetCurrentMobilityNetworkIdFlowUseCase(repoMobility)

            val vm =
                OriginListViewModel(
                    getCurrentMobilityNetworkIdFlowUseCase,
                    getStatus,
                    refreshUse,
                    getTripOriginFlowUse,
                    setTripOriginUse,
                    getUserOriginFlowUseCase,
                    getRowStylingUseCase,
                )

            // let init pipelines run
            advanceUntilIdle()

            // select station
            vm.onRowClick("st-3")
            // **now** let observeTripOrigin pick that up**
            advanceUntilIdle()

            assertEquals("st-3", vm.uiState.value.selectedTripOriginId)

            // pull to refresh
            vm.onPullToRefresh()
            advanceUntilIdle()

            // should still be “st-3”
            assertEquals("st-3", vm.uiState.value.selectedTripOriginId)

            Dispatchers.resetMain()
        }

    @Test
    fun `uiState updates on success with empty station list sets selectedStationId to null`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val networkWithEmptyStations = dummyMobilityNetworkSingleStation().copy(stationList = emptyList())
            val repoMobility = FakeSuccessMobilityRepository(networkWithEmptyStations)
            val getMobilityNetworkStatusFlowUseCase = GetMobilityNetworkStatusFlowUseCase(repoMobility)
            val refreshMobilityNetworkStatusUseCase = RefreshMobilityNetworkStatusUseCase(repoMobility)

            val fakeLocationRepo = FakeSuccessLocationRepository()
            val getTripOriginStationFlowUseCase = GetTripOriginStationFlowUseCase(fakeLocationRepo)
            val setTripOriginStationUseCase = SetTripOriginStationUseCase(fakeLocationRepo)

            val getUserOriginFlowUseCase = GetUserOriginFlowUseCase(fakeLocationRepo)
            val getRowStylingUseCase = GetRowStylingUseCase(FakeRowStylingStrategy())
            val getCurrentMobilityNetworkIdFlowUseCase = GetCurrentMobilityNetworkIdFlowUseCase(repoMobility)

            val vm =
                OriginListViewModel(
                    getCurrentMobilityNetworkIdFlowUseCase,
                    getMobilityNetworkStatusFlowUseCase,
                    refreshMobilityNetworkStatusUseCase,
                    getTripOriginStationFlowUseCase,
                    setTripOriginStationUseCase,
                    getUserOriginFlowUseCase,
                    getRowStylingUseCase,
                )

            advanceUntilIdle()

            assertEquals(
                expected =
                    OriginListUiState(
                        isProgressIndicatorVisible = false,
                        isRefreshing = false,
                        isErrorMessageVisible = false,
                        errorMessage = null,
                        selectedTripOriginId = null,
                        mobilityNetworkStationList = emptyList(),
                    ),
                actual = vm.uiState.value,
            )

            Dispatchers.resetMain()
        }
}
