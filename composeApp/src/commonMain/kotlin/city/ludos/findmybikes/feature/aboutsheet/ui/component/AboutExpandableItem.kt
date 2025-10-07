/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on October 06, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.aboutsheet.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.times
import city.ludos.findmybikes.core.design.layout.Padding
import city.ludos.findmybikes.feature.aboutsheet.ui.AboutExpandableItemUiModel

@Composable
internal fun AboutExpandableItem(
    modifier: Modifier = Modifier,
    model: AboutExpandableItemUiModel,
    level: Int,
    expandedIds: Set<String>,
    onClick: (String) -> Unit,
    childrenContent: @Composable () -> Unit,
    content: @Composable RowScope.() -> Unit,
) {
    val isExpanded = expandedIds.contains(model.id)
    val indentation = level * INDENT_SIZE

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .clickable {
                    onClick(model.id)
                }.height(IntrinsicSize.Min)
                .padding(vertical = Padding.Small.M)
                .padding(start = Padding.Small.L + indentation, end = Padding.Small.L),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = CenterVertically,
    ) {
        content()
        AboutExpandableItemIcon(
            isExpandable = model.hasChildren,
            isExpanded = isExpanded,
        )
    }

    AnimatedVisibility(
        visible = isExpanded,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
    ) {
        childrenContent()
    }

    HorizontalDivider()
}

internal val INDENT_SIZE = Padding.Small.S
