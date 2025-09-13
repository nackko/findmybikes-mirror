/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 13, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring.DampingRatioMediumBouncy
import androidx.compose.animation.core.Spring.StiffnessLow
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults.iconButtonColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.testTag
import city.ludos.findmybikes.core.design.theme.Alpha.SEVENTY_PERCENT

@Composable
fun DestinationSheetFavoriteListItemEditControlButton(
    modifier: Modifier = Modifier,
    isVisible: Boolean,
    isEnable: Boolean,
    enableContainerColor: Color,
    disableContainerColor: Color,
    iconPainter: Painter,
    iconContentDescription: String,
    onClick: () -> Unit,
) {
    val animatedContainerColor by animateColorAsState(
        targetValue =
            if (isEnable) {
                enableContainerColor
            } else {
                disableContainerColor
            },
        animationSpec =
            spring(
                dampingRatio = DampingRatioMediumBouncy,
                stiffness = StiffnessLow,
            ),
        label = "containerColorAnimation",
    )

    AnimatedVisibility(
        visible = isVisible,
        enter =
            scaleIn(
                animationSpec =
                    spring(
                        dampingRatio = DampingRatioMediumBouncy,
                        stiffness = StiffnessLow,
                    ),
            ) + fadeIn(),
        exit = scaleOut() + fadeOut(),
    ) {
        IconButton(
            enabled = isEnable,
            modifier =
                modifier
                    .testTag(tag = DESTINATION_FAVORITE_ITEM_EDIT_CONTROL_BUTTON_TAG),
            onClick = onClick,
            colors =
                iconButtonColors(
                    containerColor = animatedContainerColor,
                    disabledContainerColor = animatedContainerColor,
                ),
        ) {
            Icon(
                modifier =
                    Modifier
                        .testTag(tag = DESTINATION_FAVORITE_ITEM_EDIT_CONTROL_BUTTON_ICON_TAG),
                painter = iconPainter,
                contentDescription = iconContentDescription,
                tint = Color.White.copy(alpha = SEVENTY_PERCENT),
            )
        }
    }
}

internal const val DESTINATION_FAVORITE_ITEM_EDIT_CONTROL_BUTTON_TAG =
    "DestinationSheetFavoriteListItem:ControlButton"

internal const val DESTINATION_FAVORITE_ITEM_EDIT_CONTROL_BUTTON_ICON_TAG =
    "DestinationSheetFavoriteListItem:ControlIcon"
