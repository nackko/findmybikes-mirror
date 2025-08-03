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
import city.ludos.findmybikes.core.domain.location.entity.Address
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.core.location.domain.usecase.GetTripDestinationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripDestinationStationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripOriginStationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripDestinationStationUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripDestinationUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripOriginStationUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetMobilityNetworkStatusFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetUserOriginFlowUseCase
import city.ludos.findmybikes.fake.core.appstate.data.repository.FakeEmptyAppStateRepository
import city.ludos.findmybikes.fake.core.location.data.repository.FakeEmptyLocationRepository
import city.ludos.findmybikes.fake.core.location.data.repository.FakeSuccessLocationRepository
import city.ludos.findmybikes.fake.core.mobility.data.repository.FakeSuccessMobilityRepository
import city.ludos.findmybikes.fake.core.mobility.domain.entity.dummyMobilityNetworkMultipleStations
import city.ludos.findmybikes.feature.map.domain.entity.CircleMarkerInfo
import city.ludos.findmybikes.feature.map.domain.usecase.GetMarkerStylingUseCase
import city.ludos.findmybikes.feature.map.domain.usecase.MarkerStyling
import city.ludos.findmybikes.feature.map.domain.usecase.MarkerStylingStrategy
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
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

@OptIn(ExperimentalCoroutinesApi::class)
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

    @Test
    fun `onMapReady populates origin styledMarkerList for light theme`() =
        runTest {
            // arrange
            val network = dummyMobilityNetworkMultipleStations()
            val repoMobility = FakeSuccessMobilityRepository(network)
            val getStatus = GetMobilityNetworkStatusFlowUseCase(repoMobility)

            val fakeLocationRepo = FakeEmptyLocationRepository()
            val getTripOrigin = GetTripOriginStationFlowUseCase(fakeLocationRepo)
            val getDestination = GetTripDestinationFlowUseCase(fakeLocationRepo)
            val getTripDestStation = GetTripDestinationStationFlowUseCase(fakeLocationRepo)
            val getUserOrigin = GetUserOriginFlowUseCase(fakeLocationRepo)

            val fakeStrategy =
                MarkerStylingStrategy { _, level ->
                    MarkerStyling(
                        borderColorHex = "b-${level.name}",
                        fillColorHex = "f-${level.name}",
                    )
                }
            val getMarkerStyling = GetMarkerStylingUseCase(fakeStrategy)
            val getTabSelection = GetTabSelectionFlowUseCase(FakeEmptyAppStateRepository(TabSelection.ORIGIN))

            val getTripFlow =
                GetTripFlowUseCase(
                    getUserOriginFlowUseCase = getUserOrigin,
                    getTripOriginStationFlowUseCase = getTripOrigin,
                    getTripDestinationStationFlowUseCase = getTripDestStation,
                    getTripDestinationFlowUseCase = getDestination,
                    scope = backgroundScope,
                )

            val vm =
                MapViewModel(
                    getMobilityNetworkStatusFlowUseCase = getStatus,
                    getTripOriginStationFlowUseCase = getTripOrigin,
                    getTripDestinationStationFlowUseCase = getTripDestStation,
                    getTripDestinationFlowUseCase = getDestination,
                    getTripFlowUseCase = getTripFlow,
                    getMarkerStylingUseCase = getMarkerStyling,
                    getTabSelectionFlowUseCase = getTabSelection,
                )

            // act
            vm.onMapReady(isDarkTheme = false)
            advanceUntilIdle()

            // assert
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
    fun `onMapReady populates origin styledMarkerList for dark theme`() =
        runTest {
            // arrange
            val network = dummyMobilityNetworkMultipleStations()
            val repoMobility = FakeSuccessMobilityRepository(network)
            val getStatus = GetMobilityNetworkStatusFlowUseCase(repoMobility)

            val fakeLocationRepo = FakeEmptyLocationRepository()
            val getTripOrigin = GetTripOriginStationFlowUseCase(fakeLocationRepo)
            val getDestination = GetTripDestinationFlowUseCase(fakeLocationRepo)
            val getTripDestStation = GetTripDestinationStationFlowUseCase(fakeLocationRepo)
            val getUserOrigin = GetUserOriginFlowUseCase(fakeLocationRepo)

            val fakeStrategy =
                MarkerStylingStrategy { isDark, level ->
                    MarkerStyling(
                        borderColorHex = if (isDark) "dark-b-${level.name}" else "b-${level.name}",
                        fillColorHex = if (isDark) "dark-f-${level.name}" else "f-${level.name}",
                    )
                }
            val getMarkerStyling = GetMarkerStylingUseCase(fakeStrategy)
            val getTabSelection = GetTabSelectionFlowUseCase(FakeEmptyAppStateRepository(TabSelection.ORIGIN))

            val getTripFlow =
                GetTripFlowUseCase(
                    getUserOriginFlowUseCase = getUserOrigin,
                    getTripOriginStationFlowUseCase = getTripOrigin,
                    getTripDestinationStationFlowUseCase = getTripDestStation,
                    getTripDestinationFlowUseCase = getDestination,
                    scope = backgroundScope,
                )

            val vm =
                MapViewModel(
                    getMobilityNetworkStatusFlowUseCase = getStatus,
                    getTripOriginStationFlowUseCase = getTripOrigin,
                    getTripDestinationStationFlowUseCase = getTripDestStation,
                    getTripDestinationFlowUseCase = getDestination,
                    getTripFlowUseCase = getTripFlow,
                    getMarkerStylingUseCase = getMarkerStyling,
                    getTabSelectionFlowUseCase = getTabSelection,
                )

            // act
            vm.onMapReady(isDarkTheme = true)
            advanceUntilIdle()

            // assert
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
    fun `onMapReady populates destination styledMarkerList for light theme`() =
        runTest {
            // arrange
            val network = dummyMobilityNetworkMultipleStations()
            val repoMobility = FakeSuccessMobilityRepository(network)
            val getStatus = GetMobilityNetworkStatusFlowUseCase(repoMobility)

            val fakeLocationRepo = FakeEmptyLocationRepository()
            val getTripOrigin = GetTripOriginStationFlowUseCase(fakeLocationRepo)
            val getDestination = GetTripDestinationFlowUseCase(fakeLocationRepo)
            val getTripDestStation = GetTripDestinationStationFlowUseCase(fakeLocationRepo)
            val getUserOrigin = GetUserOriginFlowUseCase(fakeLocationRepo)

            val fakeStrategy =
                MarkerStylingStrategy { _, level ->
                    MarkerStyling(
                        borderColorHex = "b-${level.name}",
                        fillColorHex = "f-${level.name}",
                    )
                }
            val getMarkerStyling = GetMarkerStylingUseCase(fakeStrategy)
            val getTabSelection = GetTabSelectionFlowUseCase(FakeEmptyAppStateRepository(TabSelection.DESTINATION))

            val getTripFlow =
                GetTripFlowUseCase(
                    getUserOriginFlowUseCase = getUserOrigin,
                    getTripOriginStationFlowUseCase = getTripOrigin,
                    getTripDestinationStationFlowUseCase = getTripDestStation,
                    getTripDestinationFlowUseCase = getDestination,
                    scope = backgroundScope,
                )

            val vm =
                MapViewModel(
                    getMobilityNetworkStatusFlowUseCase = getStatus,
                    getTripOriginStationFlowUseCase = getTripOrigin,
                    getTripDestinationStationFlowUseCase = getTripDestStation,
                    getTripDestinationFlowUseCase = getDestination,
                    getTripFlowUseCase = getTripFlow,
                    getMarkerStylingUseCase = getMarkerStyling,
                    getTabSelectionFlowUseCase = getTabSelection,
                )

            // act
            vm.onMapReady(isDarkTheme = false)
            advanceUntilIdle()

            // assert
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
            // arrange
            val network = dummyMobilityNetworkMultipleStations()
            val repoMobility = FakeSuccessMobilityRepository(network)
            val getStatus = GetMobilityNetworkStatusFlowUseCase(repoMobility)

            val fakeLocationRepo = FakeEmptyLocationRepository()
            val getTripOrigin = GetTripOriginStationFlowUseCase(fakeLocationRepo)
            val getDestination = GetTripDestinationFlowUseCase(fakeLocationRepo)
            val getTripDestStation = GetTripDestinationStationFlowUseCase(fakeLocationRepo)
            val getUserOrigin = GetUserOriginFlowUseCase(fakeLocationRepo)

            val fakeStrategy =
                MarkerStylingStrategy { isDark, level ->
                    MarkerStyling(
                        borderColorHex = if (isDark) "dark-b-${level.name}" else "b-${level.name}",
                        fillColorHex = if (isDark) "dark-f-${level.name}" else "f-${level.name}",
                    )
                }
            val getMarkerStyling = GetMarkerStylingUseCase(fakeStrategy)
            val getTabSelection = GetTabSelectionFlowUseCase(FakeEmptyAppStateRepository(TabSelection.DESTINATION))

            val getTripFlow =
                GetTripFlowUseCase(
                    getUserOriginFlowUseCase = getUserOrigin,
                    getTripOriginStationFlowUseCase = getTripOrigin,
                    getTripDestinationStationFlowUseCase = getTripDestStation,
                    getTripDestinationFlowUseCase = getDestination,
                    scope = backgroundScope,
                )

            val vm =
                MapViewModel(
                    getMobilityNetworkStatusFlowUseCase = getStatus,
                    getTripOriginStationFlowUseCase = getTripOrigin,
                    getTripDestinationStationFlowUseCase = getTripDestStation,
                    getTripDestinationFlowUseCase = getDestination,
                    getTripFlowUseCase = getTripFlow,
                    getMarkerStylingUseCase = getMarkerStyling,
                    getTabSelectionFlowUseCase = getTabSelection,
                )

            // act
            vm.onMapReady(isDarkTheme = true)
            advanceUntilIdle()

            // assert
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
    fun `init emits FrameUserAndCoordinates for a pre-set origin station when tab is ORIGIN`() =
        runTest {
            // prepare a user origin so first leg is defined
            val userCoordinates = Coordinates(12.34, 56.78)
            val userRepo = FakeSuccessLocationRepository(Result.success(userCoordinates))
            val getUserOrigin = GetUserOriginFlowUseCase(userRepo)

            // prepare trip repo with an origin station
            val tripRepo = FakeEmptyLocationRepository()
            val originStation =
                TripStep.OriginStation(
                    coordinates = userCoordinates,
                    id = "os-1",
                    name = "My Station",
                    vehicleCount = 3,
                )
            SetTripOriginStationUseCase(tripRepo)(originStation)

            // other dependencies
            val repoMobility = FakeSuccessMobilityRepository(status = dummyMobilityNetworkMultipleStations())
            val getStatus = GetMobilityNetworkStatusFlowUseCase(repoMobility)
            val getTripOrigin = GetTripOriginStationFlowUseCase(tripRepo)
            val getTripDestStat = GetTripDestinationStationFlowUseCase(tripRepo)
            val getDest = GetTripDestinationFlowUseCase(tripRepo)
            val fakeStyling = MarkerStylingStrategy { _, lvl -> MarkerStyling("b-${lvl.name}", "f-${lvl.name}") }
            val getStyling = GetMarkerStylingUseCase(fakeStyling)
            val getTabSel = GetTabSelectionFlowUseCase(FakeEmptyAppStateRepository(TabSelection.ORIGIN))

            val getTripFlow =
                GetTripFlowUseCase(
                    getUserOriginFlowUseCase = getUserOrigin,
                    getTripOriginStationFlowUseCase = getTripOrigin,
                    getTripDestinationStationFlowUseCase = getTripDestStat,
                    getTripDestinationFlowUseCase = getDest,
                    scope = backgroundScope,
                )

            val vm =
                MapViewModel(
                    getMobilityNetworkStatusFlowUseCase = getStatus,
                    getTripOriginStationFlowUseCase = getTripOrigin,
                    getTripDestinationStationFlowUseCase = getTripDestStat,
                    getTripDestinationFlowUseCase = getDest,
                    getTripFlowUseCase = getTripFlow,
                    getMarkerStylingUseCase = getStyling,
                    getTabSelectionFlowUseCase = getTabSel,
                )

            // assert: we should immediately get one FrameUserAndCoordinates event
            vm.uiEventChannel.test {
                val ev = awaitItem()
                assertTrue(ev is MapUiEvent.FrameUserAndCoordinates)
                assertEquals(userCoordinates, (ev as MapUiEvent.FrameUserAndCoordinates).toFrame)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `observeTrip maps only firstLeg arrival OriginStation to a single marker`() =
        runTest {
            val userCoord = Coordinates(1.0, 2.0)

            // trip repo: seed only an origin station
            val tripRepo = FakeEmptyLocationRepository()
            val originStation =
                TripStep.OriginStation(
                    coordinates = userCoord,
                    id = "os-1",
                    name = "Station1",
                    vehicleCount = 5,
                )
            SetTripOriginStationUseCase(tripRepo)(originStation)

            // stub the user-origin flow so combine can run
            val userRepo = FakeSuccessLocationRepository(Result.success(userCoord))
            val getUserOrigin = GetUserOriginFlowUseCase(userRepo)

            val getOriginFlow = GetTripOriginStationFlowUseCase(tripRepo)
            val getDestStatFlow = GetTripDestinationStationFlowUseCase(tripRepo)
            val getDestFlow = GetTripDestinationFlowUseCase(tripRepo)

            // dedicated scope for the trip flow
            val testScope = CoroutineScope(dispatcher + SupervisorJob())
            val tripFlow =
                GetTripFlowUseCase(
                    getUserOriginFlowUseCase = getUserOrigin,
                    getTripOriginStationFlowUseCase = getOriginFlow,
                    getTripDestinationStationFlowUseCase = getDestStatFlow,
                    getTripDestinationFlowUseCase = getDestFlow,
                    scope = testScope,
                )

            val vm =
                MapViewModel(
                    getMobilityNetworkStatusFlowUseCase =
                        GetMobilityNetworkStatusFlowUseCase(
                            FakeSuccessMobilityRepository(dummyMobilityNetworkMultipleStations()),
                        ),
                    getTripOriginStationFlowUseCase = getOriginFlow,
                    getTripDestinationStationFlowUseCase = getDestStatFlow,
                    getTripDestinationFlowUseCase = getDestFlow,
                    getTripFlowUseCase = tripFlow,
                    getMarkerStylingUseCase =
                        GetMarkerStylingUseCase(
                            MarkerStylingStrategy { _, _ -> MarkerStyling("X", "Y") },
                        ),
                    getTabSelectionFlowUseCase = GetTabSelectionFlowUseCase(FakeEmptyAppStateRepository(TabSelection.ORIGIN)),
                )

            advanceUntilIdle()

            val markers = vm.uiState.value.tripStepMarkerInfoList

            vm.viewModelScope.cancel()
            testScope.cancel()

            assertEquals(1, markers.size)
            assertEquals("files/icon_pin_a_black.png", markers.first().iconResourcePath)
        }

    @Test
    fun `observeTrip maps two markers when originStation and destinationStation are set`() =
        runTest {
            val userCoord = Coordinates(1.0, 2.0)

            // seed both origin and destination station
            val tripRepo = FakeEmptyLocationRepository()
            val originStation = TripStep.OriginStation(userCoord, "os-1", "S1", 2)
            val destStation = TripStep.DestinationStation(userCoord, "ds-1", "S2", 3)
            SetTripOriginStationUseCase(tripRepo)(originStation)
            SetTripDestinationStationUseCase(tripRepo)(destStation)

            val userRepo = FakeSuccessLocationRepository(Result.success(userCoord))
            val getUserOrigin = GetUserOriginFlowUseCase(userRepo)
            val getOriginFlow = GetTripOriginStationFlowUseCase(tripRepo)
            val getDestStatFlow = GetTripDestinationStationFlowUseCase(tripRepo)
            val getDestFlow = GetTripDestinationFlowUseCase(tripRepo)

            val testScope = CoroutineScope(dispatcher + SupervisorJob())
            val tripFlow =
                GetTripFlowUseCase(
                    getUserOriginFlowUseCase = getUserOrigin,
                    getTripOriginStationFlowUseCase = getOriginFlow,
                    getTripDestinationStationFlowUseCase = getDestStatFlow,
                    getTripDestinationFlowUseCase = getDestFlow,
                    scope = testScope,
                )

            val vm =
                MapViewModel(
                    getMobilityNetworkStatusFlowUseCase =
                        GetMobilityNetworkStatusFlowUseCase(
                            FakeSuccessMobilityRepository(dummyMobilityNetworkMultipleStations()),
                        ),
                    getTripOriginStationFlowUseCase = getOriginFlow,
                    getTripDestinationStationFlowUseCase = getDestStatFlow,
                    getTripDestinationFlowUseCase = getDestFlow,
                    getTripFlowUseCase = tripFlow,
                    getMarkerStylingUseCase =
                        GetMarkerStylingUseCase(
                            MarkerStylingStrategy { _, _ -> MarkerStyling("X", "Y") },
                        ),
                    getTabSelectionFlowUseCase = GetTabSelectionFlowUseCase(FakeEmptyAppStateRepository(TabSelection.ORIGIN)),
                )

            advanceUntilIdle()

            val markers = vm.uiState.value.tripStepMarkerInfoList

            vm.viewModelScope.cancel()
            testScope.cancel()

            assertEquals(2, markers.size)
            assertEquals("files/icon_pin_a_black.png", markers[0].iconResourcePath)
            assertEquals("files/icon_pin_b_black.png", markers[1].iconResourcePath)
        }

    @Test
    fun `observeTrip maps three markers when full trip (originStation→destinationStation→destination)`() =
        runTest {
            val userCoord = Coordinates(1.0, 2.0)

            // seed full trip: origin station, destination station, final destination
            val tripRepo = FakeEmptyLocationRepository()
            val originStation = TripStep.OriginStation(userCoord, "os-1", "S1", 2)
            val destStation = TripStep.DestinationStation(userCoord, "ds-1", "S2", 3)
            val destination = TripStep.Destination(userCoord, "MyDest", Address(houseNumber = "Addr"))
            SetTripOriginStationUseCase(tripRepo)(originStation)
            SetTripDestinationStationUseCase(tripRepo)(destStation)
            SetTripDestinationUseCase(tripRepo)(destination)

            val userRepo = FakeSuccessLocationRepository(Result.success(userCoord))
            val getUserOrigin = GetUserOriginFlowUseCase(userRepo)
            val getOriginFlow = GetTripOriginStationFlowUseCase(tripRepo)
            val getDestStatFlow = GetTripDestinationStationFlowUseCase(tripRepo)
            val getDestFlow = GetTripDestinationFlowUseCase(tripRepo)

            val testScope = CoroutineScope(dispatcher + SupervisorJob())
            val tripFlow =
                GetTripFlowUseCase(
                    getUserOriginFlowUseCase = getUserOrigin,
                    getTripOriginStationFlowUseCase = getOriginFlow,
                    getTripDestinationStationFlowUseCase = getDestStatFlow,
                    getTripDestinationFlowUseCase = getDestFlow,
                    scope = testScope,
                )

            val vm =
                MapViewModel(
                    getMobilityNetworkStatusFlowUseCase =
                        GetMobilityNetworkStatusFlowUseCase(
                            FakeSuccessMobilityRepository(dummyMobilityNetworkMultipleStations()),
                        ),
                    getTripOriginStationFlowUseCase = getOriginFlow,
                    getTripDestinationStationFlowUseCase = getDestStatFlow,
                    getTripDestinationFlowUseCase = getDestFlow,
                    getTripFlowUseCase = tripFlow,
                    getMarkerStylingUseCase =
                        GetMarkerStylingUseCase(
                            MarkerStylingStrategy { _, _ -> MarkerStyling("X", "Y") },
                        ),
                    getTabSelectionFlowUseCase = GetTabSelectionFlowUseCase(FakeEmptyAppStateRepository(TabSelection.ORIGIN)),
                )

            advanceUntilIdle()

            val markers = vm.uiState.value.tripStepMarkerInfoList

            vm.viewModelScope.cancel()
            testScope.cancel()

            assertEquals(3, markers.size)
            assertEquals("files/icon_pin_a_black.png", markers[0].iconResourcePath) // origin
            assertEquals("files/icon_pin_b_black.png", markers[1].iconResourcePath) // destination station
            assertEquals("files/icon_pin_search_black.png", markers[2].iconResourcePath) // final destination
        }

    @Test
    fun `observeTripDestination sends FrameCoordinates when destination station and destination are set`() =
        runTest {
            val destStationCoord = Coordinates(1.0, 2.0)
            val destinationCoord = Coordinates(3.0, 4.0)

            // Create repos with destination station and destination
            val tripRepo = FakeEmptyLocationRepository()
            val destStation = TripStep.DestinationStation(destStationCoord, "ds-1", "S2", 3)
            val destination = TripStep.Destination(destinationCoord, "MyDest", Address(houseNumber = "Addr"))
            SetTripDestinationStationUseCase(tripRepo)(destStation)
            SetTripDestinationUseCase(tripRepo)(destination)

            val userRepo = FakeSuccessLocationRepository(Result.success(Coordinates(0.0, 0.0)))
            val getUserOrigin = GetUserOriginFlowUseCase(userRepo)
            val getOriginFlow = GetTripOriginStationFlowUseCase(tripRepo)
            val getDestStatFlow = GetTripDestinationStationFlowUseCase(tripRepo)
            val getDestFlow = GetTripDestinationFlowUseCase(tripRepo)

            val testScope = CoroutineScope(dispatcher + SupervisorJob())
            val tripFlow =
                GetTripFlowUseCase(
                    getUserOriginFlowUseCase = getUserOrigin,
                    getTripOriginStationFlowUseCase = getOriginFlow,
                    getTripDestinationStationFlowUseCase = getDestStatFlow,
                    getTripDestinationFlowUseCase = getDestFlow,
                    scope = testScope,
                )

            val vm =
                MapViewModel(
                    getMobilityNetworkStatusFlowUseCase =
                        GetMobilityNetworkStatusFlowUseCase(
                            FakeSuccessMobilityRepository(dummyMobilityNetworkMultipleStations()),
                        ),
                    getTripOriginStationFlowUseCase = getOriginFlow,
                    getTripDestinationStationFlowUseCase = getDestStatFlow,
                    getTripDestinationFlowUseCase = getDestFlow,
                    getTripFlowUseCase = tripFlow,
                    getMarkerStylingUseCase =
                        GetMarkerStylingUseCase(
                            MarkerStylingStrategy { _, _ -> MarkerStyling("X", "Y") },
                        ),
                    getTabSelectionFlowUseCase =
                        GetTabSelectionFlowUseCase(
                            FakeEmptyAppStateRepository(TabSelection.DESTINATION),
                        ),
                )

            // Collect UI events
            val events = mutableListOf<MapUiEvent>()
            val eventJob = launch { vm.uiEventChannel.collect { events.add(it) } }

            advanceUntilIdle()

            vm.viewModelScope.cancel()
            testScope.cancel()
            eventJob.cancel()

            val frameCoordinatesEvents = events.filterIsInstance<MapUiEvent.FrameCoordinates>()
            assertTrue(frameCoordinatesEvents.isNotEmpty())

            val event = frameCoordinatesEvents.first()
            assertEquals(2, event.coordinateList.size)
            assertEquals(destStationCoord, event.coordinateList[0])
            assertEquals(destinationCoord, event.coordinateList[1])
        }

    @Test
    fun `observeTripDestination sends FrameUserAndCoordinates when only destination is set (no station)`() =
        runTest {
            val userCoord = Coordinates(1.0, 2.0)
            val destinationCoord = Coordinates(3.0, 4.0)

            // Create repos with ONLY destination (no destination station)
            val tripRepo = FakeEmptyLocationRepository()
            val destination = TripStep.Destination(destinationCoord, "MyDest", Address(houseNumber = "Addr"))
            SetTripDestinationUseCase(tripRepo)(destination)

            val userRepo = FakeSuccessLocationRepository(Result.success(userCoord))
            val getUserOrigin = GetUserOriginFlowUseCase(userRepo)
            val getOriginFlow = GetTripOriginStationFlowUseCase(tripRepo)
            val getDestStatFlow = GetTripDestinationStationFlowUseCase(tripRepo)
            val getDestFlow = GetTripDestinationFlowUseCase(tripRepo)

            val testScope = CoroutineScope(dispatcher + SupervisorJob())
            val tripFlow =
                GetTripFlowUseCase(
                    getUserOriginFlowUseCase = getUserOrigin,
                    getTripOriginStationFlowUseCase = getOriginFlow,
                    getTripDestinationStationFlowUseCase = getDestStatFlow,
                    getTripDestinationFlowUseCase = getDestFlow,
                    scope = testScope,
                )

            val vm =
                MapViewModel(
                    getMobilityNetworkStatusFlowUseCase =
                        GetMobilityNetworkStatusFlowUseCase(
                            FakeSuccessMobilityRepository(dummyMobilityNetworkMultipleStations()),
                        ),
                    getTripOriginStationFlowUseCase = getOriginFlow,
                    getTripDestinationStationFlowUseCase = getDestStatFlow,
                    getTripDestinationFlowUseCase = getDestFlow,
                    getTripFlowUseCase = tripFlow,
                    getMarkerStylingUseCase = GetMarkerStylingUseCase { _, _ -> MarkerStyling("X", "Y") },
                    getTabSelectionFlowUseCase =
                        GetTabSelectionFlowUseCase(
                            FakeEmptyAppStateRepository(TabSelection.DESTINATION),
                        ),
                )

            val events = mutableListOf<MapUiEvent>()
            val eventJob = launch { vm.uiEventChannel.collect { events.add(it) } }

            advanceUntilIdle()

            vm.viewModelScope.cancel()
            testScope.cancel()
            eventJob.cancel()

            val frameUserAndCoordinatesEvents = events.filterIsInstance<MapUiEvent.FrameUserAndCoordinates>()
            assertTrue(frameUserAndCoordinatesEvents.isNotEmpty())

            val event = frameUserAndCoordinatesEvents.first()
            assertEquals(destinationCoord, event.toFrame)
        }

    @Test
    fun `sendCameraFramingEvent sends FrameCoordinates when DESTINATION tab selected and thirdLeg is defined`() =
        runTest {
            val userCoord = Coordinates(1.0, 2.0)
            val originStationCoord = Coordinates(3.0, 4.0)
            val destStationCoord = Coordinates(5.0, 6.0)
            val destinationCoord = Coordinates(7.0, 8.0)

            // full trip setup
            val tripRepo = FakeEmptyLocationRepository()
            val originStation = TripStep.OriginStation(originStationCoord, "os-1", "S1", 2)
            val destStation = TripStep.DestinationStation(destStationCoord, "ds-1", "S2", 3)
            val destination = TripStep.Destination(destinationCoord, "MyDest", Address(houseNumber = "Addr"))
            SetTripOriginStationUseCase(tripRepo)(originStation)
            SetTripDestinationStationUseCase(tripRepo)(destStation)
            SetTripDestinationUseCase(tripRepo)(destination)

            val userRepo = FakeSuccessLocationRepository(Result.success(userCoord))
            val getUserOrigin = GetUserOriginFlowUseCase(userRepo)
            val getOriginFlow = GetTripOriginStationFlowUseCase(tripRepo)
            val getDestStatFlow = GetTripDestinationStationFlowUseCase(tripRepo)
            val getDestFlow = GetTripDestinationFlowUseCase(tripRepo)

            val testScope = CoroutineScope(dispatcher + SupervisorJob())
            val tripFlow =
                GetTripFlowUseCase(
                    getUserOriginFlowUseCase = getUserOrigin,
                    getTripOriginStationFlowUseCase = getOriginFlow,
                    getTripDestinationStationFlowUseCase = getDestStatFlow,
                    getTripDestinationFlowUseCase = getDestFlow,
                    scope = testScope,
                )

            val tabRepo = FakeEmptyAppStateRepository(TabSelection.ORIGIN)

            val vm =
                MapViewModel(
                    getMobilityNetworkStatusFlowUseCase =
                        GetMobilityNetworkStatusFlowUseCase(
                            FakeSuccessMobilityRepository(dummyMobilityNetworkMultipleStations()),
                        ),
                    getTripOriginStationFlowUseCase = getOriginFlow,
                    getTripDestinationStationFlowUseCase = getDestStatFlow,
                    getTripDestinationFlowUseCase = getDestFlow,
                    getTripFlowUseCase = tripFlow,
                    getMarkerStylingUseCase =
                        GetMarkerStylingUseCase(
                            MarkerStylingStrategy { _, _ -> MarkerStyling("X", "Y") },
                        ),
                    getTabSelectionFlowUseCase = GetTabSelectionFlowUseCase(tabRepo),
                )

            val events = mutableListOf<MapUiEvent>()
            val eventJob = launch { vm.uiEventChannel.collect { events.add(it) } }

            advanceUntilIdle()
            events.clear()

            // switch to DESTINATION tab
            tabRepo.setTabSelection(TabSelection.DESTINATION)
            advanceUntilIdle()

            vm.viewModelScope.cancel()
            testScope.cancel()
            eventJob.cancel()

            val frameCoordinatesEvents = events.filterIsInstance<MapUiEvent.FrameCoordinates>()
            assertTrue(frameCoordinatesEvents.isNotEmpty())

            val event = frameCoordinatesEvents.last()
            assertEquals(2, event.coordinateList.size)
            assertEquals(destStationCoord, event.coordinateList[0])
            assertEquals(destinationCoord, event.coordinateList[1])
        }
}
