/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city
 *
 * Created on September 14, 2025 by nackko.
 */

package city.ludos.findmybikes.core.favorite.domain.usecase

import app.cash.turbine.testIn
import app.cash.turbine.turbineScope
import city.ludos.findmybikes.core.domain.favorite.entity.Favorite
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.fake.core.appstate.data.repository.FakeEmptyAppStateRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalTime::class)
class SetPendingFavoriteChangesUseCaseTest {
    private fun fav(
        id: String,
        name: String,
        idx: Int,
    ) = Favorite(
        id = id,
        displayName = name,
        uiIndex = idx,
        destination =
            TripStep.Destination.DestinationPlace(
                coordinates = Coordinates(0.0, 0.0),
                name = name,
                address = null,
            ),
    )

    @Test
    fun `initial pending is null, then setting list emits that list and hasPending flips true`() =
        runTest {
            val repo = FakeEmptyAppStateRepository()
            val setPending = SetPendingFavoriteChangesUseCase(repository = repo)

            val payload = listOf(fav("a", "Home", 0), fav("b", "Work", 1))

            turbineScope {
                val pendingTurbine = repo.getPendingFavoriteChanges().testIn(this)
                val hasPendingTurbine = repo.hasPendingFavoriteChanges().testIn(this)

                // initial states
                assertEquals(null, pendingTurbine.awaitItem())
                assertFalse(hasPendingTurbine.awaitItem())

                // act
                setPending(payload)

                // updated states
                assertEquals(payload, pendingTurbine.awaitItem())
                assertTrue(hasPendingTurbine.awaitItem())

                pendingTurbine.cancelAndIgnoreRemainingEvents()
                hasPendingTurbine.cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `setting empty list still counts as pending (non-null)`() =
        runTest {
            val repo = FakeEmptyAppStateRepository()
            val setPending = SetPendingFavoriteChangesUseCase(repository = repo)

            turbineScope {
                val hasPendingTurbine = repo.hasPendingFavoriteChanges().testIn(this)
                val pendingTurbine = repo.getPendingFavoriteChanges().testIn(this)

                // initial
                assertFalse(hasPendingTurbine.awaitItem())
                assertEquals(null, pendingTurbine.awaitItem())

                // act
                setPending(emptyList())

                // empty list is still "pending" because non-null
                assertTrue(hasPendingTurbine.awaitItem())
                assertEquals(emptyList<Favorite>(), pendingTurbine.awaitItem())

                pendingTurbine.cancelAndIgnoreRemainingEvents()
                hasPendingTurbine.cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `calling twice replaces previous pending list`() =
        runTest {
            val repo = FakeEmptyAppStateRepository()
            val setPending = SetPendingFavoriteChangesUseCase(repository = repo)

            val first = listOf(fav("a", "A", 0), fav("b", "B", 1))
            val second = listOf(fav("c", "C", 0))

            turbineScope {
                val pendingTurbine = repo.getPendingFavoriteChanges().testIn(this)

                assertEquals(null, pendingTurbine.awaitItem())

                setPending(first)
                assertEquals(first, pendingTurbine.awaitItem())

                setPending(second)
                assertEquals(second, pendingTurbine.awaitItem())

                pendingTurbine.cancelAndIgnoreRemainingEvents()
            }
        }
}
