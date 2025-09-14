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
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalTime::class)
class HasPendingFavoriteChangesUseCaseTest {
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
    fun `default is false (no pending changes)`() =
        runTest {
            val repo = FakeEmptyAppStateRepository()
            val useCase = HasPendingFavoriteChangesUseCase(repository = repo)

            useCase().test {
                assertFalse(awaitItem()) // initial mapped from null -> false
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `setting non-empty pending list flips to true then discard flips back to false`() =
        runTest {
            val repo = FakeEmptyAppStateRepository()
            val useCase = HasPendingFavoriteChangesUseCase(repository = repo)

            useCase().test {
                // Initial
                assertFalse(awaitItem())

                // Set one pending favorite -> true
                repo.setPendingFavoriteChanges(listOf(fav("a", "Home", 0)))
                assertTrue(awaitItem())

                // Discard -> false
                repo.discardPendingFavoriteChanges()
                assertFalse(awaitItem())

                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `empty list still counts as pending (non-null)`() =
        runTest {
            val repo = FakeEmptyAppStateRepository()
            val useCase = HasPendingFavoriteChangesUseCase(repository = repo)

            useCase().test {
                assertFalse(awaitItem())

                // Non-null empty list -> true by repository semantics (it != null)
                repo.setPendingFavoriteChanges(emptyList())
                assertTrue(awaitItem())

                cancelAndIgnoreRemainingEvents()
            }
        }
}
