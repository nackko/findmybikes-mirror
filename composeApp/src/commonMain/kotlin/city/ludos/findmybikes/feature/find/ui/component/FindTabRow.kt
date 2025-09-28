/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 27, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.find.ui.component

import androidx.compose.foundation.pager.PagerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import city.ludos.findmybikes.core.design.theme.Colors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FindTabRow(
    modifier: Modifier = Modifier,
    pagerState: PagerState,
) {
    SecondaryTabRow(
        modifier = modifier,
        selectedTabIndex = pagerState.currentPage,
        containerColor = MaterialTheme.colorScheme.surface,
        indicator = {
            TabRowDefaults.SecondaryIndicator(
                modifier =
                    Modifier
                        .tabIndicatorOffset(selectedTabIndex = pagerState.currentPage),
                color = Colors.secondaryLight,
            )
        },
    ) {
        FindTabResources.entries.forEachIndexed { index, tab ->
            FindTab(
                pagerState = pagerState,
                index = index,
                iconResource = tab.iconResource,
                contentDescriptionResource = tab.contentDescriptionResource,
            )
        }
    }
}
