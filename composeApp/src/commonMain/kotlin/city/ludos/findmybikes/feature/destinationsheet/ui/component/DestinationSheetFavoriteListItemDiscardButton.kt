/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 13, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.Center
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import city.ludos.findmybikes.core.design.graphic.Icons
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.favorite_list_item_edition_cancel_button_content_description
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun DestinationSheetFavoriteListItemDiscardButton(
    modifier: Modifier = Modifier,
    isVisible: Boolean,
    isCountdownVisible: Boolean,
    countdownProgressPercents: Float,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier,
        contentAlignment = Center,
    ) {
        DestinationSheetFavoriteListItemEditControlButton(
            isVisible = isVisible,
            isEnable = true,
            onClick = onClick,
            enableContainerColor = MaterialTheme.colorScheme.secondary,
            disableContainerColor = Color.Gray,
            iconPainter = painterResource(resource = Icons.Action.Edit.discard),
            iconContentDescription =
                stringResource(
                    resource = Res.string.favorite_list_item_edition_cancel_button_content_description,
                ),
        )

        if (isVisible && isCountdownVisible) {
            CircularProgressIndicator(
                progress = { countdownProgressPercents },
                modifier =
                    Modifier
                        .scale(1.2f),
                // Slightly larger than typical IconButton
                color = MaterialTheme.colorScheme.primary,
                trackColor = Color.Transparent,
                strokeWidth = 5.dp,
            )
        }
    }
}
