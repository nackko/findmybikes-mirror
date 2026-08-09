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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.runComposeUiTest
import city.ludos.findmybikes.core.list.ui.ListItemUiModel
import city.ludos.findmybikes.fake.feature.originlist.ui.rowStylingLambda
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.launch
import kotlin.test.Test
import kotlin.test.assertEquals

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
