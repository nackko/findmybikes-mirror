/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 20, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.find.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import city.ludos.findmybikes.core.design.theme.Colors
import city.ludos.findmybikes.core.design.theme.FindMyBikesTheme
import org.jetbrains.compose.ui.tooling.preview.Preview

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FindTopAppBar(
    titleMobilityNetworkName: String?,
    subtitleCity: String?,
    subtitleCountry: String?,
    modifier: Modifier = Modifier,
) {
    TopAppBar(
        title = {
            Column {
                FindTopAppBarTitle(mobilityNetworkName = titleMobilityNetworkName)
                FindTopAppBarSubtitle(
                    city = subtitleCity,
                    country = subtitleCountry,
                )
            }
        },
        colors =
            TopAppBarDefaults.topAppBarColors(
                containerColor = Colors.primaryLight,
            ),
        modifier = modifier,
    )
}

@Preview
@Composable
private fun FindTopAppBarPreview() {
    FindMyBikesTheme {
        FindTopAppBar(
            titleMobilityNetworkName = "bixi",
            subtitleCity = "mtl",
            subtitleCountry = "QC",
        )
    }
}
