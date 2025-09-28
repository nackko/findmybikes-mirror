/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 20, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.find.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import city.ludos.findmybikes.core.design.graphic.Icons
import city.ludos.findmybikes.core.design.theme.FindMyBikesTheme
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.info
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FindTopAppBar(
    titleMobilityNetworkName: String,
    onInfoButtonClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TopAppBar(
        modifier = modifier,
        title = {
            Column {
                FindTopAppBarTitle()
                FindTopAppBarSubtitle(
                    mobilityNetworkName = titleMobilityNetworkName,
                )
            }
        },
        actions = {
            IconButton(
                modifier = Modifier,
                onClick = onInfoButtonClick,
            ) {
                Icon(
                    painter = painterResource(Icons.Action.info),
                    contentDescription = stringResource(resource = Res.string.info),
                    tint = MaterialTheme.colorScheme.onPrimary,
                )
            }
        },
        colors =
            TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primary,
            ),
    )
}

@Preview
@Composable
private fun FindTopAppBarPreview() {
    FindMyBikesTheme {
        FindTopAppBar(
            titleMobilityNetworkName = "bixi",
            onInfoButtonClick = {},
        )
    }
}
