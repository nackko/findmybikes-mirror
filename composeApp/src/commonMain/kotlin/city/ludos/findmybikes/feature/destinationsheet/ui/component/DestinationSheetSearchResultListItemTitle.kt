/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 27, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.ui.component

import androidx.compose.foundation.basicMarquee
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag

@Composable
fun DestinationSheetSearchResultListItemTitle(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        modifier =
            modifier
                .testTag(tag = SEARCH_RESULT_TITLE_TAG)
                .basicMarquee(iterations = Int.MAX_VALUE),
    )
}

internal const val SEARCH_RESULT_TITLE_TAG = "DestinationSheetUi:ResultItem:Title"
