/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 18, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.find.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import city.ludos.findmybikes.core.design.graphic.Icons
import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection
import city.ludos.findmybikes.feature.destinationlist.ui.DestinationListView
import city.ludos.findmybikes.feature.find.ui.component.FindTabResources.DESTINATION
import city.ludos.findmybikes.feature.find.ui.component.FindTabResources.ORIGIN
import city.ludos.findmybikes.feature.originlist.ui.OriginListView
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.tab_destination_icon_content_description
import findmybikes.composeapp.generated.resources.tab_origin_icon_content_description
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FindHorizontalPager(
    modifier: Modifier = Modifier,
    onListNameHeaderClick: () -> Unit,
    onPageSelected: (TabSelection) -> Unit,
    currentTabSelection: TabSelection,
    pagerState: PagerState,
    originListState: LazyListState = rememberLazyListState(),
    destinationListState: LazyListState = rememberLazyListState(),
) {
    LaunchedEffect(pagerState) {
        snapshotFlow {
            pagerState.currentPage to pagerState.isScrollInProgress
        }.collect { (page, isScrolling) ->
            if (!isScrolling) {
                onPageSelected(TabSelection.entries.getOrElse(index = page) { TabSelection.ORIGIN })
            }
        }
    }

    LaunchedEffect(currentTabSelection) {
        pagerState.animateScrollToPage(
            page = currentTabSelection.ordinal,
        )
    }

    Column(
        modifier =
            modifier
                .testTag(tag = ROOT_COLUMN_TAG)
                .fillMaxSize(),
    ) {
        HorizontalPager(
            state = pagerState,
            modifier =
                Modifier
                    .testTag(tag = HORIZONTAL_PAGER_TAG)
                    .weight(1f),
        ) { page ->
            when (FindTabResources.entries[page]) {
                ORIGIN -> {
                    OriginListView(
                        modifier =
                            Modifier
                                .testTag(tag = ORIGIN_TAB_TAG),
                        onListNameHeaderClick = onListNameHeaderClick,
                        listState = originListState,
                    )
                }
                DESTINATION -> {
                    DestinationListView(
                        modifier =
                            Modifier
                                .testTag(tag = DESTINATION_TAB_TAG),
                        onListNameHeaderClick = onListNameHeaderClick,
                        listState = destinationListState,
                    )
                }
            }
        }
    }
}

enum class FindTabResources(
    val iconResource: DrawableResource,
    val contentDescriptionResource: StringResource,
) {
    ORIGIN(
        iconResource = Icons.Pin.Origin.inverse,
        contentDescriptionResource = Res.string.tab_origin_icon_content_description,
    ),
    DESTINATION(
        iconResource = Icons.Pin.Destination.inverse,
        contentDescriptionResource = Res.string.tab_destination_icon_content_description,
    ),
}

internal const val ROOT_COLUMN_TAG = "FindTabs:RootColumn"
internal const val HORIZONTAL_PAGER_TAG = "FindTabs:HorizontalPager"
internal const val ORIGIN_TAB_TAG = "FindTabs:OriginTab"
internal const val DESTINATION_TAB_TAG = "FindTabs:DestinationTab"
