/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 28, 2025 by nackko.
 */

package city.ludos.findmybikes.core.list.ui.component

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
internal fun ListRouletteBottomPadder(modifier: Modifier = Modifier) {
    Spacer(
        modifier =
            modifier.height(
                rouletteRowMinHeight * 4 + highlighterSize / 2,
            ),
    )
}
