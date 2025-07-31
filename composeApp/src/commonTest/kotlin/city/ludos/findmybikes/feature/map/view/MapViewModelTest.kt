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
            val getTabSelection =
                GetTabSelectionFlowUseCase(FakeEmptyAppStateRepository(TabSelection.ORIGIN))

            // <-- use backgroundScope here so stateIn is tied to the test lifecycle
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
                    getStatus,
                    getTripOrigin,
                    getTripDestStation,
                    getDestination,
                    getTripFlow,
                    getMarkerStyling,
                    getTabSelection,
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

            // cancel VM jobs so the test ends immediately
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
            val getTabSelection =
                GetTabSelectionFlowUseCase(FakeEmptyAppStateRepository(TabSelection.ORIGIN))

            // use the test's backgroundScope so stateIn can be cancelled automatically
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
                    getStatus,
                    getTripOrigin,
                    getTripDestStation,
                    getDestination,
                    getTripFlow,
                    getMarkerStyling,
                    getTabSelection,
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

            // cancel all MapViewModel coroutines so the test terminates cleanly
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
            val getTabSelection =
                GetTabSelectionFlowUseCase(FakeEmptyAppStateRepository(TabSelection.DESTINATION))

            // tie the trip‐flow stateIn to the test’s lifecycle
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
                    getStatus,
                    getTripOrigin,
                    getTripDestStation,
                    getDestination,
                    getTripFlow,
                    getMarkerStyling,
                    getTabSelection,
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

            // **tear down**: cancel all active VM coroutines so runTest can finish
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
            val getTabSelection =
                GetTabSelectionFlowUseCase(FakeEmptyAppStateRepository(TabSelection.DESTINATION))

            // tie the trip‐flow to this test's lifecycle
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
                    getStatus,
                    getTripOrigin,
                    getTripDestStation,
                    getDestination,
                    getTripFlow,
                    getMarkerStyling,
                    getTabSelection,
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

            // tear down coroutines so the test can finish immediately
            vm.viewModelScope.cancel()
        }

    @Test
    fun `init emits FrameUserAndCoordinates for a pre-set origin station when tab is ORIGIN`() =
        runTest {
            // arrange
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            // 1) prepare a fake repo that holds an origin station
            val userCoordinates = Coordinates(12.34, 56.78)
            val originStation =
                TripStep.OriginStation(
                    id = "os-1",
                    coordinates = userCoordinates,
                    name = "My Station",
                    vehicleCount = 3,
                )
            // this stub repo will back both the origin‐station flow and destination‐station flow
            val fakeRepo = FakeEmptyLocationRepository()
            // pre–set the origin
            SetTripOriginStationUseCase(fakeRepo)(originStation)

            // 2) set up all of MapViewModel’s dependencies
            val repoMobility = FakeSuccessMobilityRepository(status = dummyMobilityNetworkMultipleStations())
            val getStatus = GetMobilityNetworkStatusFlowUseCase(repoMobility)
            val getTripOrigin = GetTripOriginStationFlowUseCase(fakeRepo)
            val getTripDestStat = GetTripDestinationStationFlowUseCase(fakeRepo)
            val getDest = GetTripDestinationFlowUseCase(fakeRepo)
            val getUserOrigin = GetUserOriginFlowUseCase(fakeRepo)
            val fakeStyling = MarkerStylingStrategy { _, lvl -> MarkerStyling("b-${lvl.name}", "f-${lvl.name}") }
            val getStyling = GetMarkerStylingUseCase(fakeStyling)
            val getTabSel = GetTabSelectionFlowUseCase(FakeEmptyAppStateRepository(TabSelection.ORIGIN))
            // tie the TripFlow to this test’s backgroundScope so it auto-cancels
            val getTripFlow =
                GetTripFlowUseCase(
                    getUserOriginFlowUseCase = getUserOrigin,
                    getTripOriginStationFlowUseCase = getTripOrigin,
                    getTripDestinationStationFlowUseCase = getTripDestStat,
                    getTripDestinationFlowUseCase = getDest,
                    scope = backgroundScope,
                )

            // act
            val vm =
                MapViewModel(
                    getMobilityNetworkStatusFlowUseCase = getStatus,
                    getTripOriginStationFlowUseCase = getTripOrigin,
                    getTripDestinationFlowUseCase = getDest,
                    getTripFlowUseCase = getTripFlow,
                    getMarkerStylingUseCase = getStyling,
                    getTabSelectionFlowUseCase = getTabSel,
                    getTripDestinationStationFlowUseCase = getTripDestStat,
                )

            // assert: we should immediately get one FrameUserAndCoordinates event
            vm.uiEventChannel.test {
                val ev = awaitItem()
                assertTrue(ev is MapUiEvent.FrameUserAndCoordinates)
                assertEquals(userCoordinates, ev.toFrame)
                cancelAndIgnoreRemainingEvents()
            }

            Dispatchers.resetMain()
        }

    @Test
    fun `observeTrip maps only firstLeg arrival OriginStation to a single marker`() =
        runTest(dispatcher) {
            val userCoord = Coordinates(1.0, 2.0)
            // 1) trip repo: seed only an origin station
            val tripRepo = FakeEmptyLocationRepository()
            val originStation =
                TripStep.OriginStation(
                    coordinates = userCoord,
                    id = "os-1",
                    name = "Station1",
                    vehicleCount = 5,
                )
            SetTripOriginStationUseCase(tripRepo)(originStation)

            // 2) stub the user‐origin flow so combine() can run
            val userRepo = FakeSuccessLocationRepository(Result.success(userCoord))
            val getUserOrigin = GetUserOriginFlowUseCase(userRepo)

            // 3) build all four trip‐flows
            val getOriginFlow = GetTripOriginStationFlowUseCase(tripRepo)
            val getDestStatFlow = GetTripDestinationStationFlowUseCase(tripRepo)
            val getDestFlow = GetTripDestinationFlowUseCase(tripRepo)

            // Create a dedicated scope for the test
            val testScope = CoroutineScope(dispatcher + SupervisorJob())

            val tripFlow =
                GetTripFlowUseCase(
                    getUserOriginFlowUseCase = getUserOrigin,
                    getTripOriginStationFlowUseCase = getOriginFlow,
                    getTripDestinationStationFlowUseCase = getDestStatFlow,
                    getTripDestinationFlowUseCase = getDestFlow,
                    scope = testScope, // Use test scope instead of backgroundScope
                )

            // 4) wire up VM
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
                            MarkerStylingStrategy { _, _ ->
                                MarkerStyling("X", "Y")
                            },
                        ),
                    getTabSelectionFlowUseCase =
                        GetTabSelectionFlowUseCase(
                            FakeEmptyAppStateRepository(TabSelection.ORIGIN),
                        ),
                )

            advanceUntilIdle()

            val markers = vm.uiState.value.tripStepMarkerInfoList

            // Clean up before assertions
            vm.viewModelScope.cancel()
            testScope.cancel()

            // Now do assertions
            assertEquals(1, markers.size)
            assertEquals("files/icon_pin_a_black.png", markers.first().iconResourcePath)
        }

    @Test
    fun `observeTrip maps two markers when originStation and destinationStation are set`() =
        runTest(dispatcher) {
            val userCoord = Coordinates(1.0, 2.0)
            // seed both origin‐ and destination‐station
            val tripRepo = FakeEmptyLocationRepository()
            val originStation = TripStep.OriginStation(userCoord, "os-1", "S1", 2)
            val destStation = TripStep.DestinationStation(userCoord, "ds-1", "S2", 3)
            SetTripOriginStationUseCase(tripRepo)(originStation)
            SetTripDestinationStationUseCase(tripRepo)(destStation)

            // Create a proper user origin result
            val userRepo = FakeSuccessLocationRepository(Result.success(userCoord))
            val getUserOrigin = GetUserOriginFlowUseCase(userRepo)
            val getOriginFlow = GetTripOriginStationFlowUseCase(tripRepo)
            val getDestStatFlow = GetTripDestinationStationFlowUseCase(tripRepo)
            val getDestFlow = GetTripDestinationFlowUseCase(tripRepo)

            // Create a dedicated scope for the test that we can cancel
            val testScope = CoroutineScope(dispatcher + SupervisorJob())

            // Create GetTripFlowUseCase with our test scope
            val tripFlow =
                GetTripFlowUseCase(
                    getUserOriginFlowUseCase = getUserOrigin,
                    getTripOriginStationFlowUseCase = getOriginFlow,
                    getTripDestinationStationFlowUseCase = getDestStatFlow,
                    getTripDestinationFlowUseCase = getDestFlow,
                    scope = testScope,
                )

            // Create the ViewModel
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
                            MarkerStylingStrategy { _, _ ->
                                MarkerStyling("X", "Y")
                            },
                        ),
                    getTabSelectionFlowUseCase =
                        GetTabSelectionFlowUseCase(
                            FakeEmptyAppStateRepository(TabSelection.ORIGIN),
                        ),
                )

            // Give time for all flows to propagate
            advanceUntilIdle()

            val markers = vm.uiState.value.tripStepMarkerInfoList

            // Clean up everything before assertions
            vm.viewModelScope.cancel()
            testScope.cancel()

            // Now do assertions
            assertEquals(2, markers.size)
            assertEquals("files/icon_pin_a_black.png", markers[0].iconResourcePath)
            assertEquals("files/icon_pin_b_black.png", markers[1].iconResourcePath)
        }

    @Test
    fun `observeTrip maps three markers when full trip (originStation→destinationStation→destination)`() =
        runTest(dispatcher) {
            val userCoord = Coordinates(1.0, 2.0)
            // seed originStation, destStation and final destination
            val tripRepo = FakeEmptyLocationRepository()
            val originStation = TripStep.OriginStation(userCoord, "os-1", "S1", 2)
            val destStation = TripStep.DestinationStation(userCoord, "ds-1", "S2", 3)
            val destination = TripStep.Destination(userCoord, "MyDest", "Addr")
            SetTripOriginStationUseCase(tripRepo)(originStation)
            SetTripDestinationStationUseCase(tripRepo)(destStation)
            SetTripDestinationUseCase(tripRepo)(destination)

            // stub user origin
            val userRepo = FakeSuccessLocationRepository(Result.success(userCoord))
            val getUserOrigin = GetUserOriginFlowUseCase(userRepo)

            val getOriginFlow = GetTripOriginStationFlowUseCase(tripRepo)
            val getDestStatFlow = GetTripDestinationStationFlowUseCase(tripRepo)
            val getDestFlow = GetTripDestinationFlowUseCase(tripRepo)

            // Create a dedicated scope for the test
            val testScope = CoroutineScope(dispatcher + SupervisorJob())

            val tripFlow =
                GetTripFlowUseCase(
                    getUserOriginFlowUseCase = getUserOrigin,
                    getTripOriginStationFlowUseCase = getOriginFlow,
                    getTripDestinationStationFlowUseCase = getDestStatFlow,
                    getTripDestinationFlowUseCase = getDestFlow,
                    scope = testScope, // Use test scope instead of backgroundScope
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
                            MarkerStylingStrategy { _, _ ->
                                MarkerStyling("X", "Y")
                            },
                        ),
                    getTabSelectionFlowUseCase =
                        GetTabSelectionFlowUseCase(
                            FakeEmptyAppStateRepository(TabSelection.ORIGIN),
                        ),
                )

            advanceUntilIdle()

            val markers = vm.uiState.value.tripStepMarkerInfoList

            // Clean up before assertions
            vm.viewModelScope.cancel()
            testScope.cancel()

            // Now do assertions
            assertEquals(3, markers.size)
            assertEquals("files/icon_pin_a_black.png", markers[0].iconResourcePath) // origin
            assertEquals("files/icon_pin_b_black.png", markers[1].iconResourcePath) // destination station
            assertEquals("files/icon_pin_search_black.png", markers[2].iconResourcePath) // final destination
        }

    @Test
    fun `observeTripDestination sends FrameCoordinates when destination station and destination are set`() =
        runTest(dispatcher) {
            val destStationCoord = Coordinates(1.0, 2.0)
            val destinationCoord = Coordinates(3.0, 4.0)

            // Create repos with destination station and destination
            val tripRepo = FakeEmptyLocationRepository()
            val destStation = TripStep.DestinationStation(destStationCoord, "ds-1", "S2", 3)
            val destination = TripStep.Destination(destinationCoord, "MyDest", "Addr")
            SetTripDestinationStationUseCase(tripRepo)(destStation)
            SetTripDestinationUseCase(tripRepo)(destination)

            val userRepo = FakeSuccessLocationRepository()
            val getUserOrigin = GetUserOriginFlowUseCase(userRepo)
            val getOriginFlow = GetTripOriginStationFlowUseCase(tripRepo)
            val getDestStatFlow = GetTripDestinationStationFlowUseCase(tripRepo)
            val getDestFlow = GetTripDestinationFlowUseCase(tripRepo)

            // Create test scope
            val testScope = CoroutineScope(dispatcher + SupervisorJob())

            val tripFlow =
                GetTripFlowUseCase(
                    getUserOriginFlowUseCase = getUserOrigin,
                    getTripOriginStationFlowUseCase = getOriginFlow,
                    getTripDestinationStationFlowUseCase = getDestStatFlow,
                    getTripDestinationFlowUseCase = getDestFlow,
                    scope = testScope,
                )

            // Create ViewModel with DESTINATION tab selected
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
                            MarkerStylingStrategy { _, _ ->
                                MarkerStyling("X", "Y")
                            },
                        ),
                    getTabSelectionFlowUseCase =
                        GetTabSelectionFlowUseCase(
                            FakeEmptyAppStateRepository(TabSelection.DESTINATION), // DESTINATION tab selected
                        ),
                )

            // Collect UI events
            val events = mutableListOf<MapUiEvent>()
            val eventJob =
                launch {
                    vm.uiEventChannel.collect { event ->
                        events.add(event)
                    }
                }

            advanceUntilIdle()

            // Clean up
            vm.viewModelScope.cancel()
            testScope.cancel()
            eventJob.cancel()

            // Should have sent a FrameCoordinates event with both station and destination coordinates
            val frameCoordinatesEvents = events.filterIsInstance<MapUiEvent.FrameCoordinates>()
            assertTrue(frameCoordinatesEvents.isNotEmpty())

            val event = frameCoordinatesEvents.first()
            assertEquals(2, event.coordinateList.size)
            assertEquals(destStationCoord, event.coordinateList[0])
            assertEquals(destinationCoord, event.coordinateList[1])
        }

    @Test
    fun `observeTripDestination sends FrameUserAndCoordinates when only destination is set (no station)`() =
        runTest(dispatcher) {
            val userCoord = Coordinates(1.0, 2.0)
            val destinationCoord = Coordinates(3.0, 4.0)

            // Create repos with ONLY destination (no destination station)
            val tripRepo = FakeEmptyLocationRepository()
            val destination = TripStep.Destination(destinationCoord, "MyDest", "Addr")
            SetTripDestinationUseCase(tripRepo)(destination)
            // DO NOT set destination station

            val userRepo = FakeSuccessLocationRepository(Result.success(userCoord))
            val getUserOrigin = GetUserOriginFlowUseCase(userRepo)
            val getOriginFlow = GetTripOriginStationFlowUseCase(tripRepo)
            val getDestStatFlow = GetTripDestinationStationFlowUseCase(tripRepo)
            val getDestFlow = GetTripDestinationFlowUseCase(tripRepo)

            // Create test scope
            val testScope = CoroutineScope(dispatcher + SupervisorJob())

            val tripFlow =
                GetTripFlowUseCase(
                    getUserOriginFlowUseCase = getUserOrigin,
                    getTripOriginStationFlowUseCase = getOriginFlow,
                    getTripDestinationStationFlowUseCase = getDestStatFlow,
                    getTripDestinationFlowUseCase = getDestFlow,
                    scope = testScope,
                )

            // Create ViewModel with DESTINATION tab selected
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
                        GetMarkerStylingUseCase { _, _ ->
                            MarkerStyling("X", "Y")
                        },
                    getTabSelectionFlowUseCase =
                        GetTabSelectionFlowUseCase(
                            FakeEmptyAppStateRepository(TabSelection.DESTINATION), // DESTINATION tab selected
                        ),
                )

            // Collect UI events
            val events = mutableListOf<MapUiEvent>()
            val eventJob =
                launch {
                    vm.uiEventChannel.collect { event ->
                        events.add(event)
                    }
                }

            advanceUntilIdle()

            // Clean up
            vm.viewModelScope.cancel()
            testScope.cancel()
            eventJob.cancel()

            // Should have sent a FrameUserAndCoordinates event
            val frameUserAndCoordinatesEvents = events.filterIsInstance<MapUiEvent.FrameUserAndCoordinates>()
            assertTrue(frameUserAndCoordinatesEvents.isNotEmpty())

            val event = frameUserAndCoordinatesEvents.first()
            assertEquals(destinationCoord, event.toFrame)
        }

    @Test
    fun `sendCameraFramingEvent sends FrameCoordinates when DESTINATION tab selected and thirdLeg is defined`() =
        runTest(dispatcher) {
            val userCoord = Coordinates(1.0, 2.0)
            val originStationCoord = Coordinates(3.0, 4.0)
            val destStationCoord = Coordinates(5.0, 6.0)
            val destinationCoord = Coordinates(7.0, 8.0)

            // Create repos with full trip setup
            val tripRepo = FakeEmptyLocationRepository()
            val originStation = TripStep.OriginStation(originStationCoord, "os-1", "S1", 2)
            val destStation = TripStep.DestinationStation(destStationCoord, "ds-1", "S2", 3)
            val destination = TripStep.Destination(destinationCoord, "MyDest", "Addr")
            SetTripOriginStationUseCase(tripRepo)(originStation)
            SetTripDestinationStationUseCase(tripRepo)(destStation)
            SetTripDestinationUseCase(tripRepo)(destination)

            val userRepo = FakeSuccessLocationRepository(Result.success(userCoord))
            val getUserOrigin = GetUserOriginFlowUseCase(userRepo)
            val getOriginFlow = GetTripOriginStationFlowUseCase(tripRepo)
            val getDestStatFlow = GetTripDestinationStationFlowUseCase(tripRepo)
            val getDestFlow = GetTripDestinationFlowUseCase(tripRepo)

            // Create test scope
            val testScope = CoroutineScope(dispatcher + SupervisorJob())

            val tripFlow =
                GetTripFlowUseCase(
                    getUserOriginFlowUseCase = getUserOrigin,
                    getTripOriginStationFlowUseCase = getOriginFlow,
                    getTripDestinationStationFlowUseCase = getDestStatFlow,
                    getTripDestinationFlowUseCase = getDestFlow,
                    scope = testScope,
                )

            // Create a tab selection repository that we can control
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
                            MarkerStylingStrategy { _, _ ->
                                MarkerStyling("X", "Y")
                            },
                        ),
                    getTabSelectionFlowUseCase = GetTabSelectionFlowUseCase(tabRepo),
                )

            // Collect UI events
            val events = mutableListOf<MapUiEvent>()
            val eventJob =
                launch {
                    vm.uiEventChannel.collect { event ->
                        events.add(event)
                    }
                }

            advanceUntilIdle()
            events.clear() // Clear initial events

            // Now switch to DESTINATION tab
            tabRepo.setTabSelection(TabSelection.DESTINATION)
            advanceUntilIdle()

            // Clean up
            vm.viewModelScope.cancel()
            testScope.cancel()
            eventJob.cancel()

            // Should have sent a FrameCoordinates event with depart and arrival coordinates
            val frameCoordinatesEvents = events.filterIsInstance<MapUiEvent.FrameCoordinates>()
            assertTrue(frameCoordinatesEvents.isNotEmpty())

            val event = frameCoordinatesEvents.last()
            assertEquals(2, event.coordinateList.size)
            assertEquals(destStationCoord, event.coordinateList[0]) // tripLeg.depart (destination station)
            assertEquals(destinationCoord, event.coordinateList[1]) // tripLeg.arrival (final destination)
        }
}
