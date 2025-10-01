/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025
 *
 * Created on Aug 04, 2025 by nackko.
 * Updated on Sep 28, 2025 to match new OriginListViewModel constructor & favorite lookup.
 */

package city.ludos.findmybikes.feature.originlist.view

import androidx.lifecycle.viewModelScope
import city.ludos.findmybikes.core.domain.favorite.entity.Favorite
import city.ludos.findmybikes.core.domain.list.usecase.GetRowStylingUseCase
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.favorite.data.repository.generateFavoriteId
import city.ludos.findmybikes.core.favorite.domain.usecase.GetFavoriteByIdFlowUseCase
import city.ludos.findmybikes.core.location.domain.entity.TripStep.Destination
import city.ludos.findmybikes.core.location.domain.entity.TripStep.Destination.DestinationAddress
import city.ludos.findmybikes.core.location.domain.entity.TripStep.Destination.DestinationStation
import city.ludos.findmybikes.core.location.domain.usecase.Get20BestTripListUseCaseFlow
import city.ludos.findmybikes.core.location.domain.usecase.GetTripDestinationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripDestinationStationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripOriginStationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripDestinationUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripOriginStationUseCase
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.StandardTestDispatcher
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
        mobilityRepo: city.ludos.findmybikes.core.mobility.domain.repository.MobilityRepositoryInterface,
        userOriginSuccess: Boolean = true,
        destination: Destination? = null,
        // allow callers to customize/seed favorites
        favoriteRepo: FakeFavoriteRepository = FakeFavoriteRepository { dest -> favoriteFor("net-ignored", dest) },
    ): OriginListViewModel {
        val appStateRepository = FakeEmptyAppStateRepository()

        val getCurrentMobilityNetworkIdUseCase = GetCurrentMobilityNetworkIdUseCase(mobilityRepo)
        val getCurrentMobilityNetworkStationListFlowUseCase = GetCurrentMobilityNetworkStationListFlowUseCase(mobilityRepo)
        val getStationStatusByIdFlowUseCase = GetStationStatusByIdFlowUseCase(mobilityRepo)

        val refreshMobilityNetworkStatusUseCase =
            RefreshMobilityNetworkStatusUseCase(
                mobilityRepository = mobilityRepo,
                appStateRepository = appStateRepository,
            )

        // Single repo backing all trip flows so the VM observes consistent state
        val tripRepo = FakeEmptyLocationRepository(initialDestination = destination)
        val getTripOriginStationFlowUseCase = GetTripOriginStationFlowUseCase(tripRepo)
        val setTripOriginStationUseCase = SetTripOriginStationUseCase(tripRepo)
        val getTripDestinationFlowUseCase = GetTripDestinationFlowUseCase(tripRepo)
        val getTripDestinationStationFlowUseCase = GetTripDestinationStationFlowUseCase(tripRepo)

        val userOriginRepo =
            if (userOriginSuccess) FakeSuccessLocationRepository() else FakeEmptyLocationRepository()
        val getUserOriginFlowUseCase = GetUserOriginFlowUseCase(userOriginRepo)

        val get20BestTripListUseCaseFlow =
            Get20BestTripListUseCaseFlow(
                getUserOriginFlowUseCase = getUserOriginFlowUseCase,
                getCurrentMobilityNetworkStationListFlowUseCase = getCurrentMobilityNetworkStationListFlowUseCase,
                getTripDestinationUseCase = getTripDestinationFlowUseCase,
                scope = kotlinx.coroutines.test.TestScope(),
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

            val vm = buildViewModel(mobilityRepo = mobilityRepo, userOriginSuccess = true, destination = null)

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
    fun `onRowClick updates selectedTripOriginId`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                    initialMobilityNetworkId = "net-1",
                )

            val vm = buildViewModel(mobilityRepo = mobilityRepo)

            try {
                advanceUntilIdle()

                // initially none selected
                assertNull(vm.uiState.value.selectedTripOriginId)

                // click station "st-2"
                vm.onRowHighlight("st-2")
                advanceUntilIdle()
                assertEquals("st-2", vm.uiState.value.selectedTripOriginId)

                // click station "st-1"
                vm.onRowHighlight("st-1")
                advanceUntilIdle()
                assertEquals("st-1", vm.uiState.value.selectedTripOriginId)
            } finally {
                vm.viewModelScope.cancel()
                Dispatchers.resetMain()
            }
        }

    @Test
    fun `onPullToRefresh sets refreshing and then clears it on success`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                    initialMobilityNetworkId = dummyMobilityNetworkDetailsList().first().id,
                )

            val vm = buildViewModel(mobilityRepo = mobilityRepo)

            try {
                advanceUntilIdle()
                assertFalse(vm.uiState.value.isRefreshing)

                vm.onPullToRefresh()
                assertTrue(vm.uiState.value.isRefreshing, "Should flip to true immediately after pull-to-refresh")

                // Let the launched refresh coroutine run to its finally { isRefreshing = false }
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
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            // Failing mobility repo
            val mobilityRepo = FakeFailureMobilityRepository(RuntimeException("fail"))
            // Seed a current network so downstream flows don't stall
            val currentNet = dummyMobilityNetworkDetailsList().first()
            mobilityRepo.setCurrentMobilityNetworkId(currentNet.id)

            val vm = buildViewModel(mobilityRepo = mobilityRepo)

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

            val vm = buildViewModel(mobilityRepo = mobilityRepo, destination = destination)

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

            val vm = buildViewModel(mobilityRepo = mobilityRepo, destination = destination)

            try {
                advanceUntilIdle()
                assertEquals(ListHeaderIcon.SEARCH, vm.uiState.value.listHeaderIcon)
                assertEquals("", vm.uiState.value.nameHeaderText)
            } finally {
                vm.viewModelScope.cancel()
                Dispatchers.resetMain()
            }
        }
}
