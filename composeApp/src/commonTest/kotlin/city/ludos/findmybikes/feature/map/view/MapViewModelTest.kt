/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 23, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.map.view

import androidx.lifecycle.viewModelScope
import app.cash.turbine.test
import city.ludos.findmybikes.core.appstate.domain.usecase.GetTabSelectionFlowUseCase
import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection
import city.ludos.findmybikes.core.domain.favorite.entity.Favorite
import city.ludos.findmybikes.core.domain.favorite.repository.FavoriteRepositoryInterface
import city.ludos.findmybikes.core.domain.location.entity.Address
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.favorite.domain.usecase.IsFavoriteDestinationFlowUseCase
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.core.location.domain.usecase.GetTripDestinationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripDestinationStationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripOriginStationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripDestinationStationUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripDestinationUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripOriginStationUseCase
import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkDetails
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkDetailsFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkStationListFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetUserOriginFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.SetCurrentMobilityNetworkDetailsUseCase
import city.ludos.findmybikes.fake.core.appstate.data.repository.FakeEmptyAppStateRepository
import city.ludos.findmybikes.fake.core.location.data.repository.FakeEmptyLocationRepository
import city.ludos.findmybikes.fake.core.location.data.repository.FakeSuccessLocationRepository
import city.ludos.findmybikes.fake.core.mobility.data.repository.FakeSuccessMobilityRepository
import city.ludos.findmybikes.fake.core.mobility.domain.entity.dummyMobilityNetworkMultipleStations
import city.ludos.findmybikes.feature.map.domain.entity.CircleMarkerInfo
import city.ludos.findmybikes.feature.map.domain.usecase.GetMarkerStylingUseCase
import city.ludos.findmybikes.feature.map.domain.usecase.MarkerStyling
import city.ludos.findmybikes.feature.map.domain.usecase.MarkerStylingStrategy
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
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalCoroutinesApi::class, ExperimentalTime::class)
class MapViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // --- Simple test-local favorite repo that exposes a single, toggleable flow ---
    private class FavRepoFlowFake : FavoriteRepositoryInterface {
        private val fav = MutableStateFlow(false)

        override suspend fun addFavorite(
            mobilityNetworkId: String,
            favoriteDestination: TripStep.Destination,
        ) {
            fav.value = true
        }

        override fun isFavoriteDestination(
            mobilityNetworkId: String,
            destination: TripStep.Destination,
        ): Flow<Boolean> = fav

        override fun getFavoriteList(mobilityNetworkId: String): Flow<List<Favorite>> = MutableStateFlow(emptyList())
    }

    @Test
    fun `onMapReady populates origin styledMarkerList for light theme`() =
        runTest {
            val network = dummyMobilityNetworkMultipleStations()
            val repoMobility = FakeSuccessMobilityRepository(stationList = network.stationList)

            val getStatus = GetCurrentMobilityNetworkStationListFlowUseCase(repoMobility)
            val getDetails = GetCurrentMobilityNetworkDetailsFlowUseCase(repoMobility)

            val tripRepo = FakeEmptyLocationRepository()
            val getTripOrigin = GetTripOriginStationFlowUseCase(tripRepo)
            val getDestination = GetTripDestinationFlowUseCase(tripRepo)
            val getTripDestStation = GetTripDestinationStationFlowUseCase(tripRepo)

            val getUserOrigin = GetUserOriginFlowUseCase(FakeEmptyLocationRepository())

            val getTripFlow =
                GetTripFlowUseCase(
                    getUserOriginFlowUseCase = getUserOrigin,
                    getTripOriginStationFlowUseCase = getTripOrigin,
                    getTripDestinationStationFlowUseCase = getTripDestStation,
                    getTripDestinationFlowUseCase = getDestination,
                )

            val fakeStrategy =
                MarkerStylingStrategy { _, level ->
                    MarkerStyling(borderColorHex = "b-${level.name}", fillColorHex = "f-${level.name}")
                }
            val getMarkerStyling = GetMarkerStylingUseCase(fakeStrategy)
            val getTabSelection = GetTabSelectionFlowUseCase(FakeEmptyAppStateRepository(TabSelection.ORIGIN))

            val favRepo = FavRepoFlowFake()
            val isFavorite = IsFavoriteDestinationFlowUseCase(favRepo)

            val vm =
                MapViewModel(
                    getCurrentMobilityNetworkStationListFlowUseCase = getStatus,
                    getTripOriginStationFlowUseCase = getTripOrigin,
                    getTripDestinationFlowUseCase = getDestination,
                    getTripFlowUseCase = getTripFlow,
                    getMarkerStylingUseCase = getMarkerStyling,
                    getTabSelectionFlowUseCase = getTabSelection,
                    isFavoriteDestinationFlowUseCase = isFavorite,
                    getCurrentMobilityNetworkDetailsFlowUseCase = getDetails,
                )

            vm.onMapReady(isDarkTheme = false)
            advanceUntilIdle()

            val expected =
                listOf(
                    CircleMarkerInfo(Coordinates(3.0, 4.0), MarkerStyling("b-HIGH", "f-HIGH")),
                    CircleMarkerInfo(Coordinates(5.0, 6.0), MarkerStyling("b-LOW", "f-LOW")),
                    CircleMarkerInfo(Coordinates(7.0, 8.0), MarkerStyling("b-CRITICAL", "f-CRITICAL")),
                )
            assertEquals(expected, vm.uiState.value.circleMarkerInfoList)

            vm.viewModelScope.cancel()
        }

    @Test
    fun `onMapReady populates destination styledMarkerList for dark theme`() =
        runTest {
            val network = dummyMobilityNetworkMultipleStations()
            val repoMobility = FakeSuccessMobilityRepository(stationList = network.stationList)

            val getStatus = GetCurrentMobilityNetworkStationListFlowUseCase(repoMobility)
            val getDetails = GetCurrentMobilityNetworkDetailsFlowUseCase(repoMobility)

            val tripRepo = FakeEmptyLocationRepository()
            val getTripOrigin = GetTripOriginStationFlowUseCase(tripRepo)
            val getDestination = GetTripDestinationFlowUseCase(tripRepo)
            val getTripDestStation = GetTripDestinationStationFlowUseCase(tripRepo)
            val getUserOrigin = GetUserOriginFlowUseCase(FakeEmptyLocationRepository())

            val getTripFlow =
                GetTripFlowUseCase(
                    getUserOriginFlowUseCase = getUserOrigin,
                    getTripOriginStationFlowUseCase = getTripOrigin,
                    getTripDestinationStationFlowUseCase = getTripDestStation,
                    getTripDestinationFlowUseCase = getDestination,
                )

            val fakeStrategy =
                MarkerStylingStrategy { isDark, level ->
                    MarkerStyling(
                        borderColorHex = if (isDark) "dark-b-${level.name}" else "b-${level.name}",
                        fillColorHex = if (isDark) "dark-f-${level.name}" else "f-${level.name}",
                    )
                }
            val getMarkerStyling = GetMarkerStylingUseCase(fakeStrategy)
            val getTabSelection = GetTabSelectionFlowUseCase(FakeEmptyAppStateRepository(TabSelection.DESTINATION))

            val favRepo = FavRepoFlowFake()
            val isFavorite = IsFavoriteDestinationFlowUseCase(favRepo)

            val vm =
                MapViewModel(
                    getCurrentMobilityNetworkStationListFlowUseCase = getStatus,
                    getTripOriginStationFlowUseCase = getTripOrigin,
                    getTripDestinationFlowUseCase = getDestination,
                    getTripFlowUseCase = getTripFlow,
                    getMarkerStylingUseCase = getMarkerStyling,
                    getTabSelectionFlowUseCase = getTabSelection,
                    isFavoriteDestinationFlowUseCase = isFavorite,
                    getCurrentMobilityNetworkDetailsFlowUseCase = getDetails,
                )

            vm.onMapReady(isDarkTheme = true)
            advanceUntilIdle()

            val expected =
                listOf(
                    CircleMarkerInfo(Coordinates(3.0, 4.0), MarkerStyling("dark-b-HIGH", "dark-f-HIGH")),
                    CircleMarkerInfo(Coordinates(5.0, 6.0), MarkerStyling("dark-b-LOW", "dark-f-LOW")),
                    CircleMarkerInfo(Coordinates(7.0, 8.0), MarkerStyling("dark-b-CRITICAL", "dark-f-CRITICAL")),
                )
            assertEquals(expected, vm.uiState.value.circleMarkerInfoList)

            vm.viewModelScope.cancel()
        }

    @Test
    fun `init emits FrameUserAndCoordinates when first leg is defined on ORIGIN tab`() =
        runTest {
            val userCoordinates = Coordinates(12.34, 56.78)
            val userRepo = FakeSuccessLocationRepository(Result.success(userCoordinates))
            val getUserOrigin = GetUserOriginFlowUseCase(userRepo)

            // Seed an origin station so first leg is defined
            val tripRepo = FakeEmptyLocationRepository()
            SetTripOriginStationUseCase(tripRepo)(
                TripStep.OriginStationStep(
                    coordinates = userCoordinates,
                    id = "os-1",
                    name = "Origin",
                    vehicleCount = 3,
                ),
            )

            val repoMobility = FakeSuccessMobilityRepository(stationList = dummyMobilityNetworkMultipleStations().stationList)
            val getStatus = GetCurrentMobilityNetworkStationListFlowUseCase(repoMobility)
            val getDetails = GetCurrentMobilityNetworkDetailsFlowUseCase(repoMobility)

            val getTripOrigin = GetTripOriginStationFlowUseCase(tripRepo)
            val getDestStation = GetTripDestinationStationFlowUseCase(tripRepo)
            val getDestination = GetTripDestinationFlowUseCase(tripRepo)

            val getTripFlow =
                GetTripFlowUseCase(
                    getUserOriginFlowUseCase = getUserOrigin,
                    getTripOriginStationFlowUseCase = getTripOrigin,
                    getTripDestinationStationFlowUseCase = getDestStation,
                    getTripDestinationFlowUseCase = getDestination,
                )

            val getMarkerStyling = GetMarkerStylingUseCase(MarkerStylingStrategy { _, _ -> MarkerStyling("X", "Y") })
            val getTabSelection = GetTabSelectionFlowUseCase(FakeEmptyAppStateRepository(TabSelection.ORIGIN))

            val favRepo = FavRepoFlowFake()
            val isFavorite = IsFavoriteDestinationFlowUseCase(favRepo)

            val vm =
                MapViewModel(
                    getCurrentMobilityNetworkStationListFlowUseCase = getStatus,
                    getTripOriginStationFlowUseCase = getTripOrigin,
                    getTripDestinationFlowUseCase = getDestination,
                    getTripFlowUseCase = getTripFlow,
                    getMarkerStylingUseCase = getMarkerStyling,
                    getTabSelectionFlowUseCase = getTabSelection,
                    isFavoriteDestinationFlowUseCase = isFavorite,
                    getCurrentMobilityNetworkDetailsFlowUseCase = getDetails,
                )

            vm.uiEventChannel.test {
                val ev = awaitItem()
                assertTrue(ev is MapUiEvent.FrameUserAndCoordinates)
                assertEquals(userCoordinates, (ev as MapUiEvent.FrameUserAndCoordinates).toFrame)
                cancelAndIgnoreRemainingEvents()
            }

            vm.viewModelScope.cancel()
        }

    @Test
    fun `trip markers show three pins when originStation + destinationStation + destination`() =
        runTest {
            val userCoord = Coordinates(1.0, 2.0)
            val tripRepo = FakeEmptyLocationRepository()

            // Full trip
            SetTripOriginStationUseCase(tripRepo)(
                TripStep.OriginStationStep(userCoord, "os-1", "S1", 2),
            )
            SetTripDestinationStationUseCase(tripRepo)(
                TripStep.DestinationStationStep(userCoord, "ds-1", "S2", 3),
            )
            SetTripDestinationUseCase(tripRepo)(
                TripStep.Destination.DestinationAddress(userCoord, "MyDest", Address(houseNumber = "Addr")),
            )

            val getUserOrigin = GetUserOriginFlowUseCase(FakeSuccessLocationRepository(Result.success(userCoord)))
            val getOriginFlow = GetTripOriginStationFlowUseCase(tripRepo)
            val getDestStatFlow = GetTripDestinationStationFlowUseCase(tripRepo)
            val getDestFlow = GetTripDestinationFlowUseCase(tripRepo)

            val repoMobility = FakeSuccessMobilityRepository(stationList = dummyMobilityNetworkMultipleStations().stationList)
            val getStatus = GetCurrentMobilityNetworkStationListFlowUseCase(repoMobility)
            val getDetails = GetCurrentMobilityNetworkDetailsFlowUseCase(repoMobility)

            val getTripFlow =
                GetTripFlowUseCase(
                    getUserOriginFlowUseCase = getUserOrigin,
                    getTripOriginStationFlowUseCase = getOriginFlow,
                    getTripDestinationStationFlowUseCase = getDestStatFlow,
                    getTripDestinationFlowUseCase = getDestFlow,
                )

            val vm =
                MapViewModel(
                    getCurrentMobilityNetworkStationListFlowUseCase = getStatus,
                    getTripOriginStationFlowUseCase = getOriginFlow,
                    getTripDestinationFlowUseCase = getDestFlow,
                    getTripFlowUseCase = getTripFlow,
                    getMarkerStylingUseCase = GetMarkerStylingUseCase { _, _ -> MarkerStyling("X", "Y") },
                    getTabSelectionFlowUseCase = GetTabSelectionFlowUseCase(FakeEmptyAppStateRepository(TabSelection.ORIGIN)),
                    isFavoriteDestinationFlowUseCase = IsFavoriteDestinationFlowUseCase(FavRepoFlowFake()),
                    getCurrentMobilityNetworkDetailsFlowUseCase = getDetails,
                )

            advanceUntilIdle()

            val markers = vm.uiState.value.tripStepMarkerInfoList
            assertEquals(3, markers.size)
            assertEquals("files/icon_pin_a_black.png", markers[0].iconResourcePath)
            assertEquals("files/icon_pin_b_black.png", markers[1].iconResourcePath)
            // third leg destination (not favorite yet) → default icon
            assertEquals("files/icon_pin_search_black.png", markers[2].iconResourcePath)

            vm.viewModelScope.cancel()
        }

    @Test
    fun `destination pin uses favorite icon when destination is a favorite (initially true)`() =
        runTest {
            val user = Coordinates(1.0, 2.0)
            val tripRepo = FakeEmptyLocationRepository()

            // Full trip
            SetTripOriginStationUseCase(tripRepo)(TripStep.OriginStationStep(user, "os-1", "S1", 2))
            SetTripDestinationStationUseCase(tripRepo)(TripStep.DestinationStationStep(user, "ds-1", "S2", 3))
            val destination = TripStep.Destination.DestinationAddress(user, "FavDest", Address(houseNumber = "Addr"))
            SetTripDestinationUseCase(tripRepo)(destination)

            val userRepo = FakeSuccessLocationRepository(Result.success(user))
            val getUserOrigin = GetUserOriginFlowUseCase(userRepo)
            val getOriginFlow = GetTripOriginStationFlowUseCase(tripRepo)
            val getDestStatFlow = GetTripDestinationStationFlowUseCase(tripRepo)
            val getDestFlow = GetTripDestinationFlowUseCase(tripRepo)

            val repoMobility = FakeSuccessMobilityRepository(stationList = dummyMobilityNetworkMultipleStations().stationList)
            val getStatus = GetCurrentMobilityNetworkStationListFlowUseCase(repoMobility)
            val getDetails = GetCurrentMobilityNetworkDetailsFlowUseCase(repoMobility)

            val favRepo =
                FavRepoFlowFake().also {
                    // Make it favorite BEFORE building the VM so init path (first{...}) also sees it
                    it.addFavorite("any", destination)
                }
            val isFavorite = IsFavoriteDestinationFlowUseCase(favRepo)

            val getTripFlow =
                GetTripFlowUseCase(
                    getUserOriginFlowUseCase = getUserOrigin,
                    getTripOriginStationFlowUseCase = getOriginFlow,
                    getTripDestinationStationFlowUseCase = getDestStatFlow,
                    getTripDestinationFlowUseCase = getDestFlow,
                )

            val vm =
                MapViewModel(
                    getCurrentMobilityNetworkStationListFlowUseCase = getStatus,
                    getTripOriginStationFlowUseCase = getOriginFlow,
                    getTripDestinationFlowUseCase = getDestFlow,
                    getTripFlowUseCase = getTripFlow,
                    getMarkerStylingUseCase = GetMarkerStylingUseCase { _, _ -> MarkerStyling("X", "Y") },
                    getTabSelectionFlowUseCase = GetTabSelectionFlowUseCase(FakeEmptyAppStateRepository(TabSelection.ORIGIN)),
                    isFavoriteDestinationFlowUseCase = isFavorite,
                    getCurrentMobilityNetworkDetailsFlowUseCase = getDetails,
                )

            advanceUntilIdle()

            val markers = vm.uiState.value.tripStepMarkerInfoList
            assertEquals(3, markers.size)
            assertEquals("files/icon_pin_favorite_black.png", markers[2].iconResourcePath)

            vm.viewModelScope.cancel()
        }

    @Test
    fun `destination pin switches to favorite icon when destination becomes favorite later`() =
        runTest {
            val user = Coordinates(1.0, 2.0)
            val tripRepo = FakeEmptyLocationRepository()

            // Seed a full trip BEFORE constructing the VM
            SetTripOriginStationUseCase(tripRepo)(TripStep.OriginStationStep(user, "os-1", "S1", 2))
            SetTripDestinationStationUseCase(tripRepo)(TripStep.DestinationStationStep(user, "ds-1", "S2", 3))
            val destination = TripStep.Destination.DestinationAddress(user, "FavDest", Address(houseNumber = "Addr"))
            SetTripDestinationUseCase(tripRepo)(destination)

            val userRepo = FakeSuccessLocationRepository(Result.success(user))
            val getUserOrigin = GetUserOriginFlowUseCase(userRepo)
            val getOriginFlow = GetTripOriginStationFlowUseCase(tripRepo)
            val getDestStatFlow = GetTripDestinationStationFlowUseCase(tripRepo)
            val getDestFlow = GetTripDestinationFlowUseCase(tripRepo)

            val repoMobility = FakeSuccessMobilityRepository(stationList = dummyMobilityNetworkMultipleStations().stationList)
            // Ensure an active mobility network is set so favorite lookup has a network id
            val activeNet =
                MobilityNetworkDetails(
                    id = "net-1",
                    name = "Net 1",
                    location = Coordinates(0.0, 0.0),
                    city = "City",
                    country = "Country",
                )
            SetCurrentMobilityNetworkDetailsUseCase(repoMobility)(activeNet)

            val getStatus = GetCurrentMobilityNetworkStationListFlowUseCase(repoMobility)
            val getDetails = GetCurrentMobilityNetworkDetailsFlowUseCase(repoMobility)

            val favRepo = FavRepoFlowFake() // starts false
            val isFavorite = IsFavoriteDestinationFlowUseCase(favRepo)

            val getTripFlow =
                GetTripFlowUseCase(
                    getUserOriginFlowUseCase = getUserOrigin,
                    getTripOriginStationFlowUseCase = getOriginFlow,
                    getTripDestinationStationFlowUseCase = getDestStatFlow,
                    getTripDestinationFlowUseCase = getDestFlow,
                )

            val vm =
                MapViewModel(
                    getCurrentMobilityNetworkStationListFlowUseCase = getStatus,
                    getTripOriginStationFlowUseCase = getOriginFlow,
                    getTripDestinationFlowUseCase = getDestFlow,
                    getTripFlowUseCase = getTripFlow,
                    getMarkerStylingUseCase = GetMarkerStylingUseCase { _, _ -> MarkerStyling("X", "Y") },
                    getTabSelectionFlowUseCase = GetTabSelectionFlowUseCase(FakeEmptyAppStateRepository(TabSelection.ORIGIN)),
                    isFavoriteDestinationFlowUseCase = isFavorite,
                    getCurrentMobilityNetworkDetailsFlowUseCase = getDetails,
                )

            advanceUntilIdle()

            // Initially not favorite → default destination icon
            assertEquals(
                "files/icon_pin_search_black.png",
                vm.uiState.value.tripStepMarkerInfoList
                    .last()
                    .iconResourcePath,
            )

            // Flip to favorite using the active network id
            favRepo.addFavorite(activeNet.id, destination)
            advanceUntilIdle()

            assertEquals(
                "files/icon_pin_favorite_black.png",
                vm.uiState.value.tripStepMarkerInfoList
                    .last()
                    .iconResourcePath,
            )

            vm.viewModelScope.cancel()
        }
}
