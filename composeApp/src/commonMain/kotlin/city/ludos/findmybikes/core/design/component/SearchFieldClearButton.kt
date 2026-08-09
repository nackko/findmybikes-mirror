/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 08, 2026 by nackko.
 */

package city.ludos.findmybikes.core.design.component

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
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
internal fun SearchFieldClearButton(
    isVisible: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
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
                    .testTag(tag = SEARCH_FIELD_CLEAR_BUTTON_TAG),
            colors =
                iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                ),
            onClick = onClick,
        ) {
            Icon(
                modifier =
                    Modifier
                        .testTag(tag = SEARCH_FIELD_CLEAR_BUTTON_ICON_TAG),
                painter = painterResource(resource = Icons.Action.clear),
                contentDescription = stringResource(resource = Res.string.search_field_clear_button_content_description),
                tint = MaterialTheme.colorScheme.onSecondary,
            )
        }
    }
}

@Preview
@Composable
private fun SearchFieldClearButtonPreview() {
    SearchFieldClearButton(
        isVisible = true,
        onClick = {},
    )
}

internal const val SEARCH_FIELD_CLEAR_BUTTON_TAG = "SearchFieldClearButton:Button"
internal const val SEARCH_FIELD_CLEAR_BUTTON_ICON_TAG = "SearchFieldClearButton:Icon"
