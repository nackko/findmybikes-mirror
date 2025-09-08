/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 07, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import city.ludos.findmybikes.core.design.layout.Size.Large
import city.ludos.findmybikes.feature.destinationsheet.ui.FavoriteUiModel

@Composable
internal fun DestinationSheetFavoriteListItem(
    favorite: FavoriteUiModel,
    onFavoriteClick: (FavoriteId) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .heightIn(min = Large.Xs)
                .clickable { onFavoriteClick(favorite.id) },
        contentAlignment = Alignment.CenterStart,
    ) {
        DestinationSheetFavoriteListItemName(
            text = favorite.name,
        )
    }
}
