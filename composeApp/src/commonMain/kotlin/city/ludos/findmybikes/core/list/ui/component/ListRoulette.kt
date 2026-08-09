/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 03, 2025 by nackko.
 */

package city.ludos.findmybikes.core.list.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import city.ludos.findmybikes.core.design.layout.Padding
import city.ludos.findmybikes.core.design.layout.Size
import city.ludos.findmybikes.core.domain.list.entity.AvailabilityLevel
import city.ludos.findmybikes.core.domain.list.usecase.InverseOnSurface
import city.ludos.findmybikes.core.domain.list.usecase.IsDarkMode
import city.ludos.findmybikes.core.domain.list.usecase.IsSelected
import city.ludos.findmybikes.core.domain.list.usecase.OnSurface
import city.ludos.findmybikes.core.domain.list.usecase.RowStyling
import city.ludos.findmybikes.core.domain.list.usecase.Surface
import city.ludos.findmybikes.core.list.ui.ListItemUiModel
import city.ludos.findmybikes.core.list.view.ListUiEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

@Composable
internal fun ListRoulette(
    stationList: List<ListItemUiModel>,
    onRowHighlight: (StationId) -> Unit,
    selectedStationId: String,
    getRowStyling: (
        AvailabilityLevel,
        IsSelected,
        IsDarkMode,
        Surface,
        OnSurface,
        InverseOnSurface,
    ) -> RowStyling,
    onRouletteScrollReady: () -> Unit,
    uiEventFlow: Flow<ListUiEvent>,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
) {
    val hapticFeedback = LocalHapticFeedback.current

    val highlighterSizePx =
        with(LocalDensity.current) {
            rouletteDetentSize.toPx()
        }

    var autoScrollInProgress by remember { mutableStateOf(false) }

    val highlightLineYOffsetPx =
        with(LocalDensity.current) {
            (rouletteRowMinHeight - highlighterSize / 2).toPx()
        }

    LaunchedEffect(uiEventFlow) {
        uiEventFlow.collect { event ->
            when (event) {
                is ListUiEvent.ScrollRoulette -> {
                    // A user-driven scroll (direct swipe or map pinch) may trigger a
                    // selection update that re-emits ScrollRoulette while the user is
                    // still scrolling; honoring it would slam the list back mid-gesture.
                    if (listState.isScrollInProgress) return@collect

                    autoScrollInProgress = true
                    if (event.isAnimated) {
                        listState.scrollToItem(index = 0)
                        val scrollPx = (event.targetIndex) * (highlighterSizePx)
                        listState.animateScrollBy(scrollPx)
                    } else {
                        // Filter-driven re-alignments position directly; animating on every
                        // keystroke would slam the list to the top before each re-scroll.
                        listState.scrollToItem(index = event.targetIndex)
                    }
                    autoScrollInProgress = false
                }
            }
        }
    }

    LaunchedEffect(listState, stationList, highlightLineYOffsetPx) {
        snapshotFlow {
            val layoutInfo = listState.layoutInfo

            // Item offsets are content-relative (viewportStartOffset ==
            // -beforeContentPadding), so the highlight line, expressed in viewport
            // coordinates, must be converted before comparing.
            val hitLineContentPx = highlightLineYOffsetPx - layoutInfo.beforeContentPadding

            val hit =
                layoutInfo.visibleItemsInfo.firstOrNull { itemInfo ->
                    val top = itemInfo.offset
                    val bottom = top + itemInfo.size
                    hitLineContentPx >= top && hitLineContentPx < bottom
                }
            hit?.index
        }.filterNotNull()
            .drop(1)
            .distinctUntilChanged()
            .map { stationIndex ->
                if (stationIndex in stationList.indices) stationList[stationIndex] else null
            }.filterNotNull()
            .collect { item ->
                if (!autoScrollInProgress) {
                    onRowHighlight(item.id)
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.SegmentTick)
                }
            }
    }

    LaunchedEffect(stationList.isEmpty()) {
        snapshotFlow { listState.layoutInfo }
            .first { layoutInfo ->
                layoutInfo.visibleItemsInfo.isNotEmpty() &&
                    layoutInfo.viewportSize.height > 0 &&
                    layoutInfo.totalItemsCount > 0
            }
        onRouletteScrollReady()
    }

    Box(
        modifier = modifier,
    ) {
        ListRouletteLazyColumn(
            listState = listState,
            stationList = stationList,
            selectedStationId = selectedStationId,
            getRowStyling = getRowStyling,
        )

        // No rows, nothing to highlight (e.g. the no-result filter state).
        if (stationList.isNotEmpty()) {
            Box(
                modifier =
                    Modifier
                        .height(rouletteRowMinHeight)
                        .fillMaxWidth()
                        .background(Color.Transparent),
                contentAlignment = Alignment.BottomStart,
            ) {
                ListRouletteRowHighlighter(
                    modifier =
                        Modifier
                            .padding(bottom = Padding.Small.Xxxs),
                )
            }
        }
    }
}

internal val highlighterSize = Size.Large.Xs
internal val rouletteRowMinHeight = Size.Large.Xs
internal val rouletteDetentSize: Dp = highlighterSize + Padding.Small.Xxxs
