/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on October 07, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.aboutsheet.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import city.ludos.findmybikes.core.annotation.KoverExclude

@KoverExclude
@Composable
internal fun AboutDependencyRootItemContent(
    modifier: Modifier = Modifier,
    name: String,
    description: String,
) {
    Column(
        modifier = modifier,
    ) {
        AboutDependencyRootItemName(
            name = name,
        )
        AboutDependencyLeafItemDescription(
            description = description,
        )
    }
}
