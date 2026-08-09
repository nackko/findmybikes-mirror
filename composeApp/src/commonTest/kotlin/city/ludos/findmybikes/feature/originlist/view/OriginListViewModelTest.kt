/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025
 *
 * Created on Aug 04, 2025 by nackko.
 * Updated on Sep 28, 2025 to match new OriginListViewModel constructor & favorite lookup.
 */

package city.ludos.findmybikes.feature.originlist.view

import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.snapshots.Snapshot
import androidx.lifecycle.viewModelScope
import city.ludos.findmybikes.core.appstate.domain.usecase.GetTabSelectionFlowUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.IsNetworkRequestInFlightUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.SetOriginStationFilterActiveUseCase
import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection
import city.ludos.findmybikes.core.domain.favorite.entity.Favorite
import city.ludos.findmybikes.core.domain.list.usecase.GetRowStylingUseCase
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.favorite.data.repository.generateFavoriteId
import city.ludos.findmybikes.core.favorite.domain.usecase.GetFavoriteByIdFlowUseCase
import city.ludos.findmybikes.core.list.view.ListUiEvent
import city.ludos.findmybikes.core.list.view.ListUiEvent.ScrollRoulette
import city.ludos.findmybikes.core.location.domain.entity.TripStep.Destination
import city.ludos.findmybikes.core.location.domain.entity.TripStep.Destination.DestinationAddress
import city.ludos.findmybikes.core.location.domain.entity.TripStep.Destination.DestinationStation
import city.ludos.findmybikes.core.location.domain.usecase.Get20BestTripListUseCaseFlow
import city.ludos.findmybikes.core.location.domain.usecase.GetTripDestinationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripDestinationStationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripOriginStationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripDestinationUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripOriginStationUseCase
import city.ludos.findmybikes.core.mobility.domain.entity.Station
import city.ludos.findmybikes.core.mobility.domain.entity.StationAvailability
import city.ludos.findmybikes.core.mobility.domain.repository.MobilityRepositoryInterface
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkIdUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkStationListFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetStationStatusByIdFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetUserOriginFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.RefreshMobilityNetworkStatusUseCase
import city.ludos.findmybikes.fake.core.appstate.data.repository.FakeEmptyAppStateRepository
import city.ludos.findmybikes.fake.core.favorite.data.repository.FakeFavoriteRepository
import city.ludos.findmybikes.fake.core.location.data.repository.FakeEmptyLocationRepository
import city.ludos.findmybikes.fake.core.location.data.repository.FakeSuccessLocationRepository
import city.ludos.findmybikes.fake.core.mobility.data.repository.FakeFailureMobilityRepository
import city.ludos.findmybikes.fake.core.mobility.data.repository.FakeSuccessMobilityRepository
import city.ludos.findmybikes.fake.core.mobility.domain.entity.dummyMobilityNetworkDetailsList
import city.ludos.findmybikes.fake.core.mobility.domain.entity.dummyMobilityNetworkMultipleStations
import city.ludos.findmybikes.fake.core.mobility.domain.entity.dummyMobilityNetworkSingleStation
import city.ludos.findmybikes.fake.feature.originlist.data.FakeRowStylingStrategy
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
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
import kotlin.time.Instant
import city.ludos.findmybikes.core.domain.location.entity.Address as CoreAddress

// Helper to build a Favorite that matches the VM's lookup logic
private fun favoriteFor(
    networkId: String,
    dest: Destination,
    displayName: String = dest.name,
    uiIndex: Int = 0,
) = Favorite(
    id = dest.generateFavoriteId(mobilityNetworkId = networkId),
    displayName = displayName,
    uiIndex = uiIndex,
    destination = dest,
)

@OptIn(ExperimentalCoroutinesApi::class, ExperimentalTime::class)
class OriginListViewModelTest {
    private fun buildViewModel(
        mobilityRepo: MobilityRepositoryInterface,
        userOriginSuccess: Boolean = true,
        destination: Destination? = null,
        // allow callers to customize/seed favorites
        favoriteRepo: FakeFavoriteRepository = FakeFavoriteRepository { dest -> favoriteFor("net-ignored", dest) },
        appStateRepository: FakeEmptyAppStateRepository = FakeEmptyAppStateRepository(),
        tripRepo: FakeEmptyLocationRepository? = null,
        scope: CoroutineScope,
    ): OriginListViewModel {
        val getCurrentMobilityNetworkIdUseCase = GetCurrentMobilityNetworkIdUseCase(mobilityRepo)
        val getCurrentMobilityNetworkStationListFlowUseCase = GetCurrentMobilityNetworkStationListFlowUseCase(mobilityRepo)
        val getStationStatusByIdFlowUseCase = GetStationStatusByIdFlowUseCase(mobilityRepo)

        val refreshMobilityNetworkStatusUseCase =
            RefreshMobilityNetworkStatusUseCase(
                mobilityRepository = mobilityRepo,
                appStateRepository = appStateRepository,
                scope = scope,
            )

        // Single repo backing all trip flows so the VM observes consistent state
        val resolvedTripRepo = tripRepo ?: FakeEmptyLocationRepository(initialDestination = destination)
        val getTripOriginStationFlowUseCase = GetTripOriginStationFlowUseCase(resolvedTripRepo)
        val setTripOriginStationUseCase = SetTripOriginStationUseCase(resolvedTripRepo)
        val getTripDestinationFlowUseCase = GetTripDestinationFlowUseCase(resolvedTripRepo)
        val getTripDestinationStationFlowUseCase = GetTripDestinationStationFlowUseCase(resolvedTripRepo)
        val getTabSelectionFlowUseCase = GetTabSelectionFlowUseCase(appStateRepository)
        val isNetworkRequestInFlightUseCase = IsNetworkRequestInFlightUseCase(appStateRepository)

        val userOriginRepo =
            if (userOriginSuccess) FakeSuccessLocationRepository() else FakeEmptyLocationRepository()
        val getUserOriginFlowUseCase = GetUserOriginFlowUseCase(userOriginRepo)

        val get20BestTripListUseCaseFlow =
            Get20BestTripListUseCaseFlow(
                getUserOriginFlowUseCase = getUserOriginFlowUseCase,
                getCurrentMobilityNetworkStationListFlowUseCase = getCurrentMobilityNetworkStationListFlowUseCase,
                getTripDestinationUseCase = getTripDestinationFlowUseCase,
                scope = TestScope(),
            )

        val getRowStylingUseCase = GetRowStylingUseCase(FakeRowStylingStrategy())
        val getFavoriteByIdFlowUseCase = GetFavoriteByIdFlowUseCase(favoriteRepo)

        return OriginListViewModel(
            getCurrentMobilityNetworkIdUseCase = getCurrentMobilityNetworkIdUseCase,
            getStationStatusByIdFlowUseCase = getStationStatusByIdFlowUseCase,
            getCurrentMobilityNetworkStationListFlowUseCase = getCurrentMobilityNetworkStationListFlowUseCase,
            refreshMobilityNetworkStatusUseCase = refreshMobilityNetworkStatusUseCase,
            getTripOriginStationFlowUseCase = getTripOriginStationFlowUseCase,
            get20BestTripListUseCaseFlow = get20BestTripListUseCaseFlow,
            setTripOriginStationUseCase = setTripOriginStationUseCase,
            getTripDestinationStationFlowUseCase = getTripDestinationStationFlowUseCase,
            getUserOriginFlowUseCase = getUserOriginFlowUseCase,
            getTripDestinationUseCase = getTripDestinationFlowUseCase,
            getRowStylingUseCase = getRowStylingUseCase,
            getFavoriteByIdFlowUseCase = getFavoriteByIdFlowUseCase,
            getTabSelectionFlowUseCase = getTabSelectionFlowUseCase,
            isNetworkRequestInFlightUseCase = isNetworkRequestInFlightUseCase,
            setOriginStationFilterActiveUseCase = SetOriginStationFilterActiveUseCase(appStateRepository),
        )
    }

    @Test
    fun `uiState updates on success with single station and no destination`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkSingleStation().stationList,
                    initialMobilityNetworkId = "net-1",
                )

            val vm =
                buildViewModel(mobilityRepo = mobilityRepo, userOriginSuccess = true, destination = null, scope = TestScope(dispatcher))

            try {
                advanceUntilIdle()

                val state = vm.uiState.value
                val list = state.mobilityNetworkStationList

                assertEquals(1, list.size, "Expected exactly one station in the UI model list")
                val item = list.first()
                assertEquals("st-1", item.id)
                assertEquals("Station One", item.name)
                assertTrue(item.availabilityCount >= 0)
                assertTrue(item.duration.isNotBlank(), "Expected duration to be non-empty")

                // default header icon (no destination → WALK)
                assertEquals(ListHeaderIcon.WALK, state.listHeaderIcon)
                // No destination → empty header text
                assertEquals("", state.nameHeaderText)

                assertNull(state.selectedTripOriginId)
            } finally {
                vm.viewModelScope.cancel()
                Dispatchers.resetMain()
            }
        }

    @Test
    fun `onPullToRefresh with failing mobility status ends with not refreshing`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            // Failing mobility repo
            val mobilityRepo = FakeFailureMobilityRepository(RuntimeException("fail"))
            // Seed a current network so downstream flows don't stall
            val currentNet = dummyMobilityNetworkDetailsList().first()
            mobilityRepo.setCurrentMobilityNetworkId(currentNet.id)

            val vm = buildViewModel(mobilityRepo = mobilityRepo, scope = TestScope(dispatcher))

            try {
                vm.onPullToRefresh()
                advanceUntilIdle() // let the launched refresh coroutine hit finally { isRefreshing = false }

                assertFalse(vm.uiState.value.isRefreshing, "Expected refreshing to be cleared even on failure")
            } finally {
                vm.viewModelScope.cancel()
                Dispatchers.resetMain()
            }
        }

    // ---------- New favorite & header behavior coverage ----------

    @Test
    fun `listHeaderIcon FAVORITE and nameHeaderText uses favorite displayName when favorite exists`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val networkId = "net-1"
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                    initialMobilityNetworkId = networkId,
                )

            // Destination (non-station) with a name
            val destination: Destination =
                DestinationAddress(
                    coordinates = Coordinates(10.0, 11.0),
                    address = CoreAddress(houseNumber = "1"),
                )

            // Seed destination before VM
            val tripRepo = FakeEmptyLocationRepository()
            SetTripDestinationUseCase(tripRepo)(destination)

            // Build a favorite with the correct id the VM will look up
            val favRepo = FakeFavoriteRepository { dest -> favoriteFor(networkId, dest) }
            val seeded = favoriteFor(networkId, destination, displayName = "Fav: Office")
            favRepo.upsertFavorite(networkId, seeded)

            val vm =
                buildViewModel(
                    mobilityRepo = mobilityRepo,
                    userOriginSuccess = true,
                    destination = destination, // ensure the VM sees the same destination
                    favoriteRepo = favRepo,
                    scope = TestScope(dispatcher),
                )

            try {
                advanceUntilIdle()

                assertEquals(ListHeaderIcon.FAVORITE, vm.uiState.value.listHeaderIcon)
                assertEquals("Fav: Office", vm.uiState.value.nameHeaderText)
            } finally {
                vm.viewModelScope.cancel()
                Dispatchers.resetMain()
            }
        }

    @Test
    fun `listHeaderIcon SEARCH and nameHeaderText falls back to destination name when non-station destination has no favorite`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                    initialMobilityNetworkId = "net-1",
                )

            val destination: Destination =
                Destination.DestinationPlace(
                    coordinates = Coordinates(10.0, 11.0),
                    address = CoreAddress(houseNumber = "1"),
                    name = "Gym",
                )

            val vm = buildViewModel(mobilityRepo = mobilityRepo, destination = destination, scope = TestScope(dispatcher))

            try {
                advanceUntilIdle()
                assertEquals(ListHeaderIcon.SEARCH, vm.uiState.value.listHeaderIcon)
                assertEquals("Gym", vm.uiState.value.nameHeaderText)
            } finally {
                vm.viewModelScope.cancel()
                Dispatchers.resetMain()
            }
        }

    @Test
    fun `nameHeaderText empty for station destination with no favorite and icon is SEARCH`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                    initialMobilityNetworkId = "net-1",
                )

            val destination: Destination =
                DestinationStation(
                    coordinates = Coordinates(0.0, 0.0),
                    name = "Some Station",
                    stationId = "st-2",
                )

            val vm = buildViewModel(mobilityRepo = mobilityRepo, destination = destination, scope = TestScope(dispatcher))

            try {
                advanceUntilIdle()
                assertEquals(ListHeaderIcon.SEARCH, vm.uiState.value.listHeaderIcon)
                assertEquals("", vm.uiState.value.nameHeaderText)
            } finally {
                vm.viewModelScope.cancel()
                Dispatchers.resetMain()
            }
        }

    // ---------- FMB-270 origin station filter ----------

    // TextFieldState edits happen outside composition in VM tests; snapshotFlow only
    // emits once a snapshot is applied (R4). An explicit mutable snapshot notifies
    // apply observers synchronously, unlike sendApplyNotifications which races with
    // concurrent global-snapshot advances from previously-run UI tests.
    private fun OriginListViewModel.setFilterText(text: String) {
        Snapshot.withMutableSnapshot {
            filterFieldState.setTextAndPlaceCursorAtEnd(text)
        }
    }

    private fun filterableStation(
        id: String,
        name: String,
        latitude: Double,
    ) = Station(
        id = id,
        name = name,
        coordinates = Coordinates(latitude, -73.5822),
        availability =
            StationAvailability(
                freeBikeCount = 1,
                emptySlotCount = 1,
                totalSlotCount = 2,
                availableEbikeCount = 0,
            ),
        lastUpdatedRemote = Instant.fromEpochMilliseconds(0),
    )

    // Sorted by distance to the fake user origin (45.53543): berri, metro, pap.
    private fun filterableStationList() =
        listOf(
            filterableStation(id = "st-berri", name = "Berri-UQAM", latitude = 45.5355),
            filterableStation(id = "st-metro", name = "Métro Côte-des-Neiges", latitude = 45.54),
            filterableStation(id = "st-pap", name = "Papineau", latitude = 45.55),
        )

    @Test
    fun `typing a filter narrows the station list case and accent insensitively`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = filterableStationList(),
                    initialMobilityNetworkId = "net-1",
                )
            val vm = buildViewModel(mobilityRepo = mobilityRepo, scope = TestScope(dispatcher))

            try {
                advanceUntilIdle()
                assertEquals(3, vm.uiState.value.mobilityNetworkStationList.size)
                assertTrue(vm.uiState.value.isFilterFieldVisible)

                vm.setFilterText("metro")
                advanceUntilIdle()

                assertEquals(
                    listOf("st-metro"),
                    vm.uiState.value.mobilityNetworkStationList
                        .map { station -> station.id },
                )
                assertFalse(vm.uiState.value.isNoResultVisible)
            } finally {
                vm.viewModelScope.cancel()
                Dispatchers.resetMain()
            }
        }

    @Test
    fun `surviving selection emits a direct scroll event to its filtered index`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = filterableStationList(),
                    initialMobilityNetworkId = "net-1",
                )
            val vm =
                buildViewModel(
                    mobilityRepo = mobilityRepo,
                    appStateRepository = FakeEmptyAppStateRepository(initialTabSelection = TabSelection.ORIGIN),
                    scope = TestScope(dispatcher),
                )
            val events = mutableListOf<ListUiEvent>()
            val collectJob = launch { vm.uiEventChannel.collect { event -> events += event } }

            try {
                vm.onRouletteScrollReady()
                advanceUntilIdle()
                vm.onRowHighlight("st-pap")
                advanceUntilIdle()

                // "a" matches Berri-UQAM and Papineau but not Métro Côte-des-Neiges.
                vm.setFilterText("a")
                advanceUntilIdle()

                assertEquals(
                    listOf("st-berri", "st-pap"),
                    vm.uiState.value.mobilityNetworkStationList
                        .map { station -> station.id },
                )
                assertEquals(
                    listOf(ScrollRoulette(targetIndex = 1, isAnimated = false)),
                    events.filterIsInstance<ScrollRoulette>().filter { event -> !event.isAnimated },
                )
                assertEquals("st-pap", vm.uiState.value.selectedTripOriginId)
            } finally {
                collectJob.cancel()
                vm.viewModelScope.cancel()
                Dispatchers.resetMain()
            }
        }

    @Test
    fun `lost selection with remaining results selects the first filtered station`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = filterableStationList(),
                    initialMobilityNetworkId = "net-1",
                )
            val vm =
                buildViewModel(
                    mobilityRepo = mobilityRepo,
                    appStateRepository = FakeEmptyAppStateRepository(initialTabSelection = TabSelection.ORIGIN),
                    scope = TestScope(dispatcher),
                )
            val events = mutableListOf<ListUiEvent>()
            val collectJob = launch { vm.uiEventChannel.collect { event -> events += event } }

            try {
                vm.onRouletteScrollReady()
                advanceUntilIdle()
                vm.onRowHighlight("st-berri")
                advanceUntilIdle()

                vm.setFilterText("papineau")
                advanceUntilIdle()

                assertEquals(
                    listOf("st-pap"),
                    vm.uiState.value.mobilityNetworkStationList
                        .map { station -> station.id },
                )
                assertEquals("st-pap", vm.uiState.value.selectedTripOriginId)
                assertEquals(
                    listOf(ScrollRoulette(targetIndex = 0, isAnimated = false)),
                    events.filterIsInstance<ScrollRoulette>().filter { event -> !event.isAnimated },
                )
            } finally {
                collectJob.cancel()
                vm.viewModelScope.cancel()
                Dispatchers.resetMain()
            }
        }

    @Test
    fun `filter without match clears the selection and shows the no-result state`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = filterableStationList(),
                    initialMobilityNetworkId = "net-1",
                )
            val vm =
                buildViewModel(
                    mobilityRepo = mobilityRepo,
                    appStateRepository = FakeEmptyAppStateRepository(initialTabSelection = TabSelection.ORIGIN),
                    scope = TestScope(dispatcher),
                )
            val events = mutableListOf<ListUiEvent>()
            val collectJob = launch { vm.uiEventChannel.collect { event -> events += event } }

            try {
                vm.onRouletteScrollReady()
                advanceUntilIdle()
                vm.onRowHighlight("st-berri")
                advanceUntilIdle()

                vm.setFilterText("zzz")
                advanceUntilIdle()

                assertTrue(
                    vm.uiState.value.mobilityNetworkStationList
                        .isEmpty(),
                )
                assertTrue(vm.uiState.value.isNoResultVisible)
                assertNull(vm.uiState.value.selectedTripOriginId)
                assertTrue(events.filterIsInstance<ScrollRoulette>().none { event -> !event.isAnimated })
            } finally {
                collectJob.cancel()
                vm.viewModelScope.cancel()
                Dispatchers.resetMain()
            }
        }

    @Test
    fun `station list re-emission without filter change emits no selection event`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = filterableStationList(),
                    initialMobilityNetworkId = "net-1",
                )
            val vm =
                buildViewModel(
                    mobilityRepo = mobilityRepo,
                    appStateRepository = FakeEmptyAppStateRepository(initialTabSelection = TabSelection.ORIGIN),
                    scope = TestScope(dispatcher),
                )
            val events = mutableListOf<ListUiEvent>()
            val collectJob = launch { vm.uiEventChannel.collect { event -> events += event } }

            try {
                vm.onRouletteScrollReady()
                advanceUntilIdle()
                vm.onRowHighlight("st-berri")
                advanceUntilIdle()

                vm.setFilterText("berri")
                advanceUntilIdle()
                val directEventCount = events.filterIsInstance<ScrollRoulette>().count { event -> !event.isAnimated }
                assertEquals(1, directEventCount)

                // Prove the upstream source really re-emits on a network id switch —
                // uiState instance identity cannot serve as the witness because
                // MutableStateFlow deduplicates content-equal states (R5).
                val stationListEmissions = mutableListOf<List<Station>>()
                val emissionJob =
                    launch {
                        GetCurrentMobilityNetworkStationListFlowUseCase(mobilityRepo)().collect { stationList ->
                            stationListEmissions += stationList
                        }
                    }
                advanceUntilIdle()
                val emissionCountBeforeSwitch = stationListEmissions.size

                mobilityRepo.setCurrentMobilityNetworkId("net-2")
                advanceUntilIdle()
                assertTrue(stationListEmissions.size > emissionCountBeforeSwitch)
                emissionJob.cancel()

                assertEquals(
                    directEventCount,
                    events.filterIsInstance<ScrollRoulette>().count { event -> !event.isAnimated },
                )
            } finally {
                collectJob.cancel()
                vm.viewModelScope.cancel()
                Dispatchers.resetMain()
            }
        }

    @Test
    fun `selecting a destination hides and resets the filter`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = filterableStationList(),
                    initialMobilityNetworkId = "net-1",
                )
            val appStateRepository = FakeEmptyAppStateRepository()
            val tripRepo = FakeEmptyLocationRepository()
            val vm =
                buildViewModel(
                    mobilityRepo = mobilityRepo,
                    appStateRepository = appStateRepository,
                    tripRepo = tripRepo,
                    scope = TestScope(dispatcher),
                )

            try {
                advanceUntilIdle()
                vm.setFilterText("berri")
                advanceUntilIdle()
                assertEquals(1, vm.uiState.value.mobilityNetworkStationList.size)

                SetTripDestinationUseCase(tripRepo)(
                    Destination.DestinationPlace(
                        coordinates = Coordinates(10.0, 11.0),
                        address = CoreAddress(houseNumber = "1"),
                        name = "Gym",
                    ),
                )
                advanceUntilIdle()

                assertFalse(vm.uiState.value.isFilterFieldVisible)
                assertFalse(vm.uiState.value.isNoResultVisible)
                assertEquals("", vm.filterFieldState.text.toString())
                assertFalse(appStateRepository.isOriginStationFilterActive.first())

                // Clearing the destination brings the full unfiltered list back.
                SetTripDestinationUseCase(tripRepo)(null)
                advanceUntilIdle()

                assertTrue(vm.uiState.value.isFilterFieldVisible)
                assertEquals(3, vm.uiState.value.mobilityNetworkStationList.size)
            } finally {
                vm.viewModelScope.cancel()
                Dispatchers.resetMain()
            }
        }

    @Test
    fun `focus and text drive the shared filter activity flag`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = filterableStationList(),
                    initialMobilityNetworkId = "net-1",
                )
            val appStateRepository = FakeEmptyAppStateRepository()
            val vm =
                buildViewModel(
                    mobilityRepo = mobilityRepo,
                    appStateRepository = appStateRepository,
                    scope = TestScope(dispatcher),
                )

            try {
                advanceUntilIdle()
                assertFalse(appStateRepository.isOriginStationFilterActive.first())

                // Focus alone activates (map collapses on focus).
                vm.onFilterFieldFocusChange(true)
                advanceUntilIdle()
                assertTrue(appStateRepository.isOriginStationFilterActive.first())

                // Blur with an empty field deactivates.
                vm.onFilterFieldFocusChange(false)
                advanceUntilIdle()
                assertFalse(appStateRepository.isOriginStationFilterActive.first())

                // Non-empty text keeps the flag active even without focus
                // (keyboard closed, filter still applied).
                vm.setFilterText("berri")
                advanceUntilIdle()
                assertTrue(appStateRepository.isOriginStationFilterActive.first())

                vm.onFilterFieldFocusChange(true)
                vm.onFilterFieldFocusChange(false)
                advanceUntilIdle()
                assertTrue(appStateRepository.isOriginStationFilterActive.first())

                // Clearing the text with no focus deactivates.
                vm.onFilterClearClick()
                advanceUntilIdle()
                assertFalse(appStateRepository.isOriginStationFilterActive.first())
            } finally {
                vm.viewModelScope.cancel()
                Dispatchers.resetMain()
            }
        }

    @Test
    fun `tab roundtrip re-aligns the roulette to the selection without a stale direct snap`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = filterableStationList(),
                    initialMobilityNetworkId = "net-1",
                )
            val appStateRepository = FakeEmptyAppStateRepository(initialTabSelection = TabSelection.ORIGIN)
            val vm =
                buildViewModel(
                    mobilityRepo = mobilityRepo,
                    appStateRepository = appStateRepository,
                    scope = TestScope(dispatcher),
                )
            val events = mutableListOf<ListUiEvent>()
            val collectJob = launch { vm.uiEventChannel.collect { event -> events += event } }

            try {
                vm.onRouletteScrollReady()
                advanceUntilIdle()
                vm.onRowHighlight("st-pap")
                advanceUntilIdle()

                vm.setFilterText("papineau")
                advanceUntilIdle()
                val directEventCount = events.filterIsInstance<ScrollRoulette>().count { event -> !event.isAnimated }

                // Leaving the origin tab clears the filter; the re-emission must NOT
                // produce a direct snap — the roulette may still display the stale
                // filtered list, and the hit-test would commit the wrong station.
                appStateRepository.setTabSelection(TabSelection.DESTINATION)
                advanceUntilIdle()
                assertEquals(
                    directEventCount,
                    events.filterIsInstance<ScrollRoulette>().count { event -> !event.isAnimated },
                )

                // Returning to the origin tab replays an ANIMATED re-align against the
                // fresh full list (st-pap is its third station).
                appStateRepository.setTabSelection(TabSelection.ORIGIN)
                advanceUntilIdle()
                assertEquals(
                    ScrollRoulette(targetIndex = 2, isAnimated = true),
                    events.filterIsInstance<ScrollRoulette>().last { event -> event.isAnimated },
                )
                assertEquals("st-pap", vm.uiState.value.selectedTripOriginId)
            } finally {
                collectJob.cancel()
                vm.viewModelScope.cancel()
                Dispatchers.resetMain()
            }
        }

    @Test
    fun `switching away from the origin tab clears the filter and deactivates the flag`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = filterableStationList(),
                    initialMobilityNetworkId = "net-1",
                )
            val appStateRepository = FakeEmptyAppStateRepository(initialTabSelection = TabSelection.ORIGIN)
            val vm =
                buildViewModel(
                    mobilityRepo = mobilityRepo,
                    appStateRepository = appStateRepository,
                    scope = TestScope(dispatcher),
                )

            try {
                advanceUntilIdle()
                vm.onFilterFieldFocusChange(true)
                vm.setFilterText("berri")
                advanceUntilIdle()
                assertTrue(appStateRepository.isOriginStationFilterActive.first())
                assertEquals(1, vm.uiState.value.mobilityNetworkStationList.size)

                appStateRepository.setTabSelection(TabSelection.DESTINATION)
                advanceUntilIdle()

                assertEquals("", vm.filterFieldState.text.toString())
                assertFalse(appStateRepository.isOriginStationFilterActive.first())
                assertEquals(3, vm.uiState.value.mobilityNetworkStationList.size)
            } finally {
                vm.viewModelScope.cancel()
                Dispatchers.resetMain()
            }
        }
}
