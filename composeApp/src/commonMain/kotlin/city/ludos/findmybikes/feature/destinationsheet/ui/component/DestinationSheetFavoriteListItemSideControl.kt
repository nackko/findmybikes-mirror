/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 12, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment.Companion.Center
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp

@Composable
internal fun FavoriteListItemSideControl(
    modifier: Modifier = Modifier,
    targetWidth: Dp,
    visible: Boolean,
    enter: EnterTransition,
    exit: ExitTransition,
    label: String,
    content: @Composable AnimatedVisibilityScope.() -> Unit,
) {
    val width by animateDpAsState(
        targetValue = targetWidth,
        animationSpec = WIDTH_SPRING_SPEC,
        label = label,
    )
    Box(
        modifier =
            modifier
                .width(width),
        contentAlignment = Center,
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = enter,
            exit = exit,
            content = content,
        )
    }
}
