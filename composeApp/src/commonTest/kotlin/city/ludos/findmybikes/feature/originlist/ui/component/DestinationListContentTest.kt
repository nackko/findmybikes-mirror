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
import city.ludos.findmybikes.core.domain.list.entity.AvailabilityLevel
import city.ludos.findmybikes.core.domain.list.usecase.InverseOnSurface
import city.ludos.findmybikes.core.domain.list.usecase.IsDarkMode
import city.ludos.findmybikes.core.domain.list.usecase.IsSelected
import city.ludos.findmybikes.core.domain.list.usecase.OnSurface
import city.ludos.findmybikes.core.domain.list.usecase.RowStyling
import city.ludos.findmybikes.core.domain.list.usecase.Surface
import city.ludos.findmybikes.core.list.ui.ListItemUiModel
import city.ludos.findmybikes.core.list.ui.component.LIST_HEADER_AVAILABILITY_ICON_TAG
import city.ludos.findmybikes.core.list.ui.component.LIST_HEADER_DURATION_ICON_TAG
import city.ludos.findmybikes.core.list.ui.component.LIST_ITEM_AVAILABILITY_TAG_PREFIX
import city.ludos.findmybikes.core.list.ui.component.LIST_ITEM_DURATION_TAG_PREFIX
import city.ludos.findmybikes.core.list.ui.component.LIST_ITEM_NAME_TAG_PREFIX
import city.ludos.findmybikes.core.list.ui.component.LIST_PULL_TO_REFRESH_TAG
import city.ludos.findmybikes.core.list.ui.component.StationId
import city.ludos.findmybikes.fake.feature.originlist.ui.dummyListItemList
import city.ludos.findmybikes.fake.feature.originlist.ui.dummyRowStyling
import city.ludos.findmybikes.fake.feature.originlist.ui.rowStylingLambda
import city.ludos.findmybikes.feature.destinationlist.ui.component.DESTINATION_CONTENT_HEADER_ROW_TAG
import city.ludos.findmybikes.feature.destinationlist.ui.component.DestinationListContent
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class DestinationListContentTest {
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
    fun `displays header and labels (search state)`() =
        runComposeUiTest {
            setContent {
                DestinationListContent(
                    stationList = emptyList(),
                    selectedStationId = "",
                    isRefreshing = false,
                    isSystemInDarkTheme = false,
                    isFavoriteDestination = false,
                    getRowStyling = rowStylingLambda,
                    onPullToRefresh = onPullToRefresh,
                    onRowClick = onRowClick,
                    nameHeaderText = "Search",
                )
            }

            onNodeWithTag(DESTINATION_CONTENT_HEADER_ROW_TAG).assertIsDisplayed()
            onNodeWithTag(LIST_HEADER_DURATION_ICON_TAG).assertIsDisplayed()
            onNodeWithTag(LIST_HEADER_AVAILABILITY_ICON_TAG).assertIsDisplayed()
        }

    @Test
    fun `displays header and labels (favorite state)`() =
        runComposeUiTest {
            setContent {
                DestinationListContent(
                    stationList = emptyList(),
                    selectedStationId = "",
                    isRefreshing = false,
                    isSystemInDarkTheme = false,
                    isFavoriteDestination = true,
                    getRowStyling = rowStylingLambda,
                    onPullToRefresh = onPullToRefresh,
                    onRowClick = onRowClick,
                    nameHeaderText = "Favorites",
                )
            }

            onNodeWithTag(DESTINATION_CONTENT_HEADER_ROW_TAG).assertIsDisplayed()
            onNodeWithTag(LIST_HEADER_DURATION_ICON_TAG).assertIsDisplayed()
            onNodeWithTag(LIST_HEADER_AVAILABILITY_ICON_TAG).assertIsDisplayed()
        }

    @Test
    fun `displays empty list with only header`() =
        runComposeUiTest {
            setContent {
                DestinationListContent(
                    stationList = emptyList(),
                    selectedStationId = "",
                    isRefreshing = false,
                    isSystemInDarkTheme = false,
                    isFavoriteDestination = false,
                    getRowStyling = rowStylingLambda,
                    onPullToRefresh = onPullToRefresh,
                    onRowClick = onRowClick,
                    nameHeaderText = "Search",
                )
            }

            // Header should be displayed
            onNodeWithTag(DESTINATION_CONTENT_HEADER_ROW_TAG).assertIsDisplayed()

            // No station rows should exist
            onNodeWithTag("${STATION_ROW_TAG_PREFIX}st-1").assertDoesNotExist()
            onNodeWithTag("${STATION_ROW_TAG_PREFIX}st-2").assertDoesNotExist()
        }

    @Test
    fun `displays station list with all stations light theme`() =
        runComposeUiTest {
            val stations = dummyListItemList()

            setContent {
                DestinationListContent(
                    stationList = stations,
                    selectedStationId = "id2",
                    isRefreshing = false,
                    isSystemInDarkTheme = false,
                    isFavoriteDestination = false,
                    getRowStyling = rowStylingLambda,
                    onPullToRefresh = onPullToRefresh,
                    onRowClick = onRowClick,
                    nameHeaderText = "Search",
                )
            }

            // Header should be displayed
            onNodeWithTag(DESTINATION_CONTENT_HEADER_ROW_TAG).assertIsDisplayed()

            // All station rows should be displayed
            stations.forEach { station ->
                onNodeWithTag("${STATION_ROW_TAG_PREFIX}${station.id}", useUnmergedTree = true).assertIsDisplayed()
                onNodeWithTag("${LIST_ITEM_NAME_TAG_PREFIX}${station.id}", useUnmergedTree = true).assertIsDisplayed()
                onNodeWithTag("${LIST_ITEM_DURATION_TAG_PREFIX}${station.id}", useUnmergedTree = true).assertIsDisplayed()
                onNodeWithTag("${LIST_ITEM_AVAILABILITY_TAG_PREFIX}${station.id}", useUnmergedTree = true).assertIsDisplayed()

                // Verify station data is displayed
                onNodeWithText(station.name).assertIsDisplayed()
                onNodeWithText(station.duration).assertIsDisplayed()
                onNodeWithText(station.availabilityCount.toString()).assertIsDisplayed()
            }
        }

    @Test
    fun `displays station list with all stations dark theme`() =
        runComposeUiTest {
            val stations = dummyListItemList()

            setContent {
                DestinationListContent(
                    stationList = stations,
                    selectedStationId = "id2",
                    isRefreshing = false,
                    isSystemInDarkTheme = true,
                    isFavoriteDestination = false,
                    getRowStyling = rowStylingLambda,
                    onPullToRefresh = onPullToRefresh,
                    onRowClick = onRowClick,
                    nameHeaderText = "Search",
                )
            }

            // Header should be displayed
            onNodeWithTag(DESTINATION_CONTENT_HEADER_ROW_TAG).assertIsDisplayed()

            // All station rows should be displayed
            stations.forEach { station ->
                onNodeWithTag("${STATION_ROW_TAG_PREFIX}${station.id}", useUnmergedTree = true).assertIsDisplayed()
                onNodeWithTag("${LIST_ITEM_NAME_TAG_PREFIX}${station.id}", useUnmergedTree = true).assertIsDisplayed()
                onNodeWithTag("${LIST_ITEM_DURATION_TAG_PREFIX}${station.id}", useUnmergedTree = true).assertIsDisplayed()
                onNodeWithTag("${LIST_ITEM_AVAILABILITY_TAG_PREFIX}${station.id}", useUnmergedTree = true).assertIsDisplayed()

                // Verify station data is displayed
                onNodeWithText(station.name).assertIsDisplayed()
                onNodeWithText(station.duration).assertIsDisplayed()
                onNodeWithText(station.availabilityCount.toString()).assertIsDisplayed()
            }
        }

    @Test
    fun `calls onRowClick when station row is clicked`() =
        runComposeUiTest {
            resetCallbacks()
            val stations = dummyListItemList()

            setContent {
                DestinationListContent(
                    stationList = stations,
                    selectedStationId = "",
                    isRefreshing = false,
                    isSystemInDarkTheme = false,
                    isFavoriteDestination = false,
                    getRowStyling = rowStylingLambda,
                    onPullToRefresh = onPullToRefresh,
                    onRowClick = onRowClick,
                    nameHeaderText = "Search",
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
            val stations = dummyListItemList()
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
                DestinationListContent(
                    stationList = stations,
                    selectedStationId = "id2", // Station Two is selected
                    isRefreshing = false,
                    isSystemInDarkTheme = false,
                    isFavoriteDestination = false,
                    getRowStyling = trackingGetRowStyling,
                    onPullToRefresh = onPullToRefresh,
                    onRowClick = onRowClick,
                    nameHeaderText = "Search",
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
                    ListItemUiModel(
                        duration = "2",
                        name = "Test Station",
                        id = "test-id",
                        availabilityCount = 5,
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
                DestinationListContent(
                    stationList = stations,
                    selectedStationId = "",
                    isRefreshing = false,
                    isSystemInDarkTheme = false,
                    isFavoriteDestination = false,
                    getRowStyling = customGetRowStyling,
                    onPullToRefresh = onPullToRefresh,
                    onRowClick = onRowClick,
                    nameHeaderText = "Search",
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
                DestinationListContent(
                    stationList = dummyListItemList(),
                    selectedStationId = "",
                    isRefreshing = true,
                    isSystemInDarkTheme = false,
                    isFavoriteDestination = false,
                    getRowStyling = rowStylingLambda,
                    onPullToRefresh = onPullToRefresh,
                    onRowClick = onRowClick,
                    nameHeaderText = "Search",
                )
            }

            // Pull to refresh container should be displayed
            onNodeWithTag(LIST_PULL_TO_REFRESH_TAG).assertIsDisplayed()

            // Content should still be displayed during refresh
            onNodeWithTag(DESTINATION_CONTENT_HEADER_ROW_TAG).assertIsDisplayed()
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
