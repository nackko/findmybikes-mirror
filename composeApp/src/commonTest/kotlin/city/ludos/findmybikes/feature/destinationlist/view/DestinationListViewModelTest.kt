/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025
 *
 * Created on August 4, 2025 by nackko. Updated Sep 28, 2025 for new VM APIs.
 */

package city.ludos.findmybikes.feature.destinationlist.view

import androidx.lifecycle.viewModelScope
import city.ludos.findmybikes.core.domain.favorite.entity.Favorite
import city.ludos.findmybikes.core.domain.list.usecase.GetRowStylingUseCase
import city.ludos.findmybikes.core.domain.location.entity.Address
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.favorite.data.repository.generateFavoriteId
import city.ludos.findmybikes.core.favorite.domain.usecase.GetFavoriteByIdFlowUseCase
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.core.location.domain.usecase.Get20BestTripListUseCaseFlow
import city.ludos.findmybikes.core.location.domain.usecase.GetTripDestinationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripDestinationStationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripOriginStationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripDestinationStationUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripDestinationUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripOriginStationUseCase
import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkDetails
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkIdUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkStationListFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetStationStatusByIdFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetUserOriginFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.RefreshMobilityNetworkStatusUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.SetCurrentMobilityNetworkUseCase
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

// Helper to construct a Favorite that matches VM lookup:
// favorite.id MUST equal destination.generateFavoriteId(networkId)
private fun favoriteFor(
    networkId: String,
    dest: TripStep.Destination,
    displayName: String = dest.name,
    uiIndex: Int = 0,
): Favorite =
    Favorite(
        id = dest.generateFavoriteId(mobilityNetworkId = networkId),
        displayName = displayName,
        uiIndex = uiIndex,
        destination = dest,
    )

@OptIn(ExperimentalCoroutinesApi::class, ExperimentalTime::class)
class DestinationListViewModelTest {
    @Test
    fun `uiState initial value matches default UiState when no destination and no destinationStation`() =
        runTest {
            val testDispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(testDispatcher)
            try {
                val mobilityRepo =
                    FakeSuccessMobilityRepository(
                        stationList = dummyMobilityNetworkSingleStation().stationList,
                    )
                // Set a current network id (VM depends on it via GetCurrentMobilityNetworkIdUseCase)
                SetCurrentMobilityNetworkUseCase(mobilityRepo)(dummyMobilityNetworkDetailsList().first())

                val getCurrentMobilityNetworkId = GetCurrentMobilityNetworkIdUseCase(mobilityRepo)
                val getStations = GetCurrentMobilityNetworkStationListFlowUseCase(mobilityRepo)
                val getStationStatus = GetStationStatusByIdFlowUseCase(mobilityRepo)
                val appStateRepo = FakeEmptyAppStateRepository()

                val refresh =
                    RefreshMobilityNetworkStatusUseCase(
                        mobilityRepository = mobilityRepo,
                        appStateRepository = appStateRepo,
                    )

                val dstRepo = FakeEmptyLocationRepository()
                val setTripDestinationStation = SetTripDestinationStationUseCase(dstRepo)

                val destinationFlowRepo = FakeEmptyLocationRepository()
                val getTripDestinationFlow = GetTripDestinationFlowUseCase(destinationFlowRepo)
                val getTripDestinationStationFlow = GetTripDestinationStationFlowUseCase(dstRepo)

                val userOriginRepo = FakeSuccessLocationRepository() // provides user origin
                val getUserOrigin = GetUserOriginFlowUseCase(userOriginRepo)
                val getTripOriginStationFlow = GetTripOriginStationFlowUseCase(FakeEmptyLocationRepository())

                // Not directly used by this test’s assertions, but required to build best 20 trips
                GetTripFlowUseCase(
                    getUserOriginFlowUseCase = getUserOrigin,
                    getTripOriginStationFlowUseCase = getTripOriginStationFlow,
                    getTripDestinationStationFlowUseCase = getTripDestinationStationFlow,
                    getTripDestinationFlowUseCase = getTripDestinationFlow,
                )

                val bestTripFlowUseCase =
                    Get20BestTripListUseCaseFlow(
                        getUserOriginFlowUseCase = getUserOrigin,
                        getCurrentMobilityNetworkStationListFlowUseCase = getStations,
                        getTripDestinationUseCase = getTripDestinationFlow,
                        scope = backgroundScope,
                    )

                val getRowStyling = GetRowStylingUseCase(FakeRowStylingStrategy())
                val favRepo =
                    FakeFavoriteRepository { dest ->
                        // default builder if tests ever call addFavorite; unused in this test
                        favoriteFor("net-ignored", dest)
                    }
                val getFavoriteById = GetFavoriteByIdFlowUseCase(favRepo)

                val vm =
                    DestinationListViewModel(
                        getCurrentMobilityNetworkIdUseCase = getCurrentMobilityNetworkId,
                        getStationStatusByIdFlowUseCase = getStationStatus,
                        refreshMobilityNetworkStatusUseCase = refresh,
                        setTripDestinationStationUseCase = setTripDestinationStation,
                        get20BestTripListUseCaseFlow = bestTripFlowUseCase,
                        getTripDestinationUseCase = getTripDestinationFlow,
                        getTripOriginStationFlowUseCase = getTripOriginStationFlow,
                        getTripDestinationStationUseCase = getTripDestinationStationFlow,
                        getRowStylingUseCase = getRowStyling,
                        getFavoriteByIdFlowUseCase = getFavoriteById,
                    )

                try {
                    assertEquals(expected = OriginListUiState(), actual = vm.uiState.value)
                } finally {
                    vm.viewModelScope.cancel()
                }
            } finally {
                Dispatchers.resetMain()
            }
        }

    @Test
    fun `onRowClick updates selectedTripDestinationStationId`() =
        runTest {
            val testDispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(testDispatcher)
            try {
                val mobilityRepo =
                    FakeSuccessMobilityRepository(
                        stationList = dummyMobilityNetworkMultipleStations().stationList,
                    )
                // Seed a current network so flows complete
                SetCurrentMobilityNetworkUseCase(mobilityRepo)(dummyMobilityNetworkDetailsList().first())

                val getCurrentMobilityNetworkId = GetCurrentMobilityNetworkIdUseCase(mobilityRepo)
                val getStations = GetCurrentMobilityNetworkStationListFlowUseCase(mobilityRepo)
                val getStationStatus = GetStationStatusByIdFlowUseCase(mobilityRepo)
                val appStateRepo = FakeEmptyAppStateRepository()

                val refresh =
                    RefreshMobilityNetworkStatusUseCase(
                        mobilityRepository = mobilityRepo,
                        appStateRepository = appStateRepo,
                    )

                val dstRepo = FakeEmptyLocationRepository()
                val setTripDestinationStation = SetTripDestinationStationUseCase(dstRepo)
                val getTripDestinationStationFlow = GetTripDestinationStationFlowUseCase(dstRepo)

                val destinationRepo = FakeEmptyLocationRepository()
                val getTripDestinationFlow = GetTripDestinationFlowUseCase(destinationRepo)

                val userOriginRepo = FakeSuccessLocationRepository()
                val getUserOrigin = GetUserOriginFlowUseCase(userOriginRepo)
                val getTripOriginStationFlow = GetTripOriginStationFlowUseCase(FakeEmptyLocationRepository())

                GetTripFlowUseCase(
                    getUserOriginFlowUseCase = getUserOrigin,
                    getTripOriginStationFlowUseCase = getTripOriginStationFlow,
                    getTripDestinationStationFlowUseCase = getTripDestinationStationFlow,
                    getTripDestinationFlowUseCase = getTripDestinationFlow,
                )

                val bestTripFlowUseCase =
                    Get20BestTripListUseCaseFlow(
                        getUserOriginFlowUseCase = getUserOrigin,
                        getCurrentMobilityNetworkStationListFlowUseCase = getStations,
                        getTripDestinationUseCase = getTripDestinationFlow,
                        scope = backgroundScope,
                    )

                val getRowStyling = GetRowStylingUseCase(FakeRowStylingStrategy())
                val favRepo = FakeFavoriteRepository { dest -> favoriteFor("net-ignored", dest) }
                val getFavoriteById = GetFavoriteByIdFlowUseCase(favRepo)

                val vm =
                    DestinationListViewModel(
                        getCurrentMobilityNetworkIdUseCase = getCurrentMobilityNetworkId,
                        getStationStatusByIdFlowUseCase = getStationStatus,
                        refreshMobilityNetworkStatusUseCase = refresh,
                        setTripDestinationStationUseCase = setTripDestinationStation,
                        get20BestTripListUseCaseFlow = bestTripFlowUseCase,
                        getTripDestinationUseCase = getTripDestinationFlow,
                        getTripOriginStationFlowUseCase = getTripOriginStationFlow,
                        getTripDestinationStationUseCase = getTripDestinationStationFlow,
                        getRowStylingUseCase = getRowStyling,
                        getFavoriteByIdFlowUseCase = getFavoriteById,
                    )

                try {
                    advanceUntilIdle()
                    assertNull(vm.uiState.value.selectedTripDestinationStationId)

                    vm.onRowHighlight("st-2")
                    advanceUntilIdle()
                    assertEquals("st-2", vm.uiState.value.selectedTripDestinationStationId)

                    vm.onRowHighlight("st-1")
                    advanceUntilIdle()
                    assertEquals("st-1", vm.uiState.value.selectedTripDestinationStationId)
                } finally {
                    vm.viewModelScope.cancel()
                }
            } finally {
                Dispatchers.resetMain()
            }
        }

    @Test
    fun `onPullToRefresh sets refreshing and then clears it on success`() =
        runTest {
            val testDispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(testDispatcher)
            try {
                val mobilityRepo =
                    FakeSuccessMobilityRepository(
                        stationList = dummyMobilityNetworkMultipleStations().stationList,
                    )

                SetCurrentMobilityNetworkUseCase(mobilityRepo)(dummyMobilityNetworkDetailsList().first())

                val getCurrentMobilityNetworkId = GetCurrentMobilityNetworkIdUseCase(mobilityRepo)
                val getStations = GetCurrentMobilityNetworkStationListFlowUseCase(mobilityRepo)
                val getStationStatus = GetStationStatusByIdFlowUseCase(mobilityRepo)
                val appStateRepo = FakeEmptyAppStateRepository()

                val refresh =
                    RefreshMobilityNetworkStatusUseCase(
                        mobilityRepository = mobilityRepo,
                        appStateRepository = appStateRepo,
                    )

                val dstRepo = FakeEmptyLocationRepository()
                val setTripDestinationStation = SetTripDestinationStationUseCase(dstRepo)
                val getTripDestinationStationFlow = GetTripDestinationStationFlowUseCase(dstRepo)

                val destinationRepo = FakeEmptyLocationRepository()
                val getTripDestinationFlow = GetTripDestinationFlowUseCase(destinationRepo)

                val userOriginRepo = FakeSuccessLocationRepository()
                val getUserOrigin = GetUserOriginFlowUseCase(userOriginRepo)
                val getTripOriginStationFlow = GetTripOriginStationFlowUseCase(FakeEmptyLocationRepository())

                val bestTripFlowUseCase =
                    Get20BestTripListUseCaseFlow(
                        getUserOriginFlowUseCase = getUserOrigin,
                        getCurrentMobilityNetworkStationListFlowUseCase = getStations,
                        getTripDestinationUseCase = getTripDestinationFlow,
                        scope = backgroundScope,
                    )

                val getRowStyling = GetRowStylingUseCase(FakeRowStylingStrategy())
                val favRepo = FakeFavoriteRepository { dest -> favoriteFor("net-ignored", dest) }
                val getFavoriteById = GetFavoriteByIdFlowUseCase(favRepo)

                val vm =
                    DestinationListViewModel(
                        getCurrentMobilityNetworkIdUseCase = getCurrentMobilityNetworkId,
                        getStationStatusByIdFlowUseCase = getStationStatus,
                        refreshMobilityNetworkStatusUseCase = refresh,
                        setTripDestinationStationUseCase = setTripDestinationStation,
                        get20BestTripListUseCaseFlow = bestTripFlowUseCase,
                        getTripDestinationUseCase = getTripDestinationFlow,
                        getTripOriginStationFlowUseCase = getTripOriginStationFlow,
                        getTripDestinationStationUseCase = getTripDestinationStationFlow,
                        getRowStylingUseCase = getRowStyling,
                        getFavoriteByIdFlowUseCase = getFavoriteById,
                    )

                try {
                    advanceUntilIdle()
                    assertFalse(vm.uiState.value.isRefreshing)

                    vm.onPullToRefresh()
                    assertTrue(vm.uiState.value.isRefreshing)

                    advanceUntilIdle()
                    assertFalse(vm.uiState.value.isRefreshing)
                } finally {
                    vm.viewModelScope.cancel()
                }
            } finally {
                Dispatchers.resetMain()
            }
        }

    @Test
    fun `onPullToRefresh with failing mobility status ends with not refreshing`() =
        runTest {
            val testDispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(testDispatcher)
            try {
                val mobilityRepo = FakeFailureMobilityRepository(RuntimeException("fail"))
                SetCurrentMobilityNetworkUseCase(mobilityRepo)(dummyMobilityNetworkDetailsList().first())

                val getCurrentMobilityNetworkId = GetCurrentMobilityNetworkIdUseCase(mobilityRepo)
                val getStations = GetCurrentMobilityNetworkStationListFlowUseCase(mobilityRepo)
                val getStationStatus = GetStationStatusByIdFlowUseCase(mobilityRepo)
                val appStateRepo = FakeEmptyAppStateRepository()

                val refresh =
                    RefreshMobilityNetworkStatusUseCase(
                        mobilityRepository = mobilityRepo,
                        appStateRepository = appStateRepo,
                    )

                val dstRepo = FakeEmptyLocationRepository()
                val setTripDestinationStation = SetTripDestinationStationUseCase(dstRepo)
                val getTripDestinationStationFlow = GetTripDestinationStationFlowUseCase(dstRepo)

                val destinationRepo = FakeEmptyLocationRepository()
                val getTripDestinationFlow = GetTripDestinationFlowUseCase(destinationRepo)

                val userOriginRepo = FakeSuccessLocationRepository()
                val getUserOrigin = GetUserOriginFlowUseCase(userOriginRepo)
                val getTripOriginStationFlow = GetTripOriginStationFlowUseCase(FakeEmptyLocationRepository())

                GetTripFlowUseCase(
                    getUserOriginFlowUseCase = getUserOrigin,
                    getTripOriginStationFlowUseCase = getTripOriginStationFlow,
                    getTripDestinationStationFlowUseCase = getTripDestinationStationFlow,
                    getTripDestinationFlowUseCase = getTripDestinationFlow,
                )

                val bestTripFlowUseCase =
                    Get20BestTripListUseCaseFlow(
                        getUserOriginFlowUseCase = getUserOrigin,
                        getCurrentMobilityNetworkStationListFlowUseCase = getStations,
                        getTripDestinationUseCase = getTripDestinationFlow,
                        scope = backgroundScope,
                    )

                val getRowStyling = GetRowStylingUseCase(FakeRowStylingStrategy())
                val favRepo = FakeFavoriteRepository { dest -> favoriteFor("net-ignored", dest) }
                val getFavoriteById = GetFavoriteByIdFlowUseCase(favRepo)

                val vm =
                    DestinationListViewModel(
                        getCurrentMobilityNetworkIdUseCase = getCurrentMobilityNetworkId,
                        getStationStatusByIdFlowUseCase = getStationStatus,
                        refreshMobilityNetworkStatusUseCase = refresh,
                        setTripDestinationStationUseCase = setTripDestinationStation,
                        get20BestTripListUseCaseFlow = bestTripFlowUseCase,
                        getTripDestinationUseCase = getTripDestinationFlow,
                        getTripOriginStationFlowUseCase = getTripOriginStationFlow,
                        getTripDestinationStationUseCase = getTripDestinationStationFlow,
                        getRowStylingUseCase = getRowStyling,
                        getFavoriteByIdFlowUseCase = getFavoriteById,
                    )

                try {
                    vm.onPullToRefresh()
                    advanceUntilIdle()
                    assertFalse(vm.uiState.value.isRefreshing)
                } finally {
                    vm.viewModelScope.cancel()
                }
            } finally {
                Dispatchers.resetMain()
            }
        }

    // ---------- favorite status & header text coverage (new behavior) ----------

    @Test
    fun `isTripDestinationFavorite true and nameHeaderText equals favorite displayName when favorite exists initially`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)
            try {
                val mobilityRepo =
                    FakeSuccessMobilityRepository(stationList = dummyMobilityNetworkMultipleStations().stationList)
                val details =
                    MobilityNetworkDetails(
                        id = "net-1",
                        name = "TestNet",
                        location = Coordinates(0.0, 0.0),
                        city = "City",
                        country = "Country",
                    )
                SetCurrentMobilityNetworkUseCase(mobilityRepo)(details)

                val getCurrentMobilityNetworkId = GetCurrentMobilityNetworkIdUseCase(mobilityRepo)
                val getStations = GetCurrentMobilityNetworkStationListFlowUseCase(mobilityRepo)
                val getStationStatus = GetStationStatusByIdFlowUseCase(mobilityRepo)

                val locRepo = FakeEmptyLocationRepository()

                val destination =
                    TripStep.Destination.DestinationAddress(
                        coordinates = Coordinates(10.0, 11.0),
                        address = Address(houseNumber = "1"),
                    )
                SetTripDestinationUseCase(locRepo)(destination)

                SetTripOriginStationUseCase(locRepo)(
                    TripStep.OriginStationStep(
                        id = "st-origin",
                        coordinates = Coordinates(0.0, 0.0),
                        name = "Origin",
                    ),
                )

                val getDestFlow = GetTripDestinationFlowUseCase(locRepo)
                val getDestStationFlow = GetTripDestinationStationFlowUseCase(locRepo)
                val getOriginStationFlow = GetTripOriginStationFlowUseCase(locRepo)

                val getUserOrigin =
                    GetUserOriginFlowUseCase(
                        FakeSuccessLocationRepository(Result.success(Coordinates(0.0, 0.0))),
                    )

                GetTripFlowUseCase(
                    getUserOriginFlowUseCase = getUserOrigin,
                    getTripOriginStationFlowUseCase = getOriginStationFlow,
                    getTripDestinationStationFlowUseCase = getDestStationFlow,
                    getTripDestinationFlowUseCase = getDestFlow,
                )

                val bestTripFlowUseCase =
                    Get20BestTripListUseCaseFlow(
                        getUserOriginFlowUseCase = getUserOrigin,
                        getCurrentMobilityNetworkStationListFlowUseCase = getStations,
                        getTripDestinationUseCase = getDestFlow,
                        scope = backgroundScope,
                    )

                val favRepo =
                    FakeFavoriteRepository { dest ->
                        favoriteFor(details.id, dest)
                    }
                // Seed favorite BEFORE VM creation with the correct id
                val seeded = favoriteFor(details.id, destination, displayName = "My Home")
                favRepo.upsertFavorite(details.id, seeded)

                val vm =
                    DestinationListViewModel(
                        getCurrentMobilityNetworkIdUseCase = getCurrentMobilityNetworkId,
                        getStationStatusByIdFlowUseCase = getStationStatus,
                        refreshMobilityNetworkStatusUseCase =
                            RefreshMobilityNetworkStatusUseCase(
                                mobilityRepo,
                                FakeEmptyAppStateRepository(),
                            ),
                        setTripDestinationStationUseCase = SetTripDestinationStationUseCase(locRepo),
                        get20BestTripListUseCaseFlow = bestTripFlowUseCase,
                        getTripDestinationUseCase = getDestFlow,
                        getTripOriginStationFlowUseCase = getOriginStationFlow,
                        getTripDestinationStationUseCase = getDestStationFlow,
                        getRowStylingUseCase = GetRowStylingUseCase(FakeRowStylingStrategy()),
                        getFavoriteByIdFlowUseCase = GetFavoriteByIdFlowUseCase(favRepo),
                    )

                advanceUntilIdle()
                assertTrue(vm.uiState.value.isTripDestinationFavorite)
                assertEquals("My Home", vm.uiState.value.nameHeaderText)

                vm.viewModelScope.cancel()
            } finally {
                Dispatchers.resetMain()
            }
        }

    @Test
    fun `nameHeaderText falls back to destination name when non-station destination has no favorite`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)
            try {
                val mobilityRepo =
                    FakeSuccessMobilityRepository(stationList = dummyMobilityNetworkMultipleStations().stationList)
                val details =
                    MobilityNetworkDetails(
                        id = "net-1",
                        name = "TestNet",
                        location = Coordinates(0.0, 0.0),
                        city = "City",
                        country = "Country",
                    )
                SetCurrentMobilityNetworkUseCase(mobilityRepo)(details)

                val getCurrentMobilityNetworkId = GetCurrentMobilityNetworkIdUseCase(mobilityRepo)
                val getStations = GetCurrentMobilityNetworkStationListFlowUseCase(mobilityRepo)
                val getStationStatus = GetStationStatusByIdFlowUseCase(mobilityRepo)

                val locRepo = FakeEmptyLocationRepository()
                val destination =
                    TripStep.Destination.DestinationPlace(
                        coordinates = Coordinates(10.0, 11.0),
                        address = Address(houseNumber = "1"),
                        name = "Office", // ensure name is non-empty
                    )
                SetTripDestinationUseCase(locRepo)(destination)

                val getDestFlow = GetTripDestinationFlowUseCase(locRepo)
                val getDestStationFlow = GetTripDestinationStationFlowUseCase(locRepo)
                val getOriginStationFlow = GetTripOriginStationFlowUseCase(locRepo)
                val getUserOrigin = GetUserOriginFlowUseCase(FakeSuccessLocationRepository(Result.success(Coordinates(0.0, 0.0))))

                GetTripFlowUseCase(
                    getUserOriginFlowUseCase = getUserOrigin,
                    getTripOriginStationFlowUseCase = getOriginStationFlow,
                    getTripDestinationStationFlowUseCase = getDestStationFlow,
                    getTripDestinationFlowUseCase = getDestFlow,
                )

                val bestTripFlowUseCase =
                    Get20BestTripListUseCaseFlow(
                        getUserOriginFlowUseCase = getUserOrigin,
                        getCurrentMobilityNetworkStationListFlowUseCase = getStations,
                        getTripDestinationUseCase = getDestFlow,
                        scope = backgroundScope,
                    )

                val favRepo = FakeFavoriteRepository { dest -> favoriteFor(details.id, dest) }

                val vm =
                    DestinationListViewModel(
                        getCurrentMobilityNetworkIdUseCase = getCurrentMobilityNetworkId,
                        getStationStatusByIdFlowUseCase = getStationStatus,
                        refreshMobilityNetworkStatusUseCase =
                            RefreshMobilityNetworkStatusUseCase(
                                mobilityRepo,
                                FakeEmptyAppStateRepository(),
                            ),
                        setTripDestinationStationUseCase = SetTripDestinationStationUseCase(locRepo),
                        get20BestTripListUseCaseFlow = bestTripFlowUseCase,
                        getTripDestinationUseCase = getDestFlow,
                        getTripOriginStationFlowUseCase = getOriginStationFlow,
                        getTripDestinationStationUseCase = getDestStationFlow,
                        getRowStylingUseCase = GetRowStylingUseCase(FakeRowStylingStrategy()),
                        getFavoriteByIdFlowUseCase = GetFavoriteByIdFlowUseCase(favRepo),
                    )

                advanceUntilIdle()
                assertFalse(vm.uiState.value.isTripDestinationFavorite)
                assertEquals("Office", vm.uiState.value.nameHeaderText)

                vm.viewModelScope.cancel()
            } finally {
                Dispatchers.resetMain()
            }
        }

    @Test
    fun `isTripDestinationFavorite toggles to true and header switches to favorite displayName when repo starts emitting favorite`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)
            try {
                val mobilityRepo =
                    FakeSuccessMobilityRepository(stationList = dummyMobilityNetworkMultipleStations().stationList)
                val details =
                    MobilityNetworkDetails(
                        id = "net-1",
                        name = "TestNet",
                        location = Coordinates(0.0, 0.0),
                        city = "City",
                        country = "Country",
                    )
                SetCurrentMobilityNetworkUseCase(mobilityRepo)(details)

                val getCurrentMobilityNetworkId = GetCurrentMobilityNetworkIdUseCase(mobilityRepo)
                val getStations = GetCurrentMobilityNetworkStationListFlowUseCase(mobilityRepo)
                val getStationStatus = GetStationStatusByIdFlowUseCase(mobilityRepo)

                val locRepo = FakeEmptyLocationRepository()

                val destination =
                    TripStep.Destination.DestinationPlace(
                        coordinates = Coordinates(10.0, 11.0),
                        address = Address(houseNumber = "1"),
                        name = "Gym",
                    )
                SetTripDestinationUseCase(locRepo)(destination)

                SetTripOriginStationUseCase(locRepo)(
                    TripStep.OriginStationStep(
                        id = "st-origin",
                        coordinates = Coordinates(0.0, 0.0),
                        name = "Origin",
                    ),
                )

                val getDestFlow = GetTripDestinationFlowUseCase(locRepo)
                val getDestStationFlow = GetTripDestinationStationFlowUseCase(locRepo)
                val getOriginStationFlow = GetTripOriginStationFlowUseCase(locRepo)

                val getUserOrigin = GetUserOriginFlowUseCase(FakeSuccessLocationRepository(Result.success(Coordinates(0.0, 0.0))))

                GetTripFlowUseCase(
                    getUserOriginFlowUseCase = getUserOrigin,
                    getTripOriginStationFlowUseCase = getOriginStationFlow,
                    getTripDestinationStationFlowUseCase = getDestStationFlow,
                    getTripDestinationFlowUseCase = getDestFlow,
                )

                val bestTripFlowUseCase =
                    Get20BestTripListUseCaseFlow(
                        getUserOriginFlowUseCase = getUserOrigin,
                        getCurrentMobilityNetworkStationListFlowUseCase = getStations,
                        getTripDestinationUseCase = getDestFlow,
                        scope = backgroundScope,
                    )

                val favRepo = FakeFavoriteRepository { dest -> favoriteFor(details.id, dest) }
                val getFavoriteById = GetFavoriteByIdFlowUseCase(favRepo)

                val vm =
                    DestinationListViewModel(
                        getCurrentMobilityNetworkIdUseCase = getCurrentMobilityNetworkId,
                        getStationStatusByIdFlowUseCase = getStationStatus,
                        refreshMobilityNetworkStatusUseCase =
                            RefreshMobilityNetworkStatusUseCase(
                                mobilityRepo,
                                FakeEmptyAppStateRepository(),
                            ),
                        setTripDestinationStationUseCase = SetTripDestinationStationUseCase(locRepo),
                        get20BestTripListUseCaseFlow = bestTripFlowUseCase,
                        getTripDestinationUseCase = getDestFlow,
                        getTripOriginStationFlowUseCase = getOriginStationFlow,
                        getTripDestinationStationUseCase = getDestStationFlow,
                        getRowStylingUseCase = GetRowStylingUseCase(FakeRowStylingStrategy()),
                        getFavoriteByIdFlowUseCase = getFavoriteById,
                    )

                // Initially false and header shows destination name
                advanceUntilIdle()
                assertFalse(vm.uiState.value.isTripDestinationFavorite)
                assertEquals("Gym", vm.uiState.value.nameHeaderText)

                // Flip repository to emit a favorite with the correct id; header should switch
                val fav = favoriteFor(details.id, destination, displayName = "💪 Gym Favorite")
                favRepo.upsertFavorite(details.id, fav)
                advanceUntilIdle()

                assertTrue(vm.uiState.value.isTripDestinationFavorite)
                assertEquals("💪 Gym Favorite", vm.uiState.value.nameHeaderText)

                vm.viewModelScope.cancel()
            } finally {
                Dispatchers.resetMain()
            }
        }
}
