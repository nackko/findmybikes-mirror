/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 21, 2025 by nackko.
 */

package city.ludos.findmybikes.core.location.domain.entity

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.domain.location.entity.SearchResult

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
