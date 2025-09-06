/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 17, 2025 by nackko. (updated)
 */

package city.ludos.findmybikes.feature.find.view

import androidx.lifecycle.viewModelScope
import app.cash.turbine.test
import city.ludos.findmybikes.BuildKonfig
import city.ludos.findmybikes.core.appstate.domain.usecase.CalculateMobilityNetworkStationListAgeDurationUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.ClearTripUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.GetMobilityNetworkStationListLastUpdatedInstantUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.GetTabSelectionFlowUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.IsCityBikEsRequestInFlightUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.IsMobilityNetworkStatusOutdatedUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.SetTabSelectionUseCase
import city.ludos.findmybikes.core.design.theme.Colors
import city.ludos.findmybikes.core.domain.UserLocationUpdateException
import city.ludos.findmybikes.core.domain.UserLocationUpdateException.NoTracking
import city.ludos.findmybikes.core.domain.UserLocationUpdateException.PermissionDenied
import city.ludos.findmybikes.core.domain.UserLocationUpdateException.PermissionDeniedForever
import city.ludos.findmybikes.core.domain.UserLocationUpdateException.Waiting
import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection
import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection.DESTINATION
import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection.ORIGIN
import city.ludos.findmybikes.core.domain.appstate.repository.AppStateRepositoryInterface
import city.ludos.findmybikes.core.domain.favorite.repository.FavoriteRepositoryInterface
import city.ludos.findmybikes.core.domain.location.entity.Address
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.domain.location.entity.SearchResult
import city.ludos.findmybikes.core.domain.location.entity.SearchResultList
import city.ludos.findmybikes.core.domain.location.repository.LocationRepositoryInterface
import city.ludos.findmybikes.core.favorite.domain.usecase.AddFavoriteUseCase
import city.ludos.findmybikes.core.favorite.domain.usecase.IsFavoriteDestinationUseCase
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
import city.ludos.findmybikes.core.mobility.domain.repository.MobilityRepositoryInterface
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
import city.ludos.findmybikes.fake.core.favorite.data.repository.FakeFavoriteRepository
import city.ludos.findmybikes.fake.core.location.data.FakeLocationUpdateStarter
import city.ludos.findmybikes.fake.core.location.data.repository.FakeEmptyLocationRepository
import city.ludos.findmybikes.fake.core.location.data.repository.FakeFailureLocationRepository
import city.ludos.findmybikes.fake.core.location.data.repository.FakeSuccessLocationRepository
import city.ludos.findmybikes.fake.core.mobility.data.repository.FakeFailureMobilityRepository
import city.ludos.findmybikes.fake.core.mobility.data.repository.FakeSuccessMobilityRepository
import city.ludos.findmybikes.fake.core.mobility.domain.entity.dummyMobilityNetworkMultipleStations
import city.ludos.findmybikes.feature.find.ui.component.StatusText
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.downloading
import findmybikes.composeapp.generated.resources.il_y_a
import findmybikes.composeapp.generated.resources.moments
import findmybikes.composeapp.generated.resources.pull_to_refresh
import findmybikes.composeapp.generated.resources.wait_location_fix
import kotlinx.coroutines.CoroutineScope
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
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalCoroutinesApi::class, ExperimentalTime::class)
class FindViewModelTest {
    private fun createLoadNearestUseCase(
        locationRepository: LocationRepositoryInterface =
            FakeSuccessLocationRepository(Result.success(Coordinates(45.5, -73.6))),
        mobilityRepository: MobilityRepositoryInterface =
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
            refreshMobilityNetworkStatusUseCase =
                RefreshMobilityNetworkStatusUseCase(
                    mobilityRepository,
                    appStateRepository = appStateRepository,
                ),
        )

    private fun makeViewModel(
        locationRepo: LocationRepositoryInterface,
        mobilityRepo: MobilityRepositoryInterface,
        appStateRepo: FakeEmptyAppStateRepository,
        favoriteRepo: FavoriteRepositoryInterface,
        scope: CoroutineScope,
        testClock: Clock = Clock.System,
    ): FindViewModel {
        val getUserOriginFlowUseCase = GetUserOriginFlowUseCase(locationRepo)
        val startLocationUpdateUseCase = StartLocationUpdateUseCase(FakeLocationUpdateStarter())
        val loadNearestMobilityNetworkStatusUseCase = createLoadNearestUseCase(locationRepo, mobilityRepo, appStateRepo)
        val setTabSelectionUseCase = SetTabSelectionUseCase(appStateRepo)
        val getTabSelectionFlowUseCase = GetTabSelectionFlowUseCase(appStateRepo)
        val getTripDestinationFlowUseCase = GetTripDestinationFlowUseCase(locationRepo)
        val getSearchResultFlowUseCase = GetSearchResultFlowUseCase(locationRepo)
        val addFavoriteUseCase =
            AddFavoriteUseCase(favoriteRepo)
        val isFavoriteDestinationUseCase =
            IsFavoriteDestinationUseCase(favoriteRepo)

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

        val getMobilityNetworkStationListLastUpdatedUseCase =
            GetMobilityNetworkStationListLastUpdatedInstantUseCase(appStateRepo)

        val calculateMobilityNetworkStationListAgeUseCase =
            CalculateMobilityNetworkStationListAgeDurationUseCase(testClock)

        val isMobilityNetworkStatusOutdatedUseCase =
            IsMobilityNetworkStatusOutdatedUseCase(calculateMobilityNetworkStationListAgeUseCase)

        return FindViewModel(
            startUserLocationUpdateUseCase = startLocationUpdateUseCase,
            getUserOriginFlowUseCase = getUserOriginFlowUseCase,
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
            getMobilityNetworkStationListLastUpdatedInstantUseCase = getMobilityNetworkStationListLastUpdatedUseCase,
            calculateMobilityNetworkStationListAgeDurationUseCase = calculateMobilityNetworkStationListAgeUseCase,
            isMobilityNetworkStatusOutdatedUseCase = isMobilityNetworkStatusOutdatedUseCase,
            isCityBikEsRequestInFlightUseCase = IsCityBikEsRequestInFlightUseCase(appStateRepo),
            addFavoriteUseCase = addFavoriteUseCase,
            isFavoriteDestinationUseCase = isFavoriteDestinationUseCase,
        )
    }

    @BeforeTest
    fun setup() = Dispatchers.setMain(StandardTestDispatcher())

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadMobilityNetworkAndSelectTripOriginStation failure surfaces error message`() =
        runTest {
            val locationRepo = FakeSuccessLocationRepository(Result.success(Coordinates(45.5, -73.6)))
            val mobilityRepo =
                FakeFailureMobilityRepository(exception = IllegalStateException("network failed"))
            val appStateRepo = FakeEmptyAppStateRepository()
            val favoriteRepo = FakeFavoriteRepository()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, favoriteRepo, this)
            try {
                vm.stopPeriodicUpdates()
                advanceUntilIdle()

                assertTrue(vm.uiState.value.isErrorMessageVisible)
                assertEquals("network failed", vm.uiState.value.errorMessage)
            } finally {
                vm.viewModelScope.cancel()
            }
        }

    @Test
    fun `observeCurrentMobilityNetworkDetails updates top bar title and subtitles`() =
        runTest {
            val locationRepo = FakeSuccessLocationRepository(Result.success(Coordinates(0.0, 0.0)))
            val stations = dummyMobilityNetworkMultipleStations().stationList
            val mobilityRepo = FakeSuccessMobilityRepository(stationList = stations)
            val appStateRepo = FakeEmptyAppStateRepository()
            val favoriteRepo = FakeFavoriteRepository()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, favoriteRepo, this)
            try {
                vm.stopPeriodicUpdates()
                advanceUntilIdle()

                // push details
                val details =
                    MobilityNetworkDetails(
                        id = "net-1",
                        name = "Vélo MTL",
                        location = Coordinates(1.0, 2.0),
                        city = "Montreal",
                        country = "Canada",
                    )
                // via use case (mirrors prod)
                SetCurrentMobilityNetworkDetailsUseCase(mobilityRepo)(details)

                advanceUntilIdle()

                assertEquals("Vélo MTL", vm.uiState.value.topBarTitleMobilityNetworkName)
                assertEquals("Montreal", vm.uiState.value.topBarSubtitleCity)
                assertEquals("Canada", vm.uiState.value.topBarSubtitleCountry)
            } finally {
                vm.viewModelScope.cancel()
            }
        }

    @Test
    fun `observeTripDestination toggles isTripOriginRecapVisible`() =
        runTest {
            val locationRepo = FakeSuccessLocationRepository(Result.success(Coordinates(10.0, 10.0)))
            val mobilityRepo =
                FakeSuccessMobilityRepository(stationList = dummyMobilityNetworkMultipleStations().stationList)
            val appStateRepo = FakeEmptyAppStateRepository()
            val favoriteRepo = FakeFavoriteRepository()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, favoriteRepo, this)
            try {
                vm.stopPeriodicUpdates()
                advanceUntilIdle()

                // Initially no destination → recap visible
                assertTrue(vm.uiState.value.isTripOriginRecapVisible)

                // Set destination
                SetTripDestinationUseCase(locationRepo)(
                    TripStep.Destination.DestinationPlace(
                        coordinates = Coordinates(1.0, 2.0),
                        name = "Dest",
                        address = null,
                    ),
                )
                advanceUntilIdle()
                assertFalse(vm.uiState.value.isTripOriginRecapVisible)

                // Clear destination
                SetTripDestinationUseCase(locationRepo)(null)
                advanceUntilIdle()
                assertTrue(vm.uiState.value.isTripOriginRecapVisible)
            } finally {
                vm.viewModelScope.cancel()
            }
        }

    @Test
    fun `onSearchResultClick with non existing id is a no-op`() =
        runTest {
            val locationRepo = FakeSuccessLocationRepository(Result.success(Coordinates(45.5, -73.6)))
            val mobilityRepo =
                FakeSuccessMobilityRepository(stationList = dummyMobilityNetworkMultipleStations().stationList)
            val appStateRepo = FakeEmptyAppStateRepository()
            val favoriteRepo = FakeFavoriteRepository()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, favoriteRepo, this)
            try {
                vm.stopPeriodicUpdates()
                advanceUntilIdle()

                // Publish a success state with an unrelated item
                val other =
                    SearchResult.Station(
                        id = "other-id",
                        coordinates = Coordinates(0.0, 0.0),
                        name = "Other",
                    )
                (locationRepo as FakeSuccessLocationRepository).updateSearchResults(
                    SearchResultList(
                        resultList = listOf(other),
                        isPartial = false,
                    ),
                )
                advanceUntilIdle()

                // Collect events and ensure none is emitted on click of non-existing id
                vm.uiEventChannel.test {
                    vm.onSearchResultClick("missing-id")
                    expectNoEvents()
                    cancelAndIgnoreRemainingEvents()
                }

                // FAB remains hidden, destination remains null
                assertFalse(vm.uiState.value.isClearFloatingActionButtonVisible)
                assertNull(GetTripDestinationFlowUseCase(locationRepo)().value)
            } finally {
                vm.viewModelScope.cancel()
            }
        }

    @Test
    fun `onLocationPermissionNotGranted emits LaunchLocationPermissionRequest event and sets naughty button visible`() =
        runTest {
            val locationRepo = FakeEmptyLocationRepository()
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                )
            val appStateRepo = FakeEmptyAppStateRepository()
            val favoriteRepo = FakeFavoriteRepository()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, favoriteRepo, this)

            try {
                vm.stopPeriodicUpdates()
                advanceUntilIdle()
                assertFalse(vm.uiState.value.isNaughtyButtonVisible)

                vm.uiEventChannel.test {
                    vm.onLocationPermissionNotGranted()
                    assertEquals(FindUiEvent.LaunchLocationPermissionRequest, awaitItem())
                    assertTrue(vm.uiState.value.isNaughtyButtonVisible)
                    cancelAndIgnoreRemainingEvents()
                }
            } finally {
                vm.viewModelScope.cancel()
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
            val favoriteRepo = FakeFavoriteRepository()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, favoriteRepo, this)
            vm.stopPeriodicUpdates()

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
            val favoriteRepo = FakeFavoriteRepository()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, favoriteRepo, this)
            vm.stopPeriodicUpdates()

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
            val favoriteRepo = FakeFavoriteRepository()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, favoriteRepo, this)
            vm.stopPeriodicUpdates()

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
            val favoriteRepo = FakeFavoriteRepository()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, favoriteRepo, this)
            vm.stopPeriodicUpdates()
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
            val favoriteRepo = FakeFavoriteRepository()

            val destStation =
                TripStep.DestinationStationStep(
                    id = "dest-1",
                    coordinates = Coordinates(0.0, 0.0),
                    name = "Home",
                    slotCount = 3,
                )
            SetTripDestinationStationUseCase(locationRepo)(destStation)
            SetTripDestinationUseCase(locationRepo)(
                TripStep.Destination.DestinationAddress(
                    coordinates = Coordinates(0.0, 0.0),
                    name = "Home",
                    address = Address(houseNumber = "Addr"),
                ),
            )

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, favoriteRepo, this)
            vm.stopPeriodicUpdates()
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
            val favoriteRepo = FakeFavoriteRepository()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, favoriteRepo, this)
            vm.stopPeriodicUpdates()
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
            val favoriteRepo = FakeFavoriteRepository()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, favoriteRepo, this)
            vm.stopPeriodicUpdates()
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
            val favoriteRepo = FakeFavoriteRepository()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, favoriteRepo, this)
            vm.stopPeriodicUpdates()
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
            val favoriteRepo = FakeFavoriteRepository()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, favoriteRepo, this)
            vm.stopPeriodicUpdates()
            advanceUntilIdle()

            vm.onLocationPermissionGranted()
            advanceUntilIdle()

            assertTrue(vm.uiState.value.isErrorMessageVisible)
            assertEquals("Location tracking is OFF", vm.uiState.value.errorMessage)
        }

    @Test
    fun `onLocationPermissionGranted with Waiting exception updates status bar text`() =
        runTest {
            val locationRepo = FakeFailureLocationRepository(Waiting)
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                )
            val appStateRepo = FakeEmptyAppStateRepository()
            val favoriteRepo = FakeFavoriteRepository()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, favoriteRepo, this)
            vm.stopPeriodicUpdates()
            advanceUntilIdle()

            vm.onLocationPermissionGranted()
            advanceUntilIdle()

            assertFalse(vm.uiState.value.isErrorMessageVisible)
            val statusText = vm.uiState.value.statusBarText
            assertNotNull(statusText)
            assertIs<StatusText.Plain>(statusText)
            assertEquals(Res.string.wait_location_fix, statusText.stringResource)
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
            val favoriteRepo = FakeFavoriteRepository()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, favoriteRepo, this)
            vm.stopPeriodicUpdates()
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
            val favoriteRepo = FakeFavoriteRepository()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, favoriteRepo, this)
            vm.stopPeriodicUpdates()
            advanceUntilIdle()

            vm.onLocationPermissionGranted()
            advanceUntilIdle()

            assertFalse(vm.uiState.value.isProgressIndicatorVisible)
            assertTrue(vm.uiState.value.isErrorMessageVisible)
            assertEquals("Unknown location error", vm.uiState.value.errorMessage)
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
            val favoriteRepo = FakeFavoriteRepository()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, favoriteRepo, this)
            vm.stopPeriodicUpdates()
            advanceUntilIdle()

            val origin = GetTripOriginStationFlowUseCase(locationRepo)().value
            assertNotNull(origin)
            assertTrue(origin.id in listOf("st-1", "st-2"))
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
            val favoriteRepo = FakeFavoriteRepository()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, favoriteRepo, this)
            vm.stopPeriodicUpdates()
            advanceUntilIdle()

            assertFalse(vm.uiState.value.isClearFloatingActionButtonVisible)

            // Set a destination directly (keep search results empty)
            locationRepo.setTripDestination(
                TripStep.Destination.DestinationStation(
                    coordinates = Coordinates(45.6, -73.6),
                    name = "Foo Station",
                    stationId = "foo-station",
                ),
            )
            advanceUntilIdle()

            // Force a tab emission: ORIGIN → DESTINATION
            vm.onPageSelected(ORIGIN)
            advanceUntilIdle()
            vm.onPageSelected(DESTINATION)
            advanceUntilIdle()

            // Now visible
            assertTrue(vm.uiState.value.isClearFloatingActionButtonVisible)

            // cleanup to avoid lingering collectors
            vm.viewModelScope.cancel()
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
            val favoriteRepo = FakeFavoriteRepository()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, favoriteRepo, this)
            vm.stopPeriodicUpdates()
            advanceUntilIdle()

            // ✅ Set destination without populating search results
            locationRepo.setTripDestination(
                TripStep.Destination.DestinationStation(
                    coordinates = Coordinates(45.6, -73.6),
                    name = "Foo Station",
                    stationId = "foo-station",
                ),
            )
            advanceUntilIdle()

            // ✅ Switch to DESTINATION so the Clear FAB should show
            vm.onPageSelected(DESTINATION)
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

    @Test
    fun `status bar shows moments text when age duration is 0 minutes`() =
        runTest {
            val locationRepo = FakeSuccessLocationRepository(Result.success(Coordinates(45.5, -73.6)))
            val favoriteRepo = FakeFavoriteRepository()

            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                )
            val now = Clock.System.now()
            val appStateRepo =
                FakeEmptyAppStateRepository(
                    nowProvider = { now },
                )
            // Set the last updated time to "now"
            appStateRepo.setMobilityNetworkStationListLastUpdatedAsNow()

            val vm =
                makeViewModel(
                    locationRepo,
                    mobilityRepo,
                    appStateRepo,
                    favoriteRepo,
                    this,
                    testClock =
                        object : Clock {
                            override fun now() = now
                        },
                )

            try {
                vm.stopPeriodicUpdates()
                advanceUntilIdle()

                val statusText = vm.uiState.value.statusBarText
                assertIs<StatusText.Compounded>(statusText)
                assertEquals(3, statusText.args.size)
                assertEquals("", statusText.args[0])
                assertIs<StatusText.Plain>(statusText.args[1])
                assertEquals(Res.string.moments, (statusText.args[1] as StatusText.Plain).stringResource)
            } finally {
                vm.viewModelScope.cancel()
            }
        }

    @Test
    fun `status bar shows minutes ago text when age duration is greater than 0`() =
        runTest {
            val locationRepo = FakeSuccessLocationRepository(Result.success(Coordinates(45.5, -73.6)))
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                )
            val favoriteRepo = FakeFavoriteRepository()

            val now = Clock.System.now()
            val fiveMinutesAgo = now - 5.minutes
            val appStateRepo =
                FakeEmptyAppStateRepository(
                    nowProvider = { fiveMinutesAgo },
                )
            // Set the last updated time to 5 minutes ago
            appStateRepo.setMobilityNetworkStationListLastUpdatedAsNow()

            val vm =
                makeViewModel(
                    locationRepo,
                    mobilityRepo,
                    appStateRepo,
                    favoriteRepo,
                    this,
                    testClock =
                        object : Clock {
                            override fun now() = now
                        },
                )

            try {
                // Stop periodic updates for deterministic testing
                vm.stopPeriodicUpdates()

                advanceUntilIdle()

                val statusText = vm.uiState.value.statusBarText
                assertIs<StatusText.Compounded>(statusText)
                assertEquals(3, statusText.args.size)
                assertIs<StatusText.Plain>(statusText.args[0])
                assertEquals(Res.string.il_y_a, (statusText.args[0] as StatusText.Plain).stringResource)
                assertEquals("5 min", statusText.args[1])
            } finally {
                vm.viewModelScope.cancel()
            }
        }

    @Test
    fun `status bar includes pull to refresh text for ORIGIN tab`() =
        runTest {
            val locationRepo = FakeSuccessLocationRepository(Result.success(Coordinates(45.5, -73.6)))
            val favoriteRepo = FakeFavoriteRepository()
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                )
            val now = Clock.System.now()
            val appStateRepo =
                FakeEmptyAppStateRepository(
                    initialTabSelection = ORIGIN,
                    nowProvider = { now },
                )
            appStateRepo.setMobilityNetworkStationListLastUpdatedAsNow()

            val vm =
                makeViewModel(
                    locationRepo,
                    mobilityRepo,
                    appStateRepo,
                    favoriteRepo,
                    this,
                    testClock =
                        object : Clock {
                            override fun now() = now
                        },
                )

            vm.stopPeriodicUpdates()

            // Let initial emission happen
            advanceUntilIdle()

            val statusText = vm.uiState.value.statusBarText
            assertIs<StatusText.Compounded>(statusText)
            val lastArg = statusText.args[2]
            assertIs<StatusText.Plain>(lastArg)
            assertEquals(Res.string.pull_to_refresh, lastArg.stringResource)
        }

    @Test
    fun `status bar includes pull to refresh text for DESTINATION tab with trip destination`() =
        runTest {
            val locationRepo = FakeSuccessLocationRepository(Result.success(Coordinates(45.5, -73.6)))
            val favoriteRepo = FakeFavoriteRepository()
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                )
            val now = Clock.System.now()
            val appStateRepo =
                FakeEmptyAppStateRepository(
                    initialTabSelection = DESTINATION,
                    nowProvider = { now },
                )
            appStateRepo.setMobilityNetworkStationListLastUpdatedAsNow()

            // Set trip destination
            SetTripDestinationUseCase(locationRepo)(
                TripStep.Destination.DestinationAddress(
                    coordinates = Coordinates(0.0, 0.0),
                    name = "Test Destination",
                    address = Address(houseNumber = "123"),
                ),
            )

            val vm =
                makeViewModel(
                    locationRepo,
                    mobilityRepo,
                    appStateRepo,
                    favoriteRepo,
                    this,
                    testClock =
                        object : Clock {
                            override fun now() = now
                        },
                )
            vm.stopPeriodicUpdates()

            // Let initial emission happen
            advanceUntilIdle()

            val statusText = vm.uiState.value.statusBarText
            assertIs<StatusText.Compounded>(statusText)
            val lastArg = statusText.args[2]
            assertIs<StatusText.Plain>(lastArg)
            assertEquals(Res.string.pull_to_refresh, lastArg.stringResource)
        }

    @Test
    fun `status bar shows empty postfix for DESTINATION tab without trip destination`() =
        runTest {
            val locationRepo = FakeSuccessLocationRepository(Result.success(Coordinates(45.5, -73.6)))
            val favoriteRepo = FakeFavoriteRepository()
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                )
            val now = Clock.System.now()
            val appStateRepo =
                FakeEmptyAppStateRepository(
                    initialTabSelection = DESTINATION,
                    nowProvider = { now },
                )
            appStateRepo.setMobilityNetworkStationListLastUpdatedAsNow()

            val vm =
                makeViewModel(
                    locationRepo,
                    mobilityRepo,
                    appStateRepo,
                    favoriteRepo,
                    this,
                    testClock =
                        object : Clock {
                            override fun now() = now
                        },
                )

            vm.stopPeriodicUpdates()

            advanceUntilIdle()

            val statusText = vm.uiState.value.statusBarText
            assertIs<StatusText.Compounded>(statusText)
            assertEquals("", statusText.args[2])
        }

    @Test
    fun `status bar background is secondary dark when data is outdated`() =
        runTest {
            val locationRepo = FakeSuccessLocationRepository(Result.success(Coordinates(45.5, -73.6)))
            val favoriteRepo = FakeFavoriteRepository()
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                )
            val now = Clock.System.now()
            val twoMinutesAgo = now - BuildKonfig.MOBILITY_NETWORK_LIST_TTL_SECONDS.minutes
            val appStateRepo =
                FakeEmptyAppStateRepository(
                    nowProvider = { twoMinutesAgo },
                )
            appStateRepo.setMobilityNetworkStationListLastUpdatedAsNow()

            val vm =
                makeViewModel(
                    locationRepo,
                    mobilityRepo,
                    appStateRepo,
                    favoriteRepo,
                    this,
                    testClock =
                        object : Clock {
                            override fun now() = now
                        },
                )

            vm.stopPeriodicUpdates()

            advanceUntilIdle()

            assertEquals(Colors.secondaryDark, vm.uiState.value.statusBarBackgroundColor)
        }

    @Test
    fun `status bar background is primary dark when data is fresh`() =
        runTest {
            val locationRepo = FakeSuccessLocationRepository(Result.success(Coordinates(45.5, -73.6)))
            val favoriteRepo = FakeFavoriteRepository()
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                )
            val now = Clock.System.now()
            val thirtySecondsAgo = now - 30.seconds
            val appStateRepo =
                FakeEmptyAppStateRepository(
                    nowProvider = { thirtySecondsAgo },
                )
            appStateRepo.setMobilityNetworkStationListLastUpdatedAsNow()

            val vm =
                makeViewModel(
                    locationRepo,
                    mobilityRepo,
                    appStateRepo,
                    favoriteRepo,
                    this,
                    testClock =
                        object : Clock {
                            override fun now() = now
                        },
                )

            vm.stopPeriodicUpdates()

            advanceUntilIdle()

            assertEquals(Colors.primaryDark, vm.uiState.value.statusBarBackgroundColor)
        }

    @Test
    fun `status bar text is null when no last updated time`() =
        runTest {
            val locationRepo = FakeSuccessLocationRepository(Result.success(Coordinates(45.5, -73.6)))
            val favoriteRepo = FakeFavoriteRepository()
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                )
            val appStateRepo = FakeEmptyAppStateRepository()
            // Do not set any last updated time

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, favoriteRepo, this)

            vm.stopPeriodicUpdates()

            advanceUntilIdle()

            assertNull(vm.uiState.value.statusBarText)
        }

    @Test
    fun `status bar background is primary dark when no last updated time`() =
        runTest {
            val locationRepo = FakeSuccessLocationRepository(Result.success(Coordinates(45.5, -73.6)))
            val favoriteRepo = FakeFavoriteRepository()
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                )
            val appStateRepo = FakeEmptyAppStateRepository()
            // Do not set any last updated time

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, favoriteRepo, this)

            vm.stopPeriodicUpdates()

            advanceUntilIdle()

            assertEquals(Colors.primaryDark, vm.uiState.value.statusBarBackgroundColor)
        }

    @Test
    fun `status bar shows downloading while CityBikEs request is in flight`() =
        runTest {
            val locationRepo = FakeSuccessLocationRepository(Result.success(Coordinates(45.5, -73.6)))
            val favoriteRepo = FakeFavoriteRepository()
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                )
            val now = Clock.System.now()
            val appStateRepo = FakeEmptyAppStateRepository(nowProvider = { now })

            // Record a last-updated so that when we later flip back to idle,
            // age text can be computed deterministically.
            appStateRepo.setMobilityNetworkStationListLastUpdatedAsNow()

            val vm =
                makeViewModel(
                    locationRepo,
                    mobilityRepo,
                    appStateRepo,
                    favoriteRepo,
                    this,
                    testClock =
                        object : Clock {
                            override fun now() = now
                        },
                )

            try {
                vm.stopPeriodicUpdates()
                advanceUntilIdle()

                // Initially not busy => either null or age text depending on timing; we only care about next step.
                // Flip to "busy"
                appStateRepo.setNetworkBusy(true)
                advanceUntilIdle()

                val statusText = vm.uiState.value.statusBarText
                assertNotNull(statusText)
                assertIs<StatusText.Plain>(statusText)
                assertEquals(Res.string.downloading, statusText.stringResource)

                // Background color should remain whatever it was (default primaryDark here)
                assertEquals(Colors.primaryDark, vm.uiState.value.statusBarBackgroundColor)
            } finally {
                vm.viewModelScope.cancel()
            }
        }

    @Test
    fun `status bar reverts from downloading to age text when request finishes`() =
        runTest {
            val locationRepo = FakeSuccessLocationRepository(Result.success(Coordinates(45.5, -73.6)))
            val favoriteRepo = FakeFavoriteRepository()
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                )
            val now = Clock.System.now()
            val appStateRepo = FakeEmptyAppStateRepository(nowProvider = { now })
            // Set last updated to "now" so age = 0 min → moments
            appStateRepo.setMobilityNetworkStationListLastUpdatedAsNow()

            val vm =
                makeViewModel(
                    locationRepo,
                    mobilityRepo,
                    appStateRepo,
                    favoriteRepo,
                    this,
                    testClock =
                        object : Clock {
                            override fun now() = now
                        },
                )

            try {
                vm.stopPeriodicUpdates()
                advanceUntilIdle()

                // Busy -> shows "downloading"
                appStateRepo.setNetworkBusy(true)
                advanceUntilIdle()
                assertIs<StatusText.Plain>(vm.uiState.value.statusBarText)
                assertEquals(Res.string.downloading, (vm.uiState.value.statusBarText as StatusText.Plain).stringResource)

                // Not busy -> recompute age (0 min → "moments")
                appStateRepo.setNetworkBusy(false)
                advanceUntilIdle()

                val statusText2 = vm.uiState.value.statusBarText
                assertIs<StatusText.Compounded>(statusText2)
                // args[1] should be "moments"
                val middle = statusText2.args[1]
                assertIs<StatusText.Plain>(middle)
                assertEquals(Res.string.moments, middle.stringResource)
            } finally {
                vm.viewModelScope.cancel()
            }
        }

    @Test
    fun `AddFavorite FAB is visible on DESTINATION when a destination exists and it is not a favorite`() =
        runTest {
            val locationRepo = FakeSuccessLocationRepository(Result.success(Coordinates(45.5, -73.6)))
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                )
            val appStateRepo = FakeEmptyAppStateRepository(initialTabSelection = ORIGIN)
            val favoriteRepo = FakeFavoriteRepository()

            val vm =
                makeViewModel(
                    locationRepo = locationRepo,
                    mobilityRepo = mobilityRepo,
                    appStateRepo = appStateRepo,
                    scope = this,
                    favoriteRepo = favoriteRepo, // <-- ensure your helper forwards these
                )

            try {
                vm.stopPeriodicUpdates()
                advanceUntilIdle()

                // 1) Destination must exist before we flip to DESTINATION
                val dest =
                    TripStep.Destination.DestinationAddress(
                        coordinates = Coordinates(45.6, -73.6),
                        name = "Nice Café",
                        address = Address(road = "Main"),
                    )
                SetTripDestinationUseCase(locationRepo)(dest)
                advanceUntilIdle()

                // 2) Force an emission in observeTabSelection (same pattern as your passing tests)
                vm.onPageSelected(ORIGIN)
                advanceUntilIdle()
                vm.onPageSelected(DESTINATION)
                advanceUntilIdle()

                // 3) Now the FABs should be visible on DESTINATION
                assertTrue(vm.uiState.value.isClearFloatingActionButtonVisible)
                assertTrue(vm.uiState.value.isAddFavoriteFloatingActionButtonVisible)
            } finally {
                vm.viewModelScope.cancel()
            }
        }

    @Test
    fun `onAddFavoriteButtonClick adds destination to favorites and hides AddFavorite FAB`() =
        runTest {
            val locationRepo = FakeSuccessLocationRepository(Result.success(Coordinates(45.5, -73.6)))
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                )
            val appStateRepo = FakeEmptyAppStateRepository(initialTabSelection = ORIGIN)
            val favoriteRepo = FakeFavoriteRepository()

            val vm =
                makeViewModel(
                    locationRepo = locationRepo,
                    mobilityRepo = mobilityRepo,
                    appStateRepo = appStateRepo,
                    scope = this,
                    favoriteRepo = favoriteRepo,
                )

            try {
                vm.stopPeriodicUpdates()
                advanceUntilIdle()

                // Provide a current network id (required by onAddFavoriteButtonClick)
                val net =
                    MobilityNetworkDetails(
                        id = "net-42",
                        name = "Net",
                        location = Coordinates(0.0, 0.0),
                        city = "City",
                        country = "Country",
                    )
                SetCurrentMobilityNetworkDetailsUseCase(mobilityRepo)(net)
                advanceUntilIdle()

                // Set a destination directly
                val dest =
                    TripStep.Destination.DestinationAddress(
                        coordinates = Coordinates(3.0, 4.0),
                        name = "Library",
                        address = Address(road = "Elm"),
                    )
                SetTripDestinationUseCase(locationRepo)(dest)
                advanceUntilIdle()

                // Force a tab emission so observeTabSelection updates FAB visibility
                vm.onPageSelected(ORIGIN)
                advanceUntilIdle()
                vm.onPageSelected(DESTINATION)
                advanceUntilIdle()

                // Visible before adding
                assertTrue(vm.uiState.value.isAddFavoriteFloatingActionButtonVisible)

                // Add to favorites via the ViewModel
                vm.onAddFavoriteButtonClick()
                advanceUntilIdle()

                // Hidden after adding
                assertFalse(vm.uiState.value.isAddFavoriteFloatingActionButtonVisible)

                // Verify repository actually stored it
                assertTrue(favoriteRepo.contains(net.id, dest))
            } finally {
                vm.viewModelScope.cancel()
            }
        }
}
