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
import kotlinx.coroutines.flow.StateFlow

@KoverExclude
class GetSearchResultFlowUseCase(
    private val repository: LocationRepositoryInterface,
) {
    operator fun invoke(): StateFlow<Result<List<SearchResult>>> = repository.searchResultFlow
}
