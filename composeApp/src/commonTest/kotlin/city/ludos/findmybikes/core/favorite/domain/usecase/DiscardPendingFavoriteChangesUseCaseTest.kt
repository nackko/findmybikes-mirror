/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 14, 2025 by nackko.
 */

package city.ludos.findmybikes.core.favorite.domain.usecase

import city.ludos.findmybikes.fake.core.appstate.data.repository.FakeEmptyAppStateRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalTime::class)
class DiscardPendingFavoriteChangesUseCaseTest {
    @Test
    fun `invoking use case clears pending favorite changes`() =
        runTest {
            val repo = FakeEmptyAppStateRepository()
            // Seed any non-null list to mark "has pending changes"
            repo.setPendingFavoriteChanges(emptyList())

            assertTrue(repo.hasPendingFavoriteChanges().first())

            val useCase = DiscardPendingFavoriteChangesUseCase(repository = repo)
            useCase()

            assertFalse(repo.hasPendingFavoriteChanges().first())
            assertNull(repo.getPendingFavoriteChanges().first())
        }

    @Test
    fun `invoking when no pending changes is a no-op`() =
        runTest {
            val repo = FakeEmptyAppStateRepository()
            assertFalse(repo.hasPendingFavoriteChanges().first())
            assertNull(repo.getPendingFavoriteChanges().first())

            val useCase = DiscardPendingFavoriteChangesUseCase(repository = repo)
            useCase()

            // Still no pending changes
            assertFalse(repo.hasPendingFavoriteChanges().first())
            assertNull(repo.getPendingFavoriteChanges().first())
        }
}
