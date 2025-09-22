/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 11, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.find.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import city.ludos.findmybikes.core.design.graphic.Icons
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.cancel_favorite_list_edition_button_content_description
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun FindFavoriteListDiscardButton(
    isVisible: Boolean,
    onclick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = isVisible,
        enter =
            scaleIn(
                animationSpec =
                    spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow,
                    ),
            ) + fadeIn(),
        exit = scaleOut() + fadeOut(),
    ) {
        FloatingActionButton(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            onClick = onclick,
            content = {
                Icon(
                    painter = painterResource(resource = Icons.Action.Edit.discard),
                    contentDescription = stringResource(resource = Res.string.cancel_favorite_list_edition_button_content_description),
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            },
            modifier =
                modifier
                    .testTag(CANCEL_FAVORITE_LIST_EDITION_BUTTON_TEST_TAG),
        )
    }
}

internal const val CANCEL_FAVORITE_LIST_EDITION_BUTTON_TEST_TAG = "DestinaitonSheetUi:CancelFavoriteListEditionButton"
