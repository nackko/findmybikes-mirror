/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 11, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.ui.component

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import city.ludos.findmybikes.core.design.graphic.Icons
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.reorder_favorite_list_item_button_content_description
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import sh.calvin.reorderable.ReorderableCollectionItemScope

@Composable
internal fun DestinationSheetFavoriteListItemDragHandle(
    modifier: Modifier = Modifier,
    draggableScope: ReorderableCollectionItemScope,
) {
    val hapticFeedback = LocalHapticFeedback.current

    IconButton(
        modifier =
            modifier
                .testTag(tag = DESTINATION_FAVORITE_ITEM_DRAG_HANDLE_TAG)
                .then(
                    with(draggableScope) {
                        Modifier.draggableHandle(
                            onDragStarted = {
                                hapticFeedback.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
                            },
                            onDragStopped = {
                                hapticFeedback.performHapticFeedback(HapticFeedbackType.GestureEnd)
                            },
                        )
                    },
                ),
        onClick = {},
    ) {
        Icon(
            modifier =
                Modifier
                    .testTag(tag = DESTINATION_FAVORITE_ITEM_DRAG_ICON_TAG),
            painter = painterResource(resource = Icons.Action.drag),
            contentDescription = stringResource(resource = Res.string.reorder_favorite_list_item_button_content_description),
            tint = Color.Gray,
        )
    }
}

internal const val DESTINATION_FAVORITE_ITEM_DRAG_HANDLE_TAG =
    "DestinationSheetFavoriteListItem:DragHandle"
internal const val DESTINATION_FAVORITE_ITEM_DRAG_ICON_TAG =
    "DestinationSheetFavoriteListItem:DragIcon"
