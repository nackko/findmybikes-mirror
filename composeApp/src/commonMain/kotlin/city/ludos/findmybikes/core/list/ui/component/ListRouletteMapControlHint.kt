/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 28, 2025 by nackko.
 */

package city.ludos.findmybikes.core.list.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import city.ludos.findmybikes.core.design.graphic.Icons
import city.ludos.findmybikes.core.design.theme.Alpha
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.map_control_scroll
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ListRouletteMapControlHint(modifier: Modifier = Modifier) {
    val controlContentDescription = stringResource(resource = Res.string.map_control_scroll)

    Row(
        modifier =
            modifier
                .height(height = rouletteRowMinHeight * 2)
                .fillMaxWidth()
                .semantics(mergeDescendants = true) {
                    contentDescription = controlContentDescription
                },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        ListRouletteMapControlHintIcon(
            painter = painterResource(resource = Icons.Roulette.scroll),
        )

        ListRouletteMapControlHintIcon(
            modifier =
                Modifier
                    .alpha(Alpha.FIFTY_PERCENT),
            painter = painterResource(resource = Icons.Roulette.zoomIn),
        )
        Text(
            modifier =
                Modifier
                    .alpha(Alpha.FIFTY_PERCENT),
            text = "/",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        ListRouletteMapControlHintIcon(
            modifier =
                Modifier
                    .alpha(Alpha.FIFTY_PERCENT),
            painter = painterResource(resource = Icons.Roulette.zoomOut),
        )

        ListRouletteMapControlHintIcon(
            painter = painterResource(resource = Icons.Roulette.scroll),
        )
    }
}
