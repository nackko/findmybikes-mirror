/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 27, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.core.location.domain.usecase

import city.ludos.findmybikes.core.location.domain.usecase.ThrottledSearchUseCaseInterface
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flowOf

class FakeThrottledSearchUseCase(
    private val queriesToEmit: List<String> = emptyList(),
) : ThrottledSearchUseCaseInterface {
    var invokedWithFlow: Flow<String>? = null
    var lastReceivedQueries = mutableListOf<String>()

    override operator fun invoke(queryFlow: Flow<String>): Flow<String> {
        invokedWithFlow = queryFlow

        return if (queriesToEmit.isNotEmpty()) {
            // Emit predefined queries for controlled testing
            flowOf(*queriesToEmit.toTypedArray())
        } else {
            // Just filter like the real implementation but without timing
            queryFlow
                .distinctUntilChanged()
                .filter { query ->
                    lastReceivedQueries.add(query)
                    query.isNotBlank()
                }
        }
    }
}
