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
) {
    object NoResult : SearchResultUiModel(id = "NO_RESULT")

    data class Result(
        override val id: String,
        val title: String,
        val subtitle: String,
    ) : SearchResultUiModel(id)
}
