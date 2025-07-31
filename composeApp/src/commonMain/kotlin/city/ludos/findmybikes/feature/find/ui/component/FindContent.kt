/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 20, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.find.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection
import city.ludos.findmybikes.feature.map.view.ui.FindMapView

@Composable
internal fun FindContent(
    onPageSelected: (TabSelection) -> Unit,
    isClearFloatingActionButtonVisible: Boolean,
    onClearButtonClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        floatingActionButton = {
            FindClearActionButton(
                onclick = onClearButtonClick,
                isVisible = isClearFloatingActionButtonVisible,
            )
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier.padding(paddingValues),
        ) {
            FindHorizontalPager(
                onPageSelected = onPageSelected,
                modifier =
                    Modifier
                        .weight(1f),
            )

            FindMapView(
                modifier =
                    Modifier
                        .weight(1f)
                        .fillMaxWidth(),
            )
        }
    }
}
