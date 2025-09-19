/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 20, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.find.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import city.ludos.findmybikes.core.design.layout.Padding
import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection
import city.ludos.findmybikes.feature.map.view.ui.FindMapView
import city.ludos.findmybikes.feature.triprecap.ui.TripRecapView

@Composable
internal fun FindContent(
    statusBarText: StatusText?,
    statusBarBackgroundColor: Color,
    onTabSelected: (TabSelection) -> Unit,
    currentTabSelection: TabSelection,
    isTripRecapVisible: Boolean,
    isTripOriginRecapVisible: Boolean,
    isClearFloatingActionButtonVisible: Boolean,
    isAddToFavoriteFloatingActionButtonVisible: Boolean,
    onClearButtonClick: () -> Unit,
    onAddFavoriteButtonClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        floatingActionButton = {
            Column {
                FindAddFavoriteActionButton(
                    onclick = onAddFavoriteButtonClick,
                    isVisible = isAddToFavoriteFloatingActionButtonVisible,
                )
                Spacer(
                    modifier =
                        Modifier
                            .height(Padding.Small.L),
                )
                FindClearActionButton(
                    onclick = onClearButtonClick,
                    isVisible = isClearFloatingActionButtonVisible,
                )
            }
        },
    ) { _ ->
        Column(
            modifier =
                modifier
                    .fillMaxSize(),
        ) {
            FindStatusBar(
                statusText = statusBarText,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .background(color = statusBarBackgroundColor),
            )
            FindHorizontalPager(
                onPageSelected = onTabSelected,
                currentTabSelection = currentTabSelection,
                isTripOriginRecapVisible = isTripOriginRecapVisible,
                modifier =
                    Modifier
                        .weight(1f)
                        .fillMaxWidth(),
            )

            FindMapView(
                modifier =
                    Modifier
                        .weight(1f)
                        .fillMaxWidth(),
            )
        }

        Box(
            contentAlignment = Alignment.BottomStart,
            modifier =
                Modifier
                    .fillMaxSize(),
        ) {
            AnimatedVisibility(
                visible = isTripRecapVisible,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                TripRecapView(
                    modifier =
                        Modifier
                            .testTag(tag = TRIP_RECAP_VIEW_TEST_TAG),
                )
            }
        }
    }
}

internal const val TRIP_RECAP_VIEW_TEST_TAG = "FindContent:TripRecapView"
