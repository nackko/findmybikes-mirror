/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 06, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import city.ludos.findmybikes.feature.destinationsheet.ui.FavoriteUiModel

@Composable
internal fun DestinationSheetFavoriteContent(
    favoriteList: List<FavoriteUiModel>,
    onFavoriteClick: (FavoriteId) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        DestinationSheetContentBackgroundImage(
            modifier =
                Modifier
                    .fillMaxSize(),
        )

        DestinationSheetFavoriteList(
            favoriteList = favoriteList,
            onFavoriteClick = onFavoriteClick,
        )
    }
}

internal const val FAVORITE_LIST_TAG = "DestinationSheetUi:FavoriteList"
