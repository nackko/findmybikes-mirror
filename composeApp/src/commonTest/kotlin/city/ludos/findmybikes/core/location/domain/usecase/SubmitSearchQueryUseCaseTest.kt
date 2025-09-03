/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025
 *
 * Created on Sept 03, 2025 by nackko.
 */

package city.ludos.findmybikes.core.location.domain.usecase

import city.ludos.findmybikes.fake.core.location.data.repository.FakeEmptyLocationRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

class SubmitSearchQueryUseCaseTest {
    @Test
    fun `short queries (len 0,1,2) do not call repository and succeed`() =
        runTest {
            val calls = mutableListOf<Pair<String?, String>>()
            val repo =
                FakeEmptyLocationRepository(
                    onSubmit = { mnId, q -> calls += (mnId to q) },
                )
            val useCase = SubmitSearchQueryUseCase(repo)

            assertTrue(useCase(mobilityNetworkId = "mn", query = "").isSuccess)
            assertTrue(useCase(mobilityNetworkId = "mn", query = "a").isSuccess)
            assertTrue(useCase(mobilityNetworkId = "mn", query = "ab").isSuccess)

            assertTrue(calls.isEmpty(), "Repository must not be called for queries shorter than 3 chars")
        }

    @Test
    fun `blank query (only spaces) does not call repository and succeeds`() =
        runTest {
            val calls = mutableListOf<Pair<String?, String>>()
            val repo =
                FakeEmptyLocationRepository(
                    onSubmit = { mnId, q -> calls += (mnId to q) },
                )
            val useCase = SubmitSearchQueryUseCase(repo)

            val result = useCase(mobilityNetworkId = "mn", query = "   ")
            assertTrue(result.isSuccess)
            assertTrue(calls.isEmpty(), "Repository must not be called for blank queries")
        }

    @Test
    fun `valid query (len sup or equal 3, non-blank) calls repository once with same args`() =
        runTest {
            val calls = mutableListOf<Pair<String?, String>>()
            val repo =
                FakeEmptyLocationRepository(
                    onSubmit = { mnId, q -> calls += (mnId to q) },
                )
            val useCase = SubmitSearchQueryUseCase(repo)

            val res = useCase(mobilityNetworkId = "mn-123", query = "foo")
            assertTrue(res.isSuccess)
            assertEquals(1, calls.size)
            assertEquals("mn-123" to "foo", calls.last())
        }

    @Test
    fun `use case forwards query as-is (no trimming)`() =
        runTest {
            val calls = mutableListOf<Pair<String?, String>>()
            val repo =
                FakeEmptyLocationRepository(
                    onSubmit = { mnId, q -> calls += (mnId to q) },
                )
            val useCase = SubmitSearchQueryUseCase(repo)

            val q = "  foo  " // contains spaces; still len >= 3 and non-blank
            val res = useCase(mobilityNetworkId = "mn", query = q)
            assertTrue(res.isSuccess)
            assertEquals(1, calls.size)
            assertEquals("mn" to q, calls.single(), "Query must be forwarded without trimming")
        }

    @Test
    fun `null mobilityNetworkId is forwarded unchanged`() =
        runTest {
            val calls = mutableListOf<Pair<String?, String>>()
            val repo =
                FakeEmptyLocationRepository(
                    onSubmit = { mnId, q -> calls += (mnId to q) },
                )
            val useCase = SubmitSearchQueryUseCase(repo)

            val res = useCase(mobilityNetworkId = null, query = "good")
            assertTrue(res.isSuccess)
            assertEquals(1, calls.size)
            val (mnId, q) = calls.last()
            assertNull(mnId)
            assertEquals("good", q)
        }

    @Test
    fun `repository exception is surfaced as failure`() =
        runTest {
            val calls = mutableListOf<Pair<String?, String>>()
            val boom = IllegalStateException("boom")

            val repo =
                FakeEmptyLocationRepository(
                    onSubmit = { mnId, q -> calls += (mnId to q) },
                    searchStub = { _, _, _ -> throw boom },
                )
            val useCase = SubmitSearchQueryUseCase(repo)

            val res = useCase(mobilityNetworkId = "mn", query = "good")
            assertTrue(res.isFailure)
            assertSame(boom, res.exceptionOrNull())
            // onSubmit is invoked before stub throws
            assertEquals<List<Pair<String?, String>>>(listOf("mn" to "good"), calls)
        }

    @Test
    fun `multiple valid invocations call repository each time`() =
        runTest {
            val calls = mutableListOf<Pair<String?, String>>()
            val repo =
                FakeEmptyLocationRepository(
                    onSubmit = { mnId, q -> calls += (mnId to q) },
                )
            val useCase = SubmitSearchQueryUseCase(repo)

            assertTrue(useCase("mn", "foo").isSuccess)
            assertTrue(useCase("mn", "bar").isSuccess)
            assertTrue(useCase("mn", "baz").isSuccess)

            assertEquals<List<Pair<String?, String>>>(
                listOf("mn" to "foo", "mn" to "bar", "mn" to "baz"),
                calls,
            )
        }
}
