/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 11, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.ui.component

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults.iconButtonColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import city.ludos.findmybikes.core.design.graphic.Icons
import city.ludos.findmybikes.core.design.theme.Colors
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.delete_favorite_list_item_button_content_description
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun DestinationSheetFavoriteListItemDeleteButton(modifier: Modifier = Modifier) {
    IconButton(
        modifier =
            modifier
                .testTag(tag = DESTINATION_FAVORITE_ITEM_DELETE_BUTTON_TAG),
        onClick = {},
        colors =
            iconButtonColors(
                containerColor = Colors.negativeAction,
            ),
    ) {
        Icon(
            modifier =
                Modifier
                    .testTag(tag = DESTINATION_FAVORITE_ITEM_DELETE_ICON_TAG),
            painter = painterResource(resource = Icons.Action.delete),
            contentDescription = stringResource(resource = Res.string.delete_favorite_list_item_button_content_description),
            tint = Color.White.copy(alpha = ACTION_ICON_ALPHA),
        )
    }
}

private const val ACTION_ICON_ALPHA = 0.7f

internal const val DESTINATION_FAVORITE_ITEM_DELETE_BUTTON_TAG = "DestinationSheetFavoriteListItem:DeleteButton"

internal const val DESTINATION_FAVORITE_ITEM_DELETE_ICON_TAG =
    "DestinationSheetFavoriteListItem:DeleteIcon"
