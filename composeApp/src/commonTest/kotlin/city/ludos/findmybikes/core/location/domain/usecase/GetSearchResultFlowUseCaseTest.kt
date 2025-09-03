/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 03, 2025 by nackko.
 */

package city.ludos.findmybikes.core.location.domain.usecase

import app.cash.turbine.test
import city.ludos.findmybikes.core.domain.LocationSearchException.NoResult
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.domain.location.entity.SearchResult
import city.ludos.findmybikes.core.domain.location.entity.SearchResultList
import city.ludos.findmybikes.fake.core.location.data.repository.FakeEmptyLocationRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class GetSearchResultFlowUseCaseTest {
    @Test
    fun `initial null maps to Idle`() =
        runTest {
            val repo = FakeEmptyLocationRepository()
            val useCase = GetSearchResultFlowUseCase(repo)

            useCase().test {
                val first = awaitItem()
                assertIs<SubmitSearchQueryUseCase.SearchState.Idle>(first)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `empty + partial maps to Loading`() =
        runTest {
            val repo = FakeEmptyLocationRepository()
            val useCase = GetSearchResultFlowUseCase(repo)

            useCase().test {
                assertIs<SubmitSearchQueryUseCase.SearchState.Idle>(awaitItem())

                repo.updateSearchResults(SearchResultList(resultList = emptyList(), isPartial = true))
                val loading = awaitItem()
                assertIs<SubmitSearchQueryUseCase.SearchState.Loading>(loading)

                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `non-empty + partial=false maps to Success with isLoadingMore=false`() =
        runTest {
            val repo = FakeEmptyLocationRepository()
            val useCase = GetSearchResultFlowUseCase(repo)

            val sr =
                SearchResult.Station(
                    id = "s1",
                    coordinates = Coordinates(1.0, 2.0),
                    name = "S1",
                )

            useCase().test {
                assertIs<SubmitSearchQueryUseCase.SearchState.Idle>(awaitItem())

                repo.updateSearchResults(SearchResultList(resultList = listOf(sr), isPartial = false))
                val success = awaitItem()
                assertIs<SubmitSearchQueryUseCase.SearchState.Success>(success)
                success as SubmitSearchQueryUseCase.SearchState.Success
                assertFalse(success.isLoadingMore)
                assertEquals(listOf(sr), success.resultList)

                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `non-empty + partial=true maps to Success with isLoadingMore=true`() =
        runTest {
            val repo = FakeEmptyLocationRepository()
            val useCase = GetSearchResultFlowUseCase(repo)

            val sr =
                SearchResult.Station(
                    id = "s2",
                    coordinates = Coordinates(3.0, 4.0),
                    name = "S2",
                )

            useCase().test {
                assertIs<SubmitSearchQueryUseCase.SearchState.Idle>(awaitItem())

                repo.updateSearchResults(SearchResultList(resultList = listOf(sr), isPartial = true))
                val success = awaitItem()
                assertIs<SubmitSearchQueryUseCase.SearchState.Success>(success)
                success as SubmitSearchQueryUseCase.SearchState.Success
                assertTrue(success.isLoadingMore)
                assertEquals(listOf(sr), success.resultList)

                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `empty + partial=false maps to Error(NoResult)`() =
        runTest {
            val repo = FakeEmptyLocationRepository()
            val useCase = GetSearchResultFlowUseCase(repo)

            useCase().test {
                assertIs<SubmitSearchQueryUseCase.SearchState.Idle>(awaitItem())

                // final empty result -> Error(NoResult)
                repo.updateSearchResults(SearchResultList(resultList = emptyList(), isPartial = false))
                val error = awaitItem()
                assertIs<SubmitSearchQueryUseCase.SearchState.Error>(error)
                error as SubmitSearchQueryUseCase.SearchState.Error
                assertIs<NoResult>(error.exception)

                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `sequence Idle - Loading - Success(partial) - Success(final)`() =
        runTest {
            val repo = FakeEmptyLocationRepository()
            val useCase = GetSearchResultFlowUseCase(repo)

            val partial =
                SearchResult.Station(
                    id = "p",
                    coordinates = Coordinates(0.0, 0.0),
                    name = "Partial",
                )
            val final =
                SearchResult.Station(
                    id = "f",
                    coordinates = Coordinates(9.0, 9.0),
                    name = "Final",
                )

            useCase().test {
                // Idle
                assertIs<SubmitSearchQueryUseCase.SearchState.Idle>(awaitItem())

                // Loading
                repo.updateSearchResults(SearchResultList(emptyList(), isPartial = true))
                assertIs<SubmitSearchQueryUseCase.SearchState.Loading>(awaitItem())

                // Success (loading more)
                repo.updateSearchResults(SearchResultList(listOf(partial), isPartial = true))
                val s1 = awaitItem()
                assertIs<SubmitSearchQueryUseCase.SearchState.Success>(s1)
                s1 as SubmitSearchQueryUseCase.SearchState.Success
                assertTrue(s1.isLoadingMore)
                assertEquals(listOf(partial), s1.resultList)

                // Success (final)
                repo.updateSearchResults(SearchResultList(listOf(partial, final), isPartial = false))
                val s2 = awaitItem()
                assertIs<SubmitSearchQueryUseCase.SearchState.Success>(s2)
                s2 as SubmitSearchQueryUseCase.SearchState.Success
                assertFalse(s2.isLoadingMore)
                assertEquals(listOf(partial, final), s2.resultList)

                cancelAndIgnoreRemainingEvents()
            }
        }
}
