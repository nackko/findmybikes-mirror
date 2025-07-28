/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 27, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.ui.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.where_to_today
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun DestinationSheetTitle(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(Res.string.where_to_today),
        style = MaterialTheme.typography.titleLarge,
        modifier = modifier,
    )
}
