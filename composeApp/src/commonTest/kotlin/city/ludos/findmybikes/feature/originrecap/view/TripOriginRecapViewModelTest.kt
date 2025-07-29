/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 28, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.originrecap.view

import androidx.compose.ui.graphics.Color
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.core.location.domain.usecase.GetTripOriginStationFlowUseCase
import city.ludos.findmybikes.fake.core.location.data.repository.FakeEmptyLocationRepository
import city.ludos.findmybikes.fake.feature.triporigin.data.fakeTripOriginRecapStylingStrategy
import city.ludos.findmybikes.feature.originlist.domain.entity.AvailabilityLevel
import city.ludos.findmybikes.feature.originrecap.domain.usecase.GetTripOriginRecapStylingUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class TripOriginRecapViewModelTest {
    @Test
    fun `initial ui state is loading with defaults`() =
        runTest {
            // Arrange: Test dispatcher as Main
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            // Use a fake repo that starts with no TripOrigin
            val locationRepo = FakeEmptyLocationRepository(initialTripOrigin = null)
            val getTripOriginFlow = GetTripOriginStationFlowUseCase(locationRepo)

            // Stub styling to any map (won't be used before emission)
            val stylingStrategy =
                fakeTripOriginRecapStylingStrategy(
                    mapOf(
                        AvailabilityLevel.CRITICAL to Color.Red,
                        AvailabilityLevel.LOW to Color.Green,
                        AvailabilityLevel.HIGH to Color.Blue,
                    ),
                )
            val stylingUseCase = GetTripOriginRecapStylingUseCase(stylingStrategy)

            // Act: create the ViewModel
            val vm =
                OriginRecapViewModel(
                    getTripOriginStationFlowUseCase = getTripOriginFlow,
                    getTripOriginRecapStylingUseCase = stylingUseCase,
                )

            // Let init subscription run
            advanceUntilIdle()

            // Assert: still loading, defaults unchanged
            val ui = vm.uiState.value
            assertTrue(ui.isProgressIndicatorVisible, "Should start in loading state")
            assertEquals("", ui.name, "Name should be empty initially")
            assertEquals(0, ui.vehicleCount, "Vehicle count should be zero initially")
            assertEquals(Color.Black, ui.vehicleCountColor, "Default color should be Black")

            Dispatchers.resetMain()
        }

    @Test
    fun `ui state updates when TripOrigin is emitted`() =
        runTest {
            // Arrange: Test dispatcher as Main
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            // Prepare a fake repo and a TripOrigin
            val origin =
                TripStep.OriginStation(
                    id = "st-42",
                    coordinates = Coordinates(1.23, 4.56),
                    name = "Test Station",
                    vehicleCount = 3,
                )
            val locationRepo = FakeEmptyLocationRepository(initialTripOrigin = null)
            val getTripOriginFlow = GetTripOriginStationFlowUseCase(locationRepo)

            // Stub styling so LOW → Purple
            val stylingStrategy =
                fakeTripOriginRecapStylingStrategy(
                    mapOf(AvailabilityLevel.LOW to Color.Magenta),
                )
            val stylingUseCase = GetTripOriginRecapStylingUseCase(stylingStrategy)

            // Create VM
            val vm =
                OriginRecapViewModel(
                    getTripOriginStationFlowUseCase = getTripOriginFlow,
                    getTripOriginRecapStylingUseCase = stylingUseCase,
                )

            // Flush init
            advanceUntilIdle()

            // Pre‑condition: still loading
            assertTrue(vm.uiState.value.isProgressIndicatorVisible)

            // Act: emit the TripOrigin
            locationRepo.setTripOriginStation(origin)
            advanceUntilIdle()

            // Assert: state reflects the emitted origin
            val ui = vm.uiState.value
            assertFalse(ui.isProgressIndicatorVisible, "Should stop loading after origin arrives")
            assertEquals("Test Station", ui.name)
            assertEquals(3, ui.vehicleCount)
            assertEquals(Color.Magenta, ui.vehicleCountColor)

            Dispatchers.resetMain()
        }
}
