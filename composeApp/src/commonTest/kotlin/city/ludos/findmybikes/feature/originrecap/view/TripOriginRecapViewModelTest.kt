/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Created on Sep 19, 2025 by ChatGPT.
 */

package city.ludos.findmybikes.feature.originrecap.view

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewModelScope
import city.ludos.findmybikes.core.domain.list.entity.AvailabilityLevel
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.core.location.domain.usecase.GetTripOriginStationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripOriginStationUseCase
import city.ludos.findmybikes.core.mobility.data.toAvailabilityLevel
import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkDetails
import city.ludos.findmybikes.core.mobility.domain.usecase.GetStationStatusByIdFlowUseCase
import city.ludos.findmybikes.fake.core.location.data.repository.FakeEmptyLocationRepository
import city.ludos.findmybikes.fake.core.mobility.data.repository.FakeSuccessMobilityRepository
import city.ludos.findmybikes.fake.core.mobility.domain.entity.dummyMobilityNetworkMultipleStations
import city.ludos.findmybikes.fake.feature.triporigin.data.fakeTripOriginRecapStylingStrategy
import city.ludos.findmybikes.feature.originrecap.domain.usecase.GetTripOriginRecapStylingUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class OriginRecapViewModelTest {
    @BeforeTest
    fun setup() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private data class Env(
        val vm: OriginRecapViewModel,
        val tripRepo: FakeEmptyLocationRepository,
        val mobilityRepo: FakeSuccessMobilityRepository,
    )

    private fun buildEnv(
        withOrigin: Boolean,
        originId: String = "st-1",
        originName: String = "Station 1",
    ): Env {
        // Trip repo (optionally seed origin)
        val tripRepo = FakeEmptyLocationRepository()
        if (withOrigin) {
            SetTripOriginStationUseCase(tripRepo)(
                TripStep.OriginStationStep(
                    id = originId,
                    name = originName,
                    coordinates = Coordinates(0.0, 0.0),
                ),
            )
        }

        // Mobility repo with stations + an active network
        val stations = dummyMobilityNetworkMultipleStations().stationList
        val mobilityRepo =
            FakeSuccessMobilityRepository(
                stationList = stations,
                networkList =
                    listOf(
                        MobilityNetworkDetails(
                            id = "net-1",
                            name = "Net 1",
                            location = Coordinates(0.0, 0.0),
                            city = "City",
                            country = "Country",
                        ),
                    ),
                initialMobilityNetworkId = "net-1",
            )

        // Styling use case with deterministic colors for CRITICAL/LOW/HIGH
        val levelToColor =
            mapOf(
                AvailabilityLevel.CRITICAL to Color(0xFF111111),
                AvailabilityLevel.LOW to Color(0xFF222222),
                AvailabilityLevel.HIGH to Color(0xFF333333),
            )
        val stylingUseCase =
            GetTripOriginRecapStylingUseCase(
                stylingStrategy = fakeTripOriginRecapStylingStrategy(levelToColor),
            )

        val vm =
            OriginRecapViewModel(
                getTripOriginStationFlowUseCase = GetTripOriginStationFlowUseCase(tripRepo),
                getTripOriginRecapStylingUseCase = stylingUseCase,
                getStationStatusByIdFlowUseCase = GetStationStatusByIdFlowUseCase(mobilityRepo),
            )

        return Env(vm, tripRepo, mobilityRepo)
    }

    @Test
    fun `initial state shows progress then fills with origin name, vehicle count and mapped color`() =
        runTest {
            val env = buildEnv(withOrigin = true, originId = "st-1", originName = "Station 1")
            try {
                // Initial before flows settle
                val initial = env.vm.uiState.value
                assertTrue(initial.isProgressIndicatorVisible)
                assertEquals("", initial.name)
                assertEquals(0, initial.vehicleCount)

                advanceUntilIdle()

                val state = env.vm.uiState.value
                assertFalse(state.isProgressIndicatorVisible)
                assertEquals("Station 1", state.name)

                // Cross-check count with live repo data
                val station = env.mobilityRepo.getStationStatusById("st-1").first()!!
                assertEquals(station.availability.freeBikeCount, state.vehicleCount)

                // Expected color based on repo's count -> level mapping
                val expectedLevel = station.availability.freeBikeCount.toAvailabilityLevel()
                val expectedColor =
                    GetTripOriginRecapStylingUseCase(
                        stylingStrategy =
                            fakeTripOriginRecapStylingStrategy(
                                mapOf(
                                    AvailabilityLevel.CRITICAL to Color(0xFF111111),
                                    AvailabilityLevel.LOW to Color(0xFF222222),
                                    AvailabilityLevel.HIGH to Color(0xFF333333),
                                ),
                            ),
                    )(expectedLevel).availabilityColor

                assertEquals(expectedColor, state.vehicleCountColor)
            } finally {
                env.vm.viewModelScope.cancel()
            }
        }

    @Test
    fun `late origin - setting origin after init triggers first UI update`() =
        runTest {
            val env = buildEnv(withOrigin = false)
            try {
                advanceUntilIdle()
                val pre = env.vm.uiState.value
                assertTrue(pre.isProgressIndicatorVisible)
                assertEquals("", pre.name)

                // Now set origin to another known station from fixture
                SetTripOriginStationUseCase(env.tripRepo)(
                    TripStep.OriginStationStep(
                        id = "st-2",
                        name = "Station 2",
                        coordinates = Coordinates(1.0, 1.0),
                    ),
                )
                advanceUntilIdle()

                val post = env.vm.uiState.value
                assertFalse(post.isProgressIndicatorVisible)
                assertEquals("Station 2", post.name)

                val station = env.mobilityRepo.getStationStatusById("st-2").first()!!
                assertEquals(station.availability.freeBikeCount, post.vehicleCount)
            } finally {
                env.vm.viewModelScope.cancel()
            }
        }

    @Test
    fun `origin set to unknown station id keeps UI in loading state`() =
        runTest {
            val env = buildEnv(withOrigin = false)
            try {
                advanceUntilIdle()
                // Set an origin whose id does NOT exist in the repo
                SetTripOriginStationUseCase(env.tripRepo)(
                    TripStep.OriginStationStep(
                        id = "missing-id",
                        name = "Ghost Station",
                        coordinates = Coordinates(9.0, 9.0),
                    ),
                )
                advanceUntilIdle()

                val state = env.vm.uiState.value
                // Because getStationStatusByIdFlowUseCase emits null -> filterNotNull() drops it,
                // the VM never flips the loading flag nor updates fields.
                assertTrue(state.isProgressIndicatorVisible)
                assertEquals("", state.name)
                assertEquals(0, state.vehicleCount)
            } finally {
                env.vm.viewModelScope.cancel()
            }
        }

    @Test
    fun `changing origin from st-1 to st-2 updates name, count and color`() =
        runTest {
            val env = buildEnv(withOrigin = true, originId = "st-1", originName = "Station 1")
            try {
                advanceUntilIdle()
                val initial = env.vm.uiState.value
                assertFalse(initial.isProgressIndicatorVisible)
                assertEquals("Station 1", initial.name)

                // Snapshot expected values from repo for st-1
                val st1 = env.mobilityRepo.getStationStatusById("st-1").first()!!
                val st1Color =
                    GetTripOriginRecapStylingUseCase(
                        stylingStrategy =
                            fakeTripOriginRecapStylingStrategy(
                                mapOf(
                                    AvailabilityLevel.CRITICAL to Color(0xFF111111),
                                    AvailabilityLevel.LOW to Color(0xFF222222),
                                    AvailabilityLevel.HIGH to Color(0xFF333333),
                                ),
                            ),
                    )(st1.availability.freeBikeCount.toAvailabilityLevel()).availabilityColor
                assertEquals(st1.availability.freeBikeCount, initial.vehicleCount)
                assertEquals(st1Color, initial.vehicleCountColor)

                // Switch origin to another known station
                SetTripOriginStationUseCase(env.tripRepo)(
                    TripStep.OriginStationStep(
                        id = "st-2",
                        name = "Station 2",
                        coordinates = Coordinates(1.0, 1.0),
                    ),
                )
                advanceUntilIdle()

                val updated = env.vm.uiState.value
                assertFalse(updated.isProgressIndicatorVisible)
                assertEquals("Station 2", updated.name)

                val st2 = env.mobilityRepo.getStationStatusById("st-2").first()!!
                val st2Color =
                    GetTripOriginRecapStylingUseCase(
                        stylingStrategy =
                            fakeTripOriginRecapStylingStrategy(
                                mapOf(
                                    AvailabilityLevel.CRITICAL to Color(0xFF111111),
                                    AvailabilityLevel.LOW to Color(0xFF222222),
                                    AvailabilityLevel.HIGH to Color(0xFF333333),
                                ),
                            ),
                    )(st2.availability.freeBikeCount.toAvailabilityLevel()).availabilityColor

                assertEquals(st2.availability.freeBikeCount, updated.vehicleCount)
                assertEquals(st2Color, updated.vehicleCountColor)

                // Sanity: when counts differ, color should typically differ as well (depending on thresholds).
                if (st1.availability.freeBikeCount.toAvailabilityLevel() != st2.availability.freeBikeCount.toAvailabilityLevel()) {
                    assertTrue(initial.vehicleCountColor != updated.vehicleCountColor)
                }
            } finally {
                env.vm.viewModelScope.cancel()
            }
        }

    @Test
    fun `origin change triggers recomputation even when both stations share the same level`() =
        runTest {
            // Start with st-2 to maximize chance of different counts vs. st-3; thresholds unknown,
            // so we compute expectations via toAvailabilityLevel() like the VM does.
            val env = buildEnv(withOrigin = true, originId = "st-2", originName = "Station 2")
            try {
                advanceUntilIdle()
                val before = env.vm.uiState.value

                // Switch to another station present in fixtures
                SetTripOriginStationUseCase(env.tripRepo)(
                    TripStep.OriginStationStep(
                        id = "st-3",
                        name = "Station 3",
                        coordinates = Coordinates(2.0, 2.0),
                    ),
                )
                advanceUntilIdle()

                val after = env.vm.uiState.value
                assertEquals("Station 3", after.name)

                val st2 = env.mobilityRepo.getStationStatusById("st-2").first()!!
                val st3 = env.mobilityRepo.getStationStatusById("st-3").first()!!

                // Counts reflect each station
                assertEquals(st3.availability.freeBikeCount, after.vehicleCount)

                // Colors reflect levels derived from counts (no threshold assumptions)
                val color2 =
                    GetTripOriginRecapStylingUseCase(
                        stylingStrategy =
                            fakeTripOriginRecapStylingStrategy(
                                mapOf(
                                    AvailabilityLevel.CRITICAL to Color(0xFF111111),
                                    AvailabilityLevel.LOW to Color(0xFF222222),
                                    AvailabilityLevel.HIGH to Color(0xFF333333),
                                ),
                            ),
                    )(st2.availability.freeBikeCount.toAvailabilityLevel()).availabilityColor
                val color3 =
                    GetTripOriginRecapStylingUseCase(
                        stylingStrategy =
                            fakeTripOriginRecapStylingStrategy(
                                mapOf(
                                    AvailabilityLevel.CRITICAL to Color(0xFF111111),
                                    AvailabilityLevel.LOW to Color(0xFF222222),
                                    AvailabilityLevel.HIGH to Color(0xFF333333),
                                ),
                            ),
                    )(st3.availability.freeBikeCount.toAvailabilityLevel()).availabilityColor

                // After color matches st3 level
                assertEquals(color3, after.vehicleCountColor)
                // And we at least recomputed (even if levels coincide, re-emission happened)
                assertTrue(before.vehicleCount != after.vehicleCount || color2 != color3 || before.name != after.name)
            } finally {
                env.vm.viewModelScope.cancel()
            }
        }
}
