/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 07, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.ui.component

import androidx.compose.animation.core.EaseInOutCubic
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign

@Composable
internal fun DestinationSheetFavoriteListItemName(
    text: String,
    textAlign: TextAlign,
    textAlpha: Float,
    modifier: Modifier = Modifier,
) {
    val animatedAlpha by animateFloatAsState(
        targetValue = textAlpha,
        animationSpec =
            tween(
                durationMillis = TEXT_ALPHA_ANIMATION_DURATION_MILLIS,
                easing = EaseInOutCubic,
            ),
        label = TEXT_ALPHA_ANIMATION_LABEL,
    )

    Text(
        modifier =
            modifier
                .testTag(tag = DESTINATION_FAVORITE_ITEM_NAME_TAG)
                .alpha(animatedAlpha),
        text = text,
        style = MaterialTheme.typography.titleMedium,
        textAlign = textAlign,
    )
}

internal const val DESTINATION_FAVORITE_ITEM_NAME_TAG = "DestinationSheetFavoriteListItem:Name"

private const val TEXT_ALPHA_ANIMATION_DURATION_MILLIS = 180
private const val TEXT_ALPHA_ANIMATION_LABEL = "nameAlpha"
