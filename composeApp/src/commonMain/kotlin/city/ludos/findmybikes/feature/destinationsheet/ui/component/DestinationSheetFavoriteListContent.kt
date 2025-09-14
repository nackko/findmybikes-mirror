/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 07, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.ui.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import city.ludos.findmybikes.feature.destinationsheet.ui.FavoriteUiModel
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

@Composable
internal fun DestinationSheetFavoriteListContent(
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
    val lazyListState = rememberLazyListState()
    val hapticFeedback = LocalHapticFeedback.current

    val reorderableLazyListState =
        rememberReorderableLazyListState(lazyListState) { from, to ->
            onReorderFavoriteList(from.index, to.index)
            hapticFeedback.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
        }

    LazyColumn(
        state = lazyListState,
        modifier =
            modifier
                .testTag(FAVORITE_LIST_TAG),
    ) {
        items(items = favoriteList, key = { favoriteUiModel -> favoriteUiModel.id }) { favoriteUiModel ->
            ReorderableItem(reorderableLazyListState, key = favoriteUiModel.id) { _ ->
                DestinationSheetFavoriteListItem(
                    favorite = favoriteUiModel,
                    onFavoriteClick = onFavoriteClick,
                    onFavoriteEditClick = onFavoriteEditClick,
                    onFavoriteDeleteClick = onFavoriteDeleteClick,
                    onFavoriteDiscardClick = onFavoriteDiscardClick,
                    onFavoriteConfirmClick = onFavoriteConfirmClick,
                    onFavoriteNameChange = onFavoriteNameChange,
                    isFavoriteListInEditMode = isInEditMode,
                    draggableScope = this,
                    modifier =
                        Modifier
                            .testTag("$FAVORITE_ITEM_TAG:${favoriteUiModel.id}")
                            .fillMaxWidth(),
                )
            }
            HorizontalDivider()
        }
    }
}

internal const val FAVORITE_ITEM_TAG = "DestinationSheetUi:FavoriteItem"
