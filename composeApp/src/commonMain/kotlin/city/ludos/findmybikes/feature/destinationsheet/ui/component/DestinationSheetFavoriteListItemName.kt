/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 07, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.ui.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign

@Composable
internal fun DestinationSheetFavoriteListItemName(
    text: String,
    textAlign: TextAlign,
    modifier: Modifier = Modifier,
) {
    Text(
        modifier =
            modifier
                .testTag(tag = DESTINATION_FAVORITE_ITEM_NAME_TAG),
        text = text,
        style = MaterialTheme.typography.titleMedium,
        textAlign = textAlign,
    )
}

internal const val DESTINATION_FAVORITE_ITEM_NAME_TAG = "DestinationSheetFavoriteListItem:Name"
