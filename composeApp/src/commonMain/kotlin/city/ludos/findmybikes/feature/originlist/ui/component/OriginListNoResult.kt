/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 08, 2026 by nackko.
 */

package city.ludos.findmybikes.feature.originlist.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.Center
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import city.ludos.findmybikes.core.design.layout.Padding
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.no_search_result
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
internal fun OriginListNoResult(modifier: Modifier = Modifier) {
    Box(
        modifier =
            modifier
                .testTag(tag = ORIGIN_LIST_NO_RESULT_TAG)
                .padding(vertical = Padding.Medium.M),
        contentAlignment = Center,
    ) {
        Text(
            text = stringResource(resource = Res.string.no_search_result),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Preview
@Composable
private fun OriginListNoResultPreview() {
    OriginListNoResult()
}

internal const val ORIGIN_LIST_NO_RESULT_TAG = "OriginListNoResult:Box"
