/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 17, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.find.view

import app.cash.turbine.test
import city.ludos.findmybikes.core.appstate.domain.usecase.SetTabSelectionUseCase
import city.ludos.findmybikes.core.domain.UserLocationUpdateException
import city.ludos.findmybikes.core.domain.UserLocationUpdateException.NoTracking
import city.ludos.findmybikes.core.domain.UserLocationUpdateException.PermissionDenied
import city.ludos.findmybikes.core.domain.UserLocationUpdateException.PermissionDeniedForever
import city.ludos.findmybikes.core.domain.UserLocationUpdateException.Waiting
import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection
import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection.ORIGIN
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.domain.location.repository.LocationRepositoryInterface
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.core.location.domain.usecase.AutoSelectTripOriginStationUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetSearchResultFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripDestinationStationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripOriginStationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetOptimalTripUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripDestinationStationUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripDestinationUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripOriginStationUseCase
import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkLocation
import city.ludos.findmybikes.core.mobility.domain.usecase.GetMobilityNetworkListUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetMobilityNetworkStatusFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetNearestMobilityNetworkIdUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetUserOriginFlowUseCase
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class FindViewModelTest {
    private fun createLoadNearestUseCase(
        locationRepository: LocationRepositoryInterface =
            FakeSuccessLocationRepository(Result.success(Coordinates(45.5, -73.6))),
        mobilityRepository: FakeSuccessMobilityRepository =
            FakeSuccessMobilityRepository(status = dummyMobilityNetworkMultipleStations()),
    ): LoadNearestMobilityNetworkStatusUseCase =
        LoadNearestMobilityNetworkStatusUseCase(
            getLocationUseCase = GetUserOriginFlowUseCase(locationRepository),
            getMobilityNetworkListUseCase = GetMobilityNetworkListUseCase(mobilityRepository),
            getNearestMobilityNetworkIdUseCase = GetNearestMobilityNetworkIdUseCase(),
            setCurrentMobilityNetworkIdUseCase = SetCurrentMobilityNetworkIdUseCase(mobilityRepository),
            refreshMobilityNetworkStatusUseCase = RefreshMobilityNetworkStatusUseCase(mobilityRepository),
        )

    @BeforeTest
    fun setup() = Dispatchers.setMain(StandardTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `onLocationPermissionNotGranted emits LaunchLocationPermissionRequest event and sets naughty button visible`() =
        runTest {
            val locationRepo = FakeEmptyLocationRepository()
            val mobilityRepo = FakeSuccessMobilityRepository(status = dummyMobilityNetworkMultipleStations())
            val appStateRepo = FakeEmptyAppStateRepository()

            val getUserOriginFlowUseCase = GetUserOriginFlowUseCase(locationRepo)
            val startLocationUpdateUseCase = StartLocationUpdateUseCase(FakeLocationUpdateStarter())
            val setTabSelectionUseCase = SetTabSelectionUseCase(appStateRepo)
            val getTripOriginStationFlowUseCase = GetTripOriginStationFlowUseCase(locationRepo)

            val vm =
                FindViewModel(
                    startUserLocationUpdateUseCase = startLocationUpdateUseCase,
                    getUserLocationFlowUseCase = getUserOriginFlowUseCase,
                    loadNearestMobilityNetworkStatusUseCase = createLoadNearestUseCase(locationRepo, mobilityRepo),
                    setTabSelectionUseCase = setTabSelectionUseCase,
                    getTripDestinationStationUseCase = GetTripDestinationStationFlowUseCase(locationRepo),
                    autoSelectTripOriginStationUseCase =
                        AutoSelectTripOriginStationUseCase(
                            getUserLocationFlowUseCase = getUserOriginFlowUseCase,
                            getMobilityNetworkStatusFlowUseCase = GetMobilityNetworkStatusFlowUseCase(mobilityRepo),
                            getTripOriginStationFlowUseCase = getTripOriginStationFlowUseCase,
                            setTripOriginStationUseCase = SetTripOriginStationUseCase(locationRepo),
                        ),
                    setOptimalTripUseCase =
                        SetOptimalTripUseCase(
                            getSearchResultFlowUseCase = GetSearchResultFlowUseCase(locationRepo),
                            getMobilityNetworkStatusFlowUseCase = GetMobilityNetworkStatusFlowUseCase(mobilityRepo),
                            setTripOriginStationUseCase = SetTripOriginStationUseCase(locationRepo),
                            setTripDestinationStationUseCase = SetTripDestinationStationUseCase(locationRepo),
                            setTripDestinationUseCase = SetTripDestinationUseCase(locationRepo),
                        ),
                )

            // Wait for initial load
            advanceUntilIdle()

            // Verify initial state
            assertFalse(vm.uiState.value.isNaughtyButtonVisible)

            // Act & Assert: test UI event emission and state update
            vm.uiEventChannel.test {
                vm.onLocationPermissionNotGranted()

                // Assert: event should be emitted
                assertEquals(FindUiEvent.LaunchLocationPermissionRequest, awaitItem())

                // Assert: naughty button should be visible
                assertTrue(vm.uiState.value.isNaughtyButtonVisible)

                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `onLocationPermissionDenied sets naughty button visible`() =
        runTest {
            val locationRepo = FakeEmptyLocationRepository()
            val mobilityRepo = FakeSuccessMobilityRepository(status = dummyMobilityNetworkMultipleStations())
            val appStateRepo = FakeEmptyAppStateRepository()

            val getUserOriginFlowUseCase = GetUserOriginFlowUseCase(locationRepo)
            val startLocationUpdateUseCase = StartLocationUpdateUseCase(FakeLocationUpdateStarter())
            val setTabSelectionUseCase = SetTabSelectionUseCase(appStateRepo)
            val getTripOriginStationFlowUseCase = GetTripOriginStationFlowUseCase(locationRepo)

            val vm =
                FindViewModel(
                    startUserLocationUpdateUseCase = startLocationUpdateUseCase,
                    getUserLocationFlowUseCase = getUserOriginFlowUseCase,
                    loadNearestMobilityNetworkStatusUseCase = createLoadNearestUseCase(locationRepo, mobilityRepo),
                    setTabSelectionUseCase = setTabSelectionUseCase,
                    getTripDestinationStationUseCase = GetTripDestinationStationFlowUseCase(locationRepo),
                    autoSelectTripOriginStationUseCase =
                        AutoSelectTripOriginStationUseCase(
                            getUserLocationFlowUseCase = getUserOriginFlowUseCase,
                            getMobilityNetworkStatusFlowUseCase = GetMobilityNetworkStatusFlowUseCase(mobilityRepo),
                            getTripOriginStationFlowUseCase = getTripOriginStationFlowUseCase,
                            setTripOriginStationUseCase = SetTripOriginStationUseCase(locationRepo),
                        ),
                    setOptimalTripUseCase =
                        SetOptimalTripUseCase(
                            getSearchResultFlowUseCase = GetSearchResultFlowUseCase(locationRepo),
                            getMobilityNetworkStatusFlowUseCase = GetMobilityNetworkStatusFlowUseCase(mobilityRepo),
                            setTripOriginStationUseCase = SetTripOriginStationUseCase(locationRepo),
                            setTripDestinationStationUseCase = SetTripDestinationStationUseCase(locationRepo),
                            setTripDestinationUseCase = SetTripDestinationUseCase(locationRepo),
                        ),
                )

            // Wait for initial load
            advanceUntilIdle()

            // Verify initial state
            assertFalse(vm.uiState.value.isNaughtyButtonVisible)

            // Act: call onLocationPermissionDenied
            vm.onLocationPermissionDenied()

            // Assert: naughty button should be visible
            assertTrue(vm.uiState.value.isNaughtyButtonVisible)
        }

    @Test
    fun `onNaughtyButtonClick emits OpenAppSettings event`() =
        runTest {
            val locationRepo = FakeEmptyLocationRepository()
            val mobilityRepo = FakeSuccessMobilityRepository(status = dummyMobilityNetworkMultipleStations())
            val appStateRepo = FakeEmptyAppStateRepository()

            val getUserOriginFlowUseCase = GetUserOriginFlowUseCase(locationRepo)
            val startLocationUpdateUseCase = StartLocationUpdateUseCase(FakeLocationUpdateStarter())
            val setTabSelectionUseCase = SetTabSelectionUseCase(appStateRepo)
            val getTripOriginStationFlowUseCase = GetTripOriginStationFlowUseCase(locationRepo)

            val vm =
                FindViewModel(
                    startUserLocationUpdateUseCase = startLocationUpdateUseCase,
                    getUserLocationFlowUseCase = getUserOriginFlowUseCase,
                    loadNearestMobilityNetworkStatusUseCase = createLoadNearestUseCase(locationRepo, mobilityRepo),
                    setTabSelectionUseCase = setTabSelectionUseCase,
                    getTripDestinationStationUseCase = GetTripDestinationStationFlowUseCase(locationRepo),
                    autoSelectTripOriginStationUseCase =
                        AutoSelectTripOriginStationUseCase(
                            getUserLocationFlowUseCase = getUserOriginFlowUseCase,
                            getMobilityNetworkStatusFlowUseCase = GetMobilityNetworkStatusFlowUseCase(mobilityRepo),
                            getTripOriginStationFlowUseCase = getTripOriginStationFlowUseCase,
                            setTripOriginStationUseCase = SetTripOriginStationUseCase(locationRepo),
                        ),
                    setOptimalTripUseCase =
                        SetOptimalTripUseCase(
                            getSearchResultFlowUseCase = GetSearchResultFlowUseCase(locationRepo),
                            getMobilityNetworkStatusFlowUseCase = GetMobilityNetworkStatusFlowUseCase(mobilityRepo),
                            setTripOriginStationUseCase = SetTripOriginStationUseCase(locationRepo),
                            setTripDestinationStationUseCase = SetTripDestinationStationUseCase(locationRepo),
                            setTripDestinationUseCase = SetTripDestinationUseCase(locationRepo),
                        ),
                )

            // Wait for initial load
            advanceUntilIdle()

            // Act & Assert: test UI event emission
            vm.uiEventChannel.test {
                vm.onNaughtyButtonClick()

                // Assert: event should be emitted
                assertEquals(FindUiEvent.OpenAppSettings, awaitItem())

                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `onPageSelected with ORIGIN emits HideBottomSheet event`() =
        runTest {
            val locationRepo = FakeEmptyLocationRepository()
            val mobilityRepo = FakeSuccessMobilityRepository(status = dummyMobilityNetworkMultipleStations())
            val appStateRepo = FakeEmptyAppStateRepository()

            val getUserOriginFlowUseCase = GetUserOriginFlowUseCase(locationRepo)
            val startLocationUpdateUseCase = StartLocationUpdateUseCase(FakeLocationUpdateStarter())
            val setTabSelectionUseCase = SetTabSelectionUseCase(appStateRepo)
            val getTripOriginStationFlowUseCase = GetTripOriginStationFlowUseCase(locationRepo)

            val vm =
                FindViewModel(
                    startUserLocationUpdateUseCase = startLocationUpdateUseCase,
                    getUserLocationFlowUseCase = getUserOriginFlowUseCase,
                    loadNearestMobilityNetworkStatusUseCase = createLoadNearestUseCase(locationRepo, mobilityRepo),
                    setTabSelectionUseCase = setTabSelectionUseCase,
                    getTripDestinationStationUseCase = GetTripDestinationStationFlowUseCase(locationRepo),
                    autoSelectTripOriginStationUseCase =
                        AutoSelectTripOriginStationUseCase(
                            getUserLocationFlowUseCase = getUserOriginFlowUseCase,
                            getMobilityNetworkStatusFlowUseCase = GetMobilityNetworkStatusFlowUseCase(mobilityRepo),
                            getTripOriginStationFlowUseCase = getTripOriginStationFlowUseCase,
                            setTripOriginStationUseCase = SetTripOriginStationUseCase(locationRepo),
                        ),
                    setOptimalTripUseCase =
                        SetOptimalTripUseCase(
                            getSearchResultFlowUseCase = GetSearchResultFlowUseCase(locationRepo),
                            getMobilityNetworkStatusFlowUseCase = GetMobilityNetworkStatusFlowUseCase(mobilityRepo),
                            setTripOriginStationUseCase = SetTripOriginStationUseCase(locationRepo),
                            setTripDestinationStationUseCase = SetTripDestinationStationUseCase(locationRepo),
                            setTripDestinationUseCase = SetTripDestinationUseCase(locationRepo),
                        ),
                )

            // Wait for initial load
            advanceUntilIdle()

            // Act & Assert: test UI event emission
            vm.uiEventChannel.test {
                vm.onPageSelected(ORIGIN)

                // Assert: event should be emitted
                assertEquals(FindUiEvent.HideBottomSheet, awaitItem())

                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `onPageSelected with DESTINATION emits ExpandBottomSheet event`() =
        runTest {
            val locationRepo = FakeEmptyLocationRepository()
            val mobilityRepo = FakeSuccessMobilityRepository(status = dummyMobilityNetworkMultipleStations())
            val appStateRepo = FakeEmptyAppStateRepository()

            val getUserOriginFlowUseCase = GetUserOriginFlowUseCase(locationRepo)
            val startLocationUpdateUseCase = StartLocationUpdateUseCase(FakeLocationUpdateStarter())
            val setTabSelectionUseCase = SetTabSelectionUseCase(appStateRepo)
            val getTripOriginStationFlowUseCase = GetTripOriginStationFlowUseCase(locationRepo)

            val vm =
                FindViewModel(
                    startUserLocationUpdateUseCase = startLocationUpdateUseCase,
                    getUserLocationFlowUseCase = getUserOriginFlowUseCase,
                    loadNearestMobilityNetworkStatusUseCase = createLoadNearestUseCase(locationRepo, mobilityRepo),
                    setTabSelectionUseCase = setTabSelectionUseCase,
                    getTripDestinationStationUseCase = GetTripDestinationStationFlowUseCase(locationRepo),
                    autoSelectTripOriginStationUseCase =
                        AutoSelectTripOriginStationUseCase(
                            getUserLocationFlowUseCase = getUserOriginFlowUseCase,
                            getMobilityNetworkStatusFlowUseCase = GetMobilityNetworkStatusFlowUseCase(mobilityRepo),
                            getTripOriginStationFlowUseCase = getTripOriginStationFlowUseCase,
                            setTripOriginStationUseCase = SetTripOriginStationUseCase(locationRepo),
                        ),
                    setOptimalTripUseCase =
                        SetOptimalTripUseCase(
                            getSearchResultFlowUseCase = GetSearchResultFlowUseCase(locationRepo),
                            getMobilityNetworkStatusFlowUseCase = GetMobilityNetworkStatusFlowUseCase(mobilityRepo),
                            setTripOriginStationUseCase = SetTripOriginStationUseCase(locationRepo),
                            setTripDestinationStationUseCase = SetTripDestinationStationUseCase(locationRepo),
                            setTripDestinationUseCase = SetTripDestinationUseCase(locationRepo),
                        ),
                )

            // Wait for initial load
            advanceUntilIdle()

            // Act & Assert: test UI event emission
            vm.uiEventChannel.test {
                vm.onPageSelected(TabSelection.DESTINATION)

                // Assert: event should be emitted
                assertEquals(FindUiEvent.ExpandBottomSheet, awaitItem())

                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `onLocationPermissionGranted with successful location flow hides error and naughty button`() =
        runTest {
            val coordinates = Coordinates(latitude = 45.5, longitude = -73.6)
            val locationRepo = FakeSuccessLocationRepository(Result.success(coordinates))
            val mobilityRepo = FakeSuccessMobilityRepository(status = dummyMobilityNetworkMultipleStations())
            val appStateRepo = FakeEmptyAppStateRepository()

            val getUserOriginFlowUseCase = GetUserOriginFlowUseCase(locationRepo)
            val startLocationUpdateUseCase = StartLocationUpdateUseCase(FakeLocationUpdateStarter())
            val setTabSelectionUseCase = SetTabSelectionUseCase(appStateRepo)
            val getTripOriginStationFlowUseCase = GetTripOriginStationFlowUseCase(locationRepo)

            val vm =
                FindViewModel(
                    startUserLocationUpdateUseCase = startLocationUpdateUseCase,
                    getUserLocationFlowUseCase = getUserOriginFlowUseCase,
                    loadNearestMobilityNetworkStatusUseCase = createLoadNearestUseCase(locationRepo, mobilityRepo),
                    setTabSelectionUseCase = setTabSelectionUseCase,
                    getTripDestinationStationUseCase = GetTripDestinationStationFlowUseCase(locationRepo),
                    autoSelectTripOriginStationUseCase =
                        AutoSelectTripOriginStationUseCase(
                            getUserLocationFlowUseCase = getUserOriginFlowUseCase,
                            getMobilityNetworkStatusFlowUseCase = GetMobilityNetworkStatusFlowUseCase(mobilityRepo),
                            getTripOriginStationFlowUseCase = getTripOriginStationFlowUseCase,
                            setTripOriginStationUseCase = SetTripOriginStationUseCase(locationRepo),
                        ),
                    setOptimalTripUseCase =
                        SetOptimalTripUseCase(
                            getSearchResultFlowUseCase = GetSearchResultFlowUseCase(locationRepo),
                            getMobilityNetworkStatusFlowUseCase = GetMobilityNetworkStatusFlowUseCase(mobilityRepo),
                            setTripOriginStationUseCase = SetTripOriginStationUseCase(locationRepo),
                            setTripDestinationStationUseCase = SetTripDestinationStationUseCase(locationRepo),
                            setTripDestinationUseCase = SetTripDestinationUseCase(locationRepo),
                        ),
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
        }

    @Test
    fun `onLocationPermissionGranted with PermissionDenied exception emits LaunchLocationPermissionRequest event`() =
        runTest {
            val locationRepo = FakeFailureLocationRepository(PermissionDenied)
            val mobilityRepo = FakeSuccessMobilityRepository(status = dummyMobilityNetworkMultipleStations())
            val appStateRepo = FakeEmptyAppStateRepository()

            val getUserOriginFlowUseCase = GetUserOriginFlowUseCase(locationRepo)
            val startLocationUpdateUseCase = StartLocationUpdateUseCase(FakeLocationUpdateStarter())
            val setTabSelectionUseCase = SetTabSelectionUseCase(appStateRepo)
            val getTripOriginStationFlowUseCase = GetTripOriginStationFlowUseCase(locationRepo)

            val vm =
                FindViewModel(
                    startUserLocationUpdateUseCase = startLocationUpdateUseCase,
                    getUserLocationFlowUseCase = getUserOriginFlowUseCase,
                    loadNearestMobilityNetworkStatusUseCase = createLoadNearestUseCase(locationRepo, mobilityRepo),
                    setTabSelectionUseCase = setTabSelectionUseCase,
                    getTripDestinationStationUseCase = GetTripDestinationStationFlowUseCase(locationRepo),
                    autoSelectTripOriginStationUseCase =
                        AutoSelectTripOriginStationUseCase(
                            getUserLocationFlowUseCase = getUserOriginFlowUseCase,
                            getMobilityNetworkStatusFlowUseCase = GetMobilityNetworkStatusFlowUseCase(mobilityRepo),
                            getTripOriginStationFlowUseCase = getTripOriginStationFlowUseCase,
                            setTripOriginStationUseCase = SetTripOriginStationUseCase(locationRepo),
                        ),
                    setOptimalTripUseCase =
                        SetOptimalTripUseCase(
                            getSearchResultFlowUseCase = GetSearchResultFlowUseCase(locationRepo),
                            getMobilityNetworkStatusFlowUseCase = GetMobilityNetworkStatusFlowUseCase(mobilityRepo),
                            setTripOriginStationUseCase = SetTripOriginStationUseCase(locationRepo),
                            setTripDestinationStationUseCase = SetTripDestinationStationUseCase(locationRepo),
                            setTripDestinationUseCase = SetTripDestinationUseCase(locationRepo),
                        ),
                )

            // Wait for initial load
            advanceUntilIdle()

            // Act & Assert: test UI event emission
            vm.uiEventChannel.test {
                vm.onLocationPermissionGranted()
                advanceUntilIdle()
                assertEquals(FindUiEvent.LaunchLocationPermissionRequest, awaitItem())
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `onLocationPermissionGranted with PermissionDeniedForever exception emits OpenAppSettings event`() =
        runTest {
            val locationRepo = FakeFailureLocationRepository(PermissionDeniedForever)
            val mobilityRepo = FakeSuccessMobilityRepository(status = dummyMobilityNetworkMultipleStations())
            val appStateRepo = FakeEmptyAppStateRepository()

            val getUserOriginFlowUseCase = GetUserOriginFlowUseCase(locationRepo)
            val startLocationUpdateUseCase = StartLocationUpdateUseCase(FakeLocationUpdateStarter())
            val setTabSelectionUseCase = SetTabSelectionUseCase(appStateRepo)
            val getTripOriginStationFlowUseCase = GetTripOriginStationFlowUseCase(locationRepo)

            val vm =
                FindViewModel(
                    startUserLocationUpdateUseCase = startLocationUpdateUseCase,
                    getUserLocationFlowUseCase = getUserOriginFlowUseCase,
                    loadNearestMobilityNetworkStatusUseCase = createLoadNearestUseCase(locationRepo, mobilityRepo),
                    setTabSelectionUseCase = setTabSelectionUseCase,
                    getTripDestinationStationUseCase = GetTripDestinationStationFlowUseCase(locationRepo),
                    autoSelectTripOriginStationUseCase =
                        AutoSelectTripOriginStationUseCase(
                            getUserLocationFlowUseCase = getUserOriginFlowUseCase,
                            getMobilityNetworkStatusFlowUseCase = GetMobilityNetworkStatusFlowUseCase(mobilityRepo),
                            getTripOriginStationFlowUseCase = getTripOriginStationFlowUseCase,
                            setTripOriginStationUseCase = SetTripOriginStationUseCase(locationRepo),
                        ),
                    setOptimalTripUseCase =
                        SetOptimalTripUseCase(
                            getSearchResultFlowUseCase = GetSearchResultFlowUseCase(locationRepo),
                            getMobilityNetworkStatusFlowUseCase = GetMobilityNetworkStatusFlowUseCase(mobilityRepo),
                            setTripOriginStationUseCase = SetTripOriginStationUseCase(locationRepo),
                            setTripDestinationStationUseCase = SetTripDestinationStationUseCase(locationRepo),
                            setTripDestinationUseCase = SetTripDestinationUseCase(locationRepo),
                        ),
                )

            // Wait for initial load
            advanceUntilIdle()

            // Act & Assert: test UI event emission
            vm.uiEventChannel.test {
                vm.onLocationPermissionGranted()
                advanceUntilIdle()
                assertEquals(FindUiEvent.OpenAppSettings, awaitItem())
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `onLocationPermissionGranted with NoTracking exception shows appropriate error message`() =
        runTest {
            val locationRepo = FakeFailureLocationRepository(NoTracking)
            val mobilityRepo = FakeSuccessMobilityRepository(status = dummyMobilityNetworkMultipleStations())
            val appStateRepo = FakeEmptyAppStateRepository()

            val getUserOriginFlowUseCase = GetUserOriginFlowUseCase(locationRepo)
            val startLocationUpdateUseCase = StartLocationUpdateUseCase(FakeLocationUpdateStarter())
            val setTabSelectionUseCase = SetTabSelectionUseCase(appStateRepo)
            val getTripOriginStationFlowUseCase = GetTripOriginStationFlowUseCase(locationRepo)

            val vm =
                FindViewModel(
                    startUserLocationUpdateUseCase = startLocationUpdateUseCase,
                    getUserLocationFlowUseCase = getUserOriginFlowUseCase,
                    loadNearestMobilityNetworkStatusUseCase = createLoadNearestUseCase(locationRepo, mobilityRepo),
                    setTabSelectionUseCase = setTabSelectionUseCase,
                    getTripDestinationStationUseCase = GetTripDestinationStationFlowUseCase(locationRepo),
                    autoSelectTripOriginStationUseCase =
                        AutoSelectTripOriginStationUseCase(
                            getUserLocationFlowUseCase = getUserOriginFlowUseCase,
                            getMobilityNetworkStatusFlowUseCase = GetMobilityNetworkStatusFlowUseCase(mobilityRepo),
                            getTripOriginStationFlowUseCase = getTripOriginStationFlowUseCase,
                            setTripOriginStationUseCase = SetTripOriginStationUseCase(locationRepo),
                        ),
                    setOptimalTripUseCase =
                        SetOptimalTripUseCase(
                            getSearchResultFlowUseCase = GetSearchResultFlowUseCase(locationRepo),
                            getMobilityNetworkStatusFlowUseCase = GetMobilityNetworkStatusFlowUseCase(mobilityRepo),
                            setTripOriginStationUseCase = SetTripOriginStationUseCase(locationRepo),
                            setTripDestinationStationUseCase = SetTripDestinationStationUseCase(locationRepo),
                            setTripDestinationUseCase = SetTripDestinationUseCase(locationRepo),
                        ),
                )

            // Wait for initial load
            advanceUntilIdle()

            // Act: grant location permission
            vm.onLocationPermissionGranted()
            advanceUntilIdle()

            // Assert: error message should be shown
            assertTrue(vm.uiState.value.isErrorMessageVisible)
            assertEquals("Location tracking is OFF", vm.uiState.value.errorMessage)
        }

    @Test
    fun `onLocationPermissionGranted with Waiting exception shows appropriate error message`() =
        runTest {
            val locationRepo = FakeFailureLocationRepository(Waiting)
            val mobilityRepo = FakeSuccessMobilityRepository(status = dummyMobilityNetworkMultipleStations())
            val appStateRepo = FakeEmptyAppStateRepository()

            val getUserOriginFlowUseCase = GetUserOriginFlowUseCase(locationRepo)
            val startLocationUpdateUseCase = StartLocationUpdateUseCase(FakeLocationUpdateStarter())
            val setTabSelectionUseCase = SetTabSelectionUseCase(FakeEmptyAppStateRepository())
            val getTripOriginStationFlowUseCase = GetTripOriginStationFlowUseCase(locationRepo)

            val vm =
                FindViewModel(
                    startUserLocationUpdateUseCase = startLocationUpdateUseCase,
                    getUserLocationFlowUseCase = getUserOriginFlowUseCase,
                    loadNearestMobilityNetworkStatusUseCase = createLoadNearestUseCase(locationRepo, mobilityRepo),
                    setTabSelectionUseCase = setTabSelectionUseCase,
                    getTripDestinationStationUseCase = GetTripDestinationStationFlowUseCase(locationRepo),
                    autoSelectTripOriginStationUseCase =
                        AutoSelectTripOriginStationUseCase(
                            getUserLocationFlowUseCase = getUserOriginFlowUseCase,
                            getMobilityNetworkStatusFlowUseCase = GetMobilityNetworkStatusFlowUseCase(mobilityRepo),
                            getTripOriginStationFlowUseCase = getTripOriginStationFlowUseCase,
                            setTripOriginStationUseCase = SetTripOriginStationUseCase(locationRepo),
                        ),
                    setOptimalTripUseCase =
                        SetOptimalTripUseCase(
                            getSearchResultFlowUseCase = GetSearchResultFlowUseCase(locationRepo),
                            getMobilityNetworkStatusFlowUseCase = GetMobilityNetworkStatusFlowUseCase(mobilityRepo),
                            setTripOriginStationUseCase = SetTripOriginStationUseCase(locationRepo),
                            setTripDestinationStationUseCase = SetTripDestinationStationUseCase(locationRepo),
                            setTripDestinationUseCase = SetTripDestinationUseCase(locationRepo),
                        ),
                )

            // Wait for initial load
            advanceUntilIdle()

            // Act: grant location permission
            vm.onLocationPermissionGranted()
            advanceUntilIdle()

            // Assert: error message should be shown
            assertTrue(vm.uiState.value.isErrorMessageVisible)
            assertEquals("Location tracking is waiting on fix", vm.uiState.value.errorMessage)
        }

    @Test
    fun `onLocationPermissionGranted with Error exception shows error message`() =
        runTest {
            val errorMessage = "Custom location error"
            val locationRepo = FakeFailureLocationRepository(UserLocationUpdateException.Error(errorMessage))
            val mobilityRepo = FakeSuccessMobilityRepository(status = dummyMobilityNetworkMultipleStations())
            val appStateRepo = FakeEmptyAppStateRepository()

            val getUserOriginFlowUseCase = GetUserOriginFlowUseCase(locationRepo)
            val startLocationUpdateUseCase = StartLocationUpdateUseCase(FakeLocationUpdateStarter())
            val setTabSelectionUseCase = SetTabSelectionUseCase(FakeEmptyAppStateRepository())
            val getTripOriginStationFlowUseCase = GetTripOriginStationFlowUseCase(locationRepo)

            val vm =
                FindViewModel(
                    startUserLocationUpdateUseCase = startLocationUpdateUseCase,
                    getUserLocationFlowUseCase = getUserOriginFlowUseCase,
                    loadNearestMobilityNetworkStatusUseCase = createLoadNearestUseCase(locationRepo, mobilityRepo),
                    setTabSelectionUseCase = setTabSelectionUseCase,
                    getTripDestinationStationUseCase = GetTripDestinationStationFlowUseCase(locationRepo),
                    autoSelectTripOriginStationUseCase =
                        AutoSelectTripOriginStationUseCase(
                            getUserLocationFlowUseCase = getUserOriginFlowUseCase,
                            getMobilityNetworkStatusFlowUseCase = GetMobilityNetworkStatusFlowUseCase(mobilityRepo),
                            getTripOriginStationFlowUseCase = getTripOriginStationFlowUseCase,
                            setTripOriginStationUseCase = SetTripOriginStationUseCase(locationRepo),
                        ),
                    setOptimalTripUseCase =
                        SetOptimalTripUseCase(
                            getSearchResultFlowUseCase = GetSearchResultFlowUseCase(locationRepo),
                            getMobilityNetworkStatusFlowUseCase = GetMobilityNetworkStatusFlowUseCase(mobilityRepo),
                            setTripOriginStationUseCase = SetTripOriginStationUseCase(locationRepo),
                            setTripDestinationStationUseCase = SetTripDestinationStationUseCase(locationRepo),
                            setTripDestinationUseCase = SetTripDestinationUseCase(locationRepo),
                        ),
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
        }

    @Test
    fun `onLocationPermissionGranted with unknown exception shows error message`() =
        runTest {
            val unknownException = RuntimeException("Unknown location error")
            val locationRepo = FakeFailureLocationRepository(unknownException)
            val mobilityRepo = FakeSuccessMobilityRepository(status = dummyMobilityNetworkMultipleStations())
            val appStateRepo = FakeEmptyAppStateRepository()

            val getUserOriginFlowUseCase = GetUserOriginFlowUseCase(locationRepo)
            val startLocationUpdateUseCase = StartLocationUpdateUseCase(FakeLocationUpdateStarter())
            val setTabSelectionUseCase = SetTabSelectionUseCase(FakeEmptyAppStateRepository())
            val getTripOriginStationFlowUseCase = GetTripOriginStationFlowUseCase(locationRepo)

            val vm =
                FindViewModel(
                    startUserLocationUpdateUseCase = startLocationUpdateUseCase,
                    getUserLocationFlowUseCase = getUserOriginFlowUseCase,
                    loadNearestMobilityNetworkStatusUseCase = createLoadNearestUseCase(locationRepo, mobilityRepo),
                    setTabSelectionUseCase = setTabSelectionUseCase,
                    getTripDestinationStationUseCase = GetTripDestinationStationFlowUseCase(locationRepo),
                    autoSelectTripOriginStationUseCase =
                        AutoSelectTripOriginStationUseCase(
                            getUserLocationFlowUseCase = getUserOriginFlowUseCase,
                            getMobilityNetworkStatusFlowUseCase = GetMobilityNetworkStatusFlowUseCase(mobilityRepo),
                            getTripOriginStationFlowUseCase = getTripOriginStationFlowUseCase,
                            setTripOriginStationUseCase = SetTripOriginStationUseCase(locationRepo),
                        ),
                    setOptimalTripUseCase =
                        SetOptimalTripUseCase(
                            getSearchResultFlowUseCase = GetSearchResultFlowUseCase(locationRepo),
                            getMobilityNetworkStatusFlowUseCase = GetMobilityNetworkStatusFlowUseCase(mobilityRepo),
                            setTripOriginStationUseCase = SetTripOriginStationUseCase(locationRepo),
                            setTripDestinationStationUseCase = SetTripDestinationStationUseCase(locationRepo),
                            setTripDestinationUseCase = SetTripDestinationUseCase(locationRepo),
                        ),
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
        }

    @Test
    fun `onLocationPermissionGranted with empty flow does not emit events`() =
        runTest {
            val locationRepo = FakeEmptyLocationRepository()
            val mobilityRepo = FakeSuccessMobilityRepository(status = dummyMobilityNetworkMultipleStations())
            val appStateRepo = FakeEmptyAppStateRepository()

            val getUserOriginFlowUseCase = GetUserOriginFlowUseCase(locationRepo)
            val startLocationUpdateUseCase = StartLocationUpdateUseCase(FakeLocationUpdateStarter())
            val setTabSelectionUseCase = SetTabSelectionUseCase(appStateRepo)
            val getTripOriginStationFlowUseCase = GetTripOriginStationFlowUseCase(locationRepo)

            val vm =
                FindViewModel(
                    startUserLocationUpdateUseCase = startLocationUpdateUseCase,
                    getUserLocationFlowUseCase = getUserOriginFlowUseCase,
                    loadNearestMobilityNetworkStatusUseCase = createLoadNearestUseCase(locationRepo, mobilityRepo),
                    setTabSelectionUseCase = setTabSelectionUseCase,
                    getTripDestinationStationUseCase = GetTripDestinationStationFlowUseCase(locationRepo),
                    autoSelectTripOriginStationUseCase =
                        AutoSelectTripOriginStationUseCase(
                            getUserLocationFlowUseCase = getUserOriginFlowUseCase,
                            getMobilityNetworkStatusFlowUseCase = GetMobilityNetworkStatusFlowUseCase(mobilityRepo),
                            getTripOriginStationFlowUseCase = getTripOriginStationFlowUseCase,
                            setTripOriginStationUseCase = SetTripOriginStationUseCase(locationRepo),
                        ),
                    setOptimalTripUseCase =
                        SetOptimalTripUseCase(
                            getSearchResultFlowUseCase = GetSearchResultFlowUseCase(locationRepo),
                            getMobilityNetworkStatusFlowUseCase = GetMobilityNetworkStatusFlowUseCase(mobilityRepo),
                            setTripOriginStationUseCase = SetTripOriginStationUseCase(locationRepo),
                            setTripDestinationStationUseCase = SetTripDestinationStationUseCase(locationRepo),
                            setTripDestinationUseCase = SetTripDestinationUseCase(locationRepo),
                        ),
                )

            // Wait for initial load
            advanceUntilIdle()

            // Act & Assert: test that no UI events are emitted
            vm.uiEventChannel.test {
                vm.onLocationPermissionGranted()
                advanceUntilIdle()
                expectNoEvents()
            }
        }

    @Test
    fun `tripOriginAutoSelect sets nearest available station when conditions are met`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val userCoordinates = Coordinates(45.5, -73.6)
            val locationRepo = FakeSuccessLocationRepository(Result.success(userCoordinates))
            val stationStatus = dummyMobilityNetworkMultipleStations()
            val networkLocations =
                listOf(
                    MobilityNetworkLocation(
                        id = stationStatus.id,
                        name = stationStatus.id,
                        href = "href",
                        location = Coordinates(514.0, 514.0),
                        city = "mtl",
                    ),
                )
            val mobilityRepo = FakeSuccessMobilityRepository(status = stationStatus, networkList = networkLocations)

            val getUserOriginFlowUseCase = GetUserOriginFlowUseCase(locationRepo)
            val getMobilityNetworkStatusFlowUseCase = GetMobilityNetworkStatusFlowUseCase(mobilityRepo)
            val getTripOriginStationFlowUseCase = GetTripOriginStationFlowUseCase(locationRepo)
            val setTripOriginStationUseCase = SetTripOriginStationUseCase(locationRepo)
            val startLocationUpdateUseCase = StartLocationUpdateUseCase(FakeLocationUpdateStarter())

            val loadNearestUseCase =
                LoadNearestMobilityNetworkStatusUseCase(
                    getLocationUseCase = getUserOriginFlowUseCase,
                    getMobilityNetworkListUseCase = GetMobilityNetworkListUseCase(mobilityRepo),
                    getNearestMobilityNetworkIdUseCase = GetNearestMobilityNetworkIdUseCase(),
                    setCurrentMobilityNetworkIdUseCase = SetCurrentMobilityNetworkIdUseCase(mobilityRepo),
                    refreshMobilityNetworkStatusUseCase = RefreshMobilityNetworkStatusUseCase(mobilityRepo),
                )
            val setTabSelectionUseCase = SetTabSelectionUseCase(FakeEmptyAppStateRepository())

            FindViewModel(
                startUserLocationUpdateUseCase = startLocationUpdateUseCase,
                getUserLocationFlowUseCase = getUserOriginFlowUseCase,
                loadNearestMobilityNetworkStatusUseCase = loadNearestUseCase,
                setTabSelectionUseCase = setTabSelectionUseCase,
                getTripDestinationStationUseCase = GetTripDestinationStationFlowUseCase(locationRepo),
                autoSelectTripOriginStationUseCase =
                    AutoSelectTripOriginStationUseCase(
                        getUserLocationFlowUseCase = getUserOriginFlowUseCase,
                        getMobilityNetworkStatusFlowUseCase = getMobilityNetworkStatusFlowUseCase,
                        getTripOriginStationFlowUseCase = getTripOriginStationFlowUseCase,
                        setTripOriginStationUseCase = setTripOriginStationUseCase,
                    ),
                setOptimalTripUseCase =
                    SetOptimalTripUseCase(
                        getSearchResultFlowUseCase = GetSearchResultFlowUseCase(locationRepo),
                        getMobilityNetworkStatusFlowUseCase = getMobilityNetworkStatusFlowUseCase,
                        setTripOriginStationUseCase = setTripOriginStationUseCase,
                        setTripDestinationStationUseCase = SetTripDestinationStationUseCase(locationRepo),
                        setTripDestinationUseCase = SetTripDestinationUseCase(locationRepo),
                    ),
            )

            advanceUntilIdle()

            val origin = GetTripOriginStationFlowUseCase(locationRepo)().value
            assertNotNull(origin)
            assertTrue(origin.id in listOf("st-1", "st-2"))
        }

    @Test
    fun `tripOriginAutoSelect stops when trip origin becomes non-null`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val userCoordinates = Coordinates(45.5, -73.6)
            val locationRepo = FakeSuccessLocationRepository(Result.success(userCoordinates))
            val mobilityRepo = FakeSuccessMobilityRepository(status = dummyMobilityNetworkMultipleStations())
            val appStateRepo = FakeEmptyAppStateRepository()

            val getUserOriginFlowUseCase = GetUserOriginFlowUseCase(locationRepo)
            val startLocationUpdateUseCase = StartLocationUpdateUseCase(FakeLocationUpdateStarter())
            val getMobilityNetworkStatusFlowUseCase = GetMobilityNetworkStatusFlowUseCase(mobilityRepo)
            val getTripOriginStationFlowUseCase = GetTripOriginStationFlowUseCase(locationRepo)
            val setTripOriginStationUseCase = SetTripOriginStationUseCase(locationRepo)
            val setTabSelectionUseCase = SetTabSelectionUseCase(appStateRepo)

            val existingOrigin = TripStep.OriginStation(userCoordinates, "existingid", "existingName", 0)
            SetTripOriginStationUseCase(locationRepo)(existingOrigin)

            FindViewModel(
                startUserLocationUpdateUseCase = startLocationUpdateUseCase,
                getUserLocationFlowUseCase = getUserOriginFlowUseCase,
                loadNearestMobilityNetworkStatusUseCase = createLoadNearestUseCase(locationRepo, mobilityRepo),
                setTabSelectionUseCase = setTabSelectionUseCase,
                getTripDestinationStationUseCase = GetTripDestinationStationFlowUseCase(locationRepo),
                autoSelectTripOriginStationUseCase =
                    AutoSelectTripOriginStationUseCase(
                        getUserLocationFlowUseCase = getUserOriginFlowUseCase,
                        getMobilityNetworkStatusFlowUseCase = getMobilityNetworkStatusFlowUseCase,
                        getTripOriginStationFlowUseCase = getTripOriginStationFlowUseCase,
                        setTripOriginStationUseCase = setTripOriginStationUseCase,
                    ),
                setOptimalTripUseCase =
                    SetOptimalTripUseCase(
                        getSearchResultFlowUseCase = GetSearchResultFlowUseCase(locationRepo),
                        getMobilityNetworkStatusFlowUseCase = getMobilityNetworkStatusFlowUseCase,
                        setTripOriginStationUseCase = setTripOriginStationUseCase,
                        setTripDestinationStationUseCase = SetTripDestinationStationUseCase(locationRepo),
                        setTripDestinationUseCase = SetTripDestinationUseCase(locationRepo),
                    ),
            )

            advanceUntilIdle()

            val origin = GetTripOriginStationFlowUseCase(locationRepo)().value
            assertEquals(existingOrigin, origin)
        }

    @Test
    fun `tripOriginAutoSelect handles empty station list`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val userCoordinates = Coordinates(45.5, -73.6)
            val locationRepo = FakeSuccessLocationRepository(Result.success(userCoordinates))
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    status = dummyMobilityNetworkMultipleStations().copy(stationList = emptyList()),
                )
            val appStateRepo = FakeEmptyAppStateRepository()

            val getUserOriginFlowUseCase = GetUserOriginFlowUseCase(locationRepo)
            val startLocationUpdateUseCase = StartLocationUpdateUseCase(FakeLocationUpdateStarter())
            val setTabSelectionUseCase = SetTabSelectionUseCase(appStateRepo)

            FindViewModel(
                startUserLocationUpdateUseCase = startLocationUpdateUseCase,
                getUserLocationFlowUseCase = getUserOriginFlowUseCase,
                loadNearestMobilityNetworkStatusUseCase = createLoadNearestUseCase(locationRepo, mobilityRepo),
                setTabSelectionUseCase = setTabSelectionUseCase,
                getTripDestinationStationUseCase = GetTripDestinationStationFlowUseCase(locationRepo),
                autoSelectTripOriginStationUseCase =
                    AutoSelectTripOriginStationUseCase(
                        getUserLocationFlowUseCase = getUserOriginFlowUseCase,
                        getMobilityNetworkStatusFlowUseCase = GetMobilityNetworkStatusFlowUseCase(mobilityRepo),
                        getTripOriginStationFlowUseCase = GetTripOriginStationFlowUseCase(locationRepo),
                        setTripOriginStationUseCase = SetTripOriginStationUseCase(locationRepo),
                    ),
                setOptimalTripUseCase =
                    SetOptimalTripUseCase(
                        getSearchResultFlowUseCase = GetSearchResultFlowUseCase(locationRepo),
                        getMobilityNetworkStatusFlowUseCase = GetMobilityNetworkStatusFlowUseCase(mobilityRepo),
                        setTripOriginStationUseCase = SetTripOriginStationUseCase(locationRepo),
                        setTripDestinationStationUseCase = SetTripDestinationStationUseCase(locationRepo),
                        setTripDestinationUseCase = SetTripDestinationUseCase(locationRepo),
                    ),
            )

            advanceUntilIdle()

            assertNull(GetTripOriginStationFlowUseCase(locationRepo)().value)
        }

    @Test
    fun `tripOriginAutoSelect handles user location failure`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val locationRepo = FakeFailureLocationRepository(PermissionDenied)
            val mobilityRepo = FakeSuccessMobilityRepository(status = dummyMobilityNetworkMultipleStations())
            val appStateRepo = FakeEmptyAppStateRepository()

            val getUserOriginFlowUseCase = GetUserOriginFlowUseCase(locationRepo)
            val startLocationUpdateUseCase = StartLocationUpdateUseCase(FakeLocationUpdateStarter())
            val setTabSelectionUseCase = SetTabSelectionUseCase(appStateRepo)

            FindViewModel(
                startUserLocationUpdateUseCase = startLocationUpdateUseCase,
                getUserLocationFlowUseCase = getUserOriginFlowUseCase,
                loadNearestMobilityNetworkStatusUseCase = createLoadNearestUseCase(locationRepo, mobilityRepo),
                setTabSelectionUseCase = setTabSelectionUseCase,
                getTripDestinationStationUseCase = GetTripDestinationStationFlowUseCase(locationRepo),
                autoSelectTripOriginStationUseCase =
                    AutoSelectTripOriginStationUseCase(
                        getUserLocationFlowUseCase = getUserOriginFlowUseCase,
                        getMobilityNetworkStatusFlowUseCase = GetMobilityNetworkStatusFlowUseCase(mobilityRepo),
                        getTripOriginStationFlowUseCase = GetTripOriginStationFlowUseCase(locationRepo),
                        setTripOriginStationUseCase = SetTripOriginStationUseCase(locationRepo),
                    ),
                setOptimalTripUseCase =
                    SetOptimalTripUseCase(
                        getSearchResultFlowUseCase = GetSearchResultFlowUseCase(locationRepo),
                        getMobilityNetworkStatusFlowUseCase = GetMobilityNetworkStatusFlowUseCase(mobilityRepo),
                        setTripOriginStationUseCase = SetTripOriginStationUseCase(locationRepo),
                        setTripDestinationStationUseCase = SetTripDestinationStationUseCase(locationRepo),
                        setTripDestinationUseCase = SetTripDestinationUseCase(locationRepo),
                    ),
            )

            advanceUntilIdle()

            assertNull(GetTripOriginStationFlowUseCase(locationRepo)().value)
        }

    @Test
    fun `onPageSelected with DESTINATION and existing destination station emits no event`() =
        runTest {
            // arrange
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val userCoords = Coordinates(10.0, 20.0)
            val locationRepo = FakeSuccessLocationRepository(Result.success(userCoords))
            val mobilityRepo = FakeSuccessMobilityRepository(status = dummyMobilityNetworkMultipleStations())
            val appStateRepo = FakeEmptyAppStateRepository()

            // pre‐set a destination station so getTripDestinationStationFlowUseCase().value != null
            val destStation =
                TripStep.DestinationStation(
                    id = "dest-1",
                    coordinates = Coordinates(0.0, 0.0),
                    name = "Home",
                    slotCount = 3,
                )
            SetTripDestinationStationUseCase(locationRepo)(destStation)

            val vm =
                FindViewModel(
                    startUserLocationUpdateUseCase = StartLocationUpdateUseCase(FakeLocationUpdateStarter()),
                    getUserLocationFlowUseCase = GetUserOriginFlowUseCase(locationRepo),
                    loadNearestMobilityNetworkStatusUseCase = createLoadNearestUseCase(locationRepo, mobilityRepo),
                    setTabSelectionUseCase = SetTabSelectionUseCase(appStateRepo),
                    getTripDestinationStationUseCase = GetTripDestinationStationFlowUseCase(locationRepo),
                    autoSelectTripOriginStationUseCase =
                        AutoSelectTripOriginStationUseCase(
                            GetUserOriginFlowUseCase(locationRepo),
                            GetMobilityNetworkStatusFlowUseCase(mobilityRepo),
                            GetTripOriginStationFlowUseCase(locationRepo),
                            SetTripOriginStationUseCase(locationRepo),
                        ),
                    setOptimalTripUseCase =
                        SetOptimalTripUseCase(
                            GetSearchResultFlowUseCase(locationRepo),
                            GetMobilityNetworkStatusFlowUseCase(mobilityRepo),
                            SetTripOriginStationUseCase(locationRepo),
                            SetTripDestinationStationUseCase(locationRepo),
                            SetTripDestinationUseCase(locationRepo),
                        ),
                )
            advanceUntilIdle()

            // act
            vm.uiEventChannel.test {
                vm.onPageSelected(TabSelection.DESTINATION)
                // assert: because destination station was already set, no ExpandBottomSheet is emitted
                expectNoEvents()
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `onPageSelected with DESTINATION and pre-set destination station emits no event`() =
        runTest {
            // arrange
            val locationRepo = FakeEmptyLocationRepository()
            val mobilityRepo = FakeSuccessMobilityRepository(status = dummyMobilityNetworkMultipleStations())
            val appStateRepo = FakeEmptyAppStateRepository()

            // pre-set a destination station so getTripDestinationStationFlowUseCase().value != null
            val dest =
                TripStep.DestinationStation(
                    id = "dest-1",
                    coordinates = Coordinates(0.0, 0.0),
                    name = "Home",
                    slotCount = 5,
                )
            SetTripDestinationStationUseCase(locationRepo)(dest)

            val vm =
                FindViewModel(
                    startUserLocationUpdateUseCase = StartLocationUpdateUseCase(FakeLocationUpdateStarter()),
                    getUserLocationFlowUseCase = GetUserOriginFlowUseCase(locationRepo),
                    loadNearestMobilityNetworkStatusUseCase =
                        createLoadNearestUseCase(locationRepo, mobilityRepo),
                    setTabSelectionUseCase = SetTabSelectionUseCase(appStateRepo),
                    getTripDestinationStationUseCase = GetTripDestinationStationFlowUseCase(locationRepo),
                    autoSelectTripOriginStationUseCase =
                        AutoSelectTripOriginStationUseCase(
                            getUserLocationFlowUseCase = GetUserOriginFlowUseCase(locationRepo),
                            getMobilityNetworkStatusFlowUseCase = GetMobilityNetworkStatusFlowUseCase(mobilityRepo),
                            getTripOriginStationFlowUseCase = GetTripOriginStationFlowUseCase(locationRepo),
                            setTripOriginStationUseCase = SetTripOriginStationUseCase(locationRepo),
                        ),
                    setOptimalTripUseCase =
                        SetOptimalTripUseCase(
                            getSearchResultFlowUseCase = GetSearchResultFlowUseCase(locationRepo),
                            getMobilityNetworkStatusFlowUseCase = GetMobilityNetworkStatusFlowUseCase(mobilityRepo),
                            setTripOriginStationUseCase = SetTripOriginStationUseCase(locationRepo),
                            setTripDestinationStationUseCase = SetTripDestinationStationUseCase(locationRepo),
                            setTripDestinationUseCase = SetTripDestinationUseCase(locationRepo),
                        ),
                )
            // wait for init block to finish
            advanceUntilIdle()

            // act & assert
            vm.uiEventChannel.test {
                vm.onPageSelected(TabSelection.DESTINATION)
                // since a destination station was already set, we should get *no* ExpandBottomSheet
                expectNoEvents()
                cancelAndIgnoreRemainingEvents()
            }
        }
}
