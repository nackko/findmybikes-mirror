/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 14, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.vehiclelist.ui.view

import androidx.compose.ui.graphics.Color.Companion.Black
import androidx.compose.ui.graphics.Color.Companion.Gray
import androidx.compose.ui.graphics.Color.Companion.White
import app.cash.turbine.test
import city.ludos.findmybikes.core.common.LocationUpdateException
import city.ludos.findmybikes.core.common.LocationUpdateException.NoTracking
import city.ludos.findmybikes.core.common.entity.Coordinates
import city.ludos.findmybikes.core.mobility.domain.usecase.GetLocationFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetMobilityNetworkStatusUseCase
import city.ludos.findmybikes.fake.core.mobility.data.repository.FakeEmptyLocationRepository
import city.ludos.findmybikes.fake.core.mobility.data.repository.FakeFailureLocationRepository
import city.ludos.findmybikes.fake.core.mobility.data.repository.FakeFailureMobilityRepository
import city.ludos.findmybikes.fake.core.mobility.data.repository.FakeSuccessLocationRepository
import city.ludos.findmybikes.fake.core.mobility.data.repository.FakeSuccessMobilityRepository
import city.ludos.findmybikes.fake.core.mobility.domain.entity.dummyMobilityNetworkMultipleStations
import city.ludos.findmybikes.fake.core.mobility.domain.entity.dummyMobilityNetworkSingleStation
import city.ludos.findmybikes.fake.feature.vehiclelist.data.FakeRowStylingStrategy
import city.ludos.findmybikes.feature.vehiclelist.domain.usecase.GetRowStylingUseCase
import city.ludos.findmybikes.feature.vehiclelist.ui.StationUiModel
import city.ludos.findmybikes.feature.vehiclelist.view.VehicleListUiEvent
import city.ludos.findmybikes.feature.vehiclelist.view.VehicleListUiState
import city.ludos.findmybikes.feature.vehiclelist.view.VehicleListViewModel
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
class VehicleListViewModelTest {
    @Test
    fun `uiState initial value matches default UiState`() =
        runTest {
            // Use a StandardTestDispatcher so the init coroutine is queued, not run immediately
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            // Arrange: success‐backed use-case (won't run until we advance)
            val repo = FakeSuccessMobilityRepository(dummyMobilityNetworkSingleStation())
            val getMobilityNetworkStatusUseCase = GetMobilityNetworkStatusUseCase(repo)
            val getLocationFlowUseCase = GetLocationFlowUseCase(FakeEmptyLocationRepository())
            val getRowStylingStrategy = FakeRowStylingStrategy()
            val getRowStylingUseCase = GetRowStylingUseCase(getRowStylingStrategy)
            val vm = VehicleListViewModel(getMobilityNetworkStatusUseCase, getLocationFlowUseCase, getRowStylingUseCase)

            // Act & Assert: before advancing the dispatcher, state must be the default
            assertEquals(
                expected = VehicleListUiState(),
                actual = vm.uiState.value,
            )

            Dispatchers.resetMain()
        }

    @Test
    fun `uiState updates on success with single station`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            // Arrange: use‐case that returns success immediately
            val network = dummyMobilityNetworkSingleStation()
            val repo = FakeSuccessMobilityRepository(network)
            val getMobilityNetworkStatusUseCase = GetMobilityNetworkStatusUseCase(repo)
            val getLocationFlowUseCase = GetLocationFlowUseCase(FakeSuccessLocationRepository())
            val getRowStylingStrategy = FakeRowStylingStrategy()
            val getRowStylingUseCase = GetRowStylingUseCase(getRowStylingStrategy)
            val vm = VehicleListViewModel(getMobilityNetworkStatusUseCase, getLocationFlowUseCase, getRowStylingUseCase)
            vm.onLocationPermissionGranted()

            // Act: run the queued init coroutine
            advanceUntilIdle()

            // Assert: progress hidden, no error, station list mapped, and selectedStationId set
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
                    VehicleListUiState(
                        isProgressIndicatorVisible = false,
                        isRefreshing = false,
                        isErrorMessageVisible = false,
                        errorMessage = null,
                        selectedStationId = "st-1",
                        mobilityNetworkStationList = expectedStationList,
                    ),
                actual = vm.uiState.value,
            )

            Dispatchers.resetMain()
        }

    @Test
    fun `uiState updates on success with multiple stations selects first station`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            // Arrange: use‐case with multiple stations
            val network = dummyMobilityNetworkMultipleStations()
            val repo = FakeSuccessMobilityRepository(network)
            val getMobilityNetworkStatusUseCase = GetMobilityNetworkStatusUseCase(repo)
            val getLocationFlowUseCase = GetLocationFlowUseCase(FakeSuccessLocationRepository())
            val getRowStylingStrategy = FakeRowStylingStrategy()
            val getRowStylingUseCase = GetRowStylingUseCase(getRowStylingStrategy)
            val vm = VehicleListViewModel(getMobilityNetworkStatusUseCase, getLocationFlowUseCase, getRowStylingUseCase)
            vm.onLocationPermissionGranted()

            // Act: run the queued init coroutine
            advanceUntilIdle()

            // Assert: selectedStationId should be the first station's ID
            val expectedStationList =
                listOf(
                    StationUiModel(
                        walkDurationMinutes = "> 1h",
                        name = "Station Three",
                        id = "st-3",
                        vehicleCount = 0,
                    ),
                    StationUiModel(
                        walkDurationMinutes = "> 1h",
                        name = "Station Two",
                        id = "st-2",
                        vehicleCount = 3,
                    ),
                    StationUiModel(
                        walkDurationMinutes = "> 1h",
                        name = "Station One",
                        id = "st-1",
                        vehicleCount = 5,
                    ),
                )

            assertEquals(
                expected =
                    VehicleListUiState(
                        isProgressIndicatorVisible = false,
                        isRefreshing = false,
                        isErrorMessageVisible = false,
                        errorMessage = null,
                        selectedStationId = "st-3", // First station ID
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

            // Arrange: use‐case that fails with a specific exception
            val ex = IllegalStateException("Network error")
            val repo = FakeFailureMobilityRepository(ex)
            val getMobilityNetworkStatusUseCase = GetMobilityNetworkStatusUseCase(repo)
            val getLocationFlowUseCase = GetLocationFlowUseCase(FakeFailureLocationRepository(exception = NoTracking))
            val getRowStylingStrategy = FakeRowStylingStrategy()
            val getRowStylingUseCase = GetRowStylingUseCase(getRowStylingStrategy)
            val vm = VehicleListViewModel(getMobilityNetworkStatusUseCase, getLocationFlowUseCase, getRowStylingUseCase)
            vm.onLocationPermissionGranted()

            // Act: run the queued init coroutine
            advanceUntilIdle()

            // Assert: progress hidden, error shown, refreshing stopped, station list empty
            assertEquals(
                expected =
                    VehicleListUiState(
                        isProgressIndicatorVisible = false,
                        isRefreshing = false,
                        isErrorMessageVisible = true,
                        errorMessage = "Network error",
                        selectedStationId = null,
                        mobilityNetworkStationList = emptyList(),
                    ),
                actual = vm.uiState.value,
            )

            Dispatchers.resetMain()
        }

    @Test
    fun `onRowClick updates selectedStationId`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val network = dummyMobilityNetworkMultipleStations()
            val repo = FakeSuccessMobilityRepository(network)
            val getMobilityNetworkStatusUseCase = GetMobilityNetworkStatusUseCase(repo)
            val getLocationFlowUseCase = GetLocationFlowUseCase(FakeSuccessLocationRepository())
            val getRowStylingStrategy = FakeRowStylingStrategy()
            val getRowStylingUseCase = GetRowStylingUseCase(getRowStylingStrategy)
            val vm = VehicleListViewModel(getMobilityNetworkStatusUseCase, getLocationFlowUseCase, getRowStylingUseCase)
            vm.onLocationPermissionGranted()

            // Wait for initial load
            advanceUntilIdle()

            // Verify initial state
            assertEquals("st-3", vm.uiState.value.selectedStationId)

            // Act: click on a different station
            vm.onRowClick("st-2")

            // Assert: selectedStationId should be updated
            assertEquals("st-2", vm.uiState.value.selectedStationId)

            // Act: click on another station
            vm.onRowClick("st-1")

            // Assert: selectedStationId should be updated again
            assertEquals("st-1", vm.uiState.value.selectedStationId)

            Dispatchers.resetMain()
        }

    @Test
    fun `onPullToRefresh sets refreshing and triggers reload`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val network = dummyMobilityNetworkMultipleStations()
            val repo = FakeSuccessMobilityRepository(network)
            val getMobilityNetworkStatusUseCase = GetMobilityNetworkStatusUseCase(repo)
            val getLocationFlowUseCase = GetLocationFlowUseCase(FakeSuccessLocationRepository())
            val getRowStylingStrategy = FakeRowStylingStrategy()
            val getRowStylingUseCase = GetRowStylingUseCase(getRowStylingStrategy)
            val vm = VehicleListViewModel(getMobilityNetworkStatusUseCase, getLocationFlowUseCase, getRowStylingUseCase)
            vm.onLocationPermissionGranted()

            // Wait for initial load
            advanceUntilIdle()

            // Verify initial state is not refreshing
            assertFalse(vm.uiState.value.isRefreshing)
            assertEquals("st-3", vm.uiState.value.selectedStationId)

            // Act: trigger pull to refresh
            vm.onPullToRefresh()

            // Assert: isRefreshing should be set to true immediately
            assertTrue(vm.uiState.value.isRefreshing)

            // Act: complete the refresh operation
            advanceUntilIdle()

            // Assert: refreshing should be finished and selectedStationId preserved
            assertFalse(vm.uiState.value.isRefreshing)
            assertEquals("st-3", vm.uiState.value.selectedStationId) // Should be preserved

            Dispatchers.resetMain()
        }

    @Test
    fun `onPullToRefresh preserves selectedStationId during refresh`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val network = dummyMobilityNetworkMultipleStations()
            val repo = FakeSuccessMobilityRepository(network)
            val getMobilityNetworkStatusUseCase = GetMobilityNetworkStatusUseCase(repo)
            val getLocationFlowUseCase = GetLocationFlowUseCase(FakeEmptyLocationRepository())
            val getRowStylingStrategy = FakeRowStylingStrategy()
            val getRowStylingUseCase = GetRowStylingUseCase(getRowStylingStrategy)
            val vm = VehicleListViewModel(getMobilityNetworkStatusUseCase, getLocationFlowUseCase, getRowStylingUseCase)

            // Wait for initial load
            advanceUntilIdle()

            // Act: select a different station
            vm.onRowClick("st-3")
            assertEquals("st-3", vm.uiState.value.selectedStationId)

            // Act: trigger pull to refresh
            vm.onPullToRefresh()
            advanceUntilIdle()

            // Assert: selectedStationId should be preserved after refresh
            assertEquals("st-3", vm.uiState.value.selectedStationId)

            Dispatchers.resetMain()
        }

    @Test
    fun `onPullToRefresh handles failure and stops refreshing`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            // Arrange: create a VM that will fail on any network call
            val ex = RuntimeException("Refresh failed")
            val failureRepo = FakeFailureMobilityRepository(ex)
            val getMobilityNetworkStatusUseCase = GetMobilityNetworkStatusUseCase(failureRepo)
            val getLocationFlowUseCase = GetLocationFlowUseCase(FakeSuccessLocationRepository())
            val getRowStylingStrategy = FakeRowStylingStrategy()
            val getRowStylingUseCase = GetRowStylingUseCase(getRowStylingStrategy)
            val vm = VehicleListViewModel(getMobilityNetworkStatusUseCase, getLocationFlowUseCase, getRowStylingUseCase)
            vm.onLocationPermissionGranted()
            vm.onPullToRefresh()

            // Act: trigger pull to refresh
            vm.onPullToRefresh()

            // Verify refreshing is set
            assertTrue(vm.uiState.value.isRefreshing)

            advanceUntilIdle()

            // Assert: refreshing should be stopped and error should be shown
            assertFalse(vm.uiState.value.isRefreshing)
            assertTrue(vm.uiState.value.isErrorMessageVisible)
            assertEquals("Refresh failed", vm.uiState.value.errorMessage)

            Dispatchers.resetMain()
        }

    @Test
    fun `getRowStyling delegates to use case`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val network = dummyMobilityNetworkSingleStation()
            val repo = FakeSuccessMobilityRepository(network)
            val getMobilityNetworkStatusUseCase = GetMobilityNetworkStatusUseCase(repo)
            val getLocationFlowUseCase = GetLocationFlowUseCase(FakeEmptyLocationRepository())
            val getRowStylingStrategy = FakeRowStylingStrategy()
            val getRowStylingUseCase = GetRowStylingUseCase(getRowStylingStrategy)
            val vm = VehicleListViewModel(getMobilityNetworkStatusUseCase, getLocationFlowUseCase, getRowStylingUseCase)

            // Act: call getRowStyling
            val result =
                vm.getRowStyling(
                    availabilityCount = 5,
                    isSelected = true,
                    isDarkMode = false,
                    surface = White,
                    onSurface = Black,
                    inverseOnSurface = Gray,
                )

            // Assert: should return the fake styling
            val fakeStrategy = FakeRowStylingStrategy()
            assertEquals(fakeStrategy.expectedResult, result)

            Dispatchers.resetMain()
        }

    @Test
    fun `preserves selectedStationId when it exists during successful reload`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val network = dummyMobilityNetworkMultipleStations()
            val repo = FakeSuccessMobilityRepository(network)
            val getMobilityNetworkStatusUseCase = GetMobilityNetworkStatusUseCase(repo)
            val getLocationFlowUseCase = GetLocationFlowUseCase(FakeEmptyLocationRepository())
            val getRowStylingStrategy = FakeRowStylingStrategy()
            val getRowStylingUseCase = GetRowStylingUseCase(getRowStylingStrategy)
            val vm = VehicleListViewModel(getMobilityNetworkStatusUseCase, getLocationFlowUseCase, getRowStylingUseCase)

            advanceUntilIdle()

            // Set selected station
            vm.onRowClick("st-2")
            assertEquals("st-2", vm.uiState.value.selectedStationId)

            // Trigger refresh
            vm.onPullToRefresh()
            advanceUntilIdle()

            // Assert: selectedStationId should be preserved, not reset to first station
            assertEquals("st-2", vm.uiState.value.selectedStationId)

            Dispatchers.resetMain()
        }

    @Test
    fun `uiState updates on success with empty station list sets selectedStationId to null`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            // Arrange: use‐case with empty station list
            val networkWithEmptyStations = dummyMobilityNetworkSingleStation().copy(stationList = emptyList())
            val repo = FakeSuccessMobilityRepository(networkWithEmptyStations)
            val getMobilityNetworkStatusUseCase = GetMobilityNetworkStatusUseCase(repo)
            val getLocationFlowUseCase = GetLocationFlowUseCase(FakeSuccessLocationRepository())
            val getRowStylingStrategy = FakeRowStylingStrategy()
            val getRowStylingUseCase = GetRowStylingUseCase(getRowStylingStrategy)
            val vm = VehicleListViewModel(getMobilityNetworkStatusUseCase, getLocationFlowUseCase, getRowStylingUseCase)
            vm.onLocationPermissionGranted()

            // Act: run the queued init coroutine
            advanceUntilIdle()

            // Assert: selectedStationId should be null when station list is empty
            assertEquals(
                expected =
                    VehicleListUiState(
                        isProgressIndicatorVisible = false,
                        isRefreshing = false,
                        isErrorMessageVisible = false,
                        errorMessage = null,
                        selectedStationId = null, // Should be null for empty list
                        mobilityNetworkStationList = emptyList(),
                    ),
                actual = vm.uiState.value,
            )

            Dispatchers.resetMain()
        }

    @Test
    fun `onLocationPermissionNotGranted emits LaunchLocationPermissionRequest event and sets naughty button visible`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val network = dummyMobilityNetworkSingleStation()
            val repo = FakeSuccessMobilityRepository(network)
            val getMobilityNetworkStatusUseCase = GetMobilityNetworkStatusUseCase(repo)
            val getLocationFlowUseCase = GetLocationFlowUseCase(FakeEmptyLocationRepository())
            val getRowStylingStrategy = FakeRowStylingStrategy()
            val getRowStylingUseCase = GetRowStylingUseCase(getRowStylingStrategy)
            val vm = VehicleListViewModel(getMobilityNetworkStatusUseCase, getLocationFlowUseCase, getRowStylingUseCase)

            // Wait for initial load
            advanceUntilIdle()

            // Verify initial state
            assertFalse(vm.uiState.value.isNaughtyButtonVisible)

            // Act & Assert: test UI event emission and state update
            vm.uiEventChannel.test {
                vm.onLocationPermissionNotGranted()

                // Assert: event should be emitted
                assertEquals(VehicleListUiEvent.LaunchLocationPermissionRequest, awaitItem())

                // Assert: naughty button should be visible
                assertTrue(vm.uiState.value.isNaughtyButtonVisible)

                cancelAndIgnoreRemainingEvents()
            }

            Dispatchers.resetMain()
        }

    @Test
    fun `onLocationPermissionDenied sets naughty button visible`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val network = dummyMobilityNetworkSingleStation()
            val repo = FakeSuccessMobilityRepository(network)
            val getMobilityNetworkStatusUseCase = GetMobilityNetworkStatusUseCase(repo)
            val getLocationFlowUseCase = GetLocationFlowUseCase(FakeEmptyLocationRepository())
            val getRowStylingStrategy = FakeRowStylingStrategy()
            val getRowStylingUseCase = GetRowStylingUseCase(getRowStylingStrategy)
            val vm = VehicleListViewModel(getMobilityNetworkStatusUseCase, getLocationFlowUseCase, getRowStylingUseCase)

            // Wait for initial load
            advanceUntilIdle()

            // Verify initial state
            assertFalse(vm.uiState.value.isNaughtyButtonVisible)

            // Act: call onLocationPermissionDenied
            vm.onLocationPermissionDenied()

            // Assert: naughty button should be visible
            assertTrue(vm.uiState.value.isNaughtyButtonVisible)

            Dispatchers.resetMain()
        }

    @Test
    fun `onNaughtyButtonClick emits OpenAppSettings event`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val network = dummyMobilityNetworkSingleStation()
            val repo = FakeSuccessMobilityRepository(network)
            val getMobilityNetworkStatusUseCase = GetMobilityNetworkStatusUseCase(repo)
            val getLocationFlowUseCase = GetLocationFlowUseCase(FakeEmptyLocationRepository())
            val getRowStylingStrategy = FakeRowStylingStrategy()
            val getRowStylingUseCase = GetRowStylingUseCase(getRowStylingStrategy)
            val vm = VehicleListViewModel(getMobilityNetworkStatusUseCase, getLocationFlowUseCase, getRowStylingUseCase)

            // Wait for initial load
            advanceUntilIdle()

            // Act & Assert: test UI event emission
            vm.uiEventChannel.test {
                vm.onNaughtyButtonClick()

                // Assert: event should be emitted
                assertEquals(VehicleListUiEvent.OpenAppSettings, awaitItem())

                cancelAndIgnoreRemainingEvents()
            }

            Dispatchers.resetMain()
        }

    @Test
    fun `onLocationPermissionGranted with successful location flow hides error and naughty button`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val coordinates = Coordinates(latitude = 45.5, longitude = -73.6)
            val network = dummyMobilityNetworkSingleStation()
            val repo = FakeSuccessMobilityRepository(network)
            val getMobilityNetworkStatusUseCase = GetMobilityNetworkStatusUseCase(repo)
            val getLocationFlowUseCase = GetLocationFlowUseCase(FakeSuccessLocationRepository(coordinates))
            val getRowStylingStrategy = FakeRowStylingStrategy()
            val getRowStylingUseCase = GetRowStylingUseCase(getRowStylingStrategy)
            val vm = VehicleListViewModel(getMobilityNetworkStatusUseCase, getLocationFlowUseCase, getRowStylingUseCase)

            // Wait for initial load
            advanceUntilIdle()

            // Set initial error state
            vm.onLocationPermissionDenied()
            assertTrue(vm.uiState.value.isNaughtyButtonVisible)

            // Act: grant location permission
            vm.onLocationPermissionGranted()
            advanceUntilIdle()

            // Assert: error and naughty button should be hidden
            assertFalse(vm.uiState.value.isErrorMessageVisible)
            assertFalse(vm.uiState.value.isNaughtyButtonVisible)

            Dispatchers.resetMain()
        }

    @Test
    fun `onLocationPermissionGranted with PermissionDenied exception emits LaunchLocationPermissionRequest event`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val network = dummyMobilityNetworkSingleStation()
            val repo = FakeSuccessMobilityRepository(network)
            val getMobilityNetworkStatusUseCase = GetMobilityNetworkStatusUseCase(repo)
            val getLocationFlowUseCase = GetLocationFlowUseCase(FakeFailureLocationRepository(LocationUpdateException.PermissionDenied))
            val getRowStylingStrategy = FakeRowStylingStrategy()
            val getRowStylingUseCase = GetRowStylingUseCase(getRowStylingStrategy)
            val vm = VehicleListViewModel(getMobilityNetworkStatusUseCase, getLocationFlowUseCase, getRowStylingUseCase)

            // Wait for initial load
            advanceUntilIdle()

            // Act & Assert: test UI event emission
            vm.uiEventChannel.test {
                vm.onLocationPermissionGranted()
                advanceUntilIdle()

                // Assert: event should be emitted
                assertEquals(VehicleListUiEvent.LaunchLocationPermissionRequest, awaitItem())

                cancelAndIgnoreRemainingEvents()
            }

            Dispatchers.resetMain()
        }

    @Test
    fun `onLocationPermissionGranted with PermissionDeniedForever exception emits OpenAppSettings event`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val network = dummyMobilityNetworkSingleStation()
            val repo = FakeSuccessMobilityRepository(network)
            val getMobilityNetworkStatusUseCase = GetMobilityNetworkStatusUseCase(repo)
            val getLocationFlowUseCase =
                GetLocationFlowUseCase(FakeFailureLocationRepository(LocationUpdateException.PermissionDeniedForever))
            val getRowStylingStrategy = FakeRowStylingStrategy()
            val getRowStylingUseCase = GetRowStylingUseCase(getRowStylingStrategy)
            val vm = VehicleListViewModel(getMobilityNetworkStatusUseCase, getLocationFlowUseCase, getRowStylingUseCase)

            // Wait for initial load
            advanceUntilIdle()

            // Act & Assert: test UI event emission
            vm.uiEventChannel.test {
                vm.onLocationPermissionGranted()
                advanceUntilIdle()

                // Assert: event should be emitted
                assertEquals(VehicleListUiEvent.OpenAppSettings, awaitItem())

                cancelAndIgnoreRemainingEvents()
            }

            Dispatchers.resetMain()
        }

    @Test
    fun `onLocationPermissionGranted with NoTracking exception shows appropriate error message`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val network = dummyMobilityNetworkSingleStation()
            val repo = FakeSuccessMobilityRepository(network)
            val getMobilityNetworkStatusUseCase = GetMobilityNetworkStatusUseCase(repo)
            val getLocationFlowUseCase = GetLocationFlowUseCase(FakeFailureLocationRepository(NoTracking))
            val getRowStylingStrategy = FakeRowStylingStrategy()
            val getRowStylingUseCase = GetRowStylingUseCase(getRowStylingStrategy)
            val vm = VehicleListViewModel(getMobilityNetworkStatusUseCase, getLocationFlowUseCase, getRowStylingUseCase)

            // Wait for initial load
            advanceUntilIdle()

            // Act: grant location permission
            vm.onLocationPermissionGranted()
            advanceUntilIdle()

            // Assert: error message should be shown
            assertTrue(vm.uiState.value.isErrorMessageVisible)
            assertEquals("Location tracking is OFF", vm.uiState.value.errorMessage)

            Dispatchers.resetMain()
        }

    @Test
    fun `onLocationPermissionGranted with Waiting exception shows appropriate error message`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val network = dummyMobilityNetworkSingleStation()
            val repo = FakeSuccessMobilityRepository(network)
            val getMobilityNetworkStatusUseCase = GetMobilityNetworkStatusUseCase(repo)
            val getLocationFlowUseCase = GetLocationFlowUseCase(FakeFailureLocationRepository(LocationUpdateException.Waiting))
            val getRowStylingStrategy = FakeRowStylingStrategy()
            val getRowStylingUseCase = GetRowStylingUseCase(getRowStylingStrategy)
            val vm = VehicleListViewModel(getMobilityNetworkStatusUseCase, getLocationFlowUseCase, getRowStylingUseCase)

            // Wait for initial load
            advanceUntilIdle()

            // Act: grant location permission
            vm.onLocationPermissionGranted()
            advanceUntilIdle()

            // Assert: error message should be shown
            assertTrue(vm.uiState.value.isErrorMessageVisible)
            assertEquals("Location tracking is waiting on fix", vm.uiState.value.errorMessage)

            Dispatchers.resetMain()
        }

    @Test
    fun `onLocationPermissionGranted with Error exception shows error message`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val network = dummyMobilityNetworkSingleStation()
            val repo = FakeSuccessMobilityRepository(network)
            val getMobilityNetworkStatusUseCase = GetMobilityNetworkStatusUseCase(repo)
            val errorMessage = "Custom location error"
            val getLocationFlowUseCase = GetLocationFlowUseCase(FakeFailureLocationRepository(LocationUpdateException.Error(errorMessage)))
            val getRowStylingStrategy = FakeRowStylingStrategy()
            val getRowStylingUseCase = GetRowStylingUseCase(getRowStylingStrategy)
            val vm = VehicleListViewModel(getMobilityNetworkStatusUseCase, getLocationFlowUseCase, getRowStylingUseCase)

            // Wait for initial load
            advanceUntilIdle()

            // Act: grant location permission
            vm.onLocationPermissionGranted()
            advanceUntilIdle()

            // Assert: progress hidden, refreshing stopped, error shown
            assertFalse(vm.uiState.value.isProgressIndicatorVisible)
            assertFalse(vm.uiState.value.isRefreshing)
            assertTrue(vm.uiState.value.isErrorMessageVisible)
            assertEquals(errorMessage, vm.uiState.value.errorMessage)

            Dispatchers.resetMain()
        }

    @Test
    fun `onLocationPermissionGranted with unknown exception shows error message`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val network = dummyMobilityNetworkSingleStation()
            val repo = FakeSuccessMobilityRepository(network)
            val getMobilityNetworkStatusUseCase = GetMobilityNetworkStatusUseCase(repo)
            val unknownException = RuntimeException("Unknown location error")
            val getLocationFlowUseCase = GetLocationFlowUseCase(FakeFailureLocationRepository(unknownException))
            val getRowStylingStrategy = FakeRowStylingStrategy()
            val getRowStylingUseCase = GetRowStylingUseCase(getRowStylingStrategy)
            val vm = VehicleListViewModel(getMobilityNetworkStatusUseCase, getLocationFlowUseCase, getRowStylingUseCase)

            // Wait for initial load
            advanceUntilIdle()

            // Act: grant location permission
            vm.onLocationPermissionGranted()
            advanceUntilIdle()

            // Assert: progress hidden, refreshing stopped, error shown
            assertFalse(vm.uiState.value.isProgressIndicatorVisible)
            assertFalse(vm.uiState.value.isRefreshing)
            assertTrue(vm.uiState.value.isErrorMessageVisible)
            assertEquals("Unknown location error", vm.uiState.value.errorMessage)

            Dispatchers.resetMain()
        }

    @Test
    fun `onLocationPermissionGranted with empty flow does not emit events`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val network = dummyMobilityNetworkSingleStation()
            val repo = FakeSuccessMobilityRepository(network)
            val getMobilityNetworkStatusUseCase = GetMobilityNetworkStatusUseCase(repo)
            val getLocationFlowUseCase = GetLocationFlowUseCase(FakeEmptyLocationRepository())
            val getRowStylingStrategy = FakeRowStylingStrategy()
            val getRowStylingUseCase = GetRowStylingUseCase(getRowStylingStrategy)
            val vm = VehicleListViewModel(getMobilityNetworkStatusUseCase, getLocationFlowUseCase, getRowStylingUseCase)

            // Wait for initial load
            advanceUntilIdle()

            // Act & Assert: test that no UI events are emitted
            vm.uiEventChannel.test {
                vm.onLocationPermissionGranted()
                advanceUntilIdle()

                // Assert: no events should be emitted
                expectNoEvents()
            }

            Dispatchers.resetMain()
        }

    @Test
    fun `preserves mobilityNetworkStationList during successful location update`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val coordinates = Coordinates(latitude = 45.5, longitude = -73.6)
            val network = dummyMobilityNetworkMultipleStations()
            val repo = FakeSuccessMobilityRepository(network)
            val getMobilityNetworkStatusUseCase = GetMobilityNetworkStatusUseCase(repo)
            val getLocationFlowUseCase = GetLocationFlowUseCase(FakeSuccessLocationRepository(coordinates))
            val getRowStylingStrategy = FakeRowStylingStrategy()
            val getRowStylingUseCase = GetRowStylingUseCase(getRowStylingStrategy)
            val vm = VehicleListViewModel(getMobilityNetworkStatusUseCase, getLocationFlowUseCase, getRowStylingUseCase)
            vm.onLocationPermissionGranted()

            // Wait for initial load
            advanceUntilIdle()

            // Verify initial stations are loaded
            assertEquals(3, vm.uiState.value.mobilityNetworkStationList.size)
            val initialStations = vm.uiState.value.mobilityNetworkStationList

            // Act: grant location permission
            vm.onLocationPermissionGranted()
            advanceUntilIdle()

            // Assert: station list should be preserved
            assertEquals(initialStations, vm.uiState.value.mobilityNetworkStationList)

            Dispatchers.resetMain()
        }
}
