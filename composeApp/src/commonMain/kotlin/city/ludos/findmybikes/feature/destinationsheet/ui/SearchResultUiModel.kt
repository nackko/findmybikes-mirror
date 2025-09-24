/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 27, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.ui

import city.ludos.findmybikes.core.annotation.KoverExclude

@KoverExclude
sealed class SearchResultUiModel(
    open val id: String,
    open val title: String,
) {
    @KoverExclude
    object NoResult : SearchResultUiModel(id = "NO_RESULT", title = "NO_RESULT")

    @KoverExclude
    data class Error(
        override val title: String,
    ) : SearchResultUiModel(id = "ERROR", title = title)

    @KoverExclude
    data class Result(
        override val id: String,
        override val title: String,
        val subtitle: String,
        val isAddToFavoriteButtonVisible: Boolean = false,
    ) : SearchResultUiModel(id = id, title = title)
}
