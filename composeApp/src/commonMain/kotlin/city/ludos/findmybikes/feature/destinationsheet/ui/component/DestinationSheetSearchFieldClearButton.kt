/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 22, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.ui.component

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import city.ludos.findmybikes.core.design.graphic.Icons
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.search_field_clear_button_content_description
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun DestinationSheetSearchFieldClearButton(
    modifier: Modifier = Modifier,
    isVisible: Boolean,
    onClick: () -> Unit,
) {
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
            modifier =
                modifier
                    .testTag(tag = DESTINATION_FAVORITE_ITEM_EDIT_CONTROL_BUTTON_TAG),
            colors =
                iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                ),
            onClick = onClick,
        ) {
            Icon(
                modifier =
                    Modifier
                        .testTag(tag = DESTINATION_FAVORITE_ITEM_EDIT_CONTROL_BUTTON_ICON_TAG),
                painter = painterResource(resource = Icons.Action.clear),
                contentDescription = stringResource(resource = Res.string.search_field_clear_button_content_description),
                tint = MaterialTheme.colorScheme.onSecondary,
            )
        }
    }
}
