/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 11, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.originlist.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.runComposeUiTest
import city.ludos.findmybikes.core.list.ui.component.StationId
import city.ludos.findmybikes.fake.feature.originlist.ui.dummyListItemList
import city.ludos.findmybikes.fake.feature.originlist.ui.rowStylingLambda
import city.ludos.findmybikes.feature.originlist.view.ListHeaderIcon
import com.mohamedrejeb.calf.permissions.ExperimentalPermissionsApi
import kotlinx.coroutines.flow.emptyFlow
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class, ExperimentalPermissionsApi::class)
class OriginListUiTest {
    private var highlightedStationId: StationId? = null

    @Test
    fun `content state shows station list with empty list`() =
        runComposeUiTest {
            setContent {
                OriginListUi(
                    isRefreshing = false,
                    isSystemInDarkTheme = false,
                    stationList = emptyList(),
                    selectedStationId = "",
                    getRowStyling = rowStylingLambda,
                    onPullToRefresh = {},
                    onRowHighlight = {},
                    headerIcon = ListHeaderIcon.WALK,
                    nameHeaderText = "Lorem ipsum",
                    onRouletteScrollReady = {},
                    uiEventFlow = emptyFlow(),
                )
            }

            onNodeWithTag(ORIGIN_LIST_CONTENT_TAG).assertIsDisplayed()
            onNodeWithTag(PROGRESS_TAG).assertDoesNotExist()
            onNodeWithTag(ERROR_TAG).assertDoesNotExist()
        }

    @Test
    fun `content state shows station list with populated list`() =
        runComposeUiTest {
            setContent {
                OriginListUi(
                    isRefreshing = false,
                    isSystemInDarkTheme = false,
                    stationList = dummyListItemList(),
                    selectedStationId = "id1",
                    getRowStyling = rowStylingLambda,
                    onPullToRefresh = {},
                    onRowHighlight = {},
                    headerIcon = ListHeaderIcon.WALK,
                    nameHeaderText = "Lorem ipsum",
                    onRouletteScrollReady = {},
                    uiEventFlow = emptyFlow(),
                )
            }

            onNodeWithTag(ORIGIN_LIST_CONTENT_TAG).assertIsDisplayed()
            onNodeWithTag(PROGRESS_TAG).assertDoesNotExist()
            onNodeWithTag(ERROR_TAG).assertDoesNotExist()
        }

    @Test
    fun `content state shows station list when refreshing`() =
        runComposeUiTest {
            setContent {
                OriginListUi(
                    isRefreshing = true,
                    isSystemInDarkTheme = false,
                    stationList = dummyListItemList(),
                    selectedStationId = "id2",
                    getRowStyling = rowStylingLambda,
                    onPullToRefresh = {},
                    onRowHighlight = {},
                    headerIcon = ListHeaderIcon.WALK,
                    nameHeaderText = "Lorem ipsum",
                    onRouletteScrollReady = {},
                    uiEventFlow = emptyFlow(),
                )
            }

            onNodeWithTag(ORIGIN_LIST_CONTENT_TAG).assertIsDisplayed()
            onNodeWithTag(PROGRESS_TAG).assertDoesNotExist()
            onNodeWithTag(ERROR_TAG).assertDoesNotExist()
        }

    @Test
    fun `swipe down invokes onPullToRefresh`() =
        runComposeUiTest {
            var refreshCalled = false

            setContent {
                OriginListUi(
                    isSystemInDarkTheme = false,
                    isRefreshing = false,
                    stationList = dummyListItemList(),
                    selectedStationId = "id1",
                    getRowStyling = rowStylingLambda,
                    onPullToRefresh = { refreshCalled = true },
                    onRowHighlight = { },
                    headerIcon = ListHeaderIcon.WALK,
                    nameHeaderText = "Lorem ipsum",
                    onRouletteScrollReady = {},
                    uiEventFlow = emptyFlow(),
                )
            }

            // ensure composable settled
            waitForIdle()

            val node =
                onNodeWithTag(ORIGIN_LIST_CONTENT_TAG)
                    .assertIsDisplayed()

            // perform an explicit large downward drag to exceed pull-to-refresh threshold
            node.performTouchInput {
                val start = center
                down(start)
                moveBy(Offset(0f, 300f))
                up()
            }

            // give it up to 1 second to fire the refresh callback
            waitUntil(timeoutMillis = 1_000) { refreshCalled }

            assertTrue(refreshCalled, "Expected swipe-down gesture to invoke onPullToRefresh()")
        }

    @Test
    fun `renders with highlight props and does not crash`() =
        runComposeUiTest {
            var rouletteReadyCalled = false

            setContent {
                OriginListUi(
                    isRefreshing = false,
                    isSystemInDarkTheme = false,
                    stationList = dummyListItemList(),
                    selectedStationId = "id1",
                    getRowStyling = rowStylingLambda,
                    onPullToRefresh = {},
                    onRowHighlight = {},
                    headerIcon = ListHeaderIcon.WALK,
                    nameHeaderText = "Lorem ipsum",
                    // supply a target index
                    onRouletteScrollReady = { rouletteReadyCalled = true }, // will be invoked by child when ready
                    uiEventFlow = emptyFlow(),
                )
            }

            // We can't deterministically trigger the child's "ready" signal here without peeking internals,
            // but we can at least ensure the composable renders with these props.
            onNodeWithTag(ORIGIN_LIST_CONTENT_TAG).assertIsDisplayed()
        }
}
