/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 27, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import city.ludos.findmybikes.core.design.graphic.Icons
import city.ludos.findmybikes.core.design.layout.Size
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.question_mark_glyph
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun DestinationSheetTitle(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
    ) {
        Image(
            painterResource(resource = Icons.Pin.Destination.default),
            contentDescription = null,
            modifier =
                Modifier
                    .size(Size.Medium.L),
        )

        Text(
            text = stringResource(resource = Res.string.question_mark_glyph),
            style = MaterialTheme.typography.headlineLarge,
            modifier = modifier,
        )
    }
}
