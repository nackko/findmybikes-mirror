/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 30, 2025 by nackko.
 */

package city.ludos.findmybikes.core.domain.location.entity

import city.ludos.findmybikes.core.annotation.KoverExclude

@KoverExclude
data class SearchResultList(
    val resultList: List<SearchResult>,
    val isPartial: Boolean,
)
