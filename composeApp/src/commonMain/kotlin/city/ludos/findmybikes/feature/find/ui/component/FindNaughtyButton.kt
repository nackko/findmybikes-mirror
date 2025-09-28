/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 20, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.find.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import city.ludos.findmybikes.core.design.theme.FindMyBikesTheme
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.location_permission_required
import findmybikes.composeapp.generated.resources.open_settings
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
internal fun FindNaughtyButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = CenterHorizontally,
        modifier = modifier,
    ) {
        Text(
            text = stringResource(resource = Res.string.location_permission_required),
        )
        OutlinedButton(
            modifier =
                Modifier
                    .testTag(tag = NAUGHTY_BUTTON_TAG),
            onClick = onClick,
            content = {
                Text(
                    text = stringResource(resource = Res.string.open_settings),
                )
            },
        )
    }
}

@Preview
@Composable
private fun FindNaughtyButtonPreview() {
    FindMyBikesTheme {
        FindNaughtyButton(
            onClick = { },
        )
    }
}

internal const val NAUGHTY_BUTTON_TAG = "FindUi:NaughtyButton"
