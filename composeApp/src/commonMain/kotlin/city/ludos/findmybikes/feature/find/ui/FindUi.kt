/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 17, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.find.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.feature.originlist.ui.OriginListView

@KoverExclude
@Composable
internal fun FindView(modifier: Modifier = Modifier) {
    FindUi(
        modifier = modifier,
    )
}

@Composable
internal fun FindUi(modifier: Modifier = Modifier) {
    OriginListView(
        modifier = modifier,
    )
}
