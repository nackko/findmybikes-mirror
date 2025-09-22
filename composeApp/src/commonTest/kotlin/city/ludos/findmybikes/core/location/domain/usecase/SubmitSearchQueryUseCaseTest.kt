/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025
 *
 * Created on Sept 03, 2025 by nackko.
 */

package city.ludos.findmybikes.core.location.domain.usecase

import app.cash.turbine.test
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.location.domain.entity.SearchState
import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkDetails
import city.ludos.findmybikes.fake.core.location.data.repository.FakeEmptyLocationRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class SubmitSearchQueryUseCaseTest {
    private fun mn(): MobilityNetworkDetails =
        MobilityNetworkDetails(
            id = "mn-123",
            name = "TestNet",
            location = Coordinates(45.0, -73.0),
            city = "City",
            country = "Country",
        )

    @Test
    fun `short or blank queries emit Idle and do not call repository`() =
        runTest {
            val calls = mutableListOf<Triple<String?, Coordinates, String>>()
            val repo =
                FakeEmptyLocationRepository(
                    onSubmit = { id, coords, q -> calls += Triple(id, coords, q) },
                )
            val useCase = SubmitSearchQueryUseCase(repo)
            val details = mn()

            listOf("", "a", "ab", "   ").forEach { q ->
                useCase(details, q).test {
                    assertIs<SearchState.Idle>(awaitItem())
                    cancelAndIgnoreRemainingEvents()
                }
            }

            assertTrue(calls.isEmpty(), "Repository must not be called for queries shorter than 3 chars (after trim) or blank")
        }

    @Test
    fun `valid query calls repository once with TRIMMED query and forwards repository flow`() =
        runTest {
            val calls = mutableListOf<Triple<String?, Coordinates, String>>()

            val repo =
                FakeEmptyLocationRepository(
                    onSubmit = { id, coords, q -> calls += Triple(id, coords, q) },
                    searchStub = { _, _, _, emit ->
                        emit(SearchState.Loading)
                        emit(SearchState.Success(resultList = emptyList(), isLoadingMore = false))
                    },
                )

            val useCase = SubmitSearchQueryUseCase(repo)
            val details = mn()

            useCase(details, "  foo  ").test {
                assertIs<SearchState.Loading>(awaitItem())
                val s = awaitItem()
                assertIs<SearchState.Success>(s)
                cancelAndIgnoreRemainingEvents()
            }

            assertEquals(1, calls.size)
            val (id, coords, forwardedQuery) = calls.single()
            assertEquals(details.id, id)
            assertEquals(details.location, coords)
            assertEquals("foo", forwardedQuery, "Use case must TRIM the query before forwarding")
        }

    @Test
    fun `multiple valid invocations call repository each time`() =
        runTest {
            val calls = mutableListOf<Triple<String?, Coordinates, String>>()
            val repo =
                FakeEmptyLocationRepository(
                    onSubmit = { id, coords, q -> calls += Triple(id, coords, q) },
                    searchStub = { _, _, _, emit ->
                        emit(SearchState.Loading)
                        emit(SearchState.Success(emptyList(), isLoadingMore = false))
                    },
                )
            val useCase = SubmitSearchQueryUseCase(repo)
            val details = mn()

            val queries = listOf("foo", "bar", "baz")
            for (q in queries) {
                useCase(details, q).test {
                    assertIs<SearchState.Loading>(awaitItem())
                    assertIs<SearchState.Success>(awaitItem())
                    cancelAndIgnoreRemainingEvents()
                }
            }

            assertEquals(3, calls.size)
            val expected: List<Triple<String?, Coordinates, String>> =
                queries.map { q -> Triple(details.id, details.location, q) }
            assertEquals(expected, calls)
        }
}
