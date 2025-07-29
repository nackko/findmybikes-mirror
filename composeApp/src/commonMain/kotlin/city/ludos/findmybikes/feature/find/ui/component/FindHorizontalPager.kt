/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 18, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.find.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment.Companion.TopCenter
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import city.ludos.findmybikes.core.design.layout.Padding.Medium
import city.ludos.findmybikes.core.design.theme.Colors
import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection
import city.ludos.findmybikes.feature.find.ui.component.FindTabResources.DESTINATION
import city.ludos.findmybikes.feature.find.ui.component.FindTabResources.ORIGIN
import city.ludos.findmybikes.feature.originlist.ui.OriginListView
import city.ludos.findmybikes.feature.originrecap.ui.TripOriginRecapView
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.icon_pin_a
import findmybikes.composeapp.generated.resources.icon_pin_b
import findmybikes.composeapp.generated.resources.tab_destination_icon_content_description
import findmybikes.composeapp.generated.resources.tab_origin_icon_content_description
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FindHorizontalPager(
    onPageSelected: (TabSelection) -> Unit,
    modifier: Modifier = Modifier,
) {
    val pagerState =
        rememberPagerState(
            initialPage = DESTINATION.ordinal,
            pageCount = { FindTabResources.entries.size },
        )

    LaunchedEffect(pagerState) {
        snapshotFlow {
            pagerState.currentPage to pagerState.isScrollInProgress
        }.collect { (page, isScrolling) ->
            if (!isScrolling) {
                onPageSelected(TabSelection.entries.getOrElse(index = page) { TabSelection.ORIGIN })
            }
        }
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
                    )
                }
                DESTINATION -> {
                    Box(
                        modifier =
                            Modifier
                                .testTag(tag = DESTINATION_TAB_TAG)
                                .fillMaxSize(),
                        contentAlignment = TopCenter,
                    ) {
                        TripOriginRecapView(
                            modifier =
                                Modifier
                                    .testTag(tag = TRIP_ORIGIN_RECAP_TAG)
                                    .padding(top = Medium.M),
                        )
                    }
                }
            }
        }

        SecondaryTabRow(
            selectedTabIndex = pagerState.currentPage,
            indicator = {
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(selectedTabIndex = pagerState.currentPage),
                    color = Colors.secondaryLight,
                )
            },
            modifier = Modifier.fillMaxWidth(),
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
}

enum class FindTabResources(
    val iconResource: DrawableResource,
    val contentDescriptionResource: StringResource,
) {
    ORIGIN(
        iconResource = Res.drawable.icon_pin_a,
        contentDescriptionResource = Res.string.tab_origin_icon_content_description,
    ),
    DESTINATION(
        iconResource = Res.drawable.icon_pin_b,
        contentDescriptionResource = Res.string.tab_destination_icon_content_description,
    ),
}

internal const val ROOT_COLUMN_TAG = "FindTabs:RootColumn"
internal const val HORIZONTAL_PAGER_TAG = "FindTabs:HorizontalPager"
internal const val ORIGIN_TAB_TAG = "FindTabs:OriginTab"
internal const val DESTINATION_TAB_TAG = "FindTabs:DestinationTab"
internal const val TRIP_ORIGIN_RECAP_TAG = "FindTabs:TripOriginRecap"
