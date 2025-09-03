/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 27, 2025 by nackko.
 */

package city.ludos.findmybikes.core.location.domain.usecase

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.domain.location.entity.SearchResult
import city.ludos.findmybikes.core.domain.location.repository.LocationRepositoryInterface

class SubmitSearchQueryUseCase(
    private val repository: LocationRepositoryInterface,
) {
    @KoverExclude
    sealed class SearchState {
        @KoverExclude
        object Idle : SearchState()

        @KoverExclude
        object Loading : SearchState()

        @KoverExclude
        data class Success(
            val resultList: List<SearchResult>,
            val isLoadingMore: Boolean = false,
        ) : SearchState()

        @KoverExclude
        data class Error(
            val exception: Throwable,
        ) : SearchState()
    }

    suspend operator fun invoke(
        mobilityNetworkId: String?,
        query: String,
    ): Result<Unit> =
        runCatching {
            if (query.isNotEmpty() && query.isNotBlank() && query.length >= QUERY_LENGTH_MIN) {
                repository.submitSearchQuery(mobilityNetworkId, query)
            }
        }
}

private const val QUERY_LENGTH_MIN = 3
