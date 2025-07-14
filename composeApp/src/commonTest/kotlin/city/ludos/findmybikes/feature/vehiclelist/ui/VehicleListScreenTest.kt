/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 11, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.vehiclelist.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.runComposeUiTest
import city.ludos.findmybikes.fake.feature.vehiclelist.ui.dummyStationList
import city.ludos.findmybikes.fake.feature.vehiclelist.ui.rowStylingLambda
import city.ludos.findmybikes.feature.vehiclelist.ui.component.StationId
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class VehicleListScreenTest {
    private val dummyOnRowClick: (StationId) -> Unit = { }
    private val dummyOnPullToRefresh: () -> Unit = { }

    @Test
    fun `loading state shows only progress indicator`() =
        runComposeUiTest {
            setContent {
                VehicleListScreen(
                    isProgressIndicatorVisible = true,
                    isErrorMessageVisible = false,
                    isRefreshing = false,
                    isSystemInDarkTheme = false,
                    errorMessage = null,
                    stationList = emptyList(),
                    selectedStationId = "",
                    getRowStyling = rowStylingLambda,
                    onPullToRefresh = dummyOnPullToRefresh,
                    onRowClick = dummyOnRowClick,
                )
            }

            onNodeWithTag(SCAFFOLD_TAG).assertIsDisplayed()
            onNodeWithTag(TOP_APP_BAR_TAG).assertIsDisplayed()
            onNodeWithTag(PROGRESS_TAG).assertIsDisplayed()
            onNodeWithTag(ERROR_TAG).assertDoesNotExist()
            onNodeWithTag(STATION_LIST_TAG).assertDoesNotExist()
        }

    @Test
    fun `error state shows only error message`() =
        runComposeUiTest {
            setContent {
                VehicleListScreen(
                    isProgressIndicatorVisible = false,
                    isErrorMessageVisible = true,
                    isRefreshing = false,
                    isSystemInDarkTheme = false,
                    errorMessage = "Oops, something went wrong",
                    stationList = emptyList(),
                    selectedStationId = "",
                    getRowStyling = rowStylingLambda,
                    onPullToRefresh = dummyOnPullToRefresh,
                    onRowClick = dummyOnRowClick,
                )
            }

            onNodeWithTag(SCAFFOLD_TAG).assertIsDisplayed()
            onNodeWithTag(TOP_APP_BAR_TAG).assertIsDisplayed()
            onNodeWithTag(ERROR_TAG).assertIsDisplayed()
            onNodeWithTag(PROGRESS_TAG).assertDoesNotExist()
            onNodeWithTag(STATION_LIST_TAG).assertDoesNotExist()
        }

    @Test
    fun `error state shows generic message when error message is null`() =
        runComposeUiTest {
            setContent {
                VehicleListScreen(
                    isProgressIndicatorVisible = false,
                    isErrorMessageVisible = true,
                    isRefreshing = false,
                    isSystemInDarkTheme = false,
                    errorMessage = null,
                    stationList = emptyList(),
                    selectedStationId = "",
                    getRowStyling = rowStylingLambda,
                    onPullToRefresh = dummyOnPullToRefresh,
                    onRowClick = dummyOnRowClick,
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
                VehicleListScreen(
                    isProgressIndicatorVisible = false,
                    isErrorMessageVisible = false,
                    isRefreshing = false,
                    isSystemInDarkTheme = false,
                    errorMessage = null,
                    stationList = emptyList(),
                    selectedStationId = "",
                    getRowStyling = rowStylingLambda,
                    onPullToRefresh = dummyOnPullToRefresh,
                    onRowClick = dummyOnRowClick,
                )
            }

            onNodeWithTag(SCAFFOLD_TAG).assertIsDisplayed()
            onNodeWithTag(TOP_APP_BAR_TAG).assertIsDisplayed()
            onNodeWithTag(STATION_LIST_TAG).assertIsDisplayed()
            onNodeWithTag(PROGRESS_TAG).assertDoesNotExist()
            onNodeWithTag(ERROR_TAG).assertDoesNotExist()
        }

    @Test
    fun `content state shows station list with populated list`() =
        runComposeUiTest {
            setContent {
                VehicleListScreen(
                    isProgressIndicatorVisible = false,
                    isErrorMessageVisible = false,
                    isRefreshing = false,
                    isSystemInDarkTheme = false,
                    errorMessage = null,
                    stationList = dummyStationList(),
                    selectedStationId = "id1",
                    getRowStyling = rowStylingLambda,
                    onPullToRefresh = dummyOnPullToRefresh,
                    onRowClick = dummyOnRowClick,
                )
            }

            onNodeWithTag(SCAFFOLD_TAG).assertIsDisplayed()
            onNodeWithTag(TOP_APP_BAR_TAG).assertIsDisplayed()
            onNodeWithTag(STATION_LIST_TAG).assertIsDisplayed()
            onNodeWithTag(PROGRESS_TAG).assertDoesNotExist()
            onNodeWithTag(ERROR_TAG).assertDoesNotExist()
        }

    @Test
    fun `content state shows station list when refreshing`() =
        runComposeUiTest {
            setContent {
                VehicleListScreen(
                    isProgressIndicatorVisible = false,
                    isErrorMessageVisible = false,
                    isRefreshing = true,
                    isSystemInDarkTheme = false,
                    errorMessage = null,
                    stationList = dummyStationList(),
                    selectedStationId = "id2",
                    getRowStyling = rowStylingLambda,
                    onPullToRefresh = dummyOnPullToRefresh,
                    onRowClick = dummyOnRowClick,
                )
            }

            onNodeWithTag(SCAFFOLD_TAG).assertIsDisplayed()
            onNodeWithTag(TOP_APP_BAR_TAG).assertIsDisplayed()
            onNodeWithTag(STATION_LIST_TAG).assertIsDisplayed()
            onNodeWithTag(PROGRESS_TAG).assertDoesNotExist()
            onNodeWithTag(ERROR_TAG).assertDoesNotExist()
        }

    @Test
    fun `scaffold and top app bar are always displayed`() =
        runComposeUiTest {
            setContent {
                VehicleListScreen(
                    isProgressIndicatorVisible = false,
                    isErrorMessageVisible = false,
                    isRefreshing = false,
                    isSystemInDarkTheme = false,
                    errorMessage = null,
                    stationList = emptyList(),
                    selectedStationId = "",
                    getRowStyling = rowStylingLambda,
                    onPullToRefresh = dummyOnPullToRefresh,
                    onRowClick = dummyOnRowClick,
                )
            }

            onNodeWithTag(SCAFFOLD_TAG).assertIsDisplayed()
            onNodeWithTag(TOP_APP_BAR_TAG).assertIsDisplayed()
        }

    @Test
    fun `progress indicator takes precedence over error state`() =
        runComposeUiTest {
            setContent {
                VehicleListScreen(
                    isProgressIndicatorVisible = true,
                    isErrorMessageVisible = true,
                    isRefreshing = false,
                    isSystemInDarkTheme = false,
                    errorMessage = "Error message",
                    stationList = dummyStationList(),
                    selectedStationId = "id1",
                    getRowStyling = rowStylingLambda,
                    onPullToRefresh = dummyOnPullToRefresh,
                    onRowClick = dummyOnRowClick,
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
                VehicleListScreen(
                    isProgressIndicatorVisible = false,
                    isErrorMessageVisible = true,
                    isRefreshing = false,
                    isSystemInDarkTheme = false,
                    errorMessage = "Error message",
                    stationList = dummyStationList(),
                    selectedStationId = "id1",
                    getRowStyling = rowStylingLambda,
                    onPullToRefresh = dummyOnPullToRefresh,
                    onRowClick = dummyOnRowClick,
                )
            }

            onNodeWithTag(ERROR_TAG).assertIsDisplayed()
            onNodeWithTag(PROGRESS_TAG).assertDoesNotExist()
            onNodeWithTag(STATION_LIST_TAG).assertDoesNotExist()
        }
}
