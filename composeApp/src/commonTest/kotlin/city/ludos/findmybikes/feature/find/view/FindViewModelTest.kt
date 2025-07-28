/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 17, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.find.view

import app.cash.turbine.test
import city.ludos.findmybikes.core.appstate.domain.usecase.GetTabSelectionFlowUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.SetTabSelectionUseCase
import city.ludos.findmybikes.core.domain.UserLocationUpdateException
import city.ludos.findmybikes.core.domain.UserLocationUpdateException.NoTracking
import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection
import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection.ORIGIN
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.domain.location.repository.LocationRepositoryInterface
import city.ludos.findmybikes.core.mobility.domain.repository.MobilityRepositoryInterface
import city.ludos.findmybikes.core.mobility.domain.usecase.GetLocationFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetMobilityNetworkListUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetNearestMobilityNetworkIdUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.LoadNearestMobilityNetworkStatusUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.RefreshMobilityNetworkStatusUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.SetCurrentMobilityNetworkIdUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.StartLocationUpdateUseCase
import city.ludos.findmybikes.fake.core.appstate.data.repository.FakeEmptyAppStateRepository
import city.ludos.findmybikes.fake.core.location.data.FakeLocationUpdateStarter
import city.ludos.findmybikes.fake.core.location.data.repository.FakeEmptyLocationRepository
import city.ludos.findmybikes.fake.core.location.data.repository.FakeFailureLocationRepository
import city.ludos.findmybikes.fake.core.location.data.repository.FakeSuccessLocationRepository
import city.ludos.findmybikes.fake.core.mobility.data.repository.FakeSuccessMobilityRepository
import city.ludos.findmybikes.fake.core.mobility.domain.entity.dummyMobilityNetworkMultipleStations
import city.ludos.findmybikes.feature.find.view.FindUiEvent.ExpandBottomSheet
import city.ludos.findmybikes.feature.find.view.FindUiEvent.HideBottomSheet
import city.ludos.findmybikes.feature.find.view.FindUiEvent.LaunchLocationPermissionRequest
import city.ludos.findmybikes.feature.find.view.FindUiEvent.OpenAppSettings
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
class FindViewModelTest {
    private fun createLoadNearestUseCase(
        locationRepository: LocationRepositoryInterface =
            FakeSuccessLocationRepository(
                Result.success(Coordinates(45.5, -73.6)),
            ),
        mobilityRepository: MobilityRepositoryInterface =
            FakeSuccessMobilityRepository(
                status = dummyMobilityNetworkMultipleStations(),
            ),
    ): LoadNearestMobilityNetworkStatusUseCase =
        LoadNearestMobilityNetworkStatusUseCase(
            getLocationUseCase = GetLocationFlowUseCase(locationRepository),
            getMobilityNetworkListUseCase = GetMobilityNetworkListUseCase(mobilityRepository),
            getNearestMobilityNetworkIdUseCase = GetNearestMobilityNetworkIdUseCase(),
            setCurrentMobilityNetworkIdUseCase = SetCurrentMobilityNetworkIdUseCase(mobilityRepository),
            refreshMobilityNetworkStatusUseCase = RefreshMobilityNetworkStatusUseCase(mobilityRepository),
        )

    @Test
    fun `onLocationPermissionNotGranted emits LaunchLocationPermissionRequest event and sets naughty button visible`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val locationRepo = FakeEmptyLocationRepository()
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    status = dummyMobilityNetworkMultipleStations(),
                )
            val appStateRepo = FakeEmptyAppStateRepository()

            val getLocationFlowUseCase = GetLocationFlowUseCase(locationRepo)
            val startLocationUpdateUseCase = StartLocationUpdateUseCase(FakeLocationUpdateStarter())
            val getTabSelectionFlowUseCase = GetTabSelectionFlowUseCase(appStateRepo)
            val setTabSelectionUseCase = SetTabSelectionUseCase(appStateRepo)

            val vm =
                FindViewModel(
                    startLocationUpdateUseCase,
                    getLocationFlowUseCase,
                    createLoadNearestUseCase(locationRepo, mobilityRepo),
                    setTabSelectionUseCase,
                    getTabSelectionFlowUseCase,
                )

            // Wait for initial load
            advanceUntilIdle()

            // Verify initial state
            assertFalse(vm.uiState.value.isNaughtyButtonVisible)

            // Act & Assert: test UI event emission and state update
            vm.uiEventChannel.test {
                vm.onLocationPermissionNotGranted()

                // Assert: event should be emitted
                assertEquals(LaunchLocationPermissionRequest, awaitItem())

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

            val locationRepo = FakeEmptyLocationRepository()
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    status = dummyMobilityNetworkMultipleStations(),
                )
            val appStateRepo = FakeEmptyAppStateRepository()

            val getLocationFlowUseCase = GetLocationFlowUseCase(locationRepo)
            val startLocationUpdateUseCase = StartLocationUpdateUseCase(FakeLocationUpdateStarter())
            val getTabSelectionFlowUseCase = GetTabSelectionFlowUseCase(appStateRepo)
            val setTabSelectionUseCase = SetTabSelectionUseCase(appStateRepo)

            val vm =
                FindViewModel(
                    startLocationUpdateUseCase,
                    getLocationFlowUseCase,
                    createLoadNearestUseCase(locationRepo, mobilityRepo),
                    setTabSelectionUseCase,
                    getTabSelectionFlowUseCase,
                )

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

            val locationRepo = FakeEmptyLocationRepository()
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    status = dummyMobilityNetworkMultipleStations(),
                )
            val appStateRepo = FakeEmptyAppStateRepository()

            val getLocationFlowUseCase = GetLocationFlowUseCase(locationRepo)
            val startLocationUpdateUseCase = StartLocationUpdateUseCase(FakeLocationUpdateStarter())
            val getTabSelectionFlowUseCase = GetTabSelectionFlowUseCase(appStateRepo)
            val setTabSelectionUseCase = SetTabSelectionUseCase(appStateRepo)

            val vm =
                FindViewModel(
                    startLocationUpdateUseCase,
                    getLocationFlowUseCase,
                    createLoadNearestUseCase(locationRepo, mobilityRepo),
                    setTabSelectionUseCase,
                    getTabSelectionFlowUseCase,
                )

            // Wait for initial load
            advanceUntilIdle()

            // Act & Assert: test UI event emission
            vm.uiEventChannel.test {
                vm.onNaughtyButtonClick()

                // Assert: event should be emitted
                assertEquals(OpenAppSettings, awaitItem())

                cancelAndIgnoreRemainingEvents()
            }

            Dispatchers.resetMain()
        }

    @Test
    fun `onPageSelected with ORIGIN emits HideBottomSheet event`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val locationRepo = FakeEmptyLocationRepository()
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    status = dummyMobilityNetworkMultipleStations(),
                )
            val appStateRepo = FakeEmptyAppStateRepository()

            val getLocationFlowUseCase = GetLocationFlowUseCase(locationRepo)
            val startLocationUpdateUseCase = StartLocationUpdateUseCase(FakeLocationUpdateStarter())
            val getTabSelectionFlowUseCase = GetTabSelectionFlowUseCase(appStateRepo)
            val setTabSelectionUseCase = SetTabSelectionUseCase(appStateRepo)

            val vm =
                FindViewModel(
                    startLocationUpdateUseCase,
                    getLocationFlowUseCase,
                    createLoadNearestUseCase(locationRepo, mobilityRepo),
                    setTabSelectionUseCase,
                    getTabSelectionFlowUseCase,
                )

            // Wait for initial load
            advanceUntilIdle()

            // Act & Assert: test UI event emission
            vm.uiEventChannel.test {
                vm.onPageSelected(ORIGIN)

                // Assert: event should be emitted
                assertEquals(HideBottomSheet, awaitItem())

                cancelAndIgnoreRemainingEvents()
            }

            Dispatchers.resetMain()
        }

    @Test
    fun `onPageSelected with DESTINATION emits ExpandBottomSheet event`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val locationRepo = FakeEmptyLocationRepository()
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    status = dummyMobilityNetworkMultipleStations(),
                )
            val appStateRepo = FakeEmptyAppStateRepository()

            val getLocationFlowUseCase = GetLocationFlowUseCase(locationRepo)
            val startLocationUpdateUseCase = StartLocationUpdateUseCase(FakeLocationUpdateStarter())
            val getTabSelectionFlowUseCase = GetTabSelectionFlowUseCase(appStateRepo)
            val setTabSelectionUseCase = SetTabSelectionUseCase(appStateRepo)

            val vm =
                FindViewModel(
                    startLocationUpdateUseCase,
                    getLocationFlowUseCase,
                    createLoadNearestUseCase(locationRepo, mobilityRepo),
                    setTabSelectionUseCase,
                    getTabSelectionFlowUseCase,
                )

            // Wait for initial load
            advanceUntilIdle()

            // Act & Assert: test UI event emission
            vm.uiEventChannel.test {
                vm.onPageSelected(TabSelection.DESTINATION)

                // Assert: event should be emitted
                assertEquals(ExpandBottomSheet, awaitItem())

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
            // wrap in Result.success:
            val locationRepo = FakeSuccessLocationRepository(Result.success(coordinates))
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    status = dummyMobilityNetworkMultipleStations(),
                )
            val appStateRepo = FakeEmptyAppStateRepository()

            val getLocationFlowUseCase = GetLocationFlowUseCase(locationRepo)
            val startLocationUpdateUseCase = StartLocationUpdateUseCase(FakeLocationUpdateStarter())
            val getTabSelectionFlowUseCase = GetTabSelectionFlowUseCase(appStateRepo)
            val setTabSelectionUseCase = SetTabSelectionUseCase(appStateRepo)

            val vm =
                FindViewModel(
                    startLocationUpdateUseCase,
                    getLocationFlowUseCase,
                    createLoadNearestUseCase(locationRepo, mobilityRepo),
                    setTabSelectionUseCase,
                    getTabSelectionFlowUseCase,
                )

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

            val locationRepo =
                FakeFailureLocationRepository(
                    UserLocationUpdateException.PermissionDenied,
                )
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    status = dummyMobilityNetworkMultipleStations(),
                )
            val appStateRepo = FakeEmptyAppStateRepository()

            val getLocationFlowUseCase = GetLocationFlowUseCase(locationRepo)
            val startLocationUpdateUseCase = StartLocationUpdateUseCase(FakeLocationUpdateStarter())
            val getTabSelectionFlowUseCase = GetTabSelectionFlowUseCase(appStateRepo)
            val setTabSelectionUseCase = SetTabSelectionUseCase(appStateRepo)

            val vm =
                FindViewModel(
                    startLocationUpdateUseCase,
                    getLocationFlowUseCase,
                    createLoadNearestUseCase(locationRepo, mobilityRepo),
                    setTabSelectionUseCase,
                    getTabSelectionFlowUseCase,
                )

            // Wait for initial load
            advanceUntilIdle()

            // Act & Assert: test UI event emission
            vm.uiEventChannel.test {
                vm.onLocationPermissionGranted()
                advanceUntilIdle()

                // Assert: event should be emitted
                assertEquals(LaunchLocationPermissionRequest, awaitItem())

                cancelAndIgnoreRemainingEvents()
            }

            Dispatchers.resetMain()
        }

    @Test
    fun `onLocationPermissionGranted with PermissionDeniedForever exception emits OpenAppSettings event`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val locationRepo =
                FakeFailureLocationRepository(
                    UserLocationUpdateException.PermissionDeniedForever,
                )
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    status = dummyMobilityNetworkMultipleStations(),
                )
            val appStateRepo = FakeEmptyAppStateRepository()

            val getLocationFlowUseCase = GetLocationFlowUseCase(locationRepo)
            val startLocationUpdateUseCase = StartLocationUpdateUseCase(FakeLocationUpdateStarter())
            val getTabSelectionFlowUseCase = GetTabSelectionFlowUseCase(appStateRepo)
            val setTabSelectionUseCase = SetTabSelectionUseCase(appStateRepo)

            val vm =
                FindViewModel(
                    startLocationUpdateUseCase,
                    getLocationFlowUseCase,
                    createLoadNearestUseCase(locationRepo, mobilityRepo),
                    setTabSelectionUseCase,
                    getTabSelectionFlowUseCase,
                )

            // Wait for initial load
            advanceUntilIdle()

            // Act & Assert: test UI event emission
            vm.uiEventChannel.test {
                vm.onLocationPermissionGranted()
                advanceUntilIdle()

                // Assert: event should be emitted
                assertEquals(OpenAppSettings, awaitItem())

                cancelAndIgnoreRemainingEvents()
            }

            Dispatchers.resetMain()
        }

    @Test
    fun `onLocationPermissionGranted with NoTracking exception shows appropriate error message`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val locationRepo = FakeFailureLocationRepository(NoTracking)
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    status = dummyMobilityNetworkMultipleStations(),
                )
            val appStateRepo = FakeEmptyAppStateRepository()

            val getLocationFlowUseCase = GetLocationFlowUseCase(locationRepo)
            val startLocationUpdateUseCase = StartLocationUpdateUseCase(FakeLocationUpdateStarter())
            val getTabSelectionFlowUseCase = GetTabSelectionFlowUseCase(appStateRepo)
            val setTabSelectionUseCase = SetTabSelectionUseCase(appStateRepo)

            val vm =
                FindViewModel(
                    startLocationUpdateUseCase,
                    getLocationFlowUseCase,
                    createLoadNearestUseCase(locationRepo, mobilityRepo),
                    setTabSelectionUseCase,
                    getTabSelectionFlowUseCase,
                )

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

            val locationRepo =
                FakeFailureLocationRepository(
                    UserLocationUpdateException.Waiting,
                )
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    status = dummyMobilityNetworkMultipleStations(),
                )
            val appStateRepo = FakeEmptyAppStateRepository()

            val getLocationFlowUseCase = GetLocationFlowUseCase(locationRepo)
            val startLocationUpdateUseCase = StartLocationUpdateUseCase(FakeLocationUpdateStarter())
            val getTabSelectionFlowUseCase = GetTabSelectionFlowUseCase(appStateRepo)
            val setTabSelectionUseCase = SetTabSelectionUseCase(appStateRepo)

            val vm =
                FindViewModel(
                    startLocationUpdateUseCase,
                    getLocationFlowUseCase,
                    createLoadNearestUseCase(locationRepo, mobilityRepo),
                    setTabSelectionUseCase,
                    getTabSelectionFlowUseCase,
                )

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

            val errorMessage = "Custom location error"
            val locationRepo =
                FakeFailureLocationRepository(
                    UserLocationUpdateException.Error(errorMessage),
                )
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    status = dummyMobilityNetworkMultipleStations(),
                )
            val appStateRepo = FakeEmptyAppStateRepository()

            val getLocationFlowUseCase = GetLocationFlowUseCase(locationRepo)
            val startLocationUpdateUseCase = StartLocationUpdateUseCase(FakeLocationUpdateStarter())
            val getTabSelectionFlowUseCase = GetTabSelectionFlowUseCase(appStateRepo)
            val setTabSelectionUseCase = SetTabSelectionUseCase(appStateRepo)

            val vm =
                FindViewModel(
                    startLocationUpdateUseCase,
                    getLocationFlowUseCase,
                    createLoadNearestUseCase(locationRepo, mobilityRepo),
                    setTabSelectionUseCase,
                    getTabSelectionFlowUseCase,
                )

            // Wait for initial load
            advanceUntilIdle()

            // Act: grant location permission
            vm.onLocationPermissionGranted()
            advanceUntilIdle()

            // Assert: progress hidden, refreshing stopped, error shown
            assertFalse(vm.uiState.value.isProgressIndicatorVisible)
            assertTrue(vm.uiState.value.isErrorMessageVisible)
            assertEquals(errorMessage, vm.uiState.value.errorMessage)

            Dispatchers.resetMain()
        }

    @Test
    fun `onLocationPermissionGranted with unknown exception shows error message`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val unknownException = RuntimeException("Unknown location error")
            val locationRepo = FakeFailureLocationRepository(unknownException)
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    status = dummyMobilityNetworkMultipleStations(),
                )
            val appStateRepo = FakeEmptyAppStateRepository()

            val getLocationFlowUseCase = GetLocationFlowUseCase(locationRepo)
            val startLocationUpdateUseCase = StartLocationUpdateUseCase(FakeLocationUpdateStarter())
            val getTabSelectionFlowUseCase = GetTabSelectionFlowUseCase(appStateRepo)
            val setTabSelectionUseCase = SetTabSelectionUseCase(appStateRepo)

            val vm =
                FindViewModel(
                    startLocationUpdateUseCase,
                    getLocationFlowUseCase,
                    createLoadNearestUseCase(locationRepo, mobilityRepo),
                    setTabSelectionUseCase,
                    getTabSelectionFlowUseCase,
                )

            // Wait for initial load
            advanceUntilIdle()

            // Act: grant location permission
            vm.onLocationPermissionGranted()
            advanceUntilIdle()

            // Assert: progress hidden, refreshing stopped, error shown
            assertFalse(vm.uiState.value.isProgressIndicatorVisible)
            assertTrue(vm.uiState.value.isErrorMessageVisible)
            assertEquals("Unknown location error", vm.uiState.value.errorMessage)

            Dispatchers.resetMain()
        }

    @Test
    fun `onLocationPermissionGranted with empty flow does not emit events`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val locationRepo = FakeEmptyLocationRepository()
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    status = dummyMobilityNetworkMultipleStations(),
                )
            val appStateRepo = FakeEmptyAppStateRepository()

            val getLocationFlowUseCase = GetLocationFlowUseCase(locationRepo)
            val startLocationUpdateUseCase = StartLocationUpdateUseCase(FakeLocationUpdateStarter())
            val getTabSelectionFlowUseCase = GetTabSelectionFlowUseCase(appStateRepo)
            val setTabSelectionUseCase = SetTabSelectionUseCase(appStateRepo)

            val vm =
                FindViewModel(
                    startLocationUpdateUseCase,
                    getLocationFlowUseCase,
                    createLoadNearestUseCase(locationRepo, mobilityRepo),
                    setTabSelectionUseCase,
                    getTabSelectionFlowUseCase,
                )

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
}
