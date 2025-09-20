/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 4, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationlist.view

import androidx.lifecycle.viewModelScope
import city.ludos.findmybikes.core.domain.favorite.entity.Favorite
import city.ludos.findmybikes.core.domain.list.usecase.GetRowStylingUseCase
import city.ludos.findmybikes.core.domain.location.entity.Address
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.favorite.domain.usecase.IsFavoriteDestinationFlowUseCase
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.core.location.domain.usecase.Get20BestTripListUseCaseFlow
import city.ludos.findmybikes.core.location.domain.usecase.GetTripDestinationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripDestinationStationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripOriginStationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripDestinationStationUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripDestinationUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripOriginStationUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkDetailsFlowUseCase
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

// Helper to construct a Favorite from a TripStep.Destination for the FakeFavoriteRepository.
private fun asFavorite(dest: TripStep.Destination): Favorite =
    Favorite(
        id = "fav:${dest.name}",
        displayName = dest.name,
        uiIndex = 0,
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
                // ✅ Fix: actually set the current network
                SetCurrentMobilityNetworkUseCase(mobilityRepo)(dummyMobilityNetworkDetailsList().first())

                val getCurrentMobilityNetworkDetailsFlowUseCase = GetCurrentMobilityNetworkDetailsFlowUseCase(mobilityRepo)
                val getCurrentMobilityNetworkStationListFlowUseCase = GetCurrentMobilityNetworkStationListFlowUseCase(mobilityRepo)
                val getStationStatusByIdFlowUseCase = GetStationStatusByIdFlowUseCase(mobilityRepo)
                val appStateRepo = FakeEmptyAppStateRepository()

                val refreshMobilityNetworkStatusUseCase =
                    RefreshMobilityNetworkStatusUseCase(
                        mobilityRepository = mobilityRepo,
                        appStateRepository = appStateRepo,
                    )

                val dstRepo = FakeEmptyLocationRepository()
                val setTripDestinationStationUseCase = SetTripDestinationStationUseCase(dstRepo)

                val destinationFlowRepo = FakeEmptyLocationRepository()
                val getTripDestinationFlowUseCase = GetTripDestinationFlowUseCase(destinationFlowRepo)
                val getTripDestinationStationFlowUseCase = GetTripDestinationStationFlowUseCase(dstRepo)

                val userOriginRepo = FakeSuccessLocationRepository() // provides user origin
                val getUserOriginFlowUseCase = GetUserOriginFlowUseCase(userOriginRepo)
                val getTripOriginStationFlowUseCase = GetTripOriginStationFlowUseCase(FakeEmptyLocationRepository())

                val getTripFlowUseCase =
                    GetTripFlowUseCase(
                        getUserOriginFlowUseCase = getUserOriginFlowUseCase,
                        getTripOriginStationFlowUseCase = getTripOriginStationFlowUseCase,
                        getTripDestinationStationFlowUseCase = getTripDestinationStationFlowUseCase,
                        getTripDestinationFlowUseCase = getTripDestinationFlowUseCase,
                    )

                val bestTripFlowUseCase =
                    Get20BestTripListUseCaseFlow(
                        getUserOriginFlowUseCase = getUserOriginFlowUseCase,
                        getCurrentMobilityNetworkStationListFlowUseCase = getCurrentMobilityNetworkStationListFlowUseCase,
                        getTripDestinationUseCase = getTripDestinationFlowUseCase,
                        scope = backgroundScope,
                    )

                val getRowStylingUseCase = GetRowStylingUseCase(FakeRowStylingStrategy())
                val isFavoriteDestinationFlowUseCase =
                    IsFavoriteDestinationFlowUseCase(FakeFavoriteRepository(::asFavorite))

                val vm =
                    DestinationListViewModel(
                        getCurrentMobilityNetworkDetailsFlowUseCase = getCurrentMobilityNetworkDetailsFlowUseCase,
                        getStationStatusByIdFlowUseCase = getStationStatusByIdFlowUseCase,
                        refreshMobilityNetworkStatusUseCase = refreshMobilityNetworkStatusUseCase,
                        setTripDestinationStationUseCase = setTripDestinationStationUseCase,
                        get20BestTripListUseCaseFlow = bestTripFlowUseCase,
                        getTripDestinationUseCase = getTripDestinationFlowUseCase,
                        getTripOriginStationFlowUseCase = getTripOriginStationFlowUseCase, // ✅ new param
                        getTripDestinationStationUseCase = getTripDestinationStationFlowUseCase,
                        getRowStylingUseCase = getRowStylingUseCase,
                        isFavoriteDestinationFlowUseCase = isFavoriteDestinationFlowUseCase,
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
                // Seed a current network so getStationStatusByIdFlowUseCase().filterNotNull().first() completes
                SetCurrentMobilityNetworkUseCase(mobilityRepo)(dummyMobilityNetworkDetailsList().first())

                val getCurrentMobilityNetworkDetailsFlowUseCase = GetCurrentMobilityNetworkDetailsFlowUseCase(mobilityRepo)
                val getCurrentMobilityNetworkStationListFlowUseCase = GetCurrentMobilityNetworkStationListFlowUseCase(mobilityRepo)
                val getStationStatusByIdFlowUseCase = GetStationStatusByIdFlowUseCase(mobilityRepo)
                val appStateRepo = FakeEmptyAppStateRepository()

                val refreshMobilityNetworkStatusUseCase =
                    RefreshMobilityNetworkStatusUseCase(
                        mobilityRepository = mobilityRepo,
                        appStateRepository = appStateRepo,
                    )

                val dstRepo = FakeEmptyLocationRepository()
                val setTripDestinationStationUseCase = SetTripDestinationStationUseCase(dstRepo)
                val getTripDestinationStationFlowUseCase = GetTripDestinationStationFlowUseCase(dstRepo)

                val destinationRepo = FakeEmptyLocationRepository()
                val getTripDestinationFlowUseCase = GetTripDestinationFlowUseCase(destinationRepo)

                val userOriginRepo = FakeSuccessLocationRepository()
                val getUserOriginFlowUseCase = GetUserOriginFlowUseCase(userOriginRepo)
                val getTripOriginStationFlowUseCase = GetTripOriginStationFlowUseCase(FakeEmptyLocationRepository())

                val getTripFlowUseCase =
                    GetTripFlowUseCase(
                        getUserOriginFlowUseCase = getUserOriginFlowUseCase,
                        getTripOriginStationFlowUseCase = getTripOriginStationFlowUseCase,
                        getTripDestinationStationFlowUseCase = getTripDestinationStationFlowUseCase,
                        getTripDestinationFlowUseCase = getTripDestinationFlowUseCase,
                    )

                val bestTripFlowUseCase =
                    Get20BestTripListUseCaseFlow(
                        getUserOriginFlowUseCase = getUserOriginFlowUseCase,
                        getCurrentMobilityNetworkStationListFlowUseCase = getCurrentMobilityNetworkStationListFlowUseCase,
                        getTripDestinationUseCase = getTripDestinationFlowUseCase,
                        scope = backgroundScope,
                    )

                val getRowStylingUseCase = GetRowStylingUseCase(FakeRowStylingStrategy())
                val isFavoriteDestinationFlowUseCase =
                    IsFavoriteDestinationFlowUseCase(FakeFavoriteRepository(::asFavorite))

                val vm =
                    DestinationListViewModel(
                        getCurrentMobilityNetworkDetailsFlowUseCase = getCurrentMobilityNetworkDetailsFlowUseCase,
                        getStationStatusByIdFlowUseCase = getStationStatusByIdFlowUseCase,
                        refreshMobilityNetworkStatusUseCase = refreshMobilityNetworkStatusUseCase,
                        setTripDestinationStationUseCase = setTripDestinationStationUseCase,
                        get20BestTripListUseCaseFlow = bestTripFlowUseCase,
                        getTripDestinationUseCase = getTripDestinationFlowUseCase,
                        getTripOriginStationFlowUseCase = getTripOriginStationFlowUseCase, // ✅ new param
                        getTripDestinationStationUseCase = getTripDestinationStationFlowUseCase,
                        getRowStylingUseCase = getRowStylingUseCase,
                        isFavoriteDestinationFlowUseCase = isFavoriteDestinationFlowUseCase,
                    )

                try {
                    advanceUntilIdle()
                    assertNull(vm.uiState.value.selectedTripDestinationStationId)

                    vm.onRowClick("st-2")
                    advanceUntilIdle()
                    assertEquals("st-2", vm.uiState.value.selectedTripDestinationStationId)

                    vm.onRowClick("st-1")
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

                // Seed a current network so any internal first() completes
                SetCurrentMobilityNetworkUseCase(mobilityRepo)(dummyMobilityNetworkDetailsList().first())

                val getCurrentMobilityNetworkDetailsFlowUseCase = GetCurrentMobilityNetworkDetailsFlowUseCase(mobilityRepo)
                val getCurrentMobilityNetworkStationListFlowUseCase = GetCurrentMobilityNetworkStationListFlowUseCase(mobilityRepo)
                val getStationStatusByIdFlowUseCase = GetStationStatusByIdFlowUseCase(mobilityRepo)
                val appStateRepo = FakeEmptyAppStateRepository()

                val refreshMobilityNetworkStatusUseCase =
                    RefreshMobilityNetworkStatusUseCase(
                        mobilityRepository = mobilityRepo,
                        appStateRepository = appStateRepo,
                    )

                val dstRepo = FakeEmptyLocationRepository()
                val setTripDestinationStationUseCase = SetTripDestinationStationUseCase(dstRepo)
                val getTripDestinationStationFlowUseCase = GetTripDestinationStationFlowUseCase(dstRepo)

                val destinationRepo = FakeEmptyLocationRepository()
                val getTripDestinationFlowUseCase = GetTripDestinationFlowUseCase(destinationRepo)

                val userOriginRepo = FakeSuccessLocationRepository()
                val getUserOriginFlowUseCase = GetUserOriginFlowUseCase(userOriginRepo)
                val getTripOriginStationFlowUseCase = GetTripOriginStationFlowUseCase(FakeEmptyLocationRepository())

                val bestTripFlowUseCase =
                    Get20BestTripListUseCaseFlow(
                        getUserOriginFlowUseCase = getUserOriginFlowUseCase,
                        getCurrentMobilityNetworkStationListFlowUseCase = getCurrentMobilityNetworkStationListFlowUseCase,
                        getTripDestinationUseCase = getTripDestinationFlowUseCase,
                        scope = backgroundScope,
                    )

                val getRowStylingUseCase = GetRowStylingUseCase(FakeRowStylingStrategy())
                val isFavoriteDestinationFlowUseCase =
                    IsFavoriteDestinationFlowUseCase(FakeFavoriteRepository(::asFavorite))

                val vm =
                    DestinationListViewModel(
                        getCurrentMobilityNetworkDetailsFlowUseCase = getCurrentMobilityNetworkDetailsFlowUseCase,
                        getStationStatusByIdFlowUseCase = getStationStatusByIdFlowUseCase,
                        refreshMobilityNetworkStatusUseCase = refreshMobilityNetworkStatusUseCase,
                        setTripDestinationStationUseCase = setTripDestinationStationUseCase,
                        get20BestTripListUseCaseFlow = bestTripFlowUseCase,
                        getTripDestinationUseCase = getTripDestinationFlowUseCase,
                        getTripOriginStationFlowUseCase = getTripOriginStationFlowUseCase, // ✅ new param
                        getTripDestinationStationUseCase = getTripDestinationStationFlowUseCase,
                        getRowStylingUseCase = getRowStylingUseCase,
                        isFavoriteDestinationFlowUseCase = isFavoriteDestinationFlowUseCase,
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
                // Seed a current network so first() can complete
                SetCurrentMobilityNetworkUseCase(mobilityRepo)(dummyMobilityNetworkDetailsList().first())

                val getCurrentMobilityNetworkDetailsFlowUseCase = GetCurrentMobilityNetworkDetailsFlowUseCase(mobilityRepo)
                val getCurrentMobilityNetworkStationListFlowUseCase = GetCurrentMobilityNetworkStationListFlowUseCase(mobilityRepo)
                val getStationStatusByIdFlowUseCase = GetStationStatusByIdFlowUseCase(mobilityRepo)
                val appStateRepo = FakeEmptyAppStateRepository()

                val refreshMobilityNetworkStatusUseCase =
                    RefreshMobilityNetworkStatusUseCase(
                        mobilityRepository = mobilityRepo,
                        appStateRepository = appStateRepo,
                    )

                val dstRepo = FakeEmptyLocationRepository()
                val setTripDestinationStationUseCase = SetTripDestinationStationUseCase(dstRepo)
                val getTripDestinationStationFlowUseCase = GetTripDestinationStationFlowUseCase(dstRepo)

                val destinationRepo = FakeEmptyLocationRepository()
                val getTripDestinationFlowUseCase = GetTripDestinationFlowUseCase(destinationRepo)

                val userOriginRepo = FakeSuccessLocationRepository()
                val getUserOriginFlowUseCase = GetUserOriginFlowUseCase(userOriginRepo)
                val getTripOriginStationFlowUseCase = GetTripOriginStationFlowUseCase(FakeEmptyLocationRepository())

                val getTripFlowUseCase =
                    GetTripFlowUseCase(
                        getUserOriginFlowUseCase = getUserOriginFlowUseCase,
                        getTripOriginStationFlowUseCase = getTripOriginStationFlowUseCase,
                        getTripDestinationStationFlowUseCase = getTripDestinationStationFlowUseCase,
                        getTripDestinationFlowUseCase = getTripDestinationFlowUseCase,
                    )

                val bestTripFlowUseCase =
                    Get20BestTripListUseCaseFlow(
                        getUserOriginFlowUseCase = getUserOriginFlowUseCase,
                        getCurrentMobilityNetworkStationListFlowUseCase = getCurrentMobilityNetworkStationListFlowUseCase,
                        getTripDestinationUseCase = getTripDestinationFlowUseCase,
                        scope = backgroundScope,
                    )

                val getRowStylingUseCase = GetRowStylingUseCase(FakeRowStylingStrategy())
                val isFavoriteDestinationFlowUseCase =
                    IsFavoriteDestinationFlowUseCase(FakeFavoriteRepository(::asFavorite))

                val vm =
                    DestinationListViewModel(
                        getCurrentMobilityNetworkDetailsFlowUseCase = getCurrentMobilityNetworkDetailsFlowUseCase,
                        getStationStatusByIdFlowUseCase = getStationStatusByIdFlowUseCase,
                        refreshMobilityNetworkStatusUseCase = refreshMobilityNetworkStatusUseCase,
                        setTripDestinationStationUseCase = setTripDestinationStationUseCase,
                        get20BestTripListUseCaseFlow = bestTripFlowUseCase,
                        getTripDestinationUseCase = getTripDestinationFlowUseCase,
                        getTripOriginStationFlowUseCase = getTripOriginStationFlowUseCase, // ✅ new param
                        getTripDestinationStationUseCase = getTripDestinationStationFlowUseCase,
                        getRowStylingUseCase = getRowStylingUseCase,
                        isFavoriteDestinationFlowUseCase = isFavoriteDestinationFlowUseCase,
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

    // ---------- favorite status coverage ----------

    @Test
    fun `isTripDestinationFavorite is true when destination is favorite initially`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)
            try {
                val mobilityRepo = FakeSuccessMobilityRepository(stationList = dummyMobilityNetworkMultipleStations().stationList)
                val getDetails = GetCurrentMobilityNetworkDetailsFlowUseCase(mobilityRepo)
                val getStations = GetCurrentMobilityNetworkStationListFlowUseCase(mobilityRepo)
                val getStationStatus = GetStationStatusByIdFlowUseCase(mobilityRepo)
                val appStateRepo = FakeEmptyAppStateRepository()

                val details =
                    city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkDetails(
                        id = "net-1",
                        name = "TestNet",
                        location = Coordinates(0.0, 0.0),
                        city = "City",
                        country = "Country",
                    )
                SetCurrentMobilityNetworkUseCase(mobilityRepo)(details)

                val locRepo = FakeEmptyLocationRepository()

                val destination =
                    TripStep.Destination.DestinationAddress(
                        coordinates = Coordinates(10.0, 11.0),
                        name = "FavDest",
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

                val getTripFlowUseCase =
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

                // Seed favorite BEFORE VM creation
                val favRepo = FakeFavoriteRepository(::asFavorite)
                favRepo.addFavorite(details.id, destination)

                val isFavorite = IsFavoriteDestinationFlowUseCase(favRepo)

                val vm =
                    DestinationListViewModel(
                        getCurrentMobilityNetworkDetailsFlowUseCase = getDetails,
                        getStationStatusByIdFlowUseCase = getStationStatus,
                        refreshMobilityNetworkStatusUseCase = RefreshMobilityNetworkStatusUseCase(mobilityRepo, appStateRepo),
                        setTripDestinationStationUseCase = SetTripDestinationStationUseCase(locRepo),
                        get20BestTripListUseCaseFlow = bestTripFlowUseCase,
                        getTripDestinationUseCase = getDestFlow,
                        getTripOriginStationFlowUseCase = getOriginStationFlow, // ✅ new param
                        getTripDestinationStationUseCase = getDestStationFlow,
                        getRowStylingUseCase = GetRowStylingUseCase(FakeRowStylingStrategy()),
                        isFavoriteDestinationFlowUseCase = isFavorite,
                    )

                advanceUntilIdle()
                assertTrue(vm.uiState.value.isTripDestinationFavorite)

                vm.viewModelScope.cancel()
            } finally {
                Dispatchers.resetMain()
            }
        }

    @Test
    fun `isTripDestinationFavorite toggles to true when repository starts emitting true`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)
            try {
                val mobilityRepo = FakeSuccessMobilityRepository(stationList = dummyMobilityNetworkMultipleStations().stationList)
                val getDetails = GetCurrentMobilityNetworkDetailsFlowUseCase(mobilityRepo)
                val getStations = GetCurrentMobilityNetworkStationListFlowUseCase(mobilityRepo)
                val getStationStatus = GetStationStatusByIdFlowUseCase(mobilityRepo)

                val details =
                    city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkDetails(
                        id = "net-1",
                        name = "TestNet",
                        location = Coordinates(0.0, 0.0),
                        city = "City",
                        country = "Country",
                    )
                SetCurrentMobilityNetworkUseCase(mobilityRepo)(details)

                val locRepo = FakeEmptyLocationRepository()

                val destination =
                    TripStep.Destination.DestinationAddress(
                        coordinates = Coordinates(10.0, 11.0),
                        name = "FavDest",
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

                val getUserOrigin = GetUserOriginFlowUseCase(FakeSuccessLocationRepository(Result.success(Coordinates(0.0, 0.0))))

                val getTripFlowUseCase =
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

                val favRepo = FakeFavoriteRepository(::asFavorite)
                val isFavorite = IsFavoriteDestinationFlowUseCase(favRepo)

                val vm =
                    DestinationListViewModel(
                        getCurrentMobilityNetworkDetailsFlowUseCase = getDetails,
                        getStationStatusByIdFlowUseCase = getStationStatus,
                        refreshMobilityNetworkStatusUseCase =
                            RefreshMobilityNetworkStatusUseCase(
                                mobilityRepo,
                                FakeEmptyAppStateRepository(),
                            ),
                        setTripDestinationStationUseCase = SetTripDestinationStationUseCase(locRepo),
                        get20BestTripListUseCaseFlow = bestTripFlowUseCase,
                        getTripDestinationUseCase = getDestFlow,
                        getTripOriginStationFlowUseCase = getOriginStationFlow, // ✅ new param
                        getTripDestinationStationUseCase = getDestStationFlow,
                        getRowStylingUseCase = GetRowStylingUseCase(FakeRowStylingStrategy()),
                        isFavoriteDestinationFlowUseCase = isFavorite,
                    )

                // Initially false
                advanceUntilIdle()
                assertFalse(vm.uiState.value.isTripDestinationFavorite)

                // Flip repository to start emitting true and verify VM reflects it
                favRepo.addFavorite(details.id, destination)
                advanceUntilIdle()
                assertTrue(vm.uiState.value.isTripDestinationFavorite)

                vm.viewModelScope.cancel()
            } finally {
                Dispatchers.resetMain()
            }
        }
}
