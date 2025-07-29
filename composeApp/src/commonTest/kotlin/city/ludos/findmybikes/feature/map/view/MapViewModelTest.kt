/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 23, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.map.view

import city.ludos.findmybikes.core.appstate.domain.usecase.GetTabSelectionFlowUseCase
import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.location.domain.usecase.GetTripDestinationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripOriginStationFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetMobilityNetworkStatusFlowUseCase
import city.ludos.findmybikes.fake.core.appstate.data.repository.FakeEmptyAppStateRepository
import city.ludos.findmybikes.fake.core.location.data.repository.FakeEmptyLocationRepository
import city.ludos.findmybikes.fake.core.mobility.data.repository.FakeSuccessMobilityRepository
import city.ludos.findmybikes.fake.core.mobility.domain.entity.dummyMobilityNetworkMultipleStations
import city.ludos.findmybikes.feature.map.domain.entity.MarkerLocationAndStyle
import city.ludos.findmybikes.feature.map.domain.usecase.GetMarkerStylingUseCase
import city.ludos.findmybikes.feature.map.domain.usecase.MarkerStyling
import city.ludos.findmybikes.feature.map.domain.usecase.MarkerStylingStrategy
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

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

            // stub flows as always null
            val fakeLocationRepo = FakeEmptyLocationRepository()
            val getTripOrigin = GetTripOriginStationFlowUseCase(fakeLocationRepo)
            val getDestination = GetTripDestinationFlowUseCase(fakeLocationRepo)

            val fakeStrategy =
                MarkerStylingStrategy { _, level ->
                    MarkerStyling(
                        borderColorHex = "b-${level.name}",
                        fillColorHex = "f-${level.name}",
                    )
                }
            val getMarkerStyling = GetMarkerStylingUseCase(fakeStrategy)
            val getTabSelection =
                GetTabSelectionFlowUseCase(
                    FakeEmptyAppStateRepository(TabSelection.ORIGIN),
                )

            val vm =
                MapViewModel(
                    getStatus,
                    getTripOrigin,
                    getDestination,
                    getMarkerStyling,
                    getTabSelection,
                )

            // act
            vm.onMapReady(isDarkTheme = false)
            advanceUntilIdle()

            // assert
            val expected =
                listOf(
                    MarkerLocationAndStyle(
                        location = Coordinates(3.0, 4.0),
                        style = MarkerStyling("b-HIGH", "f-HIGH"),
                    ),
                    MarkerLocationAndStyle(
                        location = Coordinates(5.0, 6.0),
                        style = MarkerStyling("b-LOW", "f-LOW"),
                    ),
                    MarkerLocationAndStyle(
                        location = Coordinates(7.0, 8.0),
                        style = MarkerStyling("b-CRITICAL", "f-CRITICAL"),
                    ),
                )
            assertEquals(expected, vm.uiState.value.styledMarkerList)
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

            val fakeStrategy =
                MarkerStylingStrategy { isDark, level ->
                    MarkerStyling(
                        borderColorHex = if (isDark) "dark-b-${level.name}" else "b-${level.name}",
                        fillColorHex = if (isDark) "dark-f-${level.name}" else "f-${level.name}",
                    )
                }
            val getMarkerStyling = GetMarkerStylingUseCase(fakeStrategy)
            val getTabSelection =
                GetTabSelectionFlowUseCase(
                    FakeEmptyAppStateRepository(TabSelection.ORIGIN),
                )

            val vm =
                MapViewModel(
                    getStatus,
                    getTripOrigin,
                    getDestination,
                    getMarkerStyling,
                    getTabSelection,
                )

            // act
            vm.onMapReady(isDarkTheme = true)
            advanceUntilIdle()

            // assert
            val expected =
                listOf(
                    MarkerLocationAndStyle(
                        location = Coordinates(3.0, 4.0),
                        style = MarkerStyling("dark-b-HIGH", "dark-f-HIGH"),
                    ),
                    MarkerLocationAndStyle(
                        location = Coordinates(5.0, 6.0),
                        style = MarkerStyling("dark-b-LOW", "dark-f-LOW"),
                    ),
                    MarkerLocationAndStyle(
                        location = Coordinates(7.0, 8.0),
                        style = MarkerStyling("dark-b-CRITICAL", "dark-f-CRITICAL"),
                    ),
                )
            assertEquals(expected, vm.uiState.value.styledMarkerList)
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

            val fakeStrategy =
                MarkerStylingStrategy { _, level ->
                    MarkerStyling(
                        borderColorHex = "b-${level.name}",
                        fillColorHex = "f-${level.name}",
                    )
                }
            val getMarkerStyling = GetMarkerStylingUseCase(fakeStrategy)
            val getTabSelection =
                GetTabSelectionFlowUseCase(
                    FakeEmptyAppStateRepository(TabSelection.DESTINATION),
                )

            val vm =
                MapViewModel(
                    getStatus,
                    getTripOrigin,
                    getDestination,
                    getMarkerStyling,
                    getTabSelection,
                )

            // act
            vm.onMapReady(isDarkTheme = false)
            advanceUntilIdle()

            // assert
            val expected =
                listOf(
                    MarkerLocationAndStyle(
                        location = Coordinates(3.0, 4.0),
                        style = MarkerStyling("b-HIGH", "f-HIGH"),
                    ),
                    MarkerLocationAndStyle(
                        location = Coordinates(5.0, 6.0),
                        style = MarkerStyling("b-LOW", "f-LOW"),
                    ),
                    MarkerLocationAndStyle(
                        location = Coordinates(7.0, 8.0),
                        style = MarkerStyling("b-CRITICAL", "f-CRITICAL"),
                    ),
                )
            assertEquals(expected, vm.uiState.value.styledMarkerList)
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

            val fakeStrategy =
                MarkerStylingStrategy { isDark, level ->
                    MarkerStyling(
                        borderColorHex = if (isDark) "dark-b-${level.name}" else "b-${level.name}",
                        fillColorHex = if (isDark) "dark-f-${level.name}" else "f-${level.name}",
                    )
                }
            val getMarkerStyling = GetMarkerStylingUseCase(fakeStrategy)
            val getTabSelection =
                GetTabSelectionFlowUseCase(
                    FakeEmptyAppStateRepository(TabSelection.DESTINATION),
                )

            val vm =
                MapViewModel(
                    getStatus,
                    getTripOrigin,
                    getDestination,
                    getMarkerStyling,
                    getTabSelection,
                )

            // act
            vm.onMapReady(isDarkTheme = true)
            advanceUntilIdle()

            // assert
            val expected =
                listOf(
                    MarkerLocationAndStyle(
                        location = Coordinates(3.0, 4.0),
                        style = MarkerStyling("dark-b-HIGH", "dark-f-HIGH"),
                    ),
                    MarkerLocationAndStyle(
                        location = Coordinates(5.0, 6.0),
                        style = MarkerStyling("dark-b-LOW", "dark-f-LOW"),
                    ),
                    MarkerLocationAndStyle(
                        location = Coordinates(7.0, 8.0),
                        style = MarkerStyling("dark-b-CRITICAL", "dark-f-CRITICAL"),
                    ),
                )
            assertEquals(expected, vm.uiState.value.styledMarkerList)
        }
}
