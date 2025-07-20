/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 20, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.find.ui.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import city.ludos.findmybikes.core.design.theme.FindMyBikesTheme
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.unknown_error
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
internal fun FindErrorText(
    message: String?,
    modifier: Modifier = Modifier,
) {
    Text(
        text = message ?: stringResource(resource = Res.string.unknown_error),
        style = MaterialTheme.typography.titleLarge,
        modifier = modifier,
    )
}

@Preview
@Composable
private fun FindErrorTextPreview() {
    FindMyBikesTheme {
        FindErrorText(
            message = "error message",
        )
    }
}
