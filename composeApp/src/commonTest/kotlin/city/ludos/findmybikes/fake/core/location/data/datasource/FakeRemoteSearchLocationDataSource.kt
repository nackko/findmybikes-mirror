/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 27, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.core.location.data.datasource

import city.ludos.findmybikes.core.domain.LocationSearchException
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.domain.location.entity.SearchResult
import city.ludos.findmybikes.core.location.data.datasource.RemoteSearchLocationDataSource

/**
 * Fake SearchLocationDataSource whose behavior is controlled by the given [stub].
 * By default it always fails with NoQuery.
 */
internal class FakeRemoteSearchLocationDataSource(
    private val stub: suspend (query: String, narrowingCircleCenter: Coordinates) -> List<SearchResult> =
        { _, _ -> throw LocationSearchException.NoQuery },
) : RemoteSearchLocationDataSource {
    // Back-compat: allow providing a stub that only depends on the query.
    constructor(
        stub: suspend (String) -> List<SearchResult>,
    ) : this(stub = { q, _ -> stub(q) })

    override suspend fun submitSearchQuery(
        query: String,
        narrowingCircleCenter: Coordinates,
    ): List<SearchResult> = stub(query, narrowingCircleCenter)
}
