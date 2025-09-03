/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 27, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.core.location.data.datasource

import city.ludos.findmybikes.core.domain.LocationSearchException
import city.ludos.findmybikes.core.location.data.datasource.RemoteSearchLocationDataSource
import city.ludos.findmybikes.core.location.data.datasource.dto.SearchResponseDto

/**
 * Fake SearchLocationDataSource whose behavior is controlled by the given [stub].
 * By default it always fails with NoQuery.
 */
internal class FakeRemoteSearchLocationDataSource(
    private val stub: suspend (String) -> Result<SearchResponseDto> =
        { Result.failure(LocationSearchException.NoQuery) },
) : RemoteSearchLocationDataSource {
    override suspend fun submitSearchQuery(query: String): Result<SearchResponseDto> = stub(query)
}
