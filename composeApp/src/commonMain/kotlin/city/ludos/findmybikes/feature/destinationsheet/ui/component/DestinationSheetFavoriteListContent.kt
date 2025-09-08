/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 07, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.ui.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import city.ludos.findmybikes.feature.destinationsheet.ui.FavoriteUiModel

@Composable
internal fun DestinationSheetFavoriteListContent(
    favoriteList: List<FavoriteUiModel>,
    onFavoriteClick: (FavoriteId) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier =
            modifier
                .testTag(FAVORITE_LIST_TAG),
    ) {
        favoriteList.forEach { favorite ->
            item {
                DestinationSheetFavoriteListItem(
                    favorite = favorite,
                    onFavoriteClick = onFavoriteClick,
                    modifier =
                        Modifier
                            .testTag("$FAVORITE_ITEM_TAG:${favorite.id}")
                            .fillMaxWidth(),
                )
                HorizontalDivider()
            }
        }
    }
}

internal const val FAVORITE_ITEM_TAG = "DestinationSheetUi:FavoriteItem"
