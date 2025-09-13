/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 13, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.ui.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import city.ludos.findmybikes.core.design.graphic.Icons
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.favorite_list_item_edition_cancel_button_content_description
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun DestinationSheetFavoriteListItemDiscardButton(
    modifier: Modifier = Modifier,
    isVisible: Boolean,
    onClick: () -> Unit,
) {
    DestinationSheetFavoriteListItemEditControlButton(
        modifier = modifier,
        isVisible = isVisible,
        isEnable = true,
        onClick = onClick,
        enableContainerColor = MaterialTheme.colorScheme.secondary,
        disableContainerColor = Color.Gray,
        iconPainter = painterResource(resource = Icons.Action.clear),
        iconContentDescription =
            stringResource(
                resource = Res.string.favorite_list_item_edition_cancel_button_content_description,
            ),
    )
}
