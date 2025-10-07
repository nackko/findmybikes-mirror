/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on October 07, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.aboutsheet.ui.component

import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.design.graphic.Icons
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.about_item_collapse_button_content_description
import findmybikes.composeapp.generated.resources.about_item_expand_button_content_description
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@KoverExclude
@Composable
internal fun AboutExpandableItemIcon(
    modifier: Modifier = Modifier,
    isExpanded: Boolean,
) {
    Icon(
        modifier = modifier,
        painter =
            painterResource(
                resource =
                    if (isExpanded) {
                        Icons.Action.collapse
                    } else {
                        Icons.Action.expand
                    },
            ),
        contentDescription =
            if (isExpanded) {
                stringResource(resource = Res.string.about_item_collapse_button_content_description)
            } else {
                stringResource(resource = Res.string.about_item_expand_button_content_description)
            },
    )
}
