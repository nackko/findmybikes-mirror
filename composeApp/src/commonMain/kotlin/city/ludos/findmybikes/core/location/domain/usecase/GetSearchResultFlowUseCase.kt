/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 27, 2025 by nackko.
 */

package city.ludos.findmybikes.core.location.domain.usecase

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.domain.LocationSearchException.NoResult
import city.ludos.findmybikes.core.domain.location.repository.LocationRepositoryInterface
import city.ludos.findmybikes.core.location.domain.usecase.SubmitSearchQueryUseCase.SearchState
import city.ludos.findmybikes.core.location.domain.usecase.SubmitSearchQueryUseCase.SearchState.Error
import city.ludos.findmybikes.core.location.domain.usecase.SubmitSearchQueryUseCase.SearchState.Idle
import city.ludos.findmybikes.core.location.domain.usecase.SubmitSearchQueryUseCase.SearchState.Loading
import city.ludos.findmybikes.core.location.domain.usecase.SubmitSearchQueryUseCase.SearchState.Success
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@KoverExclude
class GetSearchResultFlowUseCase(
    private val repository: LocationRepositoryInterface,
) {
    operator fun invoke(): Flow<SearchState> =
        repository.searchResultListFlow.map { searchResultList ->
            when {
                searchResultList == null -> Idle
                searchResultList.resultList.isEmpty() && searchResultList.isPartial -> Loading
                searchResultList.resultList.isNotEmpty() ->
                    Success(
                        resultList = searchResultList.resultList,
                        isLoadingMore = searchResultList.isPartial,
                    )
                else -> Error(exception = NoResult)
            }
        }
}
