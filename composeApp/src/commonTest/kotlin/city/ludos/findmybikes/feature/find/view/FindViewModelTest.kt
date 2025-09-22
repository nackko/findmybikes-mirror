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
import city.ludos.findmybikes.core.appstate.domain.usecase.ClearTripUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.DestinationSheetVisibilityUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.GetEditingFavoriteIdUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.GetMobilityNetworkStationListAgeDurationUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.GetMobilityNetworkStationListLastUpdatedInstantUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.GetTabSelectionFlowUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.IsCityBikEsRequestInFlightUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.IsFavoriteListInEditModeUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.IsMobilityNetworkStatusOutdatedUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.SetIsFavoriteListInEditModeUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.SetTabSelectionUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.UpdateDestinationSheetVisibilityUseCase
import city.ludos.findmybikes.core.design.theme.Colors
import city.ludos.findmybikes.core.domain.UserLocationUpdateException
import city.ludos.findmybikes.core.domain.UserLocationUpdateException.NoTracking
import city.ludos.findmybikes.core.domain.UserLocationUpdateException.PermissionDenied
import city.ludos.findmybikes.core.domain.UserLocationUpdateException.PermissionDeniedForever
import city.ludos.findmybikes.core.domain.UserLocationUpdateException.Waiting
import city.ludos.findmybikes.core.domain.appstate.entity.DestinationSheetVisibility
import city.ludos.findmybikes.core.domain.appstate.entity.DestinationSheetVisibility.EXPANDED
import city.ludos.findmybikes.core.domain.appstate.entity.DestinationSheetVisibility.FULLSCREEN
import city.ludos.findmybikes.core.domain.appstate.entity.DestinationSheetVisibility.HIDDEN
import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection
import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection.DESTINATION
import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection.ORIGIN
import city.ludos.findmybikes.core.domain.appstate.repository.AppStateRepositoryInterface
import city.ludos.findmybikes.core.domain.favorite.entity.Favorite
import city.ludos.findmybikes.core.domain.location.entity.Address
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.domain.location.entity.SearchResult
import city.ludos.findmybikes.core.favorite.domain.usecase.AddFavoriteUseCase
import city.ludos.findmybikes.core.favorite.domain.usecase.DiscardPendingFavoriteChangesUseCase
import city.ludos.findmybikes.core.favorite.domain.usecase.GetFavoriteListFlowUseCase
import city.ludos.findmybikes.core.favorite.domain.usecase.GetPendingFavoriteChangesUseCase
import city.ludos.findmybikes.core.favorite.domain.usecase.HasPendingFavoriteChangesUseCase
import city.ludos.findmybikes.core.favorite.domain.usecase.IsFavoriteDestinationFlowUseCase
import city.ludos.findmybikes.core.favorite.domain.usecase.SavePendingFavoriteChangesUseCase
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.core.location.domain.usecase.AutoSelectTripOriginStationUseCase
import city.ludos.findmybikes.core.location.domain.usecase.Get20BestTripListUseCaseFlow
import city.ludos.findmybikes.core.location.domain.usecase.GetSearchStateFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripDestinationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripOriginStationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetOptimalTripUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripDestinationStationUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripDestinationUseCase
import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkDetails
import city.ludos.findmybikes.core.mobility.domain.repository.MobilityRepositoryInterface
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkDetailsFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkIdUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetUserOriginFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.LoadNearestMobilityNetworkStatusUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.RefreshMobilityNetworkStatusUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.SetCurrentMobilityNetworkUseCase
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
import findmybikes.composeapp.generated.resources.no_favorite
import findmybikes.composeapp.generated.resources.pull_to_refresh
import findmybikes.composeapp.generated.resources.wait_location_fix
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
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

private suspend fun <T> StateFlow<T>.awaitValue(
    timeoutMs: Long = 5_000,
    predicate: (T) -> Boolean,
): T =
    withTimeout(timeoutMs) {
        val current = value
        if (predicate(current)) return@withTimeout current
        first { predicate(it) }
    }

private suspend fun <T> Flow<T>.awaitValue(
    timeoutMs: Long = 5_000,
    predicate: (T) -> Boolean,
): T =
    withTimeout(timeoutMs) {
        first { predicate(it) }
    }

@OptIn(ExperimentalCoroutinesApi::class, ExperimentalTime::class)
class FindViewModelTest {
    private fun createLoadNearestUseCase(
        locationRepository: city.ludos.findmybikes.core.domain.location.repository.LocationRepositoryInterface =
            FakeSuccessLocationRepository(Result.success(Coordinates(45.5, -73.6))),
        mobilityRepository: MobilityRepositoryInterface =
            FakeSuccessMobilityRepository(stationList = dummyMobilityNetworkMultipleStations().stationList),
        appStateRepository: AppStateRepositoryInterface = FakeEmptyAppStateRepository(),
    ): LoadNearestMobilityNetworkStatusUseCase =
        LoadNearestMobilityNetworkStatusUseCase(
            getLocationUseCase = GetUserOriginFlowUseCase(locationRepository),
            getMobilityNetworkListUseCase =
                city.ludos.findmybikes.core.mobility.domain.usecase.GetMobilityNetworkListUseCase(
                    mobilityRepository = mobilityRepository,
                    appStateRepository = appStateRepository,
                ),
            getNearestMobilityNetworkDetailsUseCase =
                city.ludos.findmybikes.core.mobility.domain.usecase
                    .GetNearestMobilityNetworkDetailsUseCase(),
            setCurrentMobilityNetworkUseCase = SetCurrentMobilityNetworkUseCase(mobilityRepository),
            refreshMobilityNetworkStatusUseCase =
                RefreshMobilityNetworkStatusUseCase(
                    mobilityRepository = mobilityRepository,
                    appStateRepository = appStateRepository,
                ),
        )

    /** Creates a FakeFavoriteRepository with a deterministic mapper used in tests. */
    private fun makeFavoriteRepo() =
        FakeFavoriteRepository { dest ->
            val id =
                when (dest) {
                    is TripStep.Destination.DestinationStation -> "st:${dest.stationId}"
                    is TripStep.Destination.DestinationPlace -> "pl:${dest.name}"
                    is TripStep.Destination.DestinationAddress -> "addr:${dest.name}"
                }
            Favorite(
                id = id,
                displayName = dest.name,
                uiIndex = 0,
                destination = dest,
            )
        }

    private fun makeViewModel(
        locationRepo: city.ludos.findmybikes.core.domain.location.repository.LocationRepositoryInterface,
        mobilityRepo: MobilityRepositoryInterface,
        appStateRepo: FakeEmptyAppStateRepository,
        favoriteRepo: city.ludos.findmybikes.core.domain.favorite.repository.FavoriteRepositoryInterface,
        scope: CoroutineScope,
        testClock: Clock = Clock.System,
    ): FindViewModel {
        val getUserOriginFlowUseCase = GetUserOriginFlowUseCase(locationRepo)
        val startLocationUpdateUseCase = StartLocationUpdateUseCase(FakeLocationUpdateStarter())
        val loadNearestMobilityNetworkStatusUseCase = createLoadNearestUseCase(locationRepo, mobilityRepo, appStateRepo)
        val setTabSelectionUseCase = SetTabSelectionUseCase(appStateRepo)
        val getTabSelectionFlowUseCase = GetTabSelectionFlowUseCase(appStateRepo)
        val getTripDestinationFlowUseCase = GetTripDestinationFlowUseCase(locationRepo)
        val getSearchResultFlowUseCase = GetSearchStateFlowUseCase(locationRepo)
        val addFavoriteUseCase = AddFavoriteUseCase(favoriteRepo)
        val isFavoriteDestinationFlowUseCase = IsFavoriteDestinationFlowUseCase(favoriteRepo)
        val getFavoriteListUseCase = GetFavoriteListFlowUseCase(favoriteRepo)

        val autoSelectTripOriginStationUseCase =
            AutoSelectTripOriginStationUseCase(
                getUserLocationFlowUseCase = getUserOriginFlowUseCase,
                getCurrentMobilityNetworkStationListFlowUseCase =
                    city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkStationListFlowUseCase(
                        mobilityRepo,
                    ),
                getTripOriginStationFlowUseCase = GetTripOriginStationFlowUseCase(locationRepo),
                setTripOriginStationUseCase =
                    city.ludos.findmybikes.core.location.domain.usecase.SetTripOriginStationUseCase(
                        locationRepo,
                    ),
            )

        val setOptimalTripUseCase =
            SetOptimalTripUseCase(
                setTripOriginStationUseCase =
                    city.ludos.findmybikes.core.location.domain.usecase.SetTripOriginStationUseCase(
                        locationRepo,
                    ),
                setTripDestinationStationUseCase = SetTripDestinationStationUseCase(locationRepo),
                get20BestTripListUseCaseFlow =
                    Get20BestTripListUseCaseFlow(
                        getUserOriginFlowUseCase = getUserOriginFlowUseCase,
                        getCurrentMobilityNetworkStationListFlowUseCase =
                            city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkStationListFlowUseCase(
                                mobilityRepo,
                            ),
                        getTripDestinationUseCase = getTripDestinationFlowUseCase,
                        scope = scope,
                    ),
                getStationStatusByIdFlowUseCase =
                    city.ludos.findmybikes.core.mobility.domain.usecase.GetStationStatusByIdFlowUseCase(
                        mobilityRepo,
                    ),
                scope = scope,
            )

        val clearTripUseCase =
            ClearTripUseCase(
                setTripDestinationUseCase = SetTripDestinationUseCase(locationRepo),
                setTripDestinationStationUseCase = SetTripDestinationStationUseCase(locationRepo),
                setTripOriginStationUseCase =
                    city.ludos.findmybikes.core.location.domain.usecase.SetTripOriginStationUseCase(
                        locationRepo,
                    ),
                autoSelectTripOriginStationUseCase = autoSelectTripOriginStationUseCase,
            )

        val getMobilityNetworkStationListLastUpdatedUseCase =
            GetMobilityNetworkStationListLastUpdatedInstantUseCase(appStateRepo)

        val calculateMobilityNetworkStationListAgeUseCase =
            GetMobilityNetworkStationListAgeDurationUseCase(testClock, appStateRepo)

        val isMobilityNetworkStatusOutdatedUseCase =
            IsMobilityNetworkStatusOutdatedUseCase(calculateMobilityNetworkStationListAgeUseCase)

        // existing
        val destinationSheetVisibilityUseCase = DestinationSheetVisibilityUseCase(appStateRepo)
        val updateDestinationSheetVisibilityUseCase = UpdateDestinationSheetVisibilityUseCase(appStateRepo)
        val isFavoriteListInEditModeUseCase = IsFavoriteListInEditModeUseCase(appStateRepo)
        val setIsFavoriteListInEditModeUseCase = SetIsFavoriteListInEditModeUseCase(appStateRepo)
        val getEditingFavoriteIdUseCase = GetEditingFavoriteIdUseCase(appStateRepo)

        // NEW
        val hasPendingFavoriteChangesUseCase = HasPendingFavoriteChangesUseCase(appStateRepo)
        val savePendingFavoriteChangesUseCase =
            SavePendingFavoriteChangesUseCase(
                repository = favoriteRepo,
                getFavoriteListFlowUseCase = getFavoriteListUseCase,
                getPendingFavoriteChangesUseCase = GetPendingFavoriteChangesUseCase(appStateRepo),
                getCurrentMobilityNetworkDetailsFlowUseCase = GetCurrentMobilityNetworkDetailsFlowUseCase(mobilityRepo),
            )
        val discardPendingFavoriteChangesUseCase = DiscardPendingFavoriteChangesUseCase(appStateRepo)

        // UPDATED: Refresh use case now needs the current-network flow use case
        val refreshMobilityNetworkStatusUseCase =
            RefreshMobilityNetworkStatusUseCase(
                mobilityRepository = mobilityRepo,
                appStateRepository = appStateRepo,
            )

        // NEW: FindViewModel now also depends on the current network id flow use case
        val getCurrentMobilityNetworkIdUseCase = GetCurrentMobilityNetworkIdUseCase(mobilityRepo)

        return FindViewModel(
            startUserLocationUpdateUseCase = startLocationUpdateUseCase,
            getUserOriginFlowUseCase = getUserOriginFlowUseCase,
            getCurrentMobilityNetworkIdUseCase = getCurrentMobilityNetworkIdUseCase,
            getCurrentMobilityNetworkDetailsFlowUseCase = GetCurrentMobilityNetworkDetailsFlowUseCase(mobilityRepo),
            loadNearestMobilityNetworkStatusUseCase = loadNearestMobilityNetworkStatusUseCase,
            setTabSelectionUseCase = setTabSelectionUseCase,
            getTabSelectionFlowUseCase = getTabSelectionFlowUseCase,
            getTripDestinationUseCase = getTripDestinationFlowUseCase,
            autoSelectTripOriginStationUseCase = autoSelectTripOriginStationUseCase,
            setOptimalTripUseCase = setOptimalTripUseCase,
            setTripDestinationUseCase = SetTripDestinationUseCase(locationRepo),
            getSearchStateFlowUseCase = getSearchResultFlowUseCase,
            clearTripUseCase = clearTripUseCase,
            getMobilityNetworkStationListLastUpdatedInstantUseCase = getMobilityNetworkStationListLastUpdatedUseCase,
            getMobilityNetworkStationListAgeDurationUseCase = calculateMobilityNetworkStationListAgeUseCase,
            isMobilityNetworkStatusOutdatedUseCase = isMobilityNetworkStatusOutdatedUseCase,
            refreshMobilityNetworkStatusUseCase = refreshMobilityNetworkStatusUseCase,
            isCityBikEsRequestInFlightUseCase = IsCityBikEsRequestInFlightUseCase(appStateRepo),
            addFavoriteUseCase = addFavoriteUseCase,
            isFavoriteDestinationFlowUseCase = isFavoriteDestinationFlowUseCase,
            getFavoriteListUseCase = getFavoriteListUseCase,
            destinationSheetVisibilityUseCase = destinationSheetVisibilityUseCase,
            updateDestinationSheetVisibilityUseCase = updateDestinationSheetVisibilityUseCase,
            isFavoriteListInEditModeUseCase = isFavoriteListInEditModeUseCase,
            setIsFavoriteListInEditModeUseCase = setIsFavoriteListInEditModeUseCase,
            getEditingFavoriteIdUseCase = getEditingFavoriteIdUseCase,
            hasPendingFavoriteChangesUseCase = hasPendingFavoriteChangesUseCase,
            savePendingFavoriteChangesUseCase = savePendingFavoriteChangesUseCase,
            discardPendingFavoriteChangesUseCase = discardPendingFavoriteChangesUseCase,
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
            val mobilityRepo = FakeFailureMobilityRepository(exception = IllegalStateException("network failed"))
            val appStateRepo = FakeEmptyAppStateRepository()
            val favoriteRepo = makeFavoriteRepo()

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

            val details =
                MobilityNetworkDetails(
                    id = "net-1",
                    name = "Vélo MTL",
                    location = Coordinates(1.0, 2.0),
                    city = "Montreal",
                    country = "Canada",
                )

            // Seed the mobility repo with the network so details flow can emit
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = stations,
                    networkList = listOf(details),
                    initialMobilityNetworkId = details.id, // optional if you keep the SetCurrent… call
                )

            val appStateRepo = FakeEmptyAppStateRepository()
            val favoriteRepo = makeFavoriteRepo()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, favoriteRepo, this)
            try {
                vm.stopPeriodicUpdates()
                advanceUntilIdle()

                // Optional: harmless if initialMobilityNetworkId set; keeps intent explicit.
                SetCurrentMobilityNetworkUseCase(mobilityRepo)(details)
                advanceUntilIdle()

                // Await until the UI reflects the emitted details to avoid races
                val state = vm.uiState.first { it.topBarTitleMobilityNetworkName != null }

                assertEquals("Vélo MTL", state.topBarTitleMobilityNetworkName)
                assertEquals("Montreal", state.topBarSubtitleCity)
                assertEquals("Canada", state.topBarSubtitleCountry)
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
            val favoriteRepo = makeFavoriteRepo()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, favoriteRepo, this)
            try {
                vm.stopPeriodicUpdates()
                advanceUntilIdle()

                assertTrue(vm.uiState.value.isTripOriginRecapVisible)

                SetTripDestinationUseCase(locationRepo)(
                    TripStep.Destination.DestinationPlace(
                        coordinates = Coordinates(1.0, 2.0),
                        name = "Dest",
                        address = null,
                    ),
                )
                advanceUntilIdle()
                assertFalse(vm.uiState.value.isTripOriginRecapVisible)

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
            // ✅ Start expanded (you already had this in one version; keep it)
            val appStateRepo =
                FakeEmptyAppStateRepository(
                    initialDestinationSheetVisibility = DestinationSheetVisibility.EXPANDED,
                )
            val favoriteRepo = makeFavoriteRepo()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, favoriteRepo, this)
            try {
                vm.stopPeriodicUpdates()
                advanceUntilIdle()

                vm.uiEventChannel.test {
                    vm.onSearchResultClick("missing-id")

                    // VM emits HideBottomSheet at the start of the click handler;
                    // but we may get a stray SetPagerSelection first — skip it if present.
                    val first = awaitItem()
                    val event =
                        if (first is FindUiEvent.SetPagerSelection) awaitItem() else first

                    assertEquals(FindUiEvent.HideBottomSheet, event)
                    cancelAndIgnoreRemainingEvents()
                }

                assertFalse(vm.uiState.value.isClearFloatingActionButtonVisible)
                assertNull(GetTripDestinationFlowUseCase(locationRepo)().first())
            } finally {
                vm.viewModelScope.cancel()
            }
        }

    @Test
    fun `onLocationPermissionNotGranted emits LaunchLocationPermissionRequest event and sets naughty button visible`() =
        runTest {
            val locationRepo = FakeEmptyLocationRepository()
            val mobilityRepo =
                FakeSuccessMobilityRepository(stationList = dummyMobilityNetworkMultipleStations().stationList)

            val appStateRepo =
                FakeEmptyAppStateRepository(
                    initialDestinationSheetVisibility = EXPANDED,
                )

            val favoriteRepo = makeFavoriteRepo()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, favoriteRepo, this)

            try {
                vm.stopPeriodicUpdates()
                advanceUntilIdle()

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
                FakeSuccessMobilityRepository(stationList = dummyMobilityNetworkMultipleStations().stationList)
            val appStateRepo = FakeEmptyAppStateRepository()
            val favoriteRepo = makeFavoriteRepo()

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
                FakeSuccessMobilityRepository(stationList = dummyMobilityNetworkMultipleStations().stationList)
            // ✅ Start expanded
            val appStateRepo =
                FakeEmptyAppStateRepository(
                    initialDestinationSheetVisibility = DestinationSheetVisibility.EXPANDED,
                )
            val favoriteRepo = makeFavoriteRepo()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, favoriteRepo, this)
            vm.stopPeriodicUpdates()
            advanceUntilIdle()

            vm.uiEventChannel.test {
                vm.onNaughtyButtonClick()

                val first = awaitItem()
                val event =
                    if (first is FindUiEvent.SetPagerSelection) awaitItem() else first

                assertEquals(FindUiEvent.OpenAppSettings, event)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `onPageSelected with ORIGIN emits HideBottomSheet event`() =
        runTest {
            val locationRepo = FakeEmptyLocationRepository()
            val mobilityRepo =
                FakeSuccessMobilityRepository(stationList = dummyMobilityNetworkMultipleStations().stationList)
            // ✅ Start expanded to avoid bootstrap SetPagerSelection
            val appStateRepo =
                FakeEmptyAppStateRepository(
                    initialDestinationSheetVisibility = DestinationSheetVisibility.EXPANDED,
                )
            val favoriteRepo = makeFavoriteRepo()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, favoriteRepo, this)
            vm.stopPeriodicUpdates()
            advanceUntilIdle()

            vm.uiEventChannel.test {
                vm.onPageSelected(ORIGIN)

                val first = awaitItem()
                val event =
                    if (first is FindUiEvent.SetPagerSelection) awaitItem() else first

                assertEquals(FindUiEvent.HideBottomSheet, event)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `onPageSelected with DESTINATION emits ExpandBottomSheet event when no trip destination set`() =
        runTest {
            val locationRepo = FakeEmptyLocationRepository()
            val mobilityRepo =
                FakeSuccessMobilityRepository(stationList = dummyMobilityNetworkMultipleStations().stationList)

            val appStateRepo =
                FakeEmptyAppStateRepository(
                    initialDestinationSheetVisibility = DestinationSheetVisibility.EXPANDED,
                )

            val favoriteRepo = makeFavoriteRepo()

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
                FakeSuccessMobilityRepository(stationList = dummyMobilityNetworkMultipleStations().stationList)
            val appStateRepo = FakeEmptyAppStateRepository()
            val favoriteRepo = makeFavoriteRepo()

            val destStation =
                TripStep.DestinationStationStep(
                    id = "dest-1",
                    coordinates = Coordinates(0.0, 0.0),
                    name = "Home",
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
                FakeSuccessMobilityRepository(stationList = dummyMobilityNetworkMultipleStations().stationList)
            val appStateRepo = FakeEmptyAppStateRepository()
            val favoriteRepo = makeFavoriteRepo()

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
                FakeSuccessMobilityRepository(stationList = dummyMobilityNetworkMultipleStations().stationList)

            val appStateRepo =
                FakeEmptyAppStateRepository(
                    initialDestinationSheetVisibility = DestinationSheetVisibility.EXPANDED,
                )

            val favoriteRepo = makeFavoriteRepo()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, favoriteRepo, this)
            vm.stopPeriodicUpdates()
            advanceUntilIdle()

            vm.uiEventChannel.test {
                vm.onLocationPermissionGranted()
                // The VM posts the permission event inside a launch; let it flush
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
                FakeSuccessMobilityRepository(stationList = dummyMobilityNetworkMultipleStations().stationList)

            // ✅ Start expanded to avoid HIDDEN → SetPagerSelection(ORIGIN) redirect on init
            val appStateRepo =
                FakeEmptyAppStateRepository(
                    initialDestinationSheetVisibility = DestinationSheetVisibility.EXPANDED,
                )

            val favoriteRepo = makeFavoriteRepo()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, favoriteRepo, this)
            vm.stopPeriodicUpdates()
            advanceUntilIdle()

            vm.uiEventChannel.test {
                vm.onLocationPermissionGranted()
                advanceUntilIdle()

                // ✅ Drain an optional early SetPagerSelection emission
                val first = awaitItem()
                val event =
                    if (first is FindUiEvent.SetPagerSelection) awaitItem() else first

                assertEquals(FindUiEvent.OpenAppSettings, event)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `onLocationPermissionGranted with NoTracking exception shows appropriate error message`() =
        runTest {
            val locationRepo = FakeFailureLocationRepository(NoTracking)
            val mobilityRepo =
                FakeSuccessMobilityRepository(stationList = dummyMobilityNetworkMultipleStations().stationList)
            val appStateRepo = FakeEmptyAppStateRepository()
            val favoriteRepo = makeFavoriteRepo()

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
                FakeSuccessMobilityRepository(stationList = dummyMobilityNetworkMultipleStations().stationList)
            val appStateRepo = FakeEmptyAppStateRepository()
            val favoriteRepo = makeFavoriteRepo()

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
                FakeSuccessMobilityRepository(stationList = dummyMobilityNetworkMultipleStations().stationList)
            val appStateRepo = FakeEmptyAppStateRepository()
            val favoriteRepo = makeFavoriteRepo()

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
                FakeSuccessMobilityRepository(stationList = dummyMobilityNetworkMultipleStations().stationList)
            val appStateRepo = FakeEmptyAppStateRepository()
            val favoriteRepo = makeFavoriteRepo()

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
            val favoriteRepo = makeFavoriteRepo()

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
                FakeSuccessMobilityRepository(stationList = dummyMobilityNetworkMultipleStations().stationList)
            val appStateRepo = FakeEmptyAppStateRepository()
            val favoriteRepo = makeFavoriteRepo()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, favoriteRepo, this)
            vm.stopPeriodicUpdates()
            advanceUntilIdle()

            assertFalse(vm.uiState.value.isClearFloatingActionButtonVisible)

            locationRepo.setTripDestination(
                TripStep.Destination.DestinationStation(
                    coordinates = Coordinates(45.6, -73.6),
                    name = "Foo Station",
                    stationId = "foo-station",
                ),
            )
            advanceUntilIdle()

            vm.onPageSelected(ORIGIN)
            advanceUntilIdle()
            vm.onPageSelected(DESTINATION)
            advanceUntilIdle()

            assertTrue(vm.uiState.value.isClearFloatingActionButtonVisible)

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
            val appStateRepo =
                FakeEmptyAppStateRepository(
                    initialTabSelection = ORIGIN,
                    initialDestinationSheetVisibility = EXPANDED,
                )
            val favoriteRepo = makeFavoriteRepo()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, favoriteRepo, this)
            vm.stopPeriodicUpdates()
            advanceUntilIdle()

            // ✅ Seed an active network so autoSelectTripOriginStationUseCase can complete
            val net =
                MobilityNetworkDetails(
                    id = "net-clear",
                    name = "NetClear",
                    location = Coordinates(0.0, 0.0),
                    city = "City",
                    country = "Country",
                )
            SetCurrentMobilityNetworkUseCase(mobilityRepo)(net)
            advanceUntilIdle()

            // Have a destination so Clear actually clears something
            locationRepo.setTripDestination(
                TripStep.Destination.DestinationStation(
                    coordinates = Coordinates(45.6, -73.6),
                    name = "Foo Station",
                    stationId = "foo-station",
                ),
            )
            advanceUntilIdle()

            vm.onPageSelected(DESTINATION)
            advanceUntilIdle()
            assertTrue(vm.uiState.value.isClearFloatingActionButtonVisible)

            // Collect the event. Use advanceUntilIdle after the click to flush launched jobs.
            vm.uiEventChannel.test {
                vm.onClearButtonClick()
                advanceUntilIdle() // let clearTrip + autoSelect finish and send the event
                assertEquals(FindUiEvent.ExpandBottomSheet, awaitItem())
                cancelAndIgnoreRemainingEvents()
            }

            advanceUntilIdle()
            assertFalse(vm.uiState.value.isClearFloatingActionButtonVisible)

            vm.viewModelScope.cancel()
        }

    @Test
    fun `status bar shows moments text when age duration is 0 minutes`() =
        runTest {
            val locationRepo = FakeSuccessLocationRepository(Result.success(Coordinates(45.5, -73.6)))
            val favoriteRepo = makeFavoriteRepo()

            val mobilityRepo =
                FakeSuccessMobilityRepository(stationList = dummyMobilityNetworkMultipleStations().stationList)
            val now = Clock.System.now()
            val appStateRepo =
                FakeEmptyAppStateRepository(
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
                FakeSuccessMobilityRepository(stationList = dummyMobilityNetworkMultipleStations().stationList)
            val favoriteRepo = makeFavoriteRepo()

            val now = Clock.System.now()
            val fiveMinutesAgo = now - 5.minutes
            val appStateRepo =
                FakeEmptyAppStateRepository(
                    nowProvider = { fiveMinutesAgo },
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

            try {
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
            val favoriteRepo = makeFavoriteRepo()
            val mobilityRepo =
                FakeSuccessMobilityRepository(stationList = dummyMobilityNetworkMultipleStations().stationList)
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
            val favoriteRepo = makeFavoriteRepo()
            val mobilityRepo =
                FakeSuccessMobilityRepository(stationList = dummyMobilityNetworkMultipleStations().stationList)
            val now = Clock.System.now()
            val appStateRepo =
                FakeEmptyAppStateRepository(
                    initialTabSelection = DESTINATION,
                    nowProvider = { now },
                )
            appStateRepo.setMobilityNetworkStationListLastUpdatedAsNow()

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
            val favoriteRepo = makeFavoriteRepo()
            val mobilityRepo =
                FakeSuccessMobilityRepository(stationList = dummyMobilityNetworkMultipleStations().stationList)
            val appStateRepo =
                FakeEmptyAppStateRepository(
                    initialTabSelection = DESTINATION,
                    nowProvider = { Clock.System.now() },
                )
            appStateRepo.setMobilityNetworkStationListLastUpdatedAsNow()

            val vm =
                makeViewModel(
                    locationRepo,
                    mobilityRepo,
                    appStateRepo,
                    favoriteRepo,
                    this,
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
            val favoriteRepo = makeFavoriteRepo()
            val mobilityRepo =
                FakeSuccessMobilityRepository(stationList = dummyMobilityNetworkMultipleStations().stationList)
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
            val favoriteRepo = makeFavoriteRepo()
            val mobilityRepo =
                FakeSuccessMobilityRepository(stationList = dummyMobilityNetworkMultipleStations().stationList)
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
    fun `status bar shows 'no_favorite' when no last updated time`() =
        runTest {
            val locationRepo = FakeSuccessLocationRepository(Result.success(Coordinates(45.5, -73.6)))
            val favoriteRepo = makeFavoriteRepo()
            val mobilityRepo =
                FakeSuccessMobilityRepository(stationList = dummyMobilityNetworkMultipleStations().stationList)
            val appStateRepo = FakeEmptyAppStateRepository()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, favoriteRepo, this)

            vm.stopPeriodicUpdates()
            advanceUntilIdle()

            val statusText = vm.uiState.value.statusBarText
            assertIs<StatusText.Plain>(statusText)
            assertEquals(Res.string.no_favorite, statusText.stringResource)
        }

    @Test
    fun `status bar background is secondary dark when no last updated time`() =
        runTest {
            val locationRepo = FakeSuccessLocationRepository(Result.success(Coordinates(45.5, -73.6)))
            val favoriteRepo = makeFavoriteRepo()
            val mobilityRepo =
                FakeSuccessMobilityRepository(stationList = dummyMobilityNetworkMultipleStations().stationList)
            val appStateRepo = FakeEmptyAppStateRepository()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, favoriteRepo, this)

            vm.stopPeriodicUpdates()
            advanceUntilIdle()

            assertEquals(Colors.secondaryDark, vm.uiState.value.statusBarBackgroundColor)
        }

    @Test
    fun `status bar shows downloading while CityBikEs request is in flight`() =
        runTest {
            val locationRepo = FakeSuccessLocationRepository(Result.success(Coordinates(45.5, -73.6)))
            val favoriteRepo = makeFavoriteRepo()
            val mobilityRepo =
                FakeSuccessMobilityRepository(stationList = dummyMobilityNetworkMultipleStations().stationList)
            val now = Clock.System.now()
            val appStateRepo = FakeEmptyAppStateRepository(nowProvider = { now })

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

                appStateRepo.setNetworkBusy(true)
                advanceUntilIdle()

                val statusText = vm.uiState.value.statusBarText
                assertNotNull(statusText)
                assertIs<StatusText.Plain>(statusText)
                assertEquals(Res.string.downloading, statusText.stringResource)

                assertEquals(Colors.primaryDark, vm.uiState.value.statusBarBackgroundColor)
            } finally {
                vm.viewModelScope.cancel()
            }
        }

    @Test
    fun `status bar reverts from downloading to age text when request finishes`() =
        runTest {
            val locationRepo = FakeSuccessLocationRepository(Result.success(Coordinates(45.5, -73.6)))
            val favoriteRepo = makeFavoriteRepo()
            val mobilityRepo =
                FakeSuccessMobilityRepository(stationList = dummyMobilityNetworkMultipleStations().stationList)
            val now = Clock.System.now()
            val appStateRepo = FakeEmptyAppStateRepository(nowProvider = { now })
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

                appStateRepo.setNetworkBusy(true)
                advanceUntilIdle()
                assertIs<StatusText.Plain>(vm.uiState.value.statusBarText)
                assertEquals(
                    Res.string.downloading,
                    (vm.uiState.value.statusBarText as StatusText.Plain).stringResource,
                )

                appStateRepo.setNetworkBusy(false)
                advanceUntilIdle()

                val statusText2 = vm.uiState.value.statusBarText
                assertIs<StatusText.Compounded>(statusText2)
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
                FakeSuccessMobilityRepository(stationList = dummyMobilityNetworkMultipleStations().stationList)
            val appStateRepo = FakeEmptyAppStateRepository(initialTabSelection = ORIGIN)
            val favoriteRepo = makeFavoriteRepo()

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

                val dest =
                    TripStep.Destination.DestinationAddress(
                        coordinates = Coordinates(45.6, -73.6),
                        name = "Nice Café",
                        address = Address(road = "Main"),
                    )
                SetTripDestinationUseCase(locationRepo)(dest)
                advanceUntilIdle()

                vm.onPageSelected(ORIGIN)
                advanceUntilIdle()
                vm.onPageSelected(DESTINATION)
                advanceUntilIdle()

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
                FakeSuccessMobilityRepository(stationList = dummyMobilityNetworkMultipleStations().stationList)
            val appStateRepo = FakeEmptyAppStateRepository(initialTabSelection = ORIGIN)
            val favoriteRepo = makeFavoriteRepo()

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

                val net =
                    MobilityNetworkDetails(
                        id = "net-42",
                        name = "Net",
                        location = Coordinates(0.0, 0.0),
                        city = "City",
                        country = "Country",
                    )
                SetCurrentMobilityNetworkUseCase(mobilityRepo)(net)
                advanceUntilIdle()

                val dest =
                    TripStep.Destination.DestinationAddress(
                        coordinates = Coordinates(3.0, 4.0),
                        name = "Library",
                        address = Address(road = "Elm"),
                    )
                SetTripDestinationUseCase(locationRepo)(dest)
                advanceUntilIdle()

                vm.onPageSelected(ORIGIN)
                advanceUntilIdle()
                vm.onPageSelected(DESTINATION)
                advanceUntilIdle()

                assertTrue(vm.uiState.value.isAddFavoriteFloatingActionButtonVisible)

                vm.onAddFavoriteButtonClick()
                advanceUntilIdle()

                assertFalse(vm.uiState.value.isAddFavoriteFloatingActionButtonVisible)

                val emitted = favoriteRepo.getFavoriteList(net.id).first()
                assertTrue(emitted.any { it.destination == dest })
            } finally {
                vm.viewModelScope.cancel()
            }
        }

    @Test
    fun `AddFavorite FAB is hidden on DESTINATION when destination is already favorite`() =
        runTest {
            val locationRepo = FakeSuccessLocationRepository(Result.success(Coordinates(45.5, -73.6)))
            val mobilityRepo =
                FakeSuccessMobilityRepository(stationList = dummyMobilityNetworkMultipleStations().stationList)
            val appStateRepo = FakeEmptyAppStateRepository(initialTabSelection = ORIGIN)
            val favoriteRepo = makeFavoriteRepo()

            val vm =
                makeViewModel(
                    locationRepo = locationRepo,
                    mobilityRepo = mobilityRepo,
                    appStateRepo = appStateRepo,
                    favoriteRepo = favoriteRepo,
                    scope = this,
                )

            try {
                vm.stopPeriodicUpdates()
                advanceUntilIdle()

                // Set active mobility network
                val net =
                    MobilityNetworkDetails(
                        id = "net-x",
                        name = "Net X",
                        location = Coordinates(0.0, 0.0),
                        city = "City",
                        country = "Country",
                    )
                SetCurrentMobilityNetworkUseCase(mobilityRepo)(net)
                advanceUntilIdle()

                // Seed a destination and make it a favorite
                val dest =
                    TripStep.Destination.DestinationAddress(
                        coordinates = Coordinates(1.0, 2.0),
                        name = "Fav Cafe",
                        address = Address(road = "Main"),
                    )
                SetTripDestinationUseCase(locationRepo)(dest)
                favoriteRepo.setFavoritesForNetwork(
                    net.id,
                    listOf(
                        Favorite(
                            id = "addr:${dest.name}",
                            displayName = dest.name,
                            uiIndex = 0,
                            destination = dest,
                        ),
                    ),
                )
                advanceUntilIdle()

                // Bounce to DESTINATION so observeTabSelection checks favorites via flow.first()
                vm.onPageSelected(ORIGIN)
                advanceUntilIdle()
                vm.onPageSelected(DESTINATION)
                advanceUntilIdle()

                assertTrue(vm.uiState.value.isClearFloatingActionButtonVisible)
                assertFalse(vm.uiState.value.isAddFavoriteFloatingActionButtonVisible)
            } finally {
                vm.viewModelScope.cancel()
            }
        }

    @Test
    fun `onSearchResultClick hides AddFavorite FAB when clicked result is already favorite`() =
        runTest {
            val locationRepo = FakeSuccessLocationRepository(Result.success(Coordinates(45.5, -73.6)))
            val mobilityRepo =
                FakeSuccessMobilityRepository(stationList = dummyMobilityNetworkMultipleStations().stationList)
            val appStateRepo =
                FakeEmptyAppStateRepository(
                    initialTabSelection = DESTINATION,
                    initialDestinationSheetVisibility = DestinationSheetVisibility.EXPANDED, // avoid bootstrap SetPagerSelection
                )
            val favoriteRepo = makeFavoriteRepo()

            val vm =
                makeViewModel(
                    locationRepo = locationRepo,
                    mobilityRepo = mobilityRepo,
                    appStateRepo = appStateRepo,
                    favoriteRepo = favoriteRepo,
                    scope = this,
                )

            try {
                vm.stopPeriodicUpdates()
                advanceUntilIdle()

                // Set active mobility network
                val net =
                    MobilityNetworkDetails(
                        id = "net-y",
                        name = "Net Y",
                        location = Coordinates(0.0, 0.0),
                        city = "City",
                        country = "Country",
                    )
                SetCurrentMobilityNetworkUseCase(mobilityRepo)(net)
                advanceUntilIdle()

                // Provide a search result and pre-favorite the corresponding destination
                val placeResult =
                    SearchResult.Place(
                        id = "place-123",
                        coordinates = Coordinates(9.0, 9.0),
                        name = "Fav Place",
                        address = null,
                    )

                // Push search results through the fake repo
                (locationRepo as FakeSuccessLocationRepository).emitSearchState(
                    city.ludos.findmybikes.core.location.domain.entity.SearchState.Success(
                        resultList = listOf(placeResult),
                    ),
                )
                advanceUntilIdle()

                val dest =
                    TripStep.Destination.DestinationPlace(
                        coordinates = placeResult.coordinates,
                        name = placeResult.name,
                        address = placeResult.address,
                    )
                favoriteRepo.setFavoritesForNetwork(
                    net.id,
                    listOf(Favorite(id = "pl:${dest.name}", displayName = dest.name, uiIndex = 0, destination = dest)),
                )
                advanceUntilIdle()

                // Click that result
                vm.uiEventChannel.test {
                    vm.onSearchResultClick("place-123")

                    // Tolerate a possible initial SetPagerSelection emission, then expect HideBottomSheet.
                    val first = awaitItem()
                    val event = if (first is FindUiEvent.SetPagerSelection) awaitItem() else first

                    assertEquals(FindUiEvent.HideBottomSheet, event)
                    cancelAndIgnoreRemainingEvents()
                }

                advanceUntilIdle()

                assertTrue(vm.uiState.value.isClearFloatingActionButtonVisible)
                assertFalse(vm.uiState.value.isAddFavoriteFloatingActionButtonVisible)
                assertTrue(vm.uiState.value.isTripRecapVisible)
            } finally {
                vm.viewModelScope.cancel()
            }
        }

    @Test
    fun `onFavoriteClick selects favorite destination, hides AddFavorite FAB, shows Clear FAB, and hides bottom sheet`() =
        runTest {
            val locationRepo = FakeSuccessLocationRepository(Result.success(Coordinates(45.5, -73.6)))
            val mobilityRepo =
                FakeSuccessMobilityRepository(stationList = dummyMobilityNetworkMultipleStations().stationList)
            // Start EXPANDED to avoid an initial SetPagerSelection emission on init
            val appStateRepo =
                FakeEmptyAppStateRepository(
                    initialTabSelection = DESTINATION,
                    initialDestinationSheetVisibility = DestinationSheetVisibility.EXPANDED,
                )
            val favoriteRepo = makeFavoriteRepo()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, favoriteRepo, this)
            try {
                vm.stopPeriodicUpdates()
                advanceUntilIdle()

                // Ensure the VM has an active network so it subscribes to favorites
                val net =
                    MobilityNetworkDetails(
                        id = "net-1",
                        name = "Net 1",
                        location = Coordinates(0.0, 0.0),
                        city = "City",
                        country = "Country",
                    )
                SetCurrentMobilityNetworkUseCase(mobilityRepo)(net)
                advanceUntilIdle()

                // Seed one favorite for that network
                val favoriteDestination =
                    TripStep.Destination.DestinationAddress(
                        coordinates = Coordinates(1.0, 2.0),
                        name = "Home",
                        address = Address(road = "Main"),
                    )
                val seededFavorite =
                    Favorite(
                        id = "fav-1",
                        displayName = "Home",
                        uiIndex = 0,
                        destination = favoriteDestination,
                    )
                favoriteRepo.setFavoritesForNetwork(net.id, listOf(seededFavorite))
                advanceUntilIdle() // allow VM to observe the seeded list

                // Mirror other tests: bounce tabs to ensure DESTINATION UI path is active
                vm.onPageSelected(ORIGIN)
                advanceUntilIdle()
                vm.onPageSelected(DESTINATION)
                advanceUntilIdle()

                vm.uiEventChannel.test {
                    vm.onFavoriteClick("fav-1")

                    // Some setups may still emit a SetPagerSelection first; tolerate it.
                    val first = awaitItem()
                    val event = if (first is FindUiEvent.SetPagerSelection) awaitItem() else first

                    assertEquals(FindUiEvent.HideBottomSheet, event)
                    cancelAndIgnoreRemainingEvents()
                }

                advanceUntilIdle()

                assertTrue(vm.uiState.value.isClearFloatingActionButtonVisible)
                assertFalse(vm.uiState.value.isAddFavoriteFloatingActionButtonVisible)
                assertTrue(vm.uiState.value.isTripRecapVisible)
            } finally {
                vm.viewModelScope.cancel()
            }
        }

    @Test
    fun `edit, save, discard FABs react to sheet visibility, favorites, and edit-mode`() =
        runTest {
            val locationRepo = FakeSuccessLocationRepository(Result.success(Coordinates(0.0, 0.0)))

            // Define the network up front and seed the fake repo with it
            val net =
                MobilityNetworkDetails(
                    id = "net-fab",
                    name = "NetFab",
                    location = Coordinates(1.0, 2.0),
                    city = "City",
                    country = "Country",
                )

            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                    networkList = listOf(net), // <-- IMPORTANT
                    initialMobilityNetworkId = net.id, // <-- ensure details flow is non-null
                )

            val appStateRepo =
                FakeEmptyAppStateRepository(
                    initialTabSelection = DESTINATION,
                    initialDestinationSheetVisibility = HIDDEN,
                )
            val favoriteRepo = makeFavoriteRepo()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, favoriteRepo, this)
            try {
                vm.stopPeriodicUpdates()
                advanceUntilIdle()

                // We already set the current network via initialMobilityNetworkId; calling this again is harmless:
                // SetCurrentMobilityNetworkUseCase(mobilityRepo)(net)
                // advanceUntilIdle()

                val dest =
                    TripStep.Destination.DestinationAddress(
                        coordinates = Coordinates(3.0, 4.0),
                        name = "Fav One",
                        address = Address(road = "Elm"),
                    )
                favoriteRepo.setFavoritesForNetwork(
                    net.id,
                    listOf(
                        Favorite(
                            id = "addr:${dest.name}",
                            displayName = dest.name,
                            uiIndex = 0,
                            destination = dest,
                        ),
                    ),
                )
                advanceUntilIdle()

                // HIDDEN → no FABs
                assertFalse(vm.uiState.value.isEditFavoriteListFabVisible)
                assertFalse(vm.uiState.value.isFavoriteListSaveFabVisible)
                assertFalse(vm.uiState.value.isFavoriteListDiscardFabVisible)

                // Expand sheet → edit FAB shows (favorites exist)
                appStateRepo.setDestinationSheetVisibility(EXPANDED)
                advanceUntilIdle()
                assertTrue(vm.uiState.value.isEditFavoriteListFabVisible)
                assertFalse(vm.uiState.value.isFavoriteListSaveFabVisible)
                assertFalse(vm.uiState.value.isFavoriteListDiscardFabVisible)

                // Seed pending so Save can be visible in edit mode
                appStateRepo.setPendingFavoriteChanges(
                    listOf(
                        Favorite(
                            id = "addr:${dest.name}",
                            displayName = dest.name,
                            uiIndex = 1,
                            destination = dest,
                        ),
                    ),
                )

                // Enter edit mode → save+discard show, edit hides
                vm.onEditFavoriteListButtonClick()
                advanceUntilIdle()
                assertFalse(vm.uiState.value.isEditFavoriteListFabVisible)
                assertTrue(vm.uiState.value.isFavoriteListSaveFabVisible)
                assertTrue(vm.uiState.value.isFavoriteListDiscardFabVisible)
                assertFalse(vm.uiState.value.isDestinationSheetSwipeEnabled)

                // Exit edit mode via VM API (Save) → edit shows again, save+discard hide
                vm.onSaveFavoriteListPendingChangesClick()
                advanceUntilIdle()
                assertTrue(vm.uiState.value.isEditFavoriteListFabVisible)
                assertFalse(vm.uiState.value.isFavoriteListSaveFabVisible)
                assertFalse(vm.uiState.value.isFavoriteListDiscardFabVisible)
                assertTrue(vm.uiState.value.isDestinationSheetSwipeEnabled)

                // Hide sheet again → all FABs hidden
                appStateRepo.setDestinationSheetVisibility(HIDDEN)
                advanceUntilIdle()
                assertFalse(vm.uiState.value.isEditFavoriteListFabVisible)
                assertFalse(vm.uiState.value.isFavoriteListSaveFabVisible)
                assertFalse(vm.uiState.value.isFavoriteListDiscardFabVisible)
            } finally {
                vm.viewModelScope.cancel()
            }
        }

    @Test
    fun `onDestinationSheetFullscreenChange toggles repository visibility and FABs`() =
        runTest {
            val locationRepo = FakeSuccessLocationRepository(Result.success(Coordinates(0.0, 0.0)))

            // Define the network up front
            val net =
                MobilityNetworkDetails(
                    id = "net-full",
                    name = "NetFull",
                    location = Coordinates(0.0, 0.0),
                    city = "City",
                    country = "Country",
                )

            // Seed fake repo with this network and make it current so detailsFlow != null immediately
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                    networkList = listOf(net),
                    initialMobilityNetworkId = net.id,
                )

            val appStateRepo =
                FakeEmptyAppStateRepository(
                    initialTabSelection = DESTINATION,
                    initialDestinationSheetVisibility = EXPANDED, // start expanded
                )
            val favoriteRepo = makeFavoriteRepo()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, favoriteRepo, this)
            try {
                vm.stopPeriodicUpdates()
                advanceUntilIdle()

                // Seed one favorite for the active network
                val fav = TripStep.Destination.DestinationPlace(Coordinates(9.0, 9.0), "FavPlace", null)
                favoriteRepo.setFavoritesForNetwork(net.id, listOf(Favorite("pl:${fav.name}", fav.name, 0, fav)))
                advanceUntilIdle()

                // Precondition: EXPANDED + favorites → edit FAB visible
                assertTrue(vm.uiState.value.isEditFavoriteListFabVisible)
                assertFalse(vm.uiState.value.isFavoriteListSaveFabVisible)

                // Go FULLSCREEN → repo visibility FULLSCREEN, all FABs hidden
                vm.onDestinationSheetFullscreenChange(isFullscreen = true)
                advanceUntilIdle()
                assertEquals(FULLSCREEN, appStateRepo.destinationSheetVisibility.first())
                assertFalse(vm.uiState.value.isEditFavoriteListFabVisible)
                assertFalse(vm.uiState.value.isFavoriteListSaveFabVisible)
                assertFalse(vm.uiState.value.isFavoriteListDiscardFabVisible)

                // Leave fullscreen → VM sets EXPANDED (since current != HIDDEN); edit FAB visible again
                vm.onDestinationSheetFullscreenChange(isFullscreen = false)
                advanceUntilIdle()
                assertEquals(EXPANDED, appStateRepo.destinationSheetVisibility.first())
                assertTrue(vm.uiState.value.isEditFavoriteListFabVisible)

                // Put sheet to HIDDEN manually…
                appStateRepo.setDestinationSheetVisibility(HIDDEN)
                advanceUntilIdle()
                assertFalse(vm.uiState.value.isEditFavoriteListFabVisible)

                // …then call "leave fullscreen" again → should remain HIDDEN; FABs still hidden
                vm.onDestinationSheetFullscreenChange(isFullscreen = false)
                advanceUntilIdle()
                assertEquals(HIDDEN, appStateRepo.destinationSheetVisibility.first())
                assertFalse(vm.uiState.value.isEditFavoriteListFabVisible)
                assertFalse(vm.uiState.value.isFavoriteListSaveFabVisible)
                assertFalse(vm.uiState.value.isFavoriteListDiscardFabVisible)
            } finally {
                vm.viewModelScope.cancel()
            }
        }

    @Test
    fun `onDestinationSheetDidExpand and DidHide update visibility and FABs`() =
        runTest {
            val locationRepo = FakeSuccessLocationRepository(Result.success(Coordinates(0.0, 0.0)))

            // Seed the fake with the network you’ll use and make it current
            val net = MobilityNetworkDetails("net-vis", "NetVis", Coordinates(0.0, 0.0), "City", "Country")
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                    networkList = listOf(net), // <-- critical
                    initialMobilityNetworkId = net.id, // <-- ensures details flow != null
                )

            val appStateRepo =
                FakeEmptyAppStateRepository(
                    initialTabSelection = DESTINATION,
                    initialDestinationSheetVisibility = HIDDEN,
                )
            val favoriteRepo = makeFavoriteRepo()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, favoriteRepo, this)
            try {
                vm.stopPeriodicUpdates()
                advanceUntilIdle()

                // Pre-seed one favorite for the *current* network
                val fav = TripStep.Destination.DestinationStation(Coordinates(1.0, 1.0), "FavSt", "st-1")
                favoriteRepo.setFavoritesForNetwork(net.id, listOf(Favorite("st:${fav.stationId}", fav.name, 0, fav)))
                advanceUntilIdle()

                // Start HIDDEN → no FABs
                assertEquals(HIDDEN, appStateRepo.destinationSheetVisibility.first())
                assertFalse(vm.uiState.value.isEditFavoriteListFabVisible)

                // Expand → EXPANDED in repo, edit FAB visible
                vm.onDestinationSheetDidExpand()
                advanceUntilIdle()
                assertEquals(EXPANDED, appStateRepo.destinationSheetVisibility.first())
                assertTrue(vm.uiState.value.isEditFavoriteListFabVisible)

                // Hide → HIDDEN in repo, FAB hidden
                vm.onDestinationSheetDidHide()
                advanceUntilIdle()
                assertEquals(HIDDEN, appStateRepo.destinationSheetVisibility.first())
                assertFalse(vm.uiState.value.isEditFavoriteListFabVisible)
            } finally {
                vm.viewModelScope.cancel()
            }
        }

    @Test
    fun `edit FAB hidden when sheet is EXPANDED but favorites list is empty`() =
        runTest {
            val locationRepo = FakeSuccessLocationRepository(Result.success(Coordinates(0.0, 0.0)))
            val mobilityRepo =
                FakeSuccessMobilityRepository(stationList = dummyMobilityNetworkMultipleStations().stationList)

            // Start with sheet EXPANDED but we won't seed any favorites
            val appStateRepo =
                FakeEmptyAppStateRepository(
                    initialTabSelection = DESTINATION,
                    initialDestinationSheetVisibility = DestinationSheetVisibility.EXPANDED,
                )
            val favoriteRepo = makeFavoriteRepo()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, favoriteRepo, this)
            try {
                vm.stopPeriodicUpdates()
                advanceUntilIdle()

                // Set active network (favorite flow is per-network, but we keep it empty)
                val net = MobilityNetworkDetails("net-empty", "Empty", Coordinates(0.0, 0.0), "City", "Country")
                SetCurrentMobilityNetworkUseCase(mobilityRepo)(net)
                advanceUntilIdle()

                // EXPANDED + empty favorites → edit FAB should be hidden, save/discard hidden
                assertFalse(vm.uiState.value.isEditFavoriteListFabVisible)
                assertFalse(vm.uiState.value.isFavoriteListSaveFabVisible)
                assertFalse(vm.uiState.value.isFavoriteListDiscardFabVisible)
            } finally {
                vm.viewModelScope.cancel()
            }
        }

    @Test
    fun `visibility change resets edit mode and toggles FABs correctly`() =
        runTest {
            val locationRepo = FakeSuccessLocationRepository(Result.success(Coordinates(0.0, 0.0)))

            // define the network FIRST
            val net = MobilityNetworkDetails("net-reset", "Reset", Coordinates(0.0, 0.0), "City", "Country")

            // seed the fake with that network and set it current so detailsFlow != null
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                    networkList = listOf(net),
                    initialMobilityNetworkId = net.id,
                )

            val appStateRepo =
                FakeEmptyAppStateRepository(
                    initialTabSelection = DESTINATION,
                    initialDestinationSheetVisibility = EXPANDED,
                )
            val favoriteRepo = makeFavoriteRepo()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, favoriteRepo, this)

            try {
                vm.stopPeriodicUpdates()
                advanceUntilIdle()

                // seed one favorite for the current network
                val fav =
                    TripStep.Destination.DestinationAddress(
                        Coordinates(1.0, 1.0),
                        "Fav Reset",
                        city.ludos.findmybikes.core.domain.location.entity
                            .Address(road = "Main"),
                    )
                favoriteRepo.setFavoritesForNetwork(net.id, listOf(Favorite("addr:${fav.name}", fav.name, 0, fav)))
                advanceUntilIdle()

                // EXPANDED + favorites → edit FAB visible, save/discard hidden
                vm.uiState.awaitValue {
                    it.isEditFavoriteListFabVisible &&
                        !it.isFavoriteListSaveFabVisible &&
                        !it.isFavoriteListDiscardFabVisible
                }

                // Seed pending so Save can show while editing
                appStateRepo.setPendingFavoriteChanges(listOf(Favorite("addr:${fav.name}", fav.name, 2, fav)))
                advanceUntilIdle()

                // Enter edit mode -> save/discard visible, edit hidden
                vm.onEditFavoriteListButtonClick()
                vm.uiState.awaitValue {
                    !it.isEditFavoriteListFabVisible &&
                        it.isFavoriteListSaveFabVisible &&
                        it.isFavoriteListDiscardFabVisible
                }
                appStateRepo.isFavoriteListInEditMode.awaitValue { value -> value }

                // EXPANDED → FULLSCREEN resets edit mode → all FABs hidden
                appStateRepo.setDestinationSheetVisibility(DestinationSheetVisibility.FULLSCREEN)
                appStateRepo.isFavoriteListInEditMode.awaitValue { value -> !value }
                vm.uiState.awaitValue {
                    !it.isEditFavoriteListFabVisible &&
                        !it.isFavoriteListSaveFabVisible &&
                        !it.isFavoriteListDiscardFabVisible
                }

                // FULLSCREEN → EXPANDED: edit mode false; edit FAB visible again
                appStateRepo.setDestinationSheetVisibility(DestinationSheetVisibility.EXPANDED)
                appStateRepo.isFavoriteListInEditMode.awaitValue { value -> !value }
                vm.uiState.awaitValue {
                    it.isEditFavoriteListFabVisible &&
                        !it.isFavoriteListSaveFabVisible &&
                        !it.isFavoriteListDiscardFabVisible
                }
            } finally {
                vm.viewModelScope.cancel()
            }
        }

    @Test
    fun `save and discard FABs hide when a particular favorite is being edited, and reappear when cleared`() =
        runTest {
            val locationRepo = FakeSuccessLocationRepository(Result.success(Coordinates(0.0, 0.0)))

            // Define the network up front
            val net = MobilityNetworkDetails("net-editing", "NetE", Coordinates(0.0, 0.0), "City", "Country")

            // Seed the fake repo so detailsFlow can emit non-null
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                    networkList = listOf(net),
                    initialMobilityNetworkId = net.id, // optional, you can also keep the explicit SetCurrent... call below
                )

            val appStateRepo =
                FakeEmptyAppStateRepository(
                    initialTabSelection = DESTINATION,
                    initialDestinationSheetVisibility = DestinationSheetVisibility.EXPANDED,
                )
            val favoriteRepo = makeFavoriteRepo()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, favoriteRepo, this)
            try {
                vm.stopPeriodicUpdates()
                advanceUntilIdle()

                // (Optional) keep this — safe now because the repo knows the network
                SetCurrentMobilityNetworkUseCase(mobilityRepo)(net)
                advanceUntilIdle()

                val dest = TripStep.Destination.DestinationPlace(Coordinates(1.0, 1.0), "Fav Edit", null)
                val fav = Favorite("pl:${dest.name}", dest.name, 0, dest)
                favoriteRepo.setFavoritesForNetwork(net.id, listOf(fav))
                advanceUntilIdle()

                // Seed pending so Save becomes visible while editing
                appStateRepo.setPendingFavoriteChanges(listOf(fav.copy(uiIndex = 1)))
                advanceUntilIdle()

                // Enter edit mode (no specific item yet)
                vm.onEditFavoriteListButtonClick()
                advanceUntilIdle()
                assertTrue(vm.uiState.value.isFavoriteListSaveFabVisible)
                assertTrue(vm.uiState.value.isFavoriteListDiscardFabVisible)
                assertFalse(vm.uiState.value.isEditFavoriteListFabVisible)

                // Start editing a particular favorite → save/discard should hide
                appStateRepo.setEditingFavoriteId(fav.id)
                advanceUntilIdle()
                assertFalse(vm.uiState.value.isFavoriteListSaveFabVisible)
                assertFalse(vm.uiState.value.isFavoriteListDiscardFabVisible)

                // Clear editing favorite id → save/discard return
                appStateRepo.setEditingFavoriteId(null)
                advanceUntilIdle()
                assertTrue(vm.uiState.value.isFavoriteListSaveFabVisible)
                assertTrue(vm.uiState.value.isFavoriteListDiscardFabVisible)

                // Exit edit mode → edit FAB shows again, save/discard hide
                vm.onSaveFavoriteListPendingChangesClick()
                advanceUntilIdle()
                assertTrue(vm.uiState.value.isEditFavoriteListFabVisible)
                assertFalse(vm.uiState.value.isFavoriteListSaveFabVisible)
                assertFalse(vm.uiState.value.isFavoriteListDiscardFabVisible)
            } finally {
                vm.viewModelScope.cancel()
            }
        }

    @Test
    fun `FABs remain hidden when sheet is HIDDEN even if edit mode is toggled on`() =
        runTest {
            val locationRepo = FakeSuccessLocationRepository(Result.success(Coordinates(0.0, 0.0)))
            val mobilityRepo =
                FakeSuccessMobilityRepository(stationList = dummyMobilityNetworkMultipleStations().stationList)
            val appStateRepo =
                FakeEmptyAppStateRepository(
                    initialTabSelection = DESTINATION,
                    initialDestinationSheetVisibility = DestinationSheetVisibility.HIDDEN,
                )
            val favoriteRepo = makeFavoriteRepo()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, favoriteRepo, this)
            try {
                vm.stopPeriodicUpdates()
                advanceUntilIdle()

                val net = MobilityNetworkDetails("net-hide", "Hide", Coordinates(0.0, 0.0), "City", "Country")
                SetCurrentMobilityNetworkUseCase(mobilityRepo)(net)
                val fav = TripStep.Destination.DestinationPlace(Coordinates(2.0, 2.0), "Fav Hidden", null)
                favoriteRepo.setFavoritesForNetwork(net.id, listOf(Favorite("pl:${fav.name}", fav.name, 0, fav)))
                advanceUntilIdle()

                // While HIDDEN, turning on edit mode shouldn't surface FABs
                vm.onEditFavoriteListButtonClick()
                advanceUntilIdle()
                assertTrue(appStateRepo.isFavoriteListInEditMode.first()) // it's on…
                assertFalse(vm.uiState.value.isEditFavoriteListFabVisible) // …but still hidden because sheet is HIDDEN
                assertFalse(vm.uiState.value.isFavoriteListSaveFabVisible)
                assertFalse(vm.uiState.value.isFavoriteListDiscardFabVisible)
            } finally {
                vm.viewModelScope.cancel()
            }
        }

    @Test
    fun `onDiscardFavoriteListPendingChangesClick exits edit mode, re-enables swipe, and clears pending`() =
        runTest {
            val locationRepo = FakeSuccessLocationRepository(Result.success(Coordinates(0.0, 0.0)))
            val mobilityRepo =
                FakeSuccessMobilityRepository(stationList = dummyMobilityNetworkMultipleStations().stationList)
            val appStateRepo =
                FakeEmptyAppStateRepository(
                    initialTabSelection = DESTINATION,
                    initialDestinationSheetVisibility = EXPANDED,
                )
            val favoriteRepo = makeFavoriteRepo()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, favoriteRepo, this)
            try {
                vm.stopPeriodicUpdates()
                advanceUntilIdle()

                // Make sure we're in edit mode and have pending
                vm.onEditFavoriteListButtonClick()
                appStateRepo.setPendingFavoriteChanges(emptyList())
                advanceUntilIdle()
                assertTrue(appStateRepo.isFavoriteListInEditMode.first())

                vm.onDiscardFavoriteListPendingChangesClick()
                advanceUntilIdle()

                assertFalse(appStateRepo.isFavoriteListInEditMode.first())
                assertTrue(vm.uiState.value.isDestinationSheetSwipeEnabled)
                // Pending should be cleared (null) by the discard use case
                assertFalse(HasPendingFavoriteChangesUseCase(appStateRepo)().first())
            } finally {
                vm.viewModelScope.cancel()
            }
        }

    @Test
    fun `onSaveFavoriteListPendingChangesClick exits edit mode and re-enables swipe`() =
        runTest {
            val locationRepo = FakeSuccessLocationRepository(Result.success(Coordinates(0.0, 0.0)))
            val mobilityRepo =
                FakeSuccessMobilityRepository(stationList = dummyMobilityNetworkMultipleStations().stationList)
            val appStateRepo =
                FakeEmptyAppStateRepository(
                    initialTabSelection = DESTINATION,
                    initialDestinationSheetVisibility = EXPANDED,
                )
            val favoriteRepo = makeFavoriteRepo()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, favoriteRepo, this)
            try {
                vm.stopPeriodicUpdates()
                advanceUntilIdle()

                // Enter edit mode and set pending so Save is meaningful
                vm.onEditFavoriteListButtonClick()
                appStateRepo.setPendingFavoriteChanges(emptyList())
                advanceUntilIdle()
                assertTrue(appStateRepo.isFavoriteListInEditMode.first())

                vm.onSaveFavoriteListPendingChangesClick()
                advanceUntilIdle()

                assertFalse(appStateRepo.isFavoriteListInEditMode.first())
                assertTrue(vm.uiState.value.isDestinationSheetSwipeEnabled)
                // (We don't assert pending cleared here; Save use case doesn't clear it.)
            } finally {
                vm.viewModelScope.cancel()
            }
        }

    @Test
    fun `visibility HIDDEN with no destination emits SetPagerSelection(ORIGIN)`() =
        runTest {
            val locationRepo = FakeSuccessLocationRepository(Result.success(Coordinates(0.0, 0.0)))
            // Seed a real network so details flow is non-null immediately
            val net = MobilityNetworkDetails("net-hide-1", "Net1", Coordinates(0.0, 0.0), "City", "Country")
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                    networkList = listOf(net),
                    initialMobilityNetworkId = net.id,
                )
            val appStateRepo =
                FakeEmptyAppStateRepository(
                    initialTabSelection = DESTINATION,
                    initialDestinationSheetVisibility = EXPANDED,
                )
            val favoriteRepo = makeFavoriteRepo()

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, favoriteRepo, this)
            try {
                vm.stopPeriodicUpdates()
                advanceUntilIdle()

                // Sanity: no destination set yet
                assertNull(GetTripDestinationFlowUseCase(locationRepo)().first())

                vm.uiEventChannel.test {
                    // Trigger HIDDEN while no destination is selected
                    appStateRepo.setDestinationSheetVisibility(HIDDEN)
                    // ViewModel should emit SetPagerSelection(ORIGIN)
                    val ev = awaitItem()
                    assertIs<FindUiEvent.SetPagerSelection>(ev)
                    assertEquals(ORIGIN, ev.selection)
                    cancelAndIgnoreRemainingEvents()
                }
            } finally {
                vm.viewModelScope.cancel()
            }
        }

    @Test
    fun `visibility HIDDEN with an existing destination emits no SetPagerSelection`() =
        runTest {
            val locationRepo = FakeSuccessLocationRepository(Result.success(Coordinates(0.0, 0.0)))
            val net = MobilityNetworkDetails("net-hide-2", "Net2", Coordinates(0.0, 0.0), "City", "Country")
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                    networkList = listOf(net),
                    initialMobilityNetworkId = net.id,
                )
            val appStateRepo =
                FakeEmptyAppStateRepository(
                    initialTabSelection = DESTINATION,
                    initialDestinationSheetVisibility = EXPANDED,
                )
            val favoriteRepo = makeFavoriteRepo()

            // Seed a destination in the repo so the VM sees a non-null destination
            SetTripDestinationUseCase(locationRepo)(
                TripStep.Destination.DestinationPlace(
                    coordinates = Coordinates(1.0, 2.0),
                    name = "HasDest",
                    address = null,
                ),
            )

            val vm = makeViewModel(locationRepo, mobilityRepo, appStateRepo, favoriteRepo, this)
            try {
                vm.stopPeriodicUpdates()
                advanceUntilIdle()

                // Confirm destination is present
                assertNotNull(GetTripDestinationFlowUseCase(locationRepo)().first())

                vm.uiEventChannel.test {
                    appStateRepo.setDestinationSheetVisibility(HIDDEN)
                    // No SetPagerSelection should be emitted in this case
                    expectNoEvents()
                    cancelAndIgnoreRemainingEvents()
                }
            } finally {
                vm.viewModelScope.cancel()
            }
        }
}
