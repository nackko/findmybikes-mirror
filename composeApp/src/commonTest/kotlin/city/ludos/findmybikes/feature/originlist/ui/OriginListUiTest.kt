/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 11, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.originlist.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.test.swipeDown
import city.ludos.findmybikes.fake.feature.originlist.ui.dummyStationList
import city.ludos.findmybikes.fake.feature.originlist.ui.rowStylingLambda
import city.ludos.findmybikes.feature.originlist.ui.component.StationId
import com.mohamedrejeb.calf.permissions.ExperimentalPermissionsApi
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class, ExperimentalPermissionsApi::class)
class OriginListUiTest {
    private var clickedStationId: StationId? = null

    @Test
    fun `loading state shows only progress indicator`() =
        runComposeUiTest {
            setContent {
                OriginListUi(
                    isProgressIndicatorVisible = true,
                    isErrorMessageVisible = false,
                    isRefreshing = false,
                    isSystemInDarkTheme = false,
                    errorMessage = null,
                    stationList = emptyList(),
                    selectedStationId = "",
                    getRowStyling = rowStylingLambda,
                    onPullToRefresh = {},
                    onRowClick = {},
                )
            }

            onNodeWithTag(PROGRESS_TAG).assertIsDisplayed()
            onNodeWithTag(ERROR_TAG).assertDoesNotExist()
            onNodeWithTag(STATION_LIST_TAG).assertDoesNotExist()
        }

    @Test
    fun `error state shows only error message`() =
        runComposeUiTest {
            setContent {
                OriginListUi(
                    isProgressIndicatorVisible = false,
                    isErrorMessageVisible = true,
                    isRefreshing = false,
                    isSystemInDarkTheme = false,
                    errorMessage = "Oops, something went wrong",
                    stationList = emptyList(),
                    selectedStationId = "",
                    getRowStyling = rowStylingLambda,
                    onPullToRefresh = {},
                    onRowClick = {},
                )
            }

            onNodeWithTag(ERROR_TAG).assertIsDisplayed()
            onNodeWithTag(PROGRESS_TAG).assertDoesNotExist()
            onNodeWithTag(STATION_LIST_TAG).assertDoesNotExist()
        }

    @Test
    fun `error state shows generic message when error message is null`() =
        runComposeUiTest {
            setContent {
                OriginListUi(
                    isProgressIndicatorVisible = false,
                    isErrorMessageVisible = true,
                    isRefreshing = false,
                    isSystemInDarkTheme = false,
                    errorMessage = null,
                    stationList = emptyList(),
                    selectedStationId = "",
                    getRowStyling = rowStylingLambda,
                    onPullToRefresh = {},
                    onRowClick = {},
                )
            }

            onNodeWithTag(ERROR_TAG).assertIsDisplayed()
            onNodeWithTag(PROGRESS_TAG).assertDoesNotExist()
            onNodeWithTag(STATION_LIST_TAG).assertDoesNotExist()
        }

    @Test
    fun `content state shows station list with empty list`() =
        runComposeUiTest {
            setContent {
                OriginListUi(
                    isProgressIndicatorVisible = false,
                    isErrorMessageVisible = false,
                    isRefreshing = false,
                    isSystemInDarkTheme = false,
                    errorMessage = null,
                    stationList = emptyList(),
                    selectedStationId = "",
                    getRowStyling = rowStylingLambda,
                    onPullToRefresh = {},
                    onRowClick = {},
                )
            }

            // onNodeWithTag(SCAFFOLD_TAG).assertIsDisplayed()
            // onNodeWithTag(TOP_APP_BAR_TAG).assertIsDisplayed()
            onNodeWithTag(STATION_LIST_TAG).assertIsDisplayed()
            onNodeWithTag(PROGRESS_TAG).assertDoesNotExist()
            onNodeWithTag(ERROR_TAG).assertDoesNotExist()
        }

    @Test
    fun `content state shows station list with populated list`() =
        runComposeUiTest {
            setContent {
                OriginListUi(
                    isProgressIndicatorVisible = false,
                    isErrorMessageVisible = false,
                    isRefreshing = false,
                    isSystemInDarkTheme = false,
                    errorMessage = null,
                    stationList = dummyStationList(),
                    selectedStationId = "id1",
                    getRowStyling = rowStylingLambda,
                    onPullToRefresh = {},
                    onRowClick = {},
                )
            }

            onNodeWithTag(STATION_LIST_TAG).assertIsDisplayed()
            onNodeWithTag(PROGRESS_TAG).assertDoesNotExist()
            onNodeWithTag(ERROR_TAG).assertDoesNotExist()
        }

    @Test
    fun `content state shows station list when refreshing`() =
        runComposeUiTest {
            setContent {
                OriginListUi(
                    isProgressIndicatorVisible = false,
                    isErrorMessageVisible = false,
                    isRefreshing = true,
                    isSystemInDarkTheme = false,
                    errorMessage = null,
                    stationList = dummyStationList(),
                    selectedStationId = "id2",
                    getRowStyling = rowStylingLambda,
                    onPullToRefresh = {},
                    onRowClick = {},
                )
            }

            onNodeWithTag(STATION_LIST_TAG).assertIsDisplayed()
            onNodeWithTag(PROGRESS_TAG).assertDoesNotExist()
            onNodeWithTag(ERROR_TAG).assertDoesNotExist()
        }

    @Test
    fun `progress indicator takes precedence over error state`() =
        runComposeUiTest {
            setContent {
                OriginListUi(
                    isProgressIndicatorVisible = true,
                    isErrorMessageVisible = true,
                    isRefreshing = false,
                    isSystemInDarkTheme = false,
                    errorMessage = "Error message",
                    stationList = dummyStationList(),
                    selectedStationId = "id1",
                    getRowStyling = rowStylingLambda,
                    onPullToRefresh = {},
                    onRowClick = {},
                )
            }

            onNodeWithTag(PROGRESS_TAG).assertIsDisplayed()
            onNodeWithTag(ERROR_TAG).assertDoesNotExist()
            onNodeWithTag(STATION_LIST_TAG).assertDoesNotExist()
        }

    @Test
    fun `error state takes precedence over content state`() =
        runComposeUiTest {
            setContent {
                OriginListUi(
                    isProgressIndicatorVisible = false,
                    isErrorMessageVisible = true,
                    isRefreshing = false,
                    isSystemInDarkTheme = false,
                    errorMessage = "Error message",
                    stationList = dummyStationList(),
                    selectedStationId = "id1",
                    getRowStyling = rowStylingLambda,
                    onPullToRefresh = {},
                    onRowClick = {},
                )
            }

            onNodeWithTag(ERROR_TAG).assertIsDisplayed()
            onNodeWithTag(PROGRESS_TAG).assertDoesNotExist()
            onNodeWithTag(STATION_LIST_TAG).assertDoesNotExist()
        }

    @Test
    fun `swipe down invokes pullToRefresh`() =
        runComposeUiTest {
            var refreshCalled = false

            setContent {
                OriginListUi(
                    isProgressIndicatorVisible = false,
                    isErrorMessageVisible = false,
                    isRefreshing = false,
                    isSystemInDarkTheme = false,
                    errorMessage = null,
                    stationList = dummyStationList(),
                    selectedStationId = "id1",
                    getRowStyling = rowStylingLambda,
                    onPullToRefresh = { refreshCalled = true },
                    onRowClick = { },
                )
            }

            waitForIdle()

            onNodeWithTag(STATION_LIST_TAG)
                .assertIsDisplayed()
                .performTouchInput {
                    swipeDown(
                        startY = top,
                        endY = bottom,
                    )
                }

            waitForIdle()
            assertTrue(refreshCalled, "Expected swipe-down gesture to invoke onPullToRefresh()")
        }

    @Test
    fun `row click invokes onRowClick with correct id`() =
        runComposeUiTest {
            clickedStationId = null

            setContent {
                OriginListUi(
                    isProgressIndicatorVisible = false,
                    isErrorMessageVisible = false,
                    isRefreshing = false,
                    isSystemInDarkTheme = false,
                    errorMessage = null,
                    stationList = dummyStationList(),
                    selectedStationId = "",
                    getRowStyling = rowStylingLambda,
                    onPullToRefresh = { },
                    onRowClick = { clickedStationId = it },
                )
            }

            onNodeWithTag("StationList:Row:id2")
                .assertIsDisplayed()
                .performClick()

            assertEquals("id2", clickedStationId, "Expected onRowClick to be called with the station's id")
        }
}
