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
import city.ludos.findmybikes.fake.feature.vehiclelist.ui.dummyStationList
import city.ludos.findmybikes.fake.feature.vehiclelist.ui.rowStylingLambda
import city.ludos.findmybikes.feature.vehiclelist.ui.component.StationId
import city.ludos.findmybikes.feature.vehiclelist.view.VehicleListUiEvent
import com.mohamedrejeb.calf.permissions.ExperimentalPermissionsApi
import com.mohamedrejeb.calf.permissions.PermissionStatus
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class, ExperimentalPermissionsApi::class)
class VehicleListScreenTest {
    private var didRequestPermission = false
    private var didRefresh = false
    private var clickedStationId: StationId? = null

    @Test
    fun `loading state shows only progress indicator`() =
        runComposeUiTest {
            setContent {
                VehicleListScreen(
                    isProgressIndicatorVisible = true,
                    isErrorMessageVisible = false,
                    isRefreshing = false,
                    isSystemInDarkTheme = false,
                    isNaughtyButtonVisible = false,
                    errorMessage = null,
                    stationList = emptyList(),
                    selectedStationId = "",
                    getRowStyling = rowStylingLambda,
                    permissionStatus = PermissionStatus.Granted,
                    uiEventFlow = emptyFlow(),
                    onPermissionGranted = {},
                    onPermissionNotGranted = {},
                    onPermissionDenied = {},
                    onNaughtyButtonClick = {},
                    onPullToRefresh = {},
                    onRowClick = {},
                    launchLocationPermissionRequest = {},
                    openAppSettings = {},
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
                    isNaughtyButtonVisible = false,
                    errorMessage = "Oops, something went wrong",
                    stationList = emptyList(),
                    selectedStationId = "",
                    getRowStyling = rowStylingLambda,
                    permissionStatus = PermissionStatus.Granted,
                    uiEventFlow = emptyFlow(),
                    onPermissionGranted = {},
                    onPermissionNotGranted = {},
                    onPermissionDenied = {},
                    onNaughtyButtonClick = {},
                    onPullToRefresh = {},
                    onRowClick = {},
                    launchLocationPermissionRequest = {},
                    openAppSettings = {},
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
                    isNaughtyButtonVisible = false,
                    errorMessage = null,
                    stationList = emptyList(),
                    selectedStationId = "",
                    getRowStyling = rowStylingLambda,
                    permissionStatus = PermissionStatus.Granted,
                    uiEventFlow = emptyFlow(),
                    onPermissionGranted = {},
                    onPermissionNotGranted = {},
                    onPermissionDenied = {},
                    onNaughtyButtonClick = {},
                    onPullToRefresh = {},
                    onRowClick = {},
                    launchLocationPermissionRequest = {},
                    openAppSettings = {},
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
                    isNaughtyButtonVisible = false,
                    errorMessage = null,
                    stationList = emptyList(),
                    selectedStationId = "",
                    getRowStyling = rowStylingLambda,
                    permissionStatus = PermissionStatus.Granted,
                    uiEventFlow = emptyFlow(),
                    onPermissionGranted = {},
                    onPermissionNotGranted = {},
                    onPermissionDenied = {},
                    onNaughtyButtonClick = {},
                    onPullToRefresh = {},
                    onRowClick = {},
                    launchLocationPermissionRequest = {},
                    openAppSettings = {},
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
                    isNaughtyButtonVisible = false,
                    errorMessage = null,
                    stationList = dummyStationList(),
                    selectedStationId = "id1",
                    getRowStyling = rowStylingLambda,
                    permissionStatus = PermissionStatus.Granted,
                    uiEventFlow = emptyFlow(),
                    onPermissionGranted = {},
                    onPermissionNotGranted = {},
                    onPermissionDenied = {},
                    onNaughtyButtonClick = {},
                    onPullToRefresh = {},
                    onRowClick = {},
                    launchLocationPermissionRequest = {},
                    openAppSettings = {},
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
                    isNaughtyButtonVisible = false,
                    errorMessage = null,
                    stationList = dummyStationList(),
                    selectedStationId = "id2",
                    getRowStyling = rowStylingLambda,
                    permissionStatus = PermissionStatus.Granted,
                    uiEventFlow = emptyFlow(),
                    onPermissionGranted = {},
                    onPermissionNotGranted = {},
                    onPermissionDenied = {},
                    onNaughtyButtonClick = {},
                    onPullToRefresh = {},
                    onRowClick = {},
                    launchLocationPermissionRequest = {},
                    openAppSettings = {},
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
                    isNaughtyButtonVisible = false,
                    errorMessage = null,
                    stationList = emptyList(),
                    selectedStationId = "",
                    getRowStyling = rowStylingLambda,
                    permissionStatus = PermissionStatus.Granted,
                    uiEventFlow = emptyFlow(),
                    onPermissionGranted = {},
                    onPermissionNotGranted = {},
                    onPermissionDenied = {},
                    onNaughtyButtonClick = {},
                    onPullToRefresh = {},
                    onRowClick = {},
                    launchLocationPermissionRequest = {},
                    openAppSettings = {},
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
                    isNaughtyButtonVisible = false,
                    errorMessage = "Error message",
                    stationList = dummyStationList(),
                    selectedStationId = "id1",
                    getRowStyling = rowStylingLambda,
                    permissionStatus = PermissionStatus.Granted,
                    uiEventFlow = emptyFlow(),
                    onPermissionGranted = {},
                    onPermissionNotGranted = {},
                    onPermissionDenied = {},
                    onNaughtyButtonClick = {},
                    onPullToRefresh = {},
                    onRowClick = {},
                    launchLocationPermissionRequest = {},
                    openAppSettings = {},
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
                    isNaughtyButtonVisible = false,
                    errorMessage = "Error message",
                    stationList = dummyStationList(),
                    selectedStationId = "id1",
                    getRowStyling = rowStylingLambda,
                    permissionStatus = PermissionStatus.Granted,
                    uiEventFlow = emptyFlow(),
                    onPermissionGranted = {},
                    onPermissionNotGranted = {},
                    onPermissionDenied = {},
                    onNaughtyButtonClick = {},
                    onPullToRefresh = {},
                    onRowClick = {},
                    launchLocationPermissionRequest = {},
                    openAppSettings = {},
                )
            }

            onNodeWithTag(ERROR_TAG).assertIsDisplayed()
            onNodeWithTag(PROGRESS_TAG).assertDoesNotExist()
            onNodeWithTag(STATION_LIST_TAG).assertDoesNotExist()
        }

    @Test
    fun `when permission not granted triggers onPermissionNotGranted`() =
        runComposeUiTest {
            var onPermissionNotGrantedCalled = false

            setContent {
                VehicleListScreen(
                    isProgressIndicatorVisible = false,
                    isErrorMessageVisible = false,
                    isRefreshing = false,
                    isSystemInDarkTheme = false,
                    isNaughtyButtonVisible = false,
                    errorMessage = null,
                    stationList = emptyList(),
                    selectedStationId = "",
                    getRowStyling = rowStylingLambda,
                    permissionStatus = PermissionStatus.Denied(shouldShowRationale = false),
                    uiEventFlow = emptyFlow(),
                    onPermissionGranted = {},
                    onPermissionNotGranted = { onPermissionNotGrantedCalled = true },
                    onPermissionDenied = {},
                    onNaughtyButtonClick = {},
                    onPullToRefresh = { },
                    onRowClick = { },
                    launchLocationPermissionRequest = {},
                    openAppSettings = {},
                )
            }

            // allow the LaunchedEffect to run
            waitForIdle()
            assertTrue(onPermissionNotGrantedCalled, "Expected onPermissionNotGranted() to be called")
        }

    @Test
    fun `when permission granted triggers onPermissionGranted`() =
        runComposeUiTest {
            var onPermissionGrantedCalled = false

            setContent {
                VehicleListScreen(
                    isProgressIndicatorVisible = false,
                    isErrorMessageVisible = false,
                    isRefreshing = false,
                    isSystemInDarkTheme = false,
                    isNaughtyButtonVisible = false,
                    errorMessage = null,
                    stationList = emptyList(),
                    selectedStationId = "",
                    getRowStyling = rowStylingLambda,
                    permissionStatus = PermissionStatus.Granted,
                    uiEventFlow = emptyFlow(),
                    onPermissionGranted = { onPermissionGrantedCalled = true },
                    onPermissionNotGranted = {},
                    onPermissionDenied = {},
                    onNaughtyButtonClick = {},
                    onPullToRefresh = {},
                    onRowClick = { },
                    launchLocationPermissionRequest = {},
                    openAppSettings = {},
                )
            }

            waitForIdle()
            assertTrue(onPermissionGrantedCalled, "Expected onPermissionGranted() to be called when permission is granted")
        }

    @Test
    fun `swipe down invokes pullToRefresh`() =
        runComposeUiTest {
            var refreshCalled = false

            setContent {
                VehicleListScreen(
                    isProgressIndicatorVisible = false,
                    isErrorMessageVisible = false,
                    isRefreshing = false,
                    isSystemInDarkTheme = false,
                    isNaughtyButtonVisible = false,
                    errorMessage = null,
                    stationList = dummyStationList(),
                    selectedStationId = "id1",
                    getRowStyling = rowStylingLambda,
                    permissionStatus = PermissionStatus.Granted,
                    uiEventFlow = emptyFlow(),
                    onPermissionGranted = {},
                    onPermissionNotGranted = {},
                    onPermissionDenied = {},
                    onNaughtyButtonClick = {},
                    onPullToRefresh = { refreshCalled = true },
                    onRowClick = { },
                    launchLocationPermissionRequest = {},
                    openAppSettings = {},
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
                VehicleListScreen(
                    isProgressIndicatorVisible = false,
                    isErrorMessageVisible = false,
                    isRefreshing = false,
                    isSystemInDarkTheme = false,
                    isNaughtyButtonVisible = false,
                    errorMessage = null,
                    stationList = dummyStationList(),
                    selectedStationId = "",
                    getRowStyling = rowStylingLambda,
                    permissionStatus = PermissionStatus.Granted,
                    uiEventFlow = emptyFlow(),
                    onPermissionGranted = {},
                    onPermissionNotGranted = {},
                    onPermissionDenied = {},
                    onNaughtyButtonClick = {},
                    onPullToRefresh = { },
                    onRowClick = { clickedStationId = it },
                    launchLocationPermissionRequest = {},
                    openAppSettings = {},
                )
            }

            onNodeWithTag("StationList:Row:id2")
                .assertIsDisplayed()
                .performClick()

            assertEquals("id2", clickedStationId, "Expected onRowClick to be called with the station's id")
        }

    @Test
    fun `permission denied status triggers onPermissionNotGranted due to condition order`() =
        runComposeUiTest {
            var onPermissionNotGrantedCalled = false

            setContent {
                VehicleListScreen(
                    isProgressIndicatorVisible = false,
                    isErrorMessageVisible = false,
                    isRefreshing = false,
                    isSystemInDarkTheme = false,
                    isNaughtyButtonVisible = false,
                    errorMessage = null,
                    stationList = emptyList(),
                    selectedStationId = "",
                    getRowStyling = rowStylingLambda,
                    permissionStatus = PermissionStatus.Denied(shouldShowRationale = true),
                    uiEventFlow = emptyFlow(),
                    onPermissionGranted = {},
                    onPermissionNotGranted = { onPermissionNotGrantedCalled = true },
                    onPermissionDenied = {},
                    onNaughtyButtonClick = {},
                    onPullToRefresh = {},
                    onRowClick = {},
                    launchLocationPermissionRequest = {},
                    openAppSettings = {},
                )
            }

            waitForIdle()
            assertTrue(onPermissionNotGrantedCalled, "Expected onPermissionNotGranted() to be called due to condition order")
        }

    @Test
    fun `UI event flow with LaunchLocationPermissionRequest calls launchLocationPermissionRequest`() =
        runComposeUiTest {
            var launchLocationPermissionRequestCalled = false

            setContent {
                VehicleListScreen(
                    isProgressIndicatorVisible = false,
                    isErrorMessageVisible = false,
                    isRefreshing = false,
                    isSystemInDarkTheme = false,
                    isNaughtyButtonVisible = false,
                    errorMessage = null,
                    stationList = emptyList(),
                    selectedStationId = "",
                    getRowStyling = rowStylingLambda,
                    permissionStatus = PermissionStatus.Granted,
                    uiEventFlow = flowOf(VehicleListUiEvent.LaunchLocationPermissionRequest),
                    onPermissionGranted = {},
                    onPermissionNotGranted = {},
                    onPermissionDenied = {},
                    onNaughtyButtonClick = {},
                    onPullToRefresh = {},
                    onRowClick = {},
                    launchLocationPermissionRequest = { launchLocationPermissionRequestCalled = true },
                    openAppSettings = {},
                )
            }

            waitForIdle()
            assertTrue(launchLocationPermissionRequestCalled, "Expected launchLocationPermissionRequest() to be called")
        }

    @Test
    fun `UI event flow with OpenAppSettings calls openAppSettings`() =
        runComposeUiTest {
            var openAppSettingsCalled = false

            setContent {
                VehicleListScreen(
                    isProgressIndicatorVisible = false,
                    isErrorMessageVisible = false,
                    isRefreshing = false,
                    isSystemInDarkTheme = false,
                    isNaughtyButtonVisible = false,
                    errorMessage = null,
                    stationList = emptyList(),
                    selectedStationId = "",
                    getRowStyling = rowStylingLambda,
                    permissionStatus = PermissionStatus.Granted,
                    uiEventFlow = flowOf(VehicleListUiEvent.OpenAppSettings),
                    onPermissionGranted = {},
                    onPermissionNotGranted = {},
                    onPermissionDenied = {},
                    onNaughtyButtonClick = {},
                    onPullToRefresh = {},
                    onRowClick = {},
                    launchLocationPermissionRequest = {},
                    openAppSettings = { openAppSettingsCalled = true },
                )
            }

            waitForIdle()
            assertTrue(openAppSettingsCalled, "Expected openAppSettings() to be called")
        }

    @Test
    fun `naughty button state shows button with correct tag`() =
        runComposeUiTest {
            setContent {
                VehicleListScreen(
                    isProgressIndicatorVisible = false,
                    isErrorMessageVisible = false,
                    isRefreshing = false,
                    isSystemInDarkTheme = false,
                    isNaughtyButtonVisible = true,
                    errorMessage = null,
                    stationList = emptyList(),
                    selectedStationId = "",
                    getRowStyling = rowStylingLambda,
                    permissionStatus = PermissionStatus.Granted,
                    uiEventFlow = emptyFlow(),
                    onPermissionGranted = {},
                    onPermissionNotGranted = {},
                    onPermissionDenied = {},
                    onNaughtyButtonClick = {},
                    onPullToRefresh = {},
                    onRowClick = {},
                    launchLocationPermissionRequest = {},
                    openAppSettings = {},
                )
            }

            onNodeWithTag(NAUGHTY_BUTTON_TAG).assertIsDisplayed()
        }

    @Test
    fun `naughty button click calls onNaughtyButtonClick`() =
        runComposeUiTest {
            var naughtyButtonClickCalled = false

            setContent {
                VehicleListScreen(
                    isProgressIndicatorVisible = false,
                    isErrorMessageVisible = false,
                    isRefreshing = false,
                    isSystemInDarkTheme = false,
                    isNaughtyButtonVisible = true,
                    errorMessage = null,
                    stationList = emptyList(),
                    selectedStationId = "",
                    getRowStyling = rowStylingLambda,
                    permissionStatus = PermissionStatus.Granted,
                    uiEventFlow = emptyFlow(),
                    onPermissionGranted = {},
                    onPermissionNotGranted = {},
                    onPermissionDenied = {},
                    onNaughtyButtonClick = { naughtyButtonClickCalled = true },
                    onPullToRefresh = {},
                    onRowClick = {},
                    launchLocationPermissionRequest = {},
                    openAppSettings = {},
                )
            }

            onNodeWithTag(NAUGHTY_BUTTON_TAG)
                .assertIsDisplayed()
                .performClick()

            assertTrue(naughtyButtonClickCalled, "Expected onNaughtyButtonClick() to be called")
        }
}
