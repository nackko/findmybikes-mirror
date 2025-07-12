/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 11, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.vehiclelist.view

import city.ludos.findmybikes.core.mobility.domain.usecase.GetMobilityNetworkStatusUseCase
import city.ludos.findmybikes.fake.core.mobility.data.repository.FakeFailureMobilityRepository
import city.ludos.findmybikes.fake.core.mobility.data.repository.FakeSuccessMobilityRepository
import city.ludos.findmybikes.fake.core.mobility.domain.entity.dummyMobilityNetwork
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class VehicleListViewModelTest {
    @Test
    fun `uiState initial value matches default UiState`() =
        runTest {
            // 1) Use a StandardTestDispatcher so the init coroutine is queued, not run immediately
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            // 2) Arrange: success‐backed use-case (won't run until we advance)
            val repo = FakeSuccessMobilityRepository(dummyMobilityNetwork())
            val useCase = GetMobilityNetworkStatusUseCase(repo)
            val vm = VehicleListViewModel(useCase)

            // 3) Act & Assert: before advancing the dispatcher, state must be the default
            assertEquals(
                expected = VehicleListUiState(),
                actual = vm.uiState.value,
            )

            Dispatchers.resetMain()
        }

    @Test
    fun `uiState updates on success`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            // Arrange: use‐case that returns success immediately
            val network = dummyMobilityNetwork()
            val repo = FakeSuccessMobilityRepository(network)
            val useCase = GetMobilityNetworkStatusUseCase(repo)
            val vm = VehicleListViewModel(useCase)

            // Act: run the queued init coroutine
            advanceUntilIdle()

            // Assert: progress hidden, no error, and rawString matches network.toString()
            assertEquals(
                expected =
                    VehicleListUiState(
                        isProgressIndicatorVisible = false,
                        isErrorMessageVisible = false,
                        errorMessage = null,
                        mobilityNetworkStatusRawString = network.toString(),
                    ),
                actual = vm.uiState.value,
            )

            Dispatchers.resetMain()
        }

    @Test
    fun `uiState updates on failure`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)

            // Arrange: use‐case that fails with a specific exception
            val ex = IllegalStateException("Network error")
            val repo = FakeFailureMobilityRepository(ex)
            val useCase = GetMobilityNetworkStatusUseCase(repo)
            val vm = VehicleListViewModel(useCase)

            // Act: run the queued init coroutine
            advanceUntilIdle()

            // Assert: progress hidden, error shown, message matches exception message
            assertEquals(
                expected =
                    VehicleListUiState(
                        isProgressIndicatorVisible = false,
                        isErrorMessageVisible = true,
                        errorMessage = "Network error",
                        mobilityNetworkStatusRawString = null,
                    ),
                actual = vm.uiState.value,
            )

            Dispatchers.resetMain()
        }
}
