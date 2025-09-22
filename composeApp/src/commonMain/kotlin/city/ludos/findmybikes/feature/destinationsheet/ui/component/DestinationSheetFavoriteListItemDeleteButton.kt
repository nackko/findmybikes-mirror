/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 11, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import city.ludos.findmybikes.core.design.graphic.Icons
import city.ludos.findmybikes.core.design.theme.Colors
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.delete_favorite_list_item_button_content_description
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun DestinationSheetFavoriteListItemDeleteButton(
    modifier: Modifier = Modifier,
    isVisible: Boolean,
    isEnable: Boolean,
    onClick: () -> Unit,
) {
    DestinationSheetFavoriteListItemEditControlButton(
        modifier = modifier,
        isVisible = isVisible,
        isEnable = isEnable,
        onClick = onClick,
        enableContainerColor = Colors.negativeAction,
        disableContainerColor = Color.Gray,
        iconPainter = painterResource(resource = Icons.Action.Edit.delete),
        iconContentDescription =
            stringResource(resource = Res.string.delete_favorite_list_item_button_content_description),
    )
}
