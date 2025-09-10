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
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkDetailsFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkStationListFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetUserOriginFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.RefreshMobilityNetworkStatusUseCase
import city.ludos.findmybikes.fake.core.appstate.data.repository.FakeEmptyAppStateRepository
import city.ludos.findmybikes.fake.core.location.data.repository.FakeEmptyLocationRepository
import city.ludos.findmybikes.fake.core.location.data.repository.FakeSuccessLocationRepository
import city.ludos.findmybikes.fake.core.mobility.data.repository.FakeFailureMobilityRepository
import city.ludos.findmybikes.fake.core.mobility.data.repository.FakeSuccessMobilityRepository
import city.ludos.findmybikes.fake.core.mobility.domain.entity.dummyMobilityNetworkMultipleStations
import city.ludos.findmybikes.fake.core.mobility.domain.entity.dummyMobilityNetworkSingleStation
import city.ludos.findmybikes.fake.feature.originlist.data.FakeRowStylingStrategy
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalCoroutinesApi::class, ExperimentalTime::class)
class DestinationListViewModelTest {
    // Minimal fake FavoriteRepositoryInterface backing the flow used by IsFavoriteDestinationFlowUseCase
    private class FavRepoFlowFake : city.ludos.findmybikes.core.domain.favorite.repository.FavoriteRepositoryInterface {
        private val favFlow = MutableStateFlow(false)

        override suspend fun addFavorite(
            mobilityNetworkId: String,
            favoriteDestination: TripStep.Destination,
        ) {
            favFlow.value = true
        }

        override fun isFavoriteDestination(
            mobilityNetworkId: String,
            destination: TripStep.Destination,
        ): Flow<Boolean> = favFlow

        override fun getFavoriteList(mobilityNetworkId: String): Flow<List<Favorite>> = MutableStateFlow(emptyList())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `uiState initial value matches default UiState when no destination and no destinationStation`() =
        runTest {
            val testDispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(testDispatcher)

            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkSingleStation().stationList,
                )
            val getCurrentMobilityNetworkDetailsFlowUseCase = GetCurrentMobilityNetworkDetailsFlowUseCase(mobilityRepo)
            val getCurrentMobilityNetworkStationListFlowUseCase = GetCurrentMobilityNetworkStationListFlowUseCase(mobilityRepo)
            val appStateRepo = FakeEmptyAppStateRepository()
            val refreshMobilityNetworkStatusUseCase = RefreshMobilityNetworkStatusUseCase(mobilityRepo, appStateRepo)

            val dstRepo = FakeEmptyLocationRepository()
            val setTripDestinationStationUseCase = SetTripDestinationStationUseCase(dstRepo)

            val destinationFlowRepo = FakeEmptyLocationRepository()
            val getTripDestinationFlowUseCase = GetTripDestinationFlowUseCase(destinationFlowRepo)
            val getTripDestinationStationFlowUseCase = GetTripDestinationStationFlowUseCase(dstRepo)

            val userOriginRepo = FakeSuccessLocationRepository() // provides user origin so trip flow can emit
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

            val isFavoriteDestinationFlowUseCase = IsFavoriteDestinationFlowUseCase(FavRepoFlowFake())

            val vm =
                DestinationListViewModel(
                    getCurrentMobilityNetworkDetailsFlowUseCase = getCurrentMobilityNetworkDetailsFlowUseCase,
                    getCurrentMobilityNetworkStationListFlowUseCase = getCurrentMobilityNetworkStationListFlowUseCase,
                    refreshMobilityNetworkStatusUseCase = refreshMobilityNetworkStatusUseCase,
                    setTripDestinationStationUseCase = setTripDestinationStationUseCase,
                    get20BestTripListUseCaseFlow = bestTripFlowUseCase,
                    getTripDestinationUseCase = getTripDestinationFlowUseCase,
                    getTripDestinationStationUseCase = getTripDestinationStationFlowUseCase,
                    getRowStylingUseCase = getRowStylingUseCase,
                    isFavoriteDestinationFlowUseCase = isFavoriteDestinationFlowUseCase,
                )

            try {
                assertEquals(expected = OriginListUiState(), actual = vm.uiState.value)
            } finally {
                vm.viewModelScope.cancel()
                Dispatchers.resetMain()
            }
        }

    @Test
    fun `onRowClick updates selectedTripDestinationStationId`() =
        runTest {
            val testDispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(testDispatcher)

            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                )
            val getCurrentMobilityNetworkDetailsFlowUseCase = GetCurrentMobilityNetworkDetailsFlowUseCase(mobilityRepo)
            val getCurrentMobilityNetworkStationListFlowUseCase = GetCurrentMobilityNetworkStationListFlowUseCase(mobilityRepo)
            val appStateRepo = FakeEmptyAppStateRepository()
            val refreshMobilityNetworkStatusUseCase = RefreshMobilityNetworkStatusUseCase(mobilityRepo, appStateRepo)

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
            val isFavoriteDestinationFlowUseCase = IsFavoriteDestinationFlowUseCase(FavRepoFlowFake())

            val vm =
                DestinationListViewModel(
                    getCurrentMobilityNetworkDetailsFlowUseCase = getCurrentMobilityNetworkDetailsFlowUseCase,
                    getCurrentMobilityNetworkStationListFlowUseCase = getCurrentMobilityNetworkStationListFlowUseCase,
                    refreshMobilityNetworkStatusUseCase = refreshMobilityNetworkStatusUseCase,
                    setTripDestinationStationUseCase = setTripDestinationStationUseCase,
                    get20BestTripListUseCaseFlow = bestTripFlowUseCase,
                    getTripDestinationUseCase = getTripDestinationFlowUseCase,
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
                Dispatchers.resetMain()
            }
        }

    @Test
    fun `onPullToRefresh sets refreshing and then clears it on success`() =
        runTest {
            val testDispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(testDispatcher)

            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                )
            val getCurrentMobilityNetworkDetailsFlowUseCase = GetCurrentMobilityNetworkDetailsFlowUseCase(mobilityRepo)
            val getCurrentMobilityNetworkStationListFlowUseCase = GetCurrentMobilityNetworkStationListFlowUseCase(mobilityRepo)
            val appStateRepo = FakeEmptyAppStateRepository()
            val refreshMobilityNetworkStatusUseCase = RefreshMobilityNetworkStatusUseCase(mobilityRepo, appStateRepo)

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
            val isFavoriteDestinationFlowUseCase = IsFavoriteDestinationFlowUseCase(FavRepoFlowFake())

            val vm =
                DestinationListViewModel(
                    getCurrentMobilityNetworkDetailsFlowUseCase = getCurrentMobilityNetworkDetailsFlowUseCase,
                    getCurrentMobilityNetworkStationListFlowUseCase = getCurrentMobilityNetworkStationListFlowUseCase,
                    refreshMobilityNetworkStatusUseCase = refreshMobilityNetworkStatusUseCase,
                    setTripDestinationStationUseCase = setTripDestinationStationUseCase,
                    get20BestTripListUseCaseFlow = bestTripFlowUseCase,
                    getTripDestinationUseCase = getTripDestinationFlowUseCase,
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
                Dispatchers.resetMain()
            }
        }

    @Test
    fun `onPullToRefresh with failing mobility status ends with not refreshing`() =
        runTest {
            val testDispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(testDispatcher)

            val mobilityRepo = FakeFailureMobilityRepository(RuntimeException("fail"))
            val getCurrentMobilityNetworkDetailsFlowUseCase = GetCurrentMobilityNetworkDetailsFlowUseCase(mobilityRepo)
            val getCurrentMobilityNetworkStationListFlowUseCase = GetCurrentMobilityNetworkStationListFlowUseCase(mobilityRepo)
            val appStateRepo = FakeEmptyAppStateRepository()
            val refreshMobilityNetworkStatusUseCase = RefreshMobilityNetworkStatusUseCase(mobilityRepo, appStateRepo)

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
            val isFavoriteDestinationFlowUseCase = IsFavoriteDestinationFlowUseCase(FavRepoFlowFake())

            val vm =
                DestinationListViewModel(
                    getCurrentMobilityNetworkDetailsFlowUseCase = getCurrentMobilityNetworkDetailsFlowUseCase,
                    getCurrentMobilityNetworkStationListFlowUseCase = getCurrentMobilityNetworkStationListFlowUseCase,
                    refreshMobilityNetworkStatusUseCase = refreshMobilityNetworkStatusUseCase,
                    setTripDestinationStationUseCase = setTripDestinationStationUseCase,
                    get20BestTripListUseCaseFlow = bestTripFlowUseCase,
                    getTripDestinationUseCase = getTripDestinationFlowUseCase,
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
                Dispatchers.resetMain()
            }
        }

    // ---------- New coverage for favorite status in DestinationListViewModel ----------

    @Test
    fun `isTripDestinationFavorite is true when destination is favorite initially`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            val mobilityRepo = FakeSuccessMobilityRepository(stationList = dummyMobilityNetworkMultipleStations().stationList)
            val getDetails = GetCurrentMobilityNetworkDetailsFlowUseCase(mobilityRepo)
            val getStations = GetCurrentMobilityNetworkStationListFlowUseCase(mobilityRepo)
            val appStateRepo = FakeEmptyAppStateRepository()

            // Set a current mobility network so the combine(...) in the VM gets a non-null details value
            val details =
                city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkDetails(
                    id = "net-1",
                    name = "TestNet",
                    location = Coordinates(0.0, 0.0),
                    city = "City",
                    country = "Country",
                )
            city.ludos.findmybikes.core.mobility.domain.usecase
                .SetCurrentMobilityNetworkDetailsUseCase(mobilityRepo)(details)

            // Use ONE shared location repository for all trip-related flows so tripFlow can be non-null
            val locRepo = FakeEmptyLocationRepository()

            // Seed destination
            val destination =
                TripStep.Destination.DestinationAddress(
                    coordinates = Coordinates(10.0, 11.0),
                    name = "FavDest",
                    address = Address(houseNumber = "1"),
                )
            city.ludos.findmybikes.core.location.domain.usecase
                .SetTripDestinationUseCase(locRepo)(destination)

            // Seed an origin station so GetTripFlowUseCase emits a non-null Trip
            city.ludos.findmybikes.core.location.domain.usecase
                .SetTripOriginStationUseCase(locRepo)(
                TripStep.OriginStationStep(
                    id = "st-origin",
                    coordinates = Coordinates(0.0, 0.0),
                    name = "Origin",
                    vehicleCount = 3,
                ),
            )

            val getDestFlow = GetTripDestinationFlowUseCase(locRepo)
            val getDestStationFlow = GetTripDestinationStationFlowUseCase(locRepo)
            val getOriginStationFlow = GetTripOriginStationFlowUseCase(locRepo)

            // User origin coordinates, required by GetTripFlowUseCase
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

            // Favorite flow starts as true BEFORE VM is created
            val favRepo =
                FavRepoFlowFake().also {
                    it.addFavorite(details.id, destination)
                }
            val isFavorite = IsFavoriteDestinationFlowUseCase(favRepo)

            val vm =
                DestinationListViewModel(
                    getCurrentMobilityNetworkDetailsFlowUseCase = getDetails,
                    getCurrentMobilityNetworkStationListFlowUseCase = getStations,
                    refreshMobilityNetworkStatusUseCase = RefreshMobilityNetworkStatusUseCase(mobilityRepo, appStateRepo),
                    setTripDestinationStationUseCase = SetTripDestinationStationUseCase(locRepo),
                    get20BestTripListUseCaseFlow = bestTripFlowUseCase,
                    getTripDestinationUseCase = getDestFlow,
                    getTripDestinationStationUseCase = getDestStationFlow,
                    getRowStylingUseCase = GetRowStylingUseCase(FakeRowStylingStrategy()),
                    isFavoriteDestinationFlowUseCase = isFavorite,
                )

            advanceUntilIdle()
            assertTrue(vm.uiState.value.isTripDestinationFavorite)

            vm.viewModelScope.cancel()
            Dispatchers.resetMain()
        }

    @Test
    fun `isTripDestinationFavorite toggles to true when repository starts emitting true`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            // Mobility repo + set a current network so the ViewModel's combine(...) gets a non-null details value
            val mobilityRepo = FakeSuccessMobilityRepository(stationList = dummyMobilityNetworkMultipleStations().stationList)
            val getDetails = GetCurrentMobilityNetworkDetailsFlowUseCase(mobilityRepo)
            val getStations = GetCurrentMobilityNetworkStationListFlowUseCase(mobilityRepo)
            val details =
                city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkDetails(
                    id = "net-1",
                    name = "TestNet",
                    location = Coordinates(0.0, 0.0),
                    city = "City",
                    country = "Country",
                )
            city.ludos.findmybikes.core.mobility.domain.usecase
                .SetCurrentMobilityNetworkDetailsUseCase(mobilityRepo)(details)

            // Use ONE shared location repo for all trip-related flows so tripFlow can become non-null
            val locRepo = FakeEmptyLocationRepository()

            // Seed destination
            val destination =
                TripStep.Destination.DestinationAddress(
                    coordinates = Coordinates(10.0, 11.0),
                    name = "FavDest",
                    address = Address(houseNumber = "1"),
                )
            city.ludos.findmybikes.core.location.domain.usecase
                .SetTripDestinationUseCase(locRepo)(destination)

            // Seed an origin station so GetTripFlowUseCase can emit a non-null Trip
            city.ludos.findmybikes.core.location.domain.usecase
                .SetTripOriginStationUseCase(locRepo)(
                TripStep.OriginStationStep(
                    id = "st-origin",
                    coordinates = Coordinates(0.0, 0.0),
                    name = "Origin",
                    vehicleCount = 3,
                ),
            )

            val getDestFlow = GetTripDestinationFlowUseCase(locRepo)
            val getDestStationFlow = GetTripDestinationStationFlowUseCase(locRepo)
            val getOriginStationFlow = GetTripOriginStationFlowUseCase(locRepo)

            // User origin stream (coords), required by GetTripFlowUseCase / trip computation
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

            // Favorite flow starts false, we'll flip it later
            val favRepo = FavRepoFlowFake()
            val isFavorite = IsFavoriteDestinationFlowUseCase(favRepo)

            val vm =
                DestinationListViewModel(
                    getCurrentMobilityNetworkDetailsFlowUseCase = getDetails,
                    getCurrentMobilityNetworkStationListFlowUseCase = getStations,
                    refreshMobilityNetworkStatusUseCase = RefreshMobilityNetworkStatusUseCase(mobilityRepo, FakeEmptyAppStateRepository()),
                    setTripDestinationStationUseCase = SetTripDestinationStationUseCase(locRepo),
                    get20BestTripListUseCaseFlow = bestTripFlowUseCase,
                    getTripDestinationUseCase = getDestFlow,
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
            Dispatchers.resetMain()
        }
}
