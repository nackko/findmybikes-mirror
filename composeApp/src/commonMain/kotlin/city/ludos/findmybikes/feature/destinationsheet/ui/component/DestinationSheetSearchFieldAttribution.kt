/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 08, 2026 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.CenterEnd
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import city.ludos.findmybikes.core.design.theme.Alpha.OPAQUE
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.here_power
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
internal fun DestinationSheetSearchFieldAttribution(
    attributionTextAlpha: Float,
    modifier: Modifier = Modifier,
) {
    Box(
        contentAlignment = CenterEnd,
        modifier =
            modifier
                .alpha(attributionTextAlpha)
                .fillMaxWidth(),
    ) {
        Text(
            text = stringResource(Res.string.here_power),
            style = MaterialTheme.typography.labelSmall,
        )
    }
}

@Preview
@Composable
private fun DestinationSheetSearchFieldAttributionPreview() {
    DestinationSheetSearchFieldAttribution(
        attributionTextAlpha = OPAQUE,
    )
}
