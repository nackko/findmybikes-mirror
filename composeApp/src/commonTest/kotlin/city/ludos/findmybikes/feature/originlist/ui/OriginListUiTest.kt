/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 11, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.originlist.ui

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import city.ludos.findmybikes.core.design.component.SEARCH_FIELD_CLEAR_BUTTON_TAG
import city.ludos.findmybikes.core.list.ui.component.StationId
import city.ludos.findmybikes.fake.feature.originlist.ui.dummyListItemList
import city.ludos.findmybikes.fake.feature.originlist.ui.rowStylingLambda
import city.ludos.findmybikes.feature.originlist.ui.component.ORIGIN_LIST_FILTER_FIELD_TAG
import city.ludos.findmybikes.feature.originlist.ui.component.ORIGIN_LIST_NO_RESULT_TAG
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
                    stationList = emptyList(),
                    selectedStationId = "",
                    getRowStyling = rowStylingLambda,
                    onRowHighlight = {},
                    headerIcon = ListHeaderIcon.WALK,
                    nameHeaderText = "Lorem ipsum",
                    onRouletteScrollReady = {},
                    uiEventFlow = emptyFlow(),
                    onNameHeaderClick = { },
                    filterFieldState = TextFieldState(),
                    isFilterFieldVisible = false,
                    isNoResultVisible = false,
                    onFilterClearClick = { },
                    onFilterFieldFocusChange = { },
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
                    stationList = dummyListItemList(),
                    selectedStationId = "id1",
                    getRowStyling = rowStylingLambda,
                    onRowHighlight = {},
                    headerIcon = ListHeaderIcon.WALK,
                    nameHeaderText = "Lorem ipsum",
                    onRouletteScrollReady = {},
                    uiEventFlow = emptyFlow(),
                    onNameHeaderClick = { },
                    filterFieldState = TextFieldState(),
                    isFilterFieldVisible = false,
                    isNoResultVisible = false,
                    onFilterClearClick = { },
                    onFilterFieldFocusChange = { },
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
                    stationList = dummyListItemList(),
                    selectedStationId = "id2",
                    getRowStyling = rowStylingLambda,
                    onRowHighlight = {},
                    headerIcon = ListHeaderIcon.WALK,
                    nameHeaderText = "Lorem ipsum",
                    onRouletteScrollReady = {},
                    uiEventFlow = emptyFlow(),
                    onNameHeaderClick = { },
                    filterFieldState = TextFieldState(),
                    isFilterFieldVisible = false,
                    isNoResultVisible = false,
                    onFilterClearClick = { },
                    onFilterFieldFocusChange = { },
                )
            }

            onNodeWithTag(ORIGIN_LIST_CONTENT_TAG).assertIsDisplayed()
            onNodeWithTag(PROGRESS_TAG).assertDoesNotExist()
            onNodeWithTag(ERROR_TAG).assertDoesNotExist()
        }

    @Test
    fun `renders with highlight props and does not crash`() =
        runComposeUiTest {
            var rouletteReadyCalled = false

            setContent {
                OriginListUi(
                    stationList = dummyListItemList(),
                    selectedStationId = "id1",
                    getRowStyling = rowStylingLambda,
                    onRowHighlight = {},
                    headerIcon = ListHeaderIcon.WALK,
                    nameHeaderText = "Lorem ipsum",
                    // supply a target index
                    onRouletteScrollReady = { rouletteReadyCalled = true }, // will be invoked by child when ready
                    uiEventFlow = emptyFlow(),
                    onNameHeaderClick = { },
                    filterFieldState = TextFieldState(),
                    isFilterFieldVisible = false,
                    isNoResultVisible = false,
                    onFilterClearClick = { },
                    onFilterFieldFocusChange = { },
                )
            }

            // We can't deterministically trigger the child's "ready" signal here without peeking internals,
            // but we can at least ensure the composable renders with these props.
            onNodeWithTag(ORIGIN_LIST_CONTENT_TAG).assertIsDisplayed()
        }

    // ---------- FMB-270 origin station filter ----------

    @Test
    fun `filter field is shown when visible and hidden otherwise`() =
        runComposeUiTest {
            var isFilterFieldVisible by mutableStateOf(true)

            setContent {
                OriginListUi(
                    stationList = dummyListItemList(),
                    selectedStationId = "",
                    getRowStyling = rowStylingLambda,
                    onRowHighlight = {},
                    headerIcon = ListHeaderIcon.WALK,
                    nameHeaderText = "Lorem ipsum",
                    onRouletteScrollReady = {},
                    uiEventFlow = emptyFlow(),
                    onNameHeaderClick = { },
                    filterFieldState = TextFieldState(),
                    isFilterFieldVisible = isFilterFieldVisible,
                    isNoResultVisible = false,
                    onFilterClearClick = { },
                    onFilterFieldFocusChange = { },
                )
            }

            onNodeWithTag(ORIGIN_LIST_FILTER_FIELD_TAG).assertIsDisplayed()
            onNodeWithTag(ORIGIN_LIST_NO_RESULT_TAG).assertDoesNotExist()

            runOnIdle { isFilterFieldVisible = false }
            onNodeWithTag(ORIGIN_LIST_FILTER_FIELD_TAG).assertDoesNotExist()
        }

    @Test
    fun `no-result state is shown when flagged`() =
        runComposeUiTest {
            setContent {
                OriginListUi(
                    stationList = emptyList(),
                    selectedStationId = "",
                    getRowStyling = rowStylingLambda,
                    onRowHighlight = {},
                    headerIcon = ListHeaderIcon.WALK,
                    nameHeaderText = "Lorem ipsum",
                    onRouletteScrollReady = {},
                    uiEventFlow = emptyFlow(),
                    onNameHeaderClick = { },
                    filterFieldState = TextFieldState(initialText = "zzz"),
                    isFilterFieldVisible = true,
                    isNoResultVisible = true,
                    onFilterClearClick = { },
                    onFilterFieldFocusChange = { },
                )
            }

            onNodeWithTag(ORIGIN_LIST_NO_RESULT_TAG).assertIsDisplayed()
        }

    @Test
    fun `clear button click on filter field invokes callback`() =
        runComposeUiTest {
            var clearClicked = false

            setContent {
                OriginListUi(
                    stationList = dummyListItemList(),
                    selectedStationId = "",
                    getRowStyling = rowStylingLambda,
                    onRowHighlight = {},
                    headerIcon = ListHeaderIcon.WALK,
                    nameHeaderText = "Lorem ipsum",
                    onRouletteScrollReady = {},
                    uiEventFlow = emptyFlow(),
                    onNameHeaderClick = { },
                    filterFieldState = TextFieldState(initialText = "berri"),
                    isFilterFieldVisible = true,
                    isNoResultVisible = false,
                    onFilterClearClick = { clearClicked = true },
                    onFilterFieldFocusChange = { },
                )
            }

            onNodeWithTag(SEARCH_FIELD_CLEAR_BUTTON_TAG).performClick()
            waitForIdle()
            assertTrue(clearClicked)
        }
}
