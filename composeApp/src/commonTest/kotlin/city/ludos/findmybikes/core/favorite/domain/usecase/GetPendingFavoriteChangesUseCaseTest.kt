/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 14, 2025 by nackko.
 */

package city.ludos.findmybikes.core.favorite.domain.usecase

import app.cash.turbine.test
import city.ludos.findmybikes.core.domain.favorite.entity.Favorite
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.fake.core.appstate.data.repository.FakeEmptyAppStateRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalTime::class)
class GetPendingFavoriteChangesUseCaseTest {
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
    fun `default emission is null`() =
        runTest {
            val repo = FakeEmptyAppStateRepository()
            val useCase = GetPendingFavoriteChangesUseCase(repository = repo)

            val first =
                useCase().test {
                    assertNull(awaitItem()) // initial from StateFlow is null
                    cancelAndIgnoreRemainingEvents()
                }
        }

    @Test
    fun `repository updates flow through to use case`() =
        runTest {
            val repo = FakeEmptyAppStateRepository()
            val useCase = GetPendingFavoriteChangesUseCase(repository = repo)

            val a = fav("a", "Home", 0)
            val b = fav("b", "Work", 1)

            useCase().test {
                // Initial emission
                assertNull(awaitItem())

                // Set one favorite pending
                repo.setPendingFavoriteChanges(listOf(a))
                assertEquals(listOf(a), awaitItem())

                // Update list
                repo.setPendingFavoriteChanges(listOf(a, b))
                assertEquals(listOf(a, b), awaitItem())

                // Discard → back to null
                repo.discardPendingFavoriteChanges()
                assertNull(awaitItem())

                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `empty list is a valid non-null emission`() =
        runTest {
            val repo = FakeEmptyAppStateRepository()
            val useCase = GetPendingFavoriteChangesUseCase(repository = repo)

            useCase().test {
                assertNull(awaitItem())
                repo.setPendingFavoriteChanges(emptyList())
                assertEquals(emptyList<Favorite>(), awaitItem())
                cancelAndIgnoreRemainingEvents()
            }
        }
}
