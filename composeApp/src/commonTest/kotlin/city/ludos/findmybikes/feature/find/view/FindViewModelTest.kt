/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 17, 2025 by nackko. (updated)
 */

package city.ludos.findmybikes.feature.find.view

import app.cash.turbine.test
import city.ludos.findmybikes.core.appstate.domain.usecase.ClearTripUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.GetTabSelectionFlowUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.SetTabSelectionUseCase
import city.ludos.findmybikes.core.domain.UserLocationUpdateException
import city.ludos.findmybikes.core.domain.UserLocationUpdateException.NoTracking
import city.ludos.findmybikes.core.domain.UserLocationUpdateException.PermissionDenied
import city.ludos.findmybikes.core.domain.UserLocationUpdateException.PermissionDeniedForever
import city.ludos.findmybikes.core.domain.UserLocationUpdateException.Waiting
import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection
import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection.ORIGIN
import city.ludos.findmybikes.core.domain.appstate.repository.AppStateRepositoryInterface
import city.ludos.findmybikes.core.domain.location.entity.Address
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.domain.location.repository.LocationRepositoryInterface
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.core.location.domain.usecase.AutoSelectTripOriginStationUseCase
import city.ludos.findmybikes.core.location.domain.usecase.Get20BestTripListUseCaseFlow
import city.ludos.findmybikes.core.location.domain.usecase.GetSearchResultFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripDestinationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripOriginStationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetOptimalTripUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripDestinationStationUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripDestinationUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripOriginStationUseCase
import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkDetails
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkDetailsFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkStationListFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetMobilityNetworkListUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetNearestMobilityNetworkDetailsUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetUserOriginFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.LoadNearestMobilityNetworkStatusUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.RefreshMobilityNetworkStatusUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.SetCurrentMobilityNetworkDetailsUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.StartLocationUpdateUseCase
import city.ludos.findmybikes.fake.core.appstate.data.repository.FakeEmptyAppStateRepository
import city.ludos.findmybikes.fake.core.location.data.FakeLocationUpdateStarter
import city.ludos.findmybikes.fake.core.location.data.repository.FakeEmptyLocationRepository
import city.ludos.findmybikes.fake.core.location.data.repository.FakeFailureLocationRepository
import city.ludos.findmybikes.fake.core.location.data.repository.FakeSuccessLocationRepository
import city.ludos.findmybikes.fake.core.mobility.data.repository.FakeSuccessMobilityRepository
import city.ludos.findmybikes.fake.core.mobility.domain.entity.dummyMobilityNetworkMultipleStations
import kotlinx.coroutines.CoroutineScope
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
import kotlin.test.assertTrue
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalCoroutinesApi::class, ExperimentalTime::class)
class FindViewModelTest {
    private fun createLoadNearestUseCase(
        locationRepository: LocationRepositoryInterface =
            FakeSuccessLocationRepository(Result.success(Coordinates(45.5, -73.6))),
        mobilityRepository: FakeSuccessMobilityRepository =
            FakeSuccessMobilityRepository(stationList = dummyMobilityNetworkMultipleStations().stationList),
        appStateRepository: AppStateRepositoryInterface = FakeEmptyAppStateRepository(),
    ): LoadNearestMobilityNetworkStatusUseCase =
        LoadNearestMobilityNetworkStatusUseCase(
            getLocationUseCase = GetUserOriginFlowUseCase(locationRepository),
            getMobilityNetworkListUseCase =
                GetMobilityNetworkListUseCase(
                    mobilityRepository = mobilityRepository,
                    appStateRepository = appStateRepository,
                ),
            getNearestMobilityNetworkDetailsUseCase = GetNearestMobilityNetworkDetailsUseCase(),
            setCurrentMobilityNetworkDetailsUseCase = SetCurrentMobilityNetworkDetailsUseCase(mobilityRepository),
            refreshMobilityNetworkStatusUseCase = RefreshMobilityNetworkStatusUseCase(mobilityRepository),
        )

    private fun makeViewModel(
        locationRepo: LocationRepositoryInterface,
        mobilityRepo: FakeSuccessMobilityRepository,
        appStateRepo: FakeEmptyAppStateRepository,
        scope: CoroutineScope,
    ): FindViewModel {
        val getUserOriginFlowUseCase = GetUserOriginFlowUseCase(locationRepo)
        val startLocationUpdateUseCase = StartLocationUpdateUseCase(FakeLocationUpdateStarter())
        val loadNearestMobilityNetworkStatusUseCase = createLoadNearestUseCase(locationRepo, mobilityRepo, appStateRepo)
        val setTabSelectionUseCase = SetTabSelectionUseCase(appStateRepo)
        val getTabSelectionFlowUseCase = GetTabSelectionFlowUseCase(appStateRepo)
        val getTripDestinationFlowUseCase = GetTripDestinationFlowUseCase(locationRepo)
        val getSearchResultFlowUseCase = GetSearchResultFlowUseCase(locationRepo)

        val autoSelectTripOriginStationUseCase =
            AutoSelectTripOriginStationUseCase(
                getUserLocationFlowUseCase = getUserOriginFlowUseCase,
                getCurrentMobilityNetworkStationListFlowUseCase = GetCurrentMobilityNetworkStationListFlowUseCase(mobilityRepo),
                getTripOriginStationFlowUseCase = GetTripOriginStationFlowUseCase(locationRepo),
                setTripOriginStationUseCase = SetTripOriginStationUseCase(locationRepo),
            )

        val setOptimalTripUseCase =
            SetOptimalTripUseCase(
                setTripOriginStationUseCase = SetTripOriginStationUseCase(locationRepo),
                setTripDestinationStationUseCase = SetTripDestinationStationUseCase(locationRepo),
                get20BestTripListUseCaseFlow =
                    Get20BestTripListUseCaseFlow(
                        getUserOriginFlowUseCase = getUserOriginFlowUseCase,
                        getCurrentMobilityNetworkStationListFlowUseCase = GetCurrentMobilityNetworkStationListFlowUseCase(mobilityRepo),
                        getTripDestinationUseCase = getTripDestinationFlowUseCase,
                        scope = scope,
                    ),
            )

        val clearTripUseCase =
            ClearTripUseCase(
                setTripDestinationUseCase = SetTripDestinationUseCase(locationRepo),
                setTripDestinationStationUseCase = SetTripDestinationStationUseCase(locationRepo),
                setTripOriginStationUseCase = SetTripOriginStationUseCase(locationRepo),
                autoSelectTripOriginStationUseCase = autoSelectTripOriginStationUseCase,
            )

        return FindViewModel(
            startUserLocationUpdateUseCase = startLocationUpdateUseCase,
            getUserLocationFlowUseCase = getUserOriginFlowUseCase,
            getCurrentMobilityNetworkDetailsFlowUseCase = GetCurrentMobilityNetworkDetailsFlowUseCase(mobilityRepo),
            loadNearestMobilityNetworkStatusUseCase = loadNearestMobilityNetworkStatusUseCase,
            setTabSelectionUseCase = setTabSelectionUseCase,
            getTabSelectionFlowUseCase = getTabSelectionFlowUseCase,
            getTripDestinationUseCase = getTripDestinationFlowUseCase,
            autoSelectTripOriginStationUseCase = autoSelectTripOriginStationUseCase,
            setOptimalTripUseCase = setOptimalTripUseCase,
            setTripDestinationUseCase = SetTripDestinationUseCase(locationRepo),
            getSearchResultFlowUseCase = getSearchResultFlowUseCase,
            clearTripUseCase = clearTripUseCase,
        )
    }

    @BeforeTest
    fun setup() = Dispatchers.setMain(StandardTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `onLocationPermissionNotGranted emits LaunchLocationPermissionRequest event and sets naughty button visible`() =
        runTest {
            val locationRepo = FakeEmptyLocationRepository()
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                )
            val appStateRepo = FakeEmptyAppStateRepository()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, this)

            advanceUntilIdle()
            assertFalse(vm.uiState.value.isNaughtyButtonVisible)

            vm.uiEventChannel.test {
                vm.onLocationPermissionNotGranted()
                assertEquals(FindUiEvent.LaunchLocationPermissionRequest, awaitItem())
                assertTrue(vm.uiState.value.isNaughtyButtonVisible)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `onLocationPermissionDenied sets naughty button visible`() =
        runTest {
            val locationRepo = FakeEmptyLocationRepository()
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                )
            val appStateRepo = FakeEmptyAppStateRepository()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, this)

            advanceUntilIdle()
            assertFalse(vm.uiState.value.isNaughtyButtonVisible)

            vm.onLocationPermissionDenied()
            assertTrue(vm.uiState.value.isNaughtyButtonVisible)
        }

    @Test
    fun `onNaughtyButtonClick emits OpenAppSettings event`() =
        runTest {
            val locationRepo = FakeEmptyLocationRepository()
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                )
            val appStateRepo = FakeEmptyAppStateRepository()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, this)

            advanceUntilIdle()

            vm.uiEventChannel.test {
                vm.onNaughtyButtonClick()
                assertEquals(FindUiEvent.OpenAppSettings, awaitItem())
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `onPageSelected with ORIGIN emits HideBottomSheet event`() =
        runTest {
            val locationRepo = FakeEmptyLocationRepository()
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                )
            val appStateRepo = FakeEmptyAppStateRepository()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, this)

            advanceUntilIdle()

            vm.uiEventChannel.test {
                vm.onPageSelected(ORIGIN)
                assertEquals(FindUiEvent.HideBottomSheet, awaitItem())
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `onPageSelected with DESTINATION emits ExpandBottomSheet event when no trip destination set`() =
        runTest {
            val locationRepo = FakeEmptyLocationRepository()
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                )
            val appStateRepo = FakeEmptyAppStateRepository()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, this)
            advanceUntilIdle()

            vm.uiEventChannel.test {
                vm.onPageSelected(TabSelection.DESTINATION)
                assertEquals(FindUiEvent.ExpandBottomSheet, awaitItem())
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `onPageSelected with DESTINATION and existing trip destination emits no event`() =
        runTest {
            val locationRepo = FakeSuccessLocationRepository(Result.success(Coordinates(10.0, 20.0)))
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                )
            val appStateRepo = FakeEmptyAppStateRepository()

            val destStation =
                TripStep.DestinationStation(
                    id = "dest-1",
                    coordinates = Coordinates(0.0, 0.0),
                    name = "Home",
                    slotCount = 3,
                )
            SetTripDestinationStationUseCase(locationRepo)(destStation)
            SetTripDestinationUseCase(locationRepo)(
                TripStep.Destination(
                    coordinates = Coordinates(0.0, 0.0),
                    name = "Home",
                    address = Address(houseNumber = "Addr"),
                ),
            )

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, this)
            advanceUntilIdle()

            vm.uiEventChannel.test {
                vm.onPageSelected(TabSelection.DESTINATION)
                expectNoEvents()
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `onPageSelected with DESTINATION and pre-set destination station and trip destination emits no event`() =
        runTest {
            val locationRepo = FakeEmptyLocationRepository()
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                )
            val appStateRepo = FakeEmptyAppStateRepository()

            val dest =
                TripStep.DestinationStation(
                    id = "dest-1",
                    coordinates = Coordinates(0.0, 0.0),
                    name = "Home",
                    slotCount = 5,
                )
            SetTripDestinationStationUseCase(locationRepo)(dest)
            SetTripDestinationUseCase(locationRepo)(
                TripStep.Destination(
                    coordinates = Coordinates(0.0, 0.0),
                    name = "Home",
                    address = Address(houseNumber = "Addr2"),
                ),
            )

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, this)
            advanceUntilIdle()

            vm.uiEventChannel.test {
                vm.onPageSelected(TabSelection.DESTINATION)
                expectNoEvents()
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `onLocationPermissionGranted with successful location flow hides error and naughty button`() =
        runTest {
            val coordinates = Coordinates(latitude = 45.5, longitude = -73.6)
            val locationRepo = FakeSuccessLocationRepository(Result.success(coordinates))
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                )
            val appStateRepo = FakeEmptyAppStateRepository()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, this)
            advanceUntilIdle()

            vm.onLocationPermissionDenied()
            assertTrue(vm.uiState.value.isNaughtyButtonVisible)

            vm.onLocationPermissionGranted()
            advanceUntilIdle()

            assertFalse(vm.uiState.value.isErrorMessageVisible)
            assertFalse(vm.uiState.value.isNaughtyButtonVisible)
        }

    @Test
    fun `onLocationPermissionGranted with PermissionDenied exception emits LaunchLocationPermissionRequest event`() =
        runTest {
            val locationRepo = FakeFailureLocationRepository(PermissionDenied)
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                )
            val appStateRepo = FakeEmptyAppStateRepository()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, this)
            advanceUntilIdle()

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
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                )
            val appStateRepo = FakeEmptyAppStateRepository()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, this)
            advanceUntilIdle()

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
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                )
            val appStateRepo = FakeEmptyAppStateRepository()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, this)
            advanceUntilIdle()

            vm.onLocationPermissionGranted()
            advanceUntilIdle()

            assertTrue(vm.uiState.value.isErrorMessageVisible)
            assertEquals("Location tracking is OFF", vm.uiState.value.errorMessage)
        }

    @Test
    fun `onLocationPermissionGranted with Waiting exception shows appropriate error message`() =
        runTest {
            val locationRepo = FakeFailureLocationRepository(Waiting)
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                )
            val appStateRepo = FakeEmptyAppStateRepository()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, this)
            advanceUntilIdle()

            vm.onLocationPermissionGranted()
            advanceUntilIdle()

            assertTrue(vm.uiState.value.isErrorMessageVisible)
            assertEquals("Location tracking is waiting on fix", vm.uiState.value.errorMessage)
        }

    @Test
    fun `onLocationPermissionGranted with Error exception shows error message`() =
        runTest {
            val errorMessage = "Custom location error"
            val locationRepo = FakeFailureLocationRepository(UserLocationUpdateException.Error(errorMessage))
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                )
            val appStateRepo = FakeEmptyAppStateRepository()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, this)
            advanceUntilIdle()

            vm.onLocationPermissionGranted()
            advanceUntilIdle()

            assertFalse(vm.uiState.value.isProgressIndicatorVisible)
            assertTrue(vm.uiState.value.isErrorMessageVisible)
            assertEquals(errorMessage, vm.uiState.value.errorMessage)
        }

    @Test
    fun `onLocationPermissionGranted with unknown exception shows error message`() =
        runTest {
            val unknownException = RuntimeException("Unknown location error")
            val locationRepo = FakeFailureLocationRepository(unknownException)
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                )
            val appStateRepo = FakeEmptyAppStateRepository()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, this)
            advanceUntilIdle()

            vm.onLocationPermissionGranted()
            advanceUntilIdle()

            assertFalse(vm.uiState.value.isProgressIndicatorVisible)
            assertTrue(vm.uiState.value.isErrorMessageVisible)
            assertEquals("Unknown location error", vm.uiState.value.errorMessage)
        }

    @Test
    fun `onLocationPermissionGranted with empty flow does not emit events`() =
        runTest {
            val locationRepo = FakeEmptyLocationRepository()
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                )
            val appStateRepo = FakeEmptyAppStateRepository()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, this)
            advanceUntilIdle()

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
                    MobilityNetworkDetails(
                        id = stationStatus.id,
                        name = stationStatus.id,
                        location = Coordinates(514.0, 514.0),
                        city = "mtl",
                        country = "Canada",
                    ),
                )
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = stationStatus.stationList,
                    networkList = networkLocations,
                )
            val appStateRepo = FakeEmptyAppStateRepository()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, this)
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

            val userCoords = Coordinates(10.0, 20.0)
            val locationRepo = FakeSuccessLocationRepository(Result.success(userCoords))
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                )
            val appStateRepo = FakeEmptyAppStateRepository()

            val getUserOriginFlowUseCase = GetUserOriginFlowUseCase(locationRepo)
            val startLocationUpdateUseCase = StartLocationUpdateUseCase(FakeLocationUpdateStarter())
            val loadNearestMobilityNetworkStatusUseCase = createLoadNearestUseCase(locationRepo, mobilityRepo, appStateRepo)
            val setTabSelectionUseCase = SetTabSelectionUseCase(appStateRepo)
            val getTabSelectionFlowUseCase = GetTabSelectionFlowUseCase(appStateRepo)
            val getTripDestinationFlowUseCase = GetTripDestinationFlowUseCase(locationRepo)

            // Pre-set existing origin
            val existingOrigin = TripStep.OriginStation(userCoords, "existingid", "existingName", 0)
            SetTripOriginStationUseCase(locationRepo)(existingOrigin)

            val autoSelectTripOriginStationUseCase =
                AutoSelectTripOriginStationUseCase(
                    getUserLocationFlowUseCase = getUserOriginFlowUseCase,
                    getCurrentMobilityNetworkStationListFlowUseCase = GetCurrentMobilityNetworkStationListFlowUseCase(mobilityRepo),
                    getTripOriginStationFlowUseCase = GetTripOriginStationFlowUseCase(locationRepo),
                    setTripOriginStationUseCase = SetTripOriginStationUseCase(locationRepo),
                )

            val setOptimalTripUseCase =
                SetOptimalTripUseCase(
                    setTripOriginStationUseCase = SetTripOriginStationUseCase(locationRepo),
                    setTripDestinationStationUseCase = SetTripDestinationStationUseCase(locationRepo),
                    get20BestTripListUseCaseFlow =
                        Get20BestTripListUseCaseFlow(
                            getUserOriginFlowUseCase = getUserOriginFlowUseCase,
                            getCurrentMobilityNetworkStationListFlowUseCase = GetCurrentMobilityNetworkStationListFlowUseCase(mobilityRepo),
                            getTripDestinationUseCase = getTripDestinationFlowUseCase,
                            scope = this,
                        ),
                )

            val clearTripUseCase =
                ClearTripUseCase(
                    setTripDestinationUseCase = SetTripDestinationUseCase(locationRepo),
                    setTripDestinationStationUseCase = SetTripDestinationStationUseCase(locationRepo),
                    setTripOriginStationUseCase = SetTripOriginStationUseCase(locationRepo),
                    autoSelectTripOriginStationUseCase = autoSelectTripOriginStationUseCase,
                )

            val vm =
                FindViewModel(
                    startUserLocationUpdateUseCase = startLocationUpdateUseCase,
                    getUserLocationFlowUseCase = getUserOriginFlowUseCase,
                    getCurrentMobilityNetworkDetailsFlowUseCase = GetCurrentMobilityNetworkDetailsFlowUseCase(mobilityRepo),
                    loadNearestMobilityNetworkStatusUseCase = loadNearestMobilityNetworkStatusUseCase,
                    setTabSelectionUseCase = setTabSelectionUseCase,
                    getTabSelectionFlowUseCase = getTabSelectionFlowUseCase,
                    getTripDestinationUseCase = getTripDestinationFlowUseCase,
                    autoSelectTripOriginStationUseCase = autoSelectTripOriginStationUseCase,
                    setOptimalTripUseCase = setOptimalTripUseCase,
                    setTripDestinationUseCase = SetTripDestinationUseCase(locationRepo),
                    getSearchResultFlowUseCase = GetSearchResultFlowUseCase(locationRepo),
                    clearTripUseCase = clearTripUseCase,
                )

            advanceUntilIdle()

            val origin = GetTripOriginStationFlowUseCase(locationRepo)().value
            assertEquals(existingOrigin, origin)
        }

    @Test
    fun `onSearchResultClick makes clear FAB visible`() =
        runTest {
            val locationRepo = FakeSuccessLocationRepository(Result.success(Coordinates(45.5, -73.6)))
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                )
            val appStateRepo = FakeEmptyAppStateRepository()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, this)
            advanceUntilIdle()

            assertFalse(vm.uiState.value.isClearFloatingActionButtonVisible)

            vm.onSearchResultClick("search-123")
            advanceUntilIdle()

            assertTrue(vm.uiState.value.isClearFloatingActionButtonVisible)
        }

    @Test
    fun `onClearButtonClick resets trip, emits ExpandBottomSheet, hides clear FAB`() =
        runTest {
            val locationRepo = FakeSuccessLocationRepository(Result.success(Coordinates(45.5, -73.6)))
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                )
            val appStateRepo = FakeEmptyAppStateRepository(initialTabSelection = ORIGIN)

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, this)
            advanceUntilIdle()

            vm.onSearchResultClick("foo")
            advanceUntilIdle()
            assertTrue(vm.uiState.value.isClearFloatingActionButtonVisible)

            vm.uiEventChannel.test {
                vm.onClearButtonClick()
                assertEquals(FindUiEvent.ExpandBottomSheet, awaitItem())
                cancelAndIgnoreRemainingEvents()
            }

            advanceUntilIdle()
            assertFalse(vm.uiState.value.isClearFloatingActionButtonVisible)
        }
}
