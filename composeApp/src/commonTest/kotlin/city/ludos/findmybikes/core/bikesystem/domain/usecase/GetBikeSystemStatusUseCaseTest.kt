/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 07, 2025 by nackko.
 */

package city.ludos.findmybikes.core.bikesystem.domain.usecase

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GetBikeSystemStatusUseCaseTest {
    @Test
    fun whenInvoked_thenDelegatesCallToFunction() =
        runTest {
            // given
            var functionCalled = false
            val useCase =
                GetBikeSystemStatusUseCase {
                    functionCalled = true
                    "callResult"
                }

            // when
            val result = useCase()

            // then
            assertTrue(actual = functionCalled)
            assertEquals(expected = "callResult", actual = result, message = "Use case did not retrieve result")
        }
}
