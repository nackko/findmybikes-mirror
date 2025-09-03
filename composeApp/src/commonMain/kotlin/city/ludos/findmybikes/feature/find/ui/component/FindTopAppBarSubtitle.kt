/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 20, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.find.ui.component

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import city.ludos.findmybikes.core.design.theme.Colors
import city.ludos.findmybikes.core.design.theme.FindMyBikesTheme
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.location_template
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FindTopAppBarSubtitle(
    city: String?,
    country: String?,
    modifier: Modifier = Modifier,
) {
    if (city != null && country != null) {
        Text(
            text =
                stringResource(
                    resource = Res.string.location_template,
                    city,
                    country,
                ),
            style = MaterialTheme.typography.bodyMedium,
            fontStyle = FontStyle.Italic,
            color = Colors.onPrimaryLight,
            modifier =
                modifier
                    .testTag(tag = FIND_TOP_APP_BAR_SUBTITLE_TAG),
        )
    }
}

@Preview
@Composable
private fun FindTopAppBarPreview() {
    FindMyBikesTheme {
        FindTopAppBarSubtitle(
            city = "Mtl",
            country = "QC",
        )
    }
}

internal const val FIND_TOP_APP_BAR_SUBTITLE_TAG = "FindTopAppBarSubtitle"
