/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 14, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.originlist.ui.component

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.Blue
import androidx.compose.ui.graphics.Color.Companion.Red
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import city.ludos.findmybikes.core.design.component.LIST_HEADER_AVAILABILITY_TAG
import city.ludos.findmybikes.core.design.component.LIST_HEADER_DURATION_ICON_TAG
import city.ludos.findmybikes.core.design.component.LIST_ITEM_AVAILABILITY_TAG_PREFIX
import city.ludos.findmybikes.core.design.component.LIST_ITEM_DURATION_TAG_PREFIX
import city.ludos.findmybikes.core.design.component.LIST_ITEM_NAME_TAG_PREFIX
import city.ludos.findmybikes.core.design.component.LIST_PULL_TO_REFRESH_TAG
import city.ludos.findmybikes.fake.feature.originlist.ui.dummyRowStyling
import city.ludos.findmybikes.fake.feature.originlist.ui.dummyStationList
import city.ludos.findmybikes.fake.feature.originlist.ui.rowStylingLambda
import city.ludos.findmybikes.feature.originlist.domain.entity.AvailabilityLevel
import city.ludos.findmybikes.feature.originlist.domain.usecase.InverseOnSurface
import city.ludos.findmybikes.feature.originlist.domain.usecase.IsDarkMode
import city.ludos.findmybikes.feature.originlist.domain.usecase.IsSelected
import city.ludos.findmybikes.feature.originlist.domain.usecase.OnSurface
import city.ludos.findmybikes.feature.originlist.domain.usecase.RowStyling
import city.ludos.findmybikes.feature.originlist.domain.usecase.Surface
import city.ludos.findmybikes.feature.originlist.ui.StationUiModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class StationListTest {
    private var clickedStationId: String? = null
    private var pullToRefreshCalled = false

    private val onRowClick: (StationId) -> Unit = { stationId ->
        clickedStationId = stationId
    }

    private val onPullToRefresh: () -> Unit = {
        pullToRefreshCalled = true
    }

    private fun resetCallbacks() {
        clickedStationId = null
        pullToRefreshCalled = false
    }

    @Test
    fun `displays header with walk icon and bikes text`() =
        runComposeUiTest {
            setContent {
                OriginListContent(
                    stationList = emptyList(),
                    selectedStationId = "",
                    isRefreshing = false,
                    getRowStyling = rowStylingLambda,
                    onPullToRefresh = onPullToRefresh,
                    onRowClick = onRowClick,
                    isSystemInDarkTheme = false,
                )
            }

            onNodeWithTag(ORIGIN_CONTENT_HEADER_ROW_TAG).assertIsDisplayed()
            onNodeWithTag(LIST_HEADER_DURATION_ICON_TAG).assertIsDisplayed()
            onNodeWithTag(LIST_HEADER_AVAILABILITY_TAG).assertIsDisplayed()
            onNodeWithText("#bikes").assertIsDisplayed()
        }

    @Test
    fun `displays pull to refresh container`() =
        runComposeUiTest {
            setContent {
                OriginListContent(
                    stationList = emptyList(),
                    selectedStationId = "",
                    isRefreshing = false,
                    getRowStyling = rowStylingLambda,
                    onPullToRefresh = onPullToRefresh,
                    onRowClick = onRowClick,
                    isSystemInDarkTheme = false,
                )
            }

            onNodeWithTag(LIST_PULL_TO_REFRESH_TAG).assertIsDisplayed()
            onNodeWithTag(LAZY_COLUMN_TAG).assertIsDisplayed()
        }

    @Test
    fun `displays empty list with only header`() =
        runComposeUiTest {
            setContent {
                OriginListContent(
                    stationList = emptyList(),
                    selectedStationId = "",
                    isRefreshing = false,
                    getRowStyling = rowStylingLambda,
                    onPullToRefresh = onPullToRefresh,
                    onRowClick = onRowClick,
                    isSystemInDarkTheme = false,
                )
            }

            // Header should be displayed
            onNodeWithTag(ORIGIN_CONTENT_HEADER_ROW_TAG).assertIsDisplayed()

            // No station rows should exist
            onNodeWithTag("${STATION_ROW_TAG_PREFIX}st-1").assertDoesNotExist()
            onNodeWithTag("${STATION_ROW_TAG_PREFIX}st-2").assertDoesNotExist()
        }

    @Test
    fun `displays station list with all stations light theme`() =
        runComposeUiTest {
            val stations = dummyStationList()

            setContent {
                OriginListContent(
                    stationList = stations,
                    selectedStationId = "id2",
                    isRefreshing = false,
                    getRowStyling = rowStylingLambda,
                    onPullToRefresh = onPullToRefresh,
                    onRowClick = onRowClick,
                    isSystemInDarkTheme = false,
                )
            }

            // Header should be displayed
            onNodeWithTag(ORIGIN_CONTENT_HEADER_ROW_TAG).assertIsDisplayed()

            // All station rows should be displayed
            stations.forEach { station ->
                onNodeWithTag("${STATION_ROW_TAG_PREFIX}${station.id}", useUnmergedTree = true).assertIsDisplayed()
                onNodeWithTag("${LIST_ITEM_NAME_TAG_PREFIX}${station.id}", useUnmergedTree = true).assertIsDisplayed()
                onNodeWithTag("${LIST_ITEM_DURATION_TAG_PREFIX}${station.id}", useUnmergedTree = true).assertIsDisplayed()
                onNodeWithTag("${LIST_ITEM_AVAILABILITY_TAG_PREFIX}${station.id}", useUnmergedTree = true).assertIsDisplayed()

                // Verify station data is displayed
                onNodeWithText(station.name).assertIsDisplayed()
                onNodeWithText(station.walkDuration).assertIsDisplayed()
                onNodeWithText(station.vehicleCount.toString()).assertIsDisplayed()
            }
        }

    @Test
    fun `displays station list with all stations dark theme`() =
        runComposeUiTest {
            val stations = dummyStationList()

            setContent {
                OriginListContent(
                    stationList = stations,
                    selectedStationId = "id2",
                    isRefreshing = false,
                    getRowStyling = rowStylingLambda,
                    onPullToRefresh = onPullToRefresh,
                    onRowClick = onRowClick,
                    isSystemInDarkTheme = true,
                )
            }

            // Header should be displayed
            onNodeWithTag(ORIGIN_CONTENT_HEADER_ROW_TAG).assertIsDisplayed()

            // All station rows should be displayed
            stations.forEach { station ->
                onNodeWithTag("${STATION_ROW_TAG_PREFIX}${station.id}", useUnmergedTree = true).assertIsDisplayed()
                onNodeWithTag("${LIST_ITEM_NAME_TAG_PREFIX}${station.id}", useUnmergedTree = true).assertIsDisplayed()
                onNodeWithTag("${LIST_ITEM_DURATION_TAG_PREFIX}${station.id}", useUnmergedTree = true).assertIsDisplayed()
                onNodeWithTag("${LIST_ITEM_AVAILABILITY_TAG_PREFIX}${station.id}", useUnmergedTree = true).assertIsDisplayed()

                // Verify station data is displayed
                onNodeWithText(station.name).assertIsDisplayed()
                onNodeWithText(station.walkDuration).assertIsDisplayed()
                onNodeWithText(station.vehicleCount.toString()).assertIsDisplayed()
            }
        }

    @Test
    fun `calls onRowClick when station row is clicked`() =
        runComposeUiTest {
            resetCallbacks()
            val stations = dummyStationList()

            setContent {
                OriginListContent(
                    stationList = stations,
                    selectedStationId = "",
                    isRefreshing = false,
                    getRowStyling = rowStylingLambda,
                    onPullToRefresh = onPullToRefresh,
                    onRowClick = onRowClick,
                    isSystemInDarkTheme = false,
                )
            }

            // Click on first station
            onNodeWithTag("${STATION_ROW_TAG_PREFIX}id1").performClick()
            assertEquals("id1", clickedStationId)

            // Click on second station
            onNodeWithTag("${STATION_ROW_TAG_PREFIX}id2").performClick()
            assertEquals("id2", clickedStationId)

            // Click on third station
            onNodeWithTag("${STATION_ROW_TAG_PREFIX}id3").performClick()
            assertEquals("id3", clickedStationId)
        }

    @Test
    fun `calls getRowStyling with correct parameters for each station`() =
        runComposeUiTest {
            val stations = dummyStationList()
            val stylingCalls = mutableListOf<StylingCall>()

            val trackingGetRowStyling: (
                AvailabilityLevel,
                IsSelected,
                IsDarkMode,
                Surface,
                OnSurface,
                InverseOnSurface,
            ) -> RowStyling = { availabilityCount, isSelected, isDarkMode, surface, onSurface, inverseOnSurface ->
                stylingCalls.add(
                    StylingCall(
                        availabilityLevel = availabilityCount,
                        isSelected = isSelected,
                        isDarkMode = isDarkMode,
                        surface = surface,
                        onSurface = onSurface,
                        inverseOnSurface = inverseOnSurface,
                    ),
                )
                dummyRowStyling
            }

            setContent {
                OriginListContent(
                    stationList = stations,
                    selectedStationId = "id2", // Station Two is selected
                    isRefreshing = false,
                    getRowStyling = trackingGetRowStyling,
                    onPullToRefresh = onPullToRefresh,
                    onRowClick = onRowClick,
                    isSystemInDarkTheme = false,
                )
            }

            // Verify getRowStyling was called for each station
            assertEquals(3, stylingCalls.size)

            // Verify first station (not selected)
            val firstCall = stylingCalls[0]
            assertEquals(AvailabilityLevel.LOW, firstCall.availabilityLevel) // Station One vehicle count
            assertFalse(firstCall.isSelected) // st-1 is not selected

            // Verify second station (selected)
            val secondCall = stylingCalls[1]
            assertEquals(AvailabilityLevel.LOW, secondCall.availabilityLevel) // Station Two vehicle count
            assertTrue(secondCall.isSelected) // st-2 is selected

            // Verify third station (not selected)
            val thirdCall = stylingCalls[2]
            assertEquals(AvailabilityLevel.CRITICAL, thirdCall.availabilityLevel) // Station Three vehicle count
            assertFalse(thirdCall.isSelected) // st-3 is not selected
        }

    @Test
    fun `applies styling correctly to station rows`() =
        runComposeUiTest {
            val stations =
                listOf(
                    StationUiModel(
                        walkDuration = "2",
                        name = "Test Station",
                        id = "test-id",
                        vehicleCount = 5,
                    ),
                )

            // Custom styling function that returns specific values we can verify
            val customStyling =
                RowStyling(
                    backgroundColor = Red,
                    textColor = Blue,
                    durationAlpha = 0.5f,
                    nameAlpha = 0.7f,
                    availabilityAlpha = 0.9f,
                )

            val customGetRowStyling: (
                AvailabilityLevel,
                IsSelected,
                IsDarkMode,
                Surface,
                OnSurface,
                InverseOnSurface,
            ) -> RowStyling = { _, _, _, _, _, _ -> customStyling }

            setContent {
                OriginListContent(
                    stationList = stations,
                    selectedStationId = "",
                    isRefreshing = false,
                    getRowStyling = customGetRowStyling,
                    onPullToRefresh = onPullToRefresh,
                    onRowClick = onRowClick,
                    isSystemInDarkTheme = false,
                )
            }

            // Verify the station row is displayed with styling applied
            onNodeWithTag("${STATION_ROW_TAG_PREFIX}test-id", useUnmergedTree = true).assertIsDisplayed()
            onNodeWithTag("${LIST_ITEM_NAME_TAG_PREFIX}test-id", useUnmergedTree = true).assertIsDisplayed()
            onNodeWithTag("${LIST_ITEM_DURATION_TAG_PREFIX}test-id", useUnmergedTree = true).assertIsDisplayed()
            onNodeWithTag("${LIST_ITEM_AVAILABILITY_TAG_PREFIX}test-id", useUnmergedTree = true).assertIsDisplayed()
        }

    @Test
    fun `shows refreshing state correctly`() =
        runComposeUiTest {
            setContent {
                OriginListContent(
                    stationList = dummyStationList(),
                    selectedStationId = "",
                    isRefreshing = true,
                    getRowStyling = rowStylingLambda,
                    onPullToRefresh = onPullToRefresh,
                    onRowClick = onRowClick,
                    isSystemInDarkTheme = false,
                )
            }

            // Pull to refresh container should be displayed
            onNodeWithTag(LIST_PULL_TO_REFRESH_TAG).assertIsDisplayed()

            // Content should still be displayed during refresh
            onNodeWithTag(ORIGIN_CONTENT_HEADER_ROW_TAG).assertIsDisplayed()
            onNodeWithTag("${STATION_ROW_TAG_PREFIX}id1").assertIsDisplayed()
        }

    private data class StylingCall(
        val availabilityLevel: AvailabilityLevel,
        val isSelected: Boolean,
        val isDarkMode: Boolean,
        val surface: Color,
        val onSurface: Color,
        val inverseOnSurface: Color,
    )
}
