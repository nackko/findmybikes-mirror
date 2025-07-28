/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 27, 2025 by nackko.
 */

package city.ludos.findmybikes.core.location.domain.usecase

import city.ludos.findmybikes.core.annotation.KoverExclude
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.sample

fun interface ThrottledSearchUseCaseInterface {
    operator fun invoke(queryFlow: Flow<String>): Flow<String>
}

@OptIn(FlowPreview::class)
@KoverExclude
class ThrottledSearchUseCase(
    private val intervalMs: Long = SEARCH_QUERY_MINIMUM_INTERVAL_MILLIS,
    private val scheduler: CoroutineDispatcher = Dispatchers.Default,
) : ThrottledSearchUseCaseInterface {
    override operator fun invoke(queryFlow: Flow<String>): Flow<String> =
        queryFlow
            .sample(periodMillis = intervalMs)
            .distinctUntilChanged()
            .filter { it.isNotBlank() }
            .flowOn(scheduler)
}

private const val SEARCH_QUERY_MINIMUM_INTERVAL_MILLIS = 1_100L
