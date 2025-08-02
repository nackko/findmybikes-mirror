/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 02, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.originlist.ui.component

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.TopCenter
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun OriginListPullRefreshBox(
    modifier: Modifier = Modifier,
    isRefreshing: Boolean,
    onPullToRefresh: () -> Unit,
    isSystemInDarkTheme: Boolean,
    content: @Composable BoxScope.() -> Unit,
) {
    val state = rememberPullToRefreshState()

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onPullToRefresh,
        state = state,
        indicator = {
            PullToRefreshDefaults.Indicator(
                state = state,
                color = MaterialTheme.colorScheme.secondary,
                containerColor =
                    if (isSystemInDarkTheme) {
                        MaterialTheme.colorScheme.inverseSurface
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
                isRefreshing = isRefreshing,
                modifier =
                    Modifier
                        .align(alignment = TopCenter),
            )
        },
        modifier =
            modifier
                .testTag(tag = PULL_TO_REFRESH_TAG),
    ) {
        content()
    }
}

internal const val PULL_TO_REFRESH_TAG = "OriginListPullRefreshBox"
