/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 04, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.originlist.view

import androidx.lifecycle.viewModelScope
import city.ludos.findmybikes.core.domain.list.usecase.GetRowStylingUseCase
import city.ludos.findmybikes.core.favorite.domain.usecase.IsFavoriteDestinationFlowUseCase
import city.ludos.findmybikes.core.location.domain.entity.TripStep.Destination
import city.ludos.findmybikes.core.location.domain.usecase.Get20BestTripListUseCaseFlow
import city.ludos.findmybikes.core.location.domain.usecase.GetTripDestinationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripDestinationStationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripOriginStationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripOriginStationUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkDetailsFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkStationListFlowUseCase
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

@OptIn(ExperimentalCoroutinesApi::class, ExperimentalTime::class)
class OriginListViewModelTest {
    /** Helper that builds a VM and wires GetTripFlowUseCase with the correct 4 dependencies. */
    private fun buildViewModel(
        mobilityRepo: FakeSuccessMobilityRepository,
        userOriginSuccess: Boolean = true,
        destination: Destination? = null,
    ): OriginListViewModel {
        val appStateRepository = FakeEmptyAppStateRepository()

        val getCurrentMobilityNetworkDetailsFlowUseCase = GetCurrentMobilityNetworkDetailsFlowUseCase(mobilityRepo)
        val getCurrentMobilityNetworkStationListFlowUseCase = GetCurrentMobilityNetworkStationListFlowUseCase(mobilityRepo)
        val refreshMobilityNetworkStatusUseCase =
            RefreshMobilityNetworkStatusUseCase(mobilityRepo, appStateRepository, getCurrentMobilityNetworkDetailsFlowUseCase)

        // Use ONE repo for trip-origin/destination (so row clicks affect the same flows the trip-flow observes)
        val tripRepo = FakeEmptyLocationRepository(initialDestination = destination)
        val getTripOriginStationFlowUseCase = GetTripOriginStationFlowUseCase(tripRepo)
        val setTripOriginStationUseCase = SetTripOriginStationUseCase(tripRepo)
        val getTripDestinationFlowUseCase = GetTripDestinationFlowUseCase(tripRepo)
        val getTripDestinationStationFlowUseCase = GetTripDestinationStationFlowUseCase(tripRepo)

        // User origin flow (separate repo ok)
        val userOriginRepo =
            if (userOriginSuccess) FakeSuccessLocationRepository() else FakeEmptyLocationRepository()
        val getUserOriginFlowUseCase = GetUserOriginFlowUseCase(userOriginRepo)

        // Best 20 trips flow (same as before)
        val get20BestTripListUseCaseFlow =
            Get20BestTripListUseCaseFlow(
                getUserOriginFlowUseCase = getUserOriginFlowUseCase,
                getCurrentMobilityNetworkStationListFlowUseCase = getCurrentMobilityNetworkStationListFlowUseCase,
                getTripDestinationUseCase = getTripDestinationFlowUseCase,
                scope = kotlinx.coroutines.test.TestScope(),
            )

        val getRowStylingUseCase = GetRowStylingUseCase(FakeRowStylingStrategy())

        // TripFlowUseCase with actual signature
        val getTripFlowUseCase =
            GetTripFlowUseCase(
                getUserOriginFlowUseCase = getUserOriginFlowUseCase,
                getTripOriginStationFlowUseCase = getTripOriginStationFlowUseCase,
                getTripDestinationStationFlowUseCase = getTripDestinationStationFlowUseCase,
                getTripDestinationFlowUseCase = getTripDestinationFlowUseCase,
            )

        // Favorites flow use case (no favorite assertions here; default false is fine)
        val isFavoriteDestinationFlowUseCase =
            IsFavoriteDestinationFlowUseCase(
                FakeFavoriteRepository(
                    toFavorite = { dest ->
                        city.ludos.findmybikes.core.domain.favorite.entity.Favorite(
                            id = "fav-${dest.hashCode().toString(16)}",
                            displayName = dest.name,
                            uiIndex = 0,
                            destination = dest,
                        )
                    },
                ),
            )

        return OriginListViewModel(
            getCurrentMobilityNetworkDetailsFlowUseCase = getCurrentMobilityNetworkDetailsFlowUseCase,
            getCurrentMobilityNetworkStationListFlowUseCase = getCurrentMobilityNetworkStationListFlowUseCase,
            refreshMobilityNetworkStatusUseCase = refreshMobilityNetworkStatusUseCase,
            getTripOriginStationFlowUseCase = getTripOriginStationFlowUseCase,
            get20BestTripListUseCaseFlow = get20BestTripListUseCaseFlow,
            setTripOriginStationUseCase = setTripOriginStationUseCase,
            getUserOriginFlowUseCase = getUserOriginFlowUseCase,
            getTripDestinationUseCase = getTripDestinationFlowUseCase,
            getRowStylingUseCase = getRowStylingUseCase,
            // <-- NEW correct wiring
            isFavoriteDestinationFlowUseCase = isFavoriteDestinationFlowUseCase, // <-- NEW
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
                )

            val vm = buildViewModel(mobilityRepo = mobilityRepo)

            try {
                advanceUntilIdle()

                // initially none selected
                assertNull(vm.uiState.value.selectedTripOriginId)

                // click station "st-2"
                vm.onRowClick("st-2")
                advanceUntilIdle()
                assertEquals("st-2", vm.uiState.value.selectedTripOriginId)

                // click station "st-1"
                vm.onRowClick("st-1")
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
                )

            // Seed current network so filterNotNull().first() in the use-case completes
            mobilityRepo.setCurrentMobilityNetworkDetails(dummyMobilityNetworkDetailsList().first())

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

            // Failing mobility repo path
            val mobilityRepo = FakeFailureMobilityRepository(RuntimeException("fail"))

            // Seed a current network so filterNotNull().first() completes
            val currentNetwork = dummyMobilityNetworkDetailsList().first()
            mobilityRepo.setCurrentMobilityNetworkDetails(currentNetwork)

            val appStateRepository = FakeEmptyAppStateRepository()

            val getCurrentMobilityNetworkDetailsFlowUseCase = GetCurrentMobilityNetworkDetailsFlowUseCase(mobilityRepo)
            val getCurrentMobilityNetworkStationListFlowUseCase = GetCurrentMobilityNetworkStationListFlowUseCase(mobilityRepo)
            val refreshMobilityNetworkStatusUseCase =
                RefreshMobilityNetworkStatusUseCase(
                    mobilityRepository = mobilityRepo,
                    appStateRepository = appStateRepository,
                    getCurrentMobilityNetworkDetailsFlowUseCase = getCurrentMobilityNetworkDetailsFlowUseCase,
                )

            // Single trip repo to back all trip-related flows so VM & tripFlow see the same data
            val tripRepo = FakeEmptyLocationRepository()
            val getTripOriginStationFlowUseCase = GetTripOriginStationFlowUseCase(tripRepo)
            val setTripOriginStationUseCase = SetTripOriginStationUseCase(tripRepo)
            val getTripDestinationFlowUseCase = GetTripDestinationFlowUseCase(tripRepo)
            val getTripDestinationStationFlowUseCase = GetTripDestinationStationFlowUseCase(tripRepo)

            // User origin success
            val userOriginRepo = FakeSuccessLocationRepository()
            val getUserOriginFlowUseCase = GetUserOriginFlowUseCase(userOriginRepo)

            val get20BestTripListUseCaseFlow =
                Get20BestTripListUseCaseFlow(
                    getUserOriginFlowUseCase = getUserOriginFlowUseCase,
                    getCurrentMobilityNetworkStationListFlowUseCase = getCurrentMobilityNetworkStationListFlowUseCase,
                    getTripDestinationUseCase = getTripDestinationFlowUseCase,
                    scope = backgroundScope,
                )

            val getRowStylingUseCase = GetRowStylingUseCase(FakeRowStylingStrategy())

            val getTripFlowUseCase =
                GetTripFlowUseCase(
                    getUserOriginFlowUseCase = getUserOriginFlowUseCase,
                    getTripOriginStationFlowUseCase = getTripOriginStationFlowUseCase,
                    getTripDestinationStationFlowUseCase = getTripDestinationStationFlowUseCase,
                    getTripDestinationFlowUseCase = getTripDestinationFlowUseCase,
                )

            val isFavoriteDestinationFlowUseCase =
                IsFavoriteDestinationFlowUseCase(
                    FakeFavoriteRepository(
                        toFavorite = { dest ->
                            city.ludos.findmybikes.core.domain.favorite.entity.Favorite(
                                id = "fav-${dest.hashCode()}",
                                displayName = dest.name,
                                uiIndex = 0,
                                destination = dest,
                            )
                        },
                    ),
                )

            val vm =
                OriginListViewModel(
                    getCurrentMobilityNetworkDetailsFlowUseCase = getCurrentMobilityNetworkDetailsFlowUseCase,
                    getCurrentMobilityNetworkStationListFlowUseCase = getCurrentMobilityNetworkStationListFlowUseCase,
                    refreshMobilityNetworkStatusUseCase = refreshMobilityNetworkStatusUseCase,
                    getTripOriginStationFlowUseCase = getTripOriginStationFlowUseCase,
                    get20BestTripListUseCaseFlow = get20BestTripListUseCaseFlow,
                    setTripOriginStationUseCase = setTripOriginStationUseCase,
                    getUserOriginFlowUseCase = getUserOriginFlowUseCase,
                    getTripDestinationUseCase = getTripDestinationFlowUseCase,
                    getRowStylingUseCase = getRowStylingUseCase,
                    isFavoriteDestinationFlowUseCase = isFavoriteDestinationFlowUseCase,
                )

            try {
                vm.onPullToRefresh()
                advanceUntilIdle() // let the launched coroutine run to finally{}

                assertFalse(vm.uiState.value.isRefreshing, "Expected refreshing to be cleared even on failure")
            } finally {
                vm.viewModelScope.cancel()
                Dispatchers.resetMain()
            }
        }
}
