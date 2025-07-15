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
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.test.swipeDown
import city.ludos.findmybikes.fake.feature.vehiclelist.ui.deniedPermState
import city.ludos.findmybikes.fake.feature.vehiclelist.ui.dummyStationList
import city.ludos.findmybikes.fake.feature.vehiclelist.ui.grantedPermState
import city.ludos.findmybikes.fake.feature.vehiclelist.ui.rowStylingLambda
import city.ludos.findmybikes.feature.vehiclelist.ui.component.StationId
import com.mohamedrejeb.calf.permissions.ExperimentalPermissionsApi
import com.mohamedrejeb.calf.permissions.Permission.FineLocation
import com.mohamedrejeb.calf.permissions.rememberPermissionState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class, ExperimentalPermissionsApi::class)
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
                    permissionState = rememberPermissionState(FineLocation),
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
                    permissionState = rememberPermissionState(FineLocation),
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
                    permissionState = rememberPermissionState(FineLocation),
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
                    permissionState = rememberPermissionState(FineLocation),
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
                    permissionState = rememberPermissionState(FineLocation),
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
                    permissionState = rememberPermissionState(FineLocation),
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
                    permissionState = rememberPermissionState(FineLocation),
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
                    permissionState = rememberPermissionState(FineLocation),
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
                    permissionState = rememberPermissionState(FineLocation),
                )
            }

            onNodeWithTag(ERROR_TAG).assertIsDisplayed()
            onNodeWithTag(PROGRESS_TAG).assertDoesNotExist()
            onNodeWithTag(STATION_LIST_TAG).assertDoesNotExist()
        }

    private var didRequestPermission = false
    private var didRefresh = false
    private var clickedStationId: StationId? = null

    @Test
    fun `when permission not granted triggers request`() =
        runComposeUiTest {
            didRequestPermission = false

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
                    onPullToRefresh = { },
                    onRowClick = { },
                    permissionState = deniedPermState { didRequestPermission = true },
                )
            }

            // allow the LaunchedEffect to run
            waitForIdle()
            assertTrue(didRequestPermission, "Expected launchPermissionRequest() to be called")
        }

    @Test
    fun `when permission granted triggers refresh`() =
        runComposeUiTest {
            didRefresh = false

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
                    onPullToRefresh = { didRefresh = true },
                    onRowClick = { },
                    permissionState = grantedPermState,
                )
            }

            waitForIdle()
            assertTrue(didRefresh, "Expected onPullToRefresh() to be called when permission is granted")
        }

    @Test
    fun `swipe down invokes pullToRefresh`() =
        runComposeUiTest {
            didRefresh = false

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
                    onPullToRefresh = { didRefresh = true },
                    onRowClick = { },
                    permissionState = grantedPermState,
                )
            }

            onNodeWithTag(STATION_LIST_TAG)
                .performTouchInput { swipeDown() }

            assertTrue(didRefresh, "Expected swipe-down gesture to invoke onPullToRefresh()")
        }

    @Test
    fun `row click invokes onRowClick with correct id`() =
        runComposeUiTest {
            clickedStationId = null

            setContent {
                VehicleListScreen(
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
                    permissionState = grantedPermState,
                )
            }

            onNodeWithTag("StationList:Row:id2")
                .assertIsDisplayed()
                .performClick()

            assertEquals("id2", clickedStationId, "Expected onRowClick to be called with the station's id")
        }
}
