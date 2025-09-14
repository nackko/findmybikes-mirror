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
    isInEditMode: Boolean,
    onFavoriteClick: (FavoriteId) -> Unit,
    onFavoriteDeleteClick: (FavoriteId) -> Unit,
    onFavoriteEditClick: (FavoriteId) -> Unit,
    onFavoriteDiscardClick: (FavoriteId) -> Unit,
    onFavoriteConfirmClick: () -> Unit,
    onFavoriteNameChange: (FavoriteId, String) -> Unit,
    onReorderFavoriteList: (fromIndex: Int, toIndex: Int) -> Unit,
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
            isInEditMode = isInEditMode,
            onFavoriteClick = onFavoriteClick,
            onFavoriteDeleteClick = onFavoriteDeleteClick,
            onFavoriteEditClick = onFavoriteEditClick,
            onFavoriteDiscardClick = onFavoriteDiscardClick,
            onFavoriteConfirmClick = onFavoriteConfirmClick,
            onFavoriteNameChange = onFavoriteNameChange,
            onReorderFavoriteList = onReorderFavoriteList,
        )
    }
}

internal const val FAVORITE_LIST_TAG = "DestinationSheetUi:FavoriteList"
