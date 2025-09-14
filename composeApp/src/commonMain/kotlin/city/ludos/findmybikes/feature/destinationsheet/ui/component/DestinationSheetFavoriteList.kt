/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 07, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import city.ludos.findmybikes.core.design.layout.Size
import city.ludos.findmybikes.feature.destinationsheet.ui.FavoriteUiModel

@Composable
internal fun DestinationSheetFavoriteList(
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
    Column(
        modifier = modifier,
    ) {
        Spacer(
            modifier =
                Modifier
                    .height(Size.Medium.M),
        )

        if (favoriteList.isNotEmpty()) {
            HorizontalDivider()
        }

        DestinationSheetFavoriteListContent(
            favoriteList = favoriteList,
            onFavoriteClick = onFavoriteClick,
            onFavoriteDeleteClick = onFavoriteDeleteClick,
            onFavoriteEditClick = onFavoriteEditClick,
            onFavoriteDiscardClick = onFavoriteDiscardClick,
            onFavoriteConfirmClick = onFavoriteConfirmClick,
            onFavoriteNameChange = onFavoriteNameChange,
            isInEditMode = isInEditMode,
            onReorderFavoriteList = onReorderFavoriteList,
            modifier =
                Modifier
                    .fillMaxSize(),
        )
    }
}
