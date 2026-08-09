/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 20, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.find.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.EaseInOutCubic
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.zIndex
import city.ludos.findmybikes.core.design.layout.Padding
import city.ludos.findmybikes.core.design.layout.Padding.Medium
import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection
import city.ludos.findmybikes.core.gesture.ui.component.MapZoomAsRouletteScroll
import city.ludos.findmybikes.core.list.ui.component.rouletteDetentSize
import city.ludos.findmybikes.feature.find.ui.component.FindTabResources.DESTINATION
import city.ludos.findmybikes.feature.find.ui.component.FindTabResources.ORIGIN
import city.ludos.findmybikes.feature.map.view.ui.FindMapView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FindContent(
    statusBarText: StatusText?,
    statusBarBackgroundColor: Color,
    onTabSelected: (TabSelection) -> Unit,
    currentTabSelection: TabSelection,
    isTripOriginRecapVisible: Boolean,
    isMapCollapsed: Boolean,
    isClearFloatingActionButtonVisible: Boolean,
    onClearButtonClick: () -> Unit,
    isRefreshFabEnable: Boolean,
    isRefreshFloatingActionButtonVisible: Boolean,
    isRefreshFabCircularAnimation: Boolean,
    onRefreshButtonClick: () -> Unit,
    onListNameHeaderClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current

    // Leaving the origin tab closes the keyboard of its filter field (the ViewModel
    // clears the filter text on its side).
    LaunchedEffect(currentTabSelection) {
        if (currentTabSelection != TabSelection.ORIGIN) {
            focusManager.clearFocus(force = true)
        }
    }

    Scaffold(
        modifier = modifier,
        floatingActionButton = {
            Row {
                FindClearActionButton(
                    onclick = onClearButtonClick,
                    isVisible = isClearFloatingActionButtonVisible,
                )

                Spacer(Modifier.width(Padding.Small.L))

                FindRefreshActionButton(
                    onclick = onRefreshButtonClick,
                    isVisible = isRefreshFloatingActionButtonVisible,
                    isEnable = isRefreshFabEnable,
                    isRefreshFabCircularAnimation = isRefreshFabCircularAnimation,
                )
            }
        },
    ) { _ ->
        Column(
            modifier
                .fillMaxSize(),
        ) {
            val pagerState =
                rememberPagerState(
                    initialPage = DESTINATION.ordinal,
                    pageCount = { FindTabResources.entries.size },
                )
            val originListState = rememberLazyListState()
            val destinationListState = rememberLazyListState()
            val activeListState =
                when (FindTabResources.entries[pagerState.currentPage]) {
                    ORIGIN -> originListState
                    DESTINATION -> destinationListState
                }

            val mapWeight by animateFloatAsState(
                targetValue = if (isMapCollapsed) MIN_MAP_WEIGHT else MAP_WEIGHT,
                animationSpec =
                    tween(
                        durationMillis = MAP_COLLAPSE_DURATION_MILLIS,
                        easing = EaseInOutCubic,
                    ),
            )

            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .weight(mapWeight),
            ) {
                MapZoomAsRouletteScroll(
                    listState = activeListState,
                    detentSize = rouletteDetentSize,
                    enabled = !isTripOriginRecapVisible,
                    modifier = Modifier.matchParentSize(),
                ) {
                    FindMapView(Modifier.matchParentSize())
                }

                // Trip recap overlay
                @Suppress("RemoveRedundantQualifierName")
                androidx.compose.animation.AnimatedVisibility(
                    visible = isTripOriginRecapVisible,
                    enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                ) {
                    FindTripOriginRecap(
                        modifier =
                            Modifier
                                .matchParentSize()
                                .background(MaterialTheme.colorScheme.inverseSurface)
                                .padding(top = Medium.M)
                                .zIndex(1f),
                    )
                }

                // Status bar shown on top of the recap
                @Suppress("RemoveRedundantQualifierName")
                androidx.compose.animation.AnimatedVisibility(
                    visible = isTripOriginRecapVisible,
                    enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                    modifier =
                        Modifier
                            .align(Alignment.TopCenter)
                            .zIndex(2f),
                ) {
                    FindStatusBar(
                        statusText = statusBarText,
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .background(statusBarBackgroundColor),
                    )
                }
            }

            // Status bar shown when recap is hidden (optional: give it a gentle slide/fade in)
            AnimatedVisibility(
                visible = !isTripOriginRecapVisible,
                enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                exit = fadeOut(),
            ) {
                FindStatusBar(
                    statusText = statusBarText,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .background(statusBarBackgroundColor),
                )
            }

            FindTabRow(
                modifier = Modifier.fillMaxWidth(),
                pagerState = pagerState,
            )
            FindHorizontalPager(
                modifier =
                    Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                onListNameHeaderClick = onListNameHeaderClick,
                onPageSelected = onTabSelected,
                currentTabSelection = currentTabSelection,
                pagerState = pagerState,
                originListState = originListState,
                destinationListState = destinationListState,
            )
        }
    }
}

private const val MAP_WEIGHT = 0.60f

// Compose requires a strictly positive weight; the floor keeps the native map view
// composed while visually collapsed (recreating it on re-inflate would reload it).
private const val MIN_MAP_WEIGHT = 0.0001f

private const val MAP_COLLAPSE_DURATION_MILLIS = 250
