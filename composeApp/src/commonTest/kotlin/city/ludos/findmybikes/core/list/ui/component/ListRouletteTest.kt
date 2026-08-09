/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 08, 2026 by nackko.
 */

package city.ludos.findmybikes.core.list.ui.component

import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertTopPositionInRootIsEqualTo
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import city.ludos.findmybikes.core.list.ui.ListItemUiModel
import city.ludos.findmybikes.core.list.view.ListUiEvent
import city.ludos.findmybikes.fake.feature.originlist.ui.rowStylingLambda
import city.ludos.findmybikes.feature.originlist.ui.component.STATION_ROW_TAG_PREFIX
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.launch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

@OptIn(ExperimentalTestApi::class)
class ListRouletteTest {
    private var highlightedStationId: StationId? = null

    private val onRowHighlight: (StationId) -> Unit = { stationId ->
        highlightedStationId = stationId
    }

    @Test
    fun `scrolling one detent highlights the second station`() =
        runComposeUiTest {
            lateinit var listState: LazyListState
            lateinit var scope: CoroutineScope
            var detentPx = 0f

            setContent {
                listState = rememberLazyListState()
                scope = rememberCoroutineScope()
                detentPx =
                    with(LocalDensity.current) {
                        rouletteDetentSize.toPx()
                    }

                ListRoulette(
                    stationList = dummyStationList(),
                    onRowHighlight = onRowHighlight,
                    selectedStationId = "",
                    getRowStyling = rowStylingLambda,
                    onRouletteScrollReady = {},
                    uiEventFlow = emptyFlow(),
                    listState = listState,
                )
            }

            runOnIdle {
                scope.launch {
                    listState.scrollBy(detentPx)
                }
            }
            waitForIdle()

            runOnIdle {
                assertEquals("st-1", highlightedStationId)
            }
        }

    @Test
    fun `scrolling two detents highlights the third station`() =
        runComposeUiTest {
            lateinit var listState: LazyListState
            lateinit var scope: CoroutineScope
            var detentPx = 0f

            setContent {
                listState = rememberLazyListState()
                scope = rememberCoroutineScope()
                detentPx =
                    with(LocalDensity.current) {
                        rouletteDetentSize.toPx()
                    }

                ListRoulette(
                    stationList = dummyStationList(),
                    onRowHighlight = onRowHighlight,
                    selectedStationId = "",
                    getRowStyling = rowStylingLambda,
                    onRouletteScrollReady = {},
                    uiEventFlow = emptyFlow(),
                    listState = listState,
                )
            }

            runOnIdle {
                scope.launch {
                    listState.scrollBy(detentPx * 2)
                }
            }
            waitForIdle()

            runOnIdle {
                assertEquals("st-2", highlightedStationId)
            }
        }

    @Test
    fun `direct scroll event places the target station under the detent and refires highlight`() =
        runComposeUiTest {
            val uiEventFlow = MutableSharedFlow<ListUiEvent>(extraBufferCapacity = 1)

            setContent {
                ListRoulette(
                    stationList = dummyStationList(),
                    onRowHighlight = onRowHighlight,
                    selectedStationId = "",
                    getRowStyling = rowStylingLambda,
                    onRouletteScrollReady = {},
                    uiEventFlow = uiEventFlow,
                )
            }

            runOnIdle {
                uiEventFlow.tryEmit(ListUiEvent.ScrollRoulette(targetIndex = 5, isAnimated = false))
            }
            waitForIdle()

            onNodeWithTag("${STATION_ROW_TAG_PREFIX}st-5", useUnmergedTree = true)
                .assertTopPositionInRootIsEqualTo(0.dp)
            runOnIdle {
                assertEquals("st-5", highlightedStationId)
            }
        }

    @Test
    fun `direct snap after a list change places the surviving station under the detent`() =
        runComposeUiTest {
            val uiEventFlow = MutableSharedFlow<ListUiEvent>(extraBufferCapacity = 1)
            // Enough survivors to keep the list scrollable so the snap is not clamped.
            val filteredList = dummyStationList().subList(fromIndex = 10, toIndex = 20)
            var stationList by mutableStateOf(dummyStationList())

            setContent {
                ListRoulette(
                    stationList = stationList,
                    onRowHighlight = onRowHighlight,
                    selectedStationId = "",
                    getRowStyling = rowStylingLambda,
                    onRouletteScrollReady = {},
                    uiEventFlow = uiEventFlow,
                )
            }

            // Shrink the list first: the hit-test effect restarts and drop(1) swallows
            // the first post-restart emission (index 0), so no highlight fires yet.
            runOnIdle { stationList = filteredList }
            waitForIdle()
            runOnIdle {
                assertNull(highlightedStationId)
            }

            // The index-CHANGING direct snap then produces the only refire.
            runOnIdle {
                uiEventFlow.tryEmit(ListUiEvent.ScrollRoulette(targetIndex = 1, isAnimated = false))
            }
            waitForIdle()

            onNodeWithTag("${STATION_ROW_TAG_PREFIX}st-11", useUnmergedTree = true)
                .assertTopPositionInRootIsEqualTo(0.dp)
            runOnIdle {
                assertEquals("st-11", highlightedStationId)
            }
        }
}

private fun dummyStationList() =
    List(STATION_COUNT) { index ->
        ListItemUiModel(
            duration = "$index",
            name = "Station $index",
            id = "st-$index",
            availabilityCount = index,
        )
    }

private const val STATION_COUNT = 30
